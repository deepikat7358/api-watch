
CREATE TABLE monitored_apis (

    id BIGINT NOT NULL AUTO_INCREMENT,

    project_id BIGINT NOT NULL,

    name VARCHAR(150) NOT NULL,

    url VARCHAR(2048) NOT NULL,

    http_method VARCHAR(10) NOT NULL,

    interval_seconds INT NOT NULL,

    timeout_ms INT NOT NULL,

    slow_threshold_ms INT NOT NULL,

    is_active BOOLEAN NOT NULL DEFAULT TRUE,

    current_status VARCHAR(20) NOT NULL DEFAULT 'UNKNOWN',

    last_checked_at DATETIME NULL,

    next_check_at DATETIME NULL,

    PRIMARY KEY (id),

    CONSTRAINT fk_monitored_apis_project
        FOREIGN KEY (project_id)
        REFERENCES projects(id)
        ON DELETE CASCADE,

    INDEX idx_monitored_apis_project_id (project_id),

    INDEX idx_monitored_apis_next_check_at (next_check_at)

);
