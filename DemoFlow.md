# 1. Start infra
docker compose -f docker/docker-compose.yml up -d

# 2. Initialize Postgres
cat postgres/schema.sql | docker exec -i npte-postgres psql -U postgres -d npte
cat postgres/seed_topics.sql | docker exec -i npte-postgres psql -U postgres -d npte

# 3. Initialize Neo4j
cat neo4j/seed_graph.cypher | docker exec -i npte-neo4j cypher-shell -u neo4j -p password123

# 4. Create topics in Redpanda
docker exec -it npte-redpanda rpk topic create learning-events
docker exec -it npte-redpanda rpk topic create weak-topic-signals
docker exec -it npte-redpanda rpk topic create recommendation-events

# 5. Run Flink job
docker cp flink-job/target/learning-events-job-1.0-SNAPSHOT.jar npte-flink-jobmanager:/opt/flink/usrlib/
docker exec -it npte-flink-jobmanager flink run /opt/flink/usrlib/learning-events-job-1.0-SNAPSHOT.jar

# 6. Produce events
source .venv/bin/activate
python producer/app.py

# 7. Inspect weak-topic stats
docker exec -it npte-postgres psql -U postgres -d npte -c "SELECT * FROM user_topic_stats;"

# 8. Generate recommendations
python scripts/generate_recommendations.py

# 9. Inspect recommendations
docker exec -it npte-postgres psql -U postgres -d npte -c "SELECT * FROM recommendation_signals;"