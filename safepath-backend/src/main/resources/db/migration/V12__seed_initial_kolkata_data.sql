-- Initial Seed Data: Kolkata Safety Zones, Police Stations, Emergency Hospitals & Transit Safe Hubs
-- Coordinates are (Longitude, Latitude) in SRID 4326

INSERT INTO safety_zones (id, name, zone_type, geometry, description, data_source, updated_at)
VALUES
    (gen_random_uuid(), 'Kolkata Police HQ (Lalbazar)', 'POLICE_STATION', 
     ST_SetSRID(ST_MakePoint(88.3516, 22.5714), 4326), 
     'Central Headquarters of Kolkata Police with 24x7 emergency control room', 'KOLKATA_POLICE', CURRENT_TIMESTAMP),

    (gen_random_uuid(), 'Park Street Police Station', 'POLICE_STATION', 
     ST_SetSRID(ST_MakePoint(88.3562, 22.5512), 4326), 
     '24x7 Active police station with dedicated women assistance cell', 'KOLKATA_POLICE', CURRENT_TIMESTAMP),

    (gen_random_uuid(), 'Bidhannagar North Police Station', 'POLICE_STATION', 
     ST_SetSRID(ST_MakePoint(88.4116, 22.5898), 4326), 
     'Salt Lake Sector 1 police post with round-the-clock patrolling', 'BIDHANNAGAR_POLICE', CURRENT_TIMESTAMP),

    (gen_random_uuid(), 'Jadavpur Police Station', 'POLICE_STATION', 
     ST_SetSRID(ST_MakePoint(88.3697, 22.4988), 4326), 
     'South Kolkata active police station covering Jadavpur and 8B area', 'KOLKATA_POLICE', CURRENT_TIMESTAMP),

    (gen_random_uuid(), 'Shyambazar Five Point Police Post', 'POLICE_STATION', 
     ST_SetSRID(ST_MakePoint(88.3712, 22.6025), 4326), 
     'North Kolkata major junction police booth with CCTV coverage', 'KOLKATA_POLICE', CURRENT_TIMESTAMP),

    (gen_random_uuid(), 'SSKM Hospital (IPGMER)', 'HOSPITAL', 
     ST_SetSRID(ST_MakePoint(88.3426, 22.5398), 4326), 
     'Premier government hospital with 24x7 trauma & emergency center', 'GOVT_WEST_BENGAL', CURRENT_TIMESTAMP),

    (gen_random_uuid(), 'Calcutta Medical College & Hospital', 'HOSPITAL', 
     ST_SetSRID(ST_MakePoint(88.3622, 22.5728), 4326), 
     '24x7 Emergency medical facility on College Street', 'GOVT_WEST_BENGAL', CURRENT_TIMESTAMP),

    (gen_random_uuid(), 'RG Kar Medical College Hospital', 'HOSPITAL', 
     ST_SetSRID(ST_MakePoint(88.3732, 22.6044), 4326), 
     'North Kolkata emergency medical center and casualty department', 'GOVT_WEST_BENGAL', CURRENT_TIMESTAMP),

    (gen_random_uuid(), 'Esplanade Metro Safe Transit Zone', 'SAFE_SHELTER', 
     ST_SetSRID(ST_MakePoint(88.3524, 22.5647), 4326), 
     'Major transit exchange with heavy security presence and illuminated corridors', 'KOLKATA_METRO', CURRENT_TIMESTAMP),

    (gen_random_uuid(), 'Howrah Railway Safe Hub', 'SAFE_SHELTER', 
     ST_SetSRID(ST_MakePoint(88.3426, 22.5838), 4326), 
     'Major transport hub with RPF and GRP assistance booths', 'INDIAN_RAILWAYS', CURRENT_TIMESTAMP);
