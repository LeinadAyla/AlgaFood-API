INSERT INTO oauth_registered_client (client_id, client_secret, redirect_uri, scopes, created_at)
VALUES (
    'algafood-web',
    '$2a$10$7QJ9kYzYJk8ZQ9xXQ9xXQOQ9xXQ9xXQ9xXQ9xXQ9xXQ9xXQ9xXQ',
    'http://localhost:8080/login/oauth2/code/algafood-web',
    'read,write',
    NOW()
);
