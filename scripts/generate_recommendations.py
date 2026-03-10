import psycopg2
from neo4j import GraphDatabase

POSTGRES_CONFIG = {
    "host": "localhost",
    "port": 5434,
    "dbname": "npte",
    "user": "postgres",
    "password": "postgres",
}

NEO4J_URI = "bolt://localhost:7687"
NEO4J_USER = "neo4j"
NEO4J_PASSWORD = "password123"


def get_weak_topics():
    conn = psycopg2.connect(**POSTGRES_CONFIG)
    cur = conn.cursor()
    cur.execute("""
        SELECT user_id, topic_id
        FROM user_topic_stats
        WHERE weak_signal = TRUE
    """)
    rows = cur.fetchall()
    cur.close()
    conn.close()
    return rows


def get_related_topic(tx, topic_id):
    query = """
    MATCH (t:Topic {topic_id: $topic_id})-[:PREREQUISITE_FOR|RELATED_TO]->(r:Topic)
    RETURN r.topic_id AS recommended_topic_id, r.title AS title
    LIMIT 1
    """
    result = tx.run(query, topic_id=topic_id)
    return result.single()


def save_recommendation(user_id, topic_id, recommended_topic_id, reason, priority="high"):
    conn = psycopg2.connect(**POSTGRES_CONFIG)
    cur = conn.cursor()
    cur.execute("""
        INSERT INTO recommendation_signals (user_id, topic_id, recommended_topic_id, reason, priority)
        VALUES (%s, %s, %s, %s, %s)
    """, (user_id, topic_id, recommended_topic_id, reason, priority))
    conn.commit()
    cur.close()
    conn.close()


def main():
    weak_topics = get_weak_topics()
    if not weak_topics:
        print("No weak topics found.")
        return

    driver = GraphDatabase.driver(NEO4J_URI, auth=(NEO4J_USER, NEO4J_PASSWORD))

    with driver.session() as session:
        for user_id, topic_id in weak_topics:
            record = session.execute_read(get_related_topic, topic_id)
            if record:
                recommended_topic_id = record["recommended_topic_id"]
                title = record["title"]
                reason = f"Weak in {topic_id}; recommend related/prerequisite topic {recommended_topic_id}"
                save_recommendation(user_id, topic_id, recommended_topic_id, reason)
                print(f"Saved recommendation for {user_id}: {topic_id} -> {recommended_topic_id} ({title})")
            else:
                print(f"No related topic found for {topic_id}")

    driver.close()


if __name__ == "__main__":
    main()