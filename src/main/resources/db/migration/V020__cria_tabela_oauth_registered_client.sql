CREATE TABLE oauth_registered_client (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    client_id VARCHAR(255) NOT NULL,
    client_secret VARCHAR(255) NOT NULL,
    redirect_uri VARCHAR(255),
    scopes VARCHAR(255),
    created_at DATETIME
);
