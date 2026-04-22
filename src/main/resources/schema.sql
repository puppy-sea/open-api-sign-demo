CREATE TABLE IF NOT EXISTS open_api_client (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    app_key VARCHAR(64) NOT NULL UNIQUE,
    app_secret VARCHAR(128) NOT NULL,
    access_token VARCHAR(128) NOT NULL,
    partner_name VARCHAR(128) NOT NULL,
    enabled TINYINT(1) NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS refund_order (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    refund_no VARCHAR(64) NOT NULL UNIQUE,
    app_key VARCHAR(64) NOT NULL,
    partner_request_no VARCHAR(64) NOT NULL,
    order_no VARCHAR(64) NOT NULL,
    refund_amount_fen INT NOT NULL,
    reason VARCHAR(128) NOT NULL,
    request_sign VARCHAR(128) NOT NULL,
    raw_body TEXT NOT NULL,
    status VARCHAR(32) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uq_app_partner_request (app_key, partner_request_no),
    KEY idx_refund_order_order_no (order_no)
);
