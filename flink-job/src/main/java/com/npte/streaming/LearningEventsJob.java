package com.npte.streaming;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.flink.api.common.functions.AggregateFunction;
import org.apache.flink.api.common.serialization.SimpleStringSchema;
import org.apache.flink.connector.jdbc.JdbcConnectionOptions;
import org.apache.flink.connector.jdbc.JdbcExecutionOptions;
import org.apache.flink.connector.jdbc.JdbcSink;
import org.apache.flink.connector.kafka.source.KafkaSource;
import org.apache.flink.connector.kafka.source.enumerator.initializer.OffsetsInitializer;
import org.apache.flink.streaming.api.datastream.DataStream;
import org.apache.flink.streaming.api.environment.StreamExecutionEnvironment;

public class LearningEventsJob {

    public static void main(String[] args) throws Exception {
        final StreamExecutionEnvironment env = StreamExecutionEnvironment.getExecutionEnvironment();
        env.setParallelism(1);

        ObjectMapper mapper = new ObjectMapper();

        KafkaSource<String> source = KafkaSource.<String>builder()
                .setBootstrapServers("redpanda:9092")
                .setTopics("learning-events")
                .setGroupId("npte-flink-group")
                .setStartingOffsets(OffsetsInitializer.earliest())
                .setValueOnlyDeserializer(new SimpleStringSchema())
                .build();

        DataStream<LearningEvent> events = env
                .fromSource(source, org.apache.flink.api.common.eventtime.WatermarkStrategy.noWatermarks(), "Kafka Source")
                .map(json -> mapper.readValue(json, LearningEvent.class))
                .name("Parse JSON");

        DataStream<UserTopicStat> stats = events
                .keyBy(event -> event.user_id + "|" + event.topic_id)
                .map(new org.apache.flink.api.common.functions.RichMapFunction<LearningEvent, UserTopicStat>() {
                    private transient java.util.Map<String, UserTopicStat> localState;

                    @Override
                    public void open(org.apache.flink.configuration.Configuration parameters) {
                        localState = new java.util.HashMap<>();
                    }

                    @Override
                    public UserTopicStat map(LearningEvent event) {
                        String key = event.user_id + "|" + event.topic_id;
                        UserTopicStat stat = localState.getOrDefault(key, new UserTopicStat(event.user_id, event.topic_id));

                        if ("quiz_attempted".equals(event.event_type)) {
                            stat.attempts += 1;
                            if (event.score != null) {
                                stat.totalScore += event.score;
                                stat.scoredCount += 1;
                                if (event.score < 60) {
                                    stat.wrongCount += 1;
                                }
                            }
                        } else if ("topic_viewed".equals(event.event_type)) {
                            stat.viewCount += 1;
                        } else if ("case_completed".equals(event.event_type)) {
                            stat.caseCount += 1;
                        }

                        stat.lastEventTs = event.event_ts;

                        double avgScore = stat.getAvgScore();
                        stat.weakSignal = (stat.wrongCount >= 2) || (stat.scoredCount > 0 && avgScore < 60);

                        localState.put(key, stat);
                        return stat;
                    }
                })
                .name("Aggregate User Topic Stats");

        stats.addSink(
                JdbcSink.sink(
                        "INSERT INTO user_topic_stats " +
                                "(user_id, topic_id, attempts, avg_score, wrong_count, view_count, case_count, weak_signal, last_event_ts) " +
                                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?::timestamp) " +
                                "ON CONFLICT (user_id, topic_id) DO UPDATE SET " +
                                "attempts = EXCLUDED.attempts, " +
                                "avg_score = EXCLUDED.avg_score, " +
                                "wrong_count = EXCLUDED.wrong_count, " +
                                "view_count = EXCLUDED.view_count, " +
                                "case_count = EXCLUDED.case_count, " +
                                "weak_signal = EXCLUDED.weak_signal, " +
                                "last_event_ts = EXCLUDED.last_event_ts",
                        (ps, stat) -> {
                            ps.setString(1, stat.userId);
                            ps.setString(2, stat.topicId);
                            ps.setInt(3, stat.attempts);
                            ps.setDouble(4, stat.getAvgScore());
                            ps.setInt(5, stat.wrongCount);
                            ps.setInt(6, stat.viewCount);
                            ps.setInt(7, stat.caseCount);
                            ps.setBoolean(8, stat.weakSignal);
                            ps.setString(9, stat.lastEventTs);
                        },
                        JdbcExecutionOptions.builder()
                                .withBatchSize(1)
                                .withBatchIntervalMs(1000)
                                .withMaxRetries(3)
                                .build(),
                        new JdbcConnectionOptions.JdbcConnectionOptionsBuilder()
                                .withUrl("jdbc:postgresql://postgres:5432/npte")
                                .withDriverName("org.postgresql.Driver")
                                .withUsername("postgres")
                                .withPassword("postgres")
                                .build()
                )
        ).name("Write to Postgres");

        env.execute("NPTE Learning Events Job");
    }
}