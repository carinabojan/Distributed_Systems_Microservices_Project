CREATE TABLE hourly_energy (
    id UUID PRIMARY KEY,
    device_id UUID NOT NULL,
    hour_start TIMESTAMP NOT NULL,
    total_energy DOUBLE PRECISION NOT NULL
);
