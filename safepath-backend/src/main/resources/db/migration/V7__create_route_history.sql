CREATE TABLE route_history (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    source_location GEOMETRY(Point, 4326) NOT NULL,
    destination_location GEOMETRY(Point, 4326) NOT NULL,
    source_address VARCHAR(255),
    destination_address VARCHAR(255),
    distance_meters DOUBLE PRECISION NOT NULL,
    duration_seconds BIGINT NOT NULL,
    selected_route_type VARCHAR(50) NOT NULL DEFAULT 'FASTEST',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_route_history_user_id ON route_history(user_id);
CREATE INDEX idx_route_history_source ON route_history USING GIST(source_location);
CREATE INDEX idx_route_history_destination ON route_history USING GIST(destination_location);
