-- Insert Permissions
INSERT INTO permissions (id, name, description)
VALUES ('perm-1', 'EVENT_READ', 'Read events'),
       ('perm-2', 'EVENT_CREATE', 'Create events'),
       ('perm-3', 'EVENT_UPDATE', 'Update events'),
       ('perm-4', 'EVENT_DELETE', 'Delete events');

-- Insert Roles
INSERT INTO roles (id, name)
VALUES ('role-1', 'ADMIN'),
       ('role-2', 'USER');

-- Insert Role-Permission Mapping for ADMIN
INSERT INTO role_permission (role_id, permission_id)
VALUES ('role-1', 'perm-1'),
       ('role-1', 'perm-2'),
       ('role-1', 'perm-3'),
       ('role-1', 'perm-4');

-- Insert Role-Permission Mapping for USER
INSERT INTO role_permission (role_id, permission_id)
VALUES ('role-2', 'perm-1');

-- Insert Admin User
INSERT INTO users (id, ol, created_at, username, password, email, full_name, time_zone, deleted)
VALUES ('user-admin-uuid',
        0,
        NOW(),
        'admin',
        '$2a$10$l/.ntO5ngnwgnStHoW/tx.W8b5gMuON7Z54PKAWvS0UpjbUJ9AGqW', -- password: admin123 (BCrypt)
        'admin@example.com',
        'Administrator',
        'Indochina Time',
        FALSE);
-- Assign ADMIN role to Admin User
INSERT INTO user_role (user_id, role_id)
VALUES ('user-admin-uuid', 'role-1');