MATCH (t:Topic {topic_id:'acl_injury'})-[:RELATED_TO|PREREQUISITE_FOR]->(r:Topic)
RETURN t.title, type(relationships((t)-[]->(r))[0]), r.title;