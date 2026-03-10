CREATE TABLE IF NOT EXISTS topics (
    topic_id TEXT PRIMARY KEY,
    title TEXT NOT NULL,
    category TEXT NOT NULL
);

INSERT INTO topics (topic_id, title, category) VALUES
('acl_injury', 'ACL Injury', 'Musculoskeletal'),
('acl_rehab_phases', 'ACL Rehab Phases', 'Musculoskeletal'),
('meniscus_injury', 'Meniscus Injury', 'Musculoskeletal'),
('stroke_rehabilitation', 'Stroke Rehabilitation', 'Neurology'),
('berg_balance_scale', 'Berg Balance Scale', 'Outcome Measure'),
('parkinsons_disease', 'Parkinson Disease', 'Neurology'),
('timed_up_and_go', 'Timed Up and Go', 'Outcome Measure'),
('rotator_cuff_tear', 'Rotator Cuff Tear', 'Musculoskeletal'),
('low_back_pain', 'Low Back Pain', 'Musculoskeletal'),
('lateral_ankle_sprain', 'Lateral Ankle Sprain', 'Musculoskeletal')
ON CONFLICT (topic_id) DO NOTHING;