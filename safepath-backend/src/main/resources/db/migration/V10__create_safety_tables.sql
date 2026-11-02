CREATE TABLE road_segments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    osm_id VARCHAR(50),
    road_type VARCHAR(50),
    geometry GEOMETRY(LineString, 4326) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_road_segments_geom ON road_segments USING GIST(geometry);

CREATE TABLE safety_zones (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(150) NOT NULL,
    zone_type VARCHAR(50) NOT NULL,
    geometry GEOMETRY(Geometry, 4326) NOT NULL,
    description TEXT,
    data_source VARCHAR(100) NOT NULL DEFAULT 'KOLKATA_POLICE',
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_safety_zones_geom ON safety_zones USING GIST(geometry);
CREATE INDEX idx_safety_zones_type ON safety_zones(zone_type);
