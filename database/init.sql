CREATE DATABASE IF NOT EXISTS femexajedrez_auth;
CREATE DATABASE IF NOT EXISTS femexajedrez_members;
CREATE DATABASE IF NOT EXISTS femexajedrez_ratings;
CREATE DATABASE IF NOT EXISTS femexajedrez_posts;
CREATE DATABASE IF NOT EXISTS femexajedrez_clubs;

USE femexajedrez_auth;
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100),
    role VARCHAR(20) NOT NULL DEFAULT 'ROLE_USER',
    association_id BIGINT,
    club_id BIGINT,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

USE femexajedrez_members;
CREATE TABLE IF NOT EXISTS members (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    fenamac_id VARCHAR(20) UNIQUE,
    fide_id VARCHAR(20),
    names VARCHAR(100) NOT NULL,
    paterno VARCHAR(100) NOT NULL,
    materno VARCHAR(100),
    curp VARCHAR(18),
    address VARCHAR(255),
    city VARCHAR(100),
    state VARCHAR(100),
    federation VARCHAR(50) DEFAULT 'MEX',
    email VARCHAR(100),
    phone VARCHAR(20),
    birthday DATE,
    photo_path VARCHAR(500),
    club_id BIGINT,
    association_id BIGINT,
    arbitro_title VARCHAR(100),
    jugador_title VARCHAR(100),
    validated BOOLEAN NOT NULL DEFAULT FALSE,
    validated_by BIGINT,
    validated_at TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

USE femexajedrez_ratings;
CREATE TABLE IF NOT EXISTS ratings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    type VARCHAR(20) NOT NULL,
    id_no VARCHAR(20),
    fide_no VARCHAR(20),
    name VARCHAR(200) NOT NULL,
    sex VARCHAR(10),
    fed VARCHAR(10),
    club_name VARCHAR(200),
    birthday DATE,
    rtg_nat INT,
    rtg_int INT,
    title VARCHAR(20),
    k VARCHAR(10),
    games_nat INT,
    games_int INT,
    upload_batch VARCHAR(100),
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_id_no (id_no),
    INDEX idx_fide_no (fide_no),
    INDEX idx_name (name),
    INDEX idx_type (type)
);

USE femexajedrez_posts;
CREATE TABLE IF NOT EXISTS posts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(500) NOT NULL,
    description TEXT,
    author_id BIGINT NOT NULL,
    published BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS post_files (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    post_id BIGINT NOT NULL,
    file_name VARCHAR(500) NOT NULL,
    file_type VARCHAR(100),
    file_path VARCHAR(1000) NOT NULL,
    file_size BIGINT,
    FOREIGN KEY (post_id) REFERENCES posts(id) ON DELETE CASCADE
);

USE femexajedrez_clubs;
CREATE TABLE IF NOT EXISTS associations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    state VARCHAR(100),
    email VARCHAR(100),
    phone VARCHAR(20),
    address VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS clubs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    location VARCHAR(500),
    email VARCHAR(100),
    state VARCHAR(100),
    association_id BIGINT NOT NULL,
    phone VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Insert default admin user (password: admin123)
USE femexajedrez_auth;
INSERT IGNORE INTO users (username, email, password, full_name, role, enabled)
VALUES ('admin', 'admin@femexajedrez.mx',
        '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
        'Administrador', 'ROLE_ADMIN', TRUE);
