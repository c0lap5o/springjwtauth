--Insert roles in the database at startup if they don't already exist
--INSERT INTO roles(name) VALUES('ROLE_USER');
--INSERT INTO roles(name) VALUES('ROLE_MODERATOR');
--INSERT INTO roles(name) VALUES('ROLE_ADMIN');
INSERT INTO roles (name)
SELECT * FROM (SELECT 'ROLE_USER') AS tmp
WHERE NOT EXISTS (SELECT name FROM roles WHERE name = 'ROLE_USER');

INSERT INTO roles (name)
SELECT * FROM (SELECT 'ROLE_MODERATOR') AS tmp
WHERE NOT EXISTS (SELECT name FROM roles WHERE name = 'ROLE_MODERATOR');

INSERT INTO roles (name)
SELECT * FROM (SELECT 'ROLE_ADMIN') AS tmp
WHERE NOT EXISTS (SELECT name FROM roles WHERE name = 'ROLE_ADMIN');
