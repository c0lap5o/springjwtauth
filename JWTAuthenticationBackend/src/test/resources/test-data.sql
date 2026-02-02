-- Individual INSERT statements for the _user table

--INSERT INTO _user (role, email, password, username) VALUES ('USER', 'user1@example.com', 'password1', 'user1');
--INSERT INTO _user (role, email, password, username) VALUES ('ADMIN', 'admin@example.com', 'adminpassword', 'admin');
--INSERT INTO _user (role, email, password, username) VALUES ('USER', 'user2@example.com', 'password2', 'user2');

-- Insert roles if they don't exist
MERGE INTO roles (id, name) KEY(name) VALUES (1, 'ROLE_USER');
MERGE INTO roles (id, name) KEY(name) VALUES (2, 'ROLE_MODERATOR');
MERGE INTO roles (id, name) KEY(name) VALUES (3, 'ROLE_ADMIN');

-- Insert users (idempotent). Use KEY(email) to make MERGE compatible with H2 unique constraints
MERGE INTO users (email, password, username) KEY(email) VALUES ('user1@example.com', 'password1', 'user1');
MERGE INTO users (email, password, username) KEY(email) VALUES ('admin@example.com', 'adminpassword', 'admin');
MERGE INTO users (email, password, username) KEY(email) VALUES ('user2@example.com', 'password2', 'user2');

-- Assign roles to users in join table user_roles
--MERGE INTO user_roles (user_id, role_id) KEY(user_id, role_id) VALUES (1, 1); -- user1 -> ROLE_USER
--MERGE INTO user_roles (user_id, role_id) KEY(user_id, role_id) VALUES (2, 3); -- admin -> ROLE_ADMIN
--MERGE INTO user_roles (user_id, role_id) KEY(user_id, role_id) VALUES (3, 1); -- user2 -> ROLE_USER