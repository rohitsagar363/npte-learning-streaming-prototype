// 1. Create Categories
MERGE (m:Category {name:'Musculoskeletal'})
MERGE (n:Category {name:'Neurology'})
MERGE (o:Category {name:'Outcome Measure'})

// 2. Create Topics
MERGE (acl:Topic {topic_id:'acl_injury', title:'ACL Injury'})
MERGE (aclr:Topic {topic_id:'acl_rehab_phases', title:'ACL Rehab Phases'})
MERGE (men:Topic {topic_id:'meniscus_injury', title:'Meniscus Injury'})
MERGE (str:Topic {topic_id:'stroke_rehabilitation', title:'Stroke Rehabilitation'})
MERGE (berg:Topic {topic_id:'berg_balance_scale', title:'Berg Balance Scale'})
MERGE (park:Topic {topic_id:'parkinsons_disease', title:'Parkinson Disease'})
MERGE (tug:Topic {topic_id:'timed_up_and_go', title:'Timed Up and Go'})
MERGE (rtc:Topic {topic_id:'rotator_cuff_tear', title:'Rotator Cuff Tear'})
MERGE (lbp:Topic {topic_id:'low_back_pain', title:'Low Back Pain'})
MERGE (las:Topic {topic_id:'lateral_ankle_sprain', title:'Lateral Ankle Sprain'})

// 3. Create Relationships (Variables are still in scope from steps above)
MERGE (acl)-[:BELONGS_TO]->(m)
MERGE (aclr)-[:BELONGS_TO]->(m)
MERGE (men)-[:BELONGS_TO]->(m)
MERGE (rtc)-[:BELONGS_TO]->(m)
MERGE (lbp)-[:BELONGS_TO]->(m)
MERGE (las)-[:BELONGS_TO]->(m)
MERGE (str)-[:BELONGS_TO]->(n)
MERGE (park)-[:BELONGS_TO]->(n)
MERGE (berg)-[:BELONGS_TO]->(o)
MERGE (tug)-[:BELONGS_TO]->(o)

MERGE (acl)-[:PREREQUISITE_FOR]->(aclr)
MERGE (men)-[:RELATED_TO]->(acl)
MERGE (str)-[:RELATED_TO]->(berg)
MERGE (park)-[:RELATED_TO]->(tug);