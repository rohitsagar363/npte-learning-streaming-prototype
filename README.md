NPTE Learning Intelligence Platform
====================================

Streaming + graph-based recommendation engine for physiotherapy education. It ingests student learning events, detects weak topics in real time, and uses a Neo4j knowledge graph to suggest prerequisite or related content for National Physical Therapy Examination (NPTE) prep.

Problem Statement
-----------------
- Students must master hundreds of musculoskeletal, neurological, and outcome-measure concepts.
- Traditional platforms are static: they rarely detect weak topics automatically, track signals in real time, or recommend prerequisites dynamically.
- This project demonstrates a streaming-first architecture that converts learning activity into actionable study recommendations.

Architecture Overview
---------------------
Event flow:

```
Student Events
   │
   ▼
Redpanda (Kafka API)
   │
   ▼
Apache Flink (stream processing)
   │
   ▼
PostgreSQL (aggregated learning signals)
   │
   ▼
Neo4j (topic graph)
   │
   ▼
Recommendation Engine (Python)
```

Architecture Diagram:

<p align="center">
  <img src="docs/architecture.png" alt="NPTE architecture diagram" width="900">
</p>

Layer | Technology | Role
----- | ---------- | ----
Event Streaming | Redpanda (Kafka API) | High-throughput ingestion
Stream Processing | Apache Flink | Real-time aggregation of learning signals
Relational Storage | PostgreSQL | Persistent learning metrics
Graph Database | Neo4j | Topic relationships and prerequisites
Recommendation Engine | Python | Graph-based study recommendations
Container Runtime | Docker | Local distributed stack

Key Features
------------
- **Real-time signal detection:** Processes topic views, quiz attempts, and case completions; flags weak topics when wrong_count ≥ 2 or avg_score < 60.
- **Knowledge graph:** Encodes clinical relationships (e.g., `ACL Injury -> PREREQUISITE_FOR -> ACL Rehab Phases`) to surface prerequisites, related concepts, and outcome-measure reviews.
- **End-to-end demo:** Producer → Flink job → Postgres aggregates → Neo4j graph → recommendation generation.

Event Schema
------------
```json
{
  "event_id": "uuid",
  "user_id": "u1",
  "event_type": "quiz_attempted",
  "topic_id": "acl_injury",
  "score": 40,
  "duration_seconds": 60,
  "event_ts": "2026-03-10T21:31:13Z"
}
```

Supported event types:

Event | Meaning
---- | -------
topic_viewed | Student opened a study topic
quiz_attempted | Student attempted a quiz
case_completed | Student completed a clinical case

Flink Stream Processing Logic
-----------------------------
- Aggregates by `(user_id, topic_id)`.
- Metrics: attempts, average score, incorrect attempts, topic views.
- Weak-topic rule: `wrong_count >= 2 OR avg_score < 60`.
- Results sink: `user_topic_stats` in PostgreSQL.

Graph-Based Recommendation Logic
--------------------------------
1) Detect weak topic.  
2) Query Neo4j:
   ```
   MATCH (t:Topic {topic_id:$topic_id})-[:PREREQUISITE_FOR|RELATED_TO]->(r:Topic)
   RETURN r
   ```
3) Store recommendation in `recommendation_signals`.

Example:

Weak Topic | Recommendation
--------- | --------------
ACL Injury | ACL Rehab Phases

Project Structure
-----------------
```
npte-learning-streaming-prototype
│
├── docker/                 # docker-compose stack
├── flink-job/              # Flink streaming job
├── producer/               # Python event producer
├── postgres/               # SQL schema + seed topics
├── neo4j/                  # Graph seeds + queries
├── scripts/                # Inspection + recommendation helpers
└── docs/                   # Architecture diagram (optional)
```

Local Deployment
----------------
1) **Start infrastructure**
   - `docker compose -f docker/docker-compose.yml up -d`
   - Ports: Postgres 5434, Neo4j 7474/7687, Redpanda 9092, Flink UI 8081.

2) **Initialize databases**
   - PostgreSQL  
     - `cat postgres/schema.sql | docker exec -i npte-postgres psql -U postgres -d npte`  
     - `cat postgres/seed_topics.sql | docker exec -i npte-postgres psql -U postgres -d npte`
   - Neo4j  
     - `cat neo4j/seed_graph.cypher | docker exec -i npte-neo4j cypher-shell -u neo4j -p password123`

3) **Deploy Flink job**
   - `cd flink-job && mvn clean package`
   - `docker cp target/learning-events-job-1.0-SNAPSHOT.jar npte-flink-jobmanager:/opt/flink/usrlib/`
   - `docker exec -it npte-flink-jobmanager flink run /opt/flink/usrlib/learning-events-job-1.0-SNAPSHOT.jar`
   - UI: http://localhost:8081

4) **Run event producer**
   - `source .venv/bin/activate`
   - `python producer/app.py`

5) **Inspect aggregates**
   - `docker exec -it npte-postgres psql -U postgres -d npte -c "SELECT * FROM user_topic_stats;"`

6) **Generate recommendations**
   - `python scripts/generate_recommendations.py`
   - `docker exec -it npte-postgres psql -U postgres -d npte -c "SELECT * FROM recommendation_signals;"`

Observability
-------------
- Flink Dashboard: http://localhost:8081
- Neo4j Browser: http://localhost:7474
- Redpanda topic inspection: `docker exec -it npte-redpanda rpk topic consume learning-events`

Production Improvements
-----------------------
- Schema registry for event contracts.
- Exactly-once guarantees and checkpointed stateful operators.
- Event deduplication by event_id.
- Kubernetes deployment for Flink and brokers.
- Observability via Prometheus + Grafana.
- Feature store integration for ML-driven recommendations.

Tech Stack
----------
Category | Technology
-------- | ----------
Streaming | Redpanda / Kafka
Stream Processing | Apache Flink
Relational Storage | PostgreSQL
Graph Storage | Neo4j
Recommendation Engine | Python
Container Runtime | Docker

Why This Architecture Matters
-----------------------------
Demonstrates how stream processing plus knowledge graphs enable adaptive learning platforms, medical education tools, and behavior-driven recommendation systems that react to learner performance in real time.
