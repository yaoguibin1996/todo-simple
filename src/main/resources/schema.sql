-- 用户表
CREATE TABLE IF NOT EXISTS users (
                       id BIGINT AUTO_INCREMENT PRIMARY KEY,
                       username VARCHAR(50) UNIQUE NOT NULL,
                       password_hash VARCHAR(255) NOT NULL,
                       department_id INT DEFAULT NULL,
                       email VARCHAR(255) UNIQUE DEFAULT NULL,
                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;


-- 任务表
CREATE TABLE IF NOT EXISTS tasks (
                       id BIGINT AUTO_INCREMENT PRIMARY KEY,
                       user_id BIGINT NOT NULL,
                       content TEXT NOT NULL,
                       category VARCHAR(20) NOT NULL,
                       priority INT NOT NULL,
                       status BOOLEAN DEFAULT FALSE,
                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                       sort_order INT DEFAULT 0,
                       detail text,
                       team_id VARCHAR(36) NULL DEFAULT NULL

) ENGINE=InnoDB;

-- 邮件记录表
CREATE TABLE IF NOT EXISTS email_records (
                               id INT AUTO_INCREMENT PRIMARY KEY,
                               sender VARCHAR(255) NOT NULL,
                               receiver VARCHAR(255) NOT NULL,
                               content VARCHAR(255) NOT NULL,
                               status INT NOT NULL,
                               send_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 团队表
CREATE TABLE IF NOT EXISTS team (
                      id VARCHAR(36) PRIMARY KEY,
                      team_name VARCHAR(100) NOT NULL,
                      creator_id BIGINT NOT NULL,
                      created_time DATETIME DEFAULT CURRENT_TIMESTAMP

) ENGINE=InnoDB;

-- 团队成员表
CREATE TABLE IF NOT EXISTS team_member (
                             id BIGINT PRIMARY KEY AUTO_INCREMENT,
                             team_id  VARCHAR(36) NOT NULL,
                             user_id BIGINT NOT NULL,
                             role ENUM('admin', 'member') NOT NULL DEFAULT 'member',
                             join_time DATETIME DEFAULT CURRENT_TIMESTAMP

) ENGINE=InnoDB;




