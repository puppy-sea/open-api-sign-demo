INSERT INTO open_api_client (app_key, app_secret, access_token, partner_name, enabled)
VALUES ('demo-app', 'demo-secret-123456', 'token-partner-A', 'Demo Partner A', 1)
ON DUPLICATE KEY UPDATE
    app_secret = VALUES(app_secret),
    access_token = VALUES(access_token),
    partner_name = VALUES(partner_name),
    enabled = VALUES(enabled);
