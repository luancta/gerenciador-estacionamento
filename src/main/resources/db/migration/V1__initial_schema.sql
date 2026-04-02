CREATE DATABASE IF NOT EXISTS parkingdb;
USE parkingdb;

CREATE TABLE sectors (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(80) NOT NULL,
    base_price DECIMAL(10, 2) NOT NULL,
    max_capacity INT NOT NULL,
    open_hour TIME NOT NULL,
    close_hour TIME NOT NULL,
    duration_limit_minutes INT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_sectors_name UNIQUE (name)
);

CREATE TABLE spots (
    id BIGINT NOT NULL AUTO_INCREMENT,
    sector_id BIGINT NOT NULL,
    lat DECIMAL(9, 6) NOT NULL,
    lng DECIMAL(9, 6) NOT NULL,
    occupied TINYINT(1) NOT NULL DEFAULT 0,
    version BIGINT,
    PRIMARY KEY (id),
    CONSTRAINT uk_spot_sector_coordinates UNIQUE (sector_id, lat, lng),
    CONSTRAINT fk_spots_sector FOREIGN KEY (sector_id) REFERENCES sectors (id)
);

CREATE TABLE parking_stays (
    id BIGINT NOT NULL AUTO_INCREMENT,
    plate VARCHAR(10) NOT NULL,
    entry_at DATETIME(6) NOT NULL,
    exit_at DATETIME(6) NULL,
    sector_id BIGINT NULL,
    spot_id BIGINT NULL,
    hourly_rate_at_entry DECIMAL(10, 2) NOT NULL,
    final_amount DECIMAL(10, 2) NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_parking_stays_sector FOREIGN KEY (sector_id) REFERENCES sectors (id),
    CONSTRAINT fk_parking_stays_spot FOREIGN KEY (spot_id) REFERENCES spots (id)
);

CREATE INDEX idx_spots_sector_id ON spots (sector_id);
CREATE INDEX idx_parking_stay_plate ON parking_stays (plate);
CREATE INDEX idx_parking_stay_entry_time ON parking_stays (entry_at);
CREATE INDEX idx_parking_stay_plate_exit_entry ON parking_stays (plate, exit_at, entry_at);
CREATE INDEX idx_parking_stay_sector_exit ON parking_stays (sector_id, exit_at);
CREATE INDEX idx_parking_stay_spot_exit ON parking_stays (spot_id, exit_at);

