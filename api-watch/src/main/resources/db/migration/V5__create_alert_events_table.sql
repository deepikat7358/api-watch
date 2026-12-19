
CREATE TABLE alert_events (

    id BIGINT NOT NULL AUTO_INCREMENT,

    monitored_api_id BIGINT NOT NULL,

    event_type VARCHAR(20) NOT NULL,

    started_at DATETIME NOT NULL,

    resolved_at DATETIME NULL,

    downtime_seconds BIGINT NULL,

    delivery_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

    last_error VARCHAR(1000) NULL,

    PRIMARY KEY (id),

    CONSTRAINT fk_alert_events_monitored_api
        FOREIGN KEY (monitored_api_id)
        REFERENCES monitored_apis(id)
        ON DELETE CASCADE,

    INDEX idx_alert_events_api_started_at
        (monitored_api_id, started_at),

    INDEX idx_alert_events_api_event_type
        (monitored_api_id, event_type)

);
