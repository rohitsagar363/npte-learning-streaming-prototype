import json
import time
import uuid
from datetime import datetime, timezone
from confluent_kafka import Producer

TOPIC = "learning-events"

producer = Producer({"bootstrap.servers": "localhost:19092"})

events = [
    {
        "event_id": str(uuid.uuid4()),
        "user_id": "u1",
        "event_type": "topic_viewed",
        "topic_id": "acl_injury",
        "score": None,
        "duration_seconds": 180,
        "event_ts": datetime.now(timezone.utc).isoformat()
    },
    {
        "event_id": str(uuid.uuid4()),
        "user_id": "u1",
        "event_type": "quiz_attempted",
        "topic_id": "acl_injury",
        "score": 40,
        "duration_seconds": 60,
        "event_ts": datetime.now(timezone.utc).isoformat()
    },
    {
        "event_id": str(uuid.uuid4()),
        "user_id": "u1",
        "event_type": "quiz_attempted",
        "topic_id": "acl_injury",
        "score": 35,
        "duration_seconds": 50,
        "event_ts": datetime.now(timezone.utc).isoformat()
    },
    {
        "event_id": str(uuid.uuid4()),
        "user_id": "u2",
        "event_type": "topic_viewed",
        "topic_id": "stroke_rehabilitation",
        "score": None,
        "duration_seconds": 240,
        "event_ts": datetime.now(timezone.utc).isoformat()
    },
    {
        "event_id": str(uuid.uuid4()),
        "user_id": "u2",
        "event_type": "quiz_attempted",
        "topic_id": "stroke_rehabilitation",
        "score": 85,
        "duration_seconds": 70,
        "event_ts": datetime.now(timezone.utc).isoformat()
    }
]

for event in events:
    producer.produce(TOPIC, key=event["user_id"], value=json.dumps(event).encode("utf-8"))
    producer.flush()
    print("Produced:", event)
    time.sleep(1)