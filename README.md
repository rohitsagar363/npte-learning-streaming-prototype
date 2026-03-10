# NPTE Learning Streaming Prototype

A real-time data platform designed to transform physiotherapy domain knowledge into a structured learning experience for NPTE candidates using an event-driven architecture.

## 🎯 Project Goal
To build an intelligence platform that ingests NPTE-related content (topics, cases, outcome measures), enriches it using LLMs, and provides personalized study recommendations through real-time stream processing.

## 🏗 Architecture
The system follows a medallion-style data architecture integrated with a streaming backbone:
* **Ingestion Layer:** Batch and streaming ingestion of PT resources (CSV seeds, medical abstracts, and reference links).
* **Streaming Layer:** Redpanda (Kafka-compatible) for the event backbone and Apache Flink for real-time processing of user learning signals (e.g., quiz attempts, topic views).
* **Storage Layer:** PostgreSQL for structured relational data and Neo4j for modeling complex topic dependencies and prerequisite graphs.
* **AI Layer:** Local LLM pipelines (via Ollama) for automated summarization, quiz generation, and clinical case enrichment.

## 🛠 Services
* **npte-postgres:** Primary relational store for resources, quizzes, and user progress.
* **npte-redpanda:** Event backbone for streaming learning activity.
* **npte-flink:** Stream processing engine for detecting weak areas and generating signals.
* **npte-neo4j:** Knowledge graph for relationship-heavy recommendations.
* **jobmanager/taskmanager:** Flink cluster components for distributed processing.

## 💻 Commands

### Start Infrastructure
```bash
docker compose up -d

# Create tables
python app/database/create_tables.py

# Verify tables exist
docker exec -it npte-postgres psql -U postgres -d npte -c "\dt"

python scripts/inspect_postgres.py

# Create directory in container
docker exec -it npte-flink-jobmanager mkdir -p /opt/flink/usrlib/

# Copy JAR
docker cp target/learning-events-job-1.0-SNAPSHOT.jar npte-flink-jobmanager:/opt/flink/usrlib/

```

✅ What is Implemented
Infrastructure: Multi-service Docker Compose setup (Postgres, Redpanda, Neo4j, Flink).

Data Modeling: Initial PostgreSQL schema for topics, learning resources, and user profiles.

Connectivity: Python-to-Postgres connection logic with support for custom port mapping (5433:5432) to avoid local host conflicts on macOS.

DevOps: Basic docker cp workflows for deploying Flink job JARs and directory initialization.

🚀 What is Next
Event Schemas: Define Avro/JSON schemas for topic_viewed and quiz_attempted events in the Redpanda cluster.

Flink Jobs: Implement the first Flink stream job to aggregate user performance and trigger weak-area signals.

Neo4j Integration: Populate the graph database with topic-to-topic relationships (e.g., "Anatomy" is a prerequisite for "Rehab").

LLM Refinement: Improving the robust parsing of JSON outputs from local Ollama models (phi3.5 and qwen2.5).

Note: If you encounter a role "postgres" does not exist error, ensure your local Mac Postgres service is stopped (brew services stop postgresql) or verify your docker-compose.yml port mapping is set to 5434:5432.