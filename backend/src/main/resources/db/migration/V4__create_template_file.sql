CREATE TABLE template_file (
    id BIGINT NOT NULL AUTO_INCREMENT,
    template_id BIGINT NOT NULL,
    file_key VARCHAR(100) NOT NULL,
    file_size BIGINT NOT NULL,
    content_type VARCHAR(100) NOT NULL,
    orientation VARCHAR(20) NOT NULL,
    page_size VARCHAR(20) NOT NULL,
    color VARCHAR(20) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_template_file_option UNIQUE (template_id, orientation, page_size, color),
    CONSTRAINT uk_template_file_key UNIQUE (file_key),
    CONSTRAINT fk_template_file_template FOREIGN KEY (template_id) REFERENCES template (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

ALTER TABLE template ADD COLUMN tone VARCHAR(20) NULL;