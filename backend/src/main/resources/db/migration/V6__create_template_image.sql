CREATE TABLE template_image (
    id BIGINT NOT NULL AUTO_INCREMENT,
    template_id BIGINT NOT NULL,
    orientation VARCHAR(20) NOT NULL,
    color VARCHAR(20) NOT NULL,
    image_key VARCHAR(100) NOT NULL,
    caption VARCHAR(50) NOT NULL,
    sort_order INT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_template_image_order UNIQUE (template_id, orientation, color, sort_order),
    CONSTRAINT uk_template_image_key UNIQUE (image_key),
    CONSTRAINT fk_template_image_template FOREIGN KEY (template_id) REFERENCES template (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;