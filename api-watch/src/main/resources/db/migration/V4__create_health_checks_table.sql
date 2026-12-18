
CREATE TABLE health_checks (

    id BIGINT NOT NULL AUTO_INCREMENT,

    monitored_api_id BIGINT NOT NULL,

    status VARCHAR(20) NOT NULL,

    http_status_code INT,

    response_time_ms BIGINT,

    error_type VARCHAR(50),

    error_message VARCHAR(1000),

    checked_at DATETIME NOT NULL,

    PRIMARY KEY (id),

    CONSTRAINT fk_health_checks_monitored_api
        FOREIGN KEY (monitored_api_id)
        REFERENCES monitored_apis(id)
        ON DELETE CASCADE,

    INDEX idx_health_checks_api_checked_at
        (monitored_api_id, checked_at)

);
