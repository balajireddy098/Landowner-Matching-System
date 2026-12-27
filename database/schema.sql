USE landowner_db;

CREATE TABLE land_records (
    record_id VARCHAR(20) PRIMARY KEY,
    owner_name VARCHAR(150) NOT NULL,
    father_name VARCHAR(150) NOT NULL,
    village VARCHAR(150) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE record_links (
    link_id INT AUTO_INCREMENT PRIMARY KEY,
    record_id_1 VARCHAR(20) NOT NULL,
    record_id_2 VARCHAR(20) NOT NULL,
    match_score DECIMAL(5,2) NOT NULL,
    approved_by VARCHAR(100) NOT NULL,
    approved_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (record_id_1)
        REFERENCES land_records(record_id),

    FOREIGN KEY (record_id_2)
        REFERENCES land_records(record_id),

    UNIQUE (record_id_1, record_id_2),

    CHECK (record_id_1 < record_id_2),

    CHECK (match_score BETWEEN 0 AND 100)
);

CREATE TABLE audit_logs (
    audit_id INT AUTO_INCREMENT PRIMARY KEY,
    record_id_1 VARCHAR(20) NOT NULL,
    record_id_2 VARCHAR(20) NOT NULL,
    action ENUM('APPROVED', 'REJECTED') NOT NULL,
    officer_name VARCHAR(100) NOT NULL,
    action_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (record_id_1)
        REFERENCES land_records(record_id),

    FOREIGN KEY (record_id_2)
        REFERENCES land_records(record_id)
);