CREATE TABLE permissions (
    id VARCHAR(36) PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    description VARCHAR(512),
    ol BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ DEFAULT now(),
    created_by VARCHAR(255),
    last_modified_at TIMESTAMPTZ DEFAULT now(),
    last_modified_by VARCHAR(255)
);

CREATE TABLE roles (
    id VARCHAR(36) PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    ol BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ DEFAULT now(),
    created_by VARCHAR(255),
    last_modified_at TIMESTAMPTZ DEFAULT now(),
    last_modified_by VARCHAR(255)
);

CREATE TABLE role_permission (
    role_id VARCHAR(36) NOT NULL,
    permission_id VARCHAR(36) NOT NULL,
    PRIMARY KEY (role_id, permission_id),
    CONSTRAINT fk_role_permission_roles
        FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE,
    CONSTRAINT fk_role_permission_permissions
        FOREIGN KEY (permission_id) REFERENCES permissions(id) ON DELETE CASCADE
);

CREATE TABLE users (
    id VARCHAR(36) PRIMARY KEY,
    username VARCHAR(255) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    password TEXT,
    full_name VARCHAR(255),
    country VARCHAR(255),
    time_zone VARCHAR(255) NOT NULL,
    avatar_url VARCHAR,
    is_active BOOLEAN DEFAULT TRUE,
    oauth_id VARCHAR(255),
    deleted BOOLEAN DEFAULT FALSE,
    ol BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ DEFAULT now(),
    created_by VARCHAR(255),
    last_modified_at TIMESTAMPTZ DEFAULT now(),
    last_modified_by VARCHAR(255)
);

CREATE TABLE user_role (
    user_id VARCHAR(36) NOT NULL,
    role_id VARCHAR(36) NOT NULL,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_role_users
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_user_role_roles
        FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);

