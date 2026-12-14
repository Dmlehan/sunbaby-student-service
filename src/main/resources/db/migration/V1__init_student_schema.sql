CREATE TABLE roles (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(40) NOT NULL UNIQUE
);

CREATE TABLE users (
    id CHAR(36) PRIMARY KEY,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(120) NOT NULL,
    phone VARCHAR(30),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    failed_attempts INT NOT NULL DEFAULT 0,
    locked_until TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_users_status ON users (status);

CREATE TABLE user_roles (
    user_id CHAR(36) NOT NULL,
    role_id INT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_ur_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_ur_role FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE RESTRICT
);

CREATE TABLE refresh_tokens (
    id CHAR(36) PRIMARY KEY,
    user_id CHAR(36) NOT NULL,
    token_hash VARCHAR(255) NOT NULL UNIQUE,
    expires_at TIMESTAMP NOT NULL,
    revoked BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_rt_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
CREATE INDEX idx_rt_user_revoked ON refresh_tokens (user_id, revoked);

CREATE TABLE academic_levels (
    id CHAR(36) PRIMARY KEY,
    code VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    default_monthly_fee DECIMAL(10, 2) NOT NULL,
    currency VARCHAR(10) NOT NULL DEFAULT 'LKR',
    description VARCHAR(255),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE class_batches (
    id CHAR(36) PRIMARY KEY,
    level_id CHAR(36) NOT NULL,
    teacher_user_id CHAR(36) NULL,
    batch_code VARCHAR(40) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    schedule_summary VARCHAR(150) NOT NULL,
    academic_year INT NOT NULL,
    max_capacity INT NOT NULL DEFAULT 30,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_batch_level FOREIGN KEY (level_id) REFERENCES academic_levels(id),
    CONSTRAINT fk_batch_teacher FOREIGN KEY (teacher_user_id) REFERENCES users(id) ON DELETE SET NULL
);
CREATE INDEX idx_batch_year_status ON class_batches (academic_year, status);
CREATE INDEX idx_batch_teacher ON class_batches (teacher_user_id);

CREATE TABLE students (
    id CHAR(36) PRIMARY KEY,
    user_id CHAR(36) NULL UNIQUE,
    student_code VARCHAR(30) NOT NULL UNIQUE,
    first_name VARCHAR(80) NOT NULL,
    last_name VARCHAR(80) NOT NULL,
    date_of_birth DATE NOT NULL,
    gender VARCHAR(15) NOT NULL,
    address TEXT,
    profile_photo_gcs_path VARCHAR(255),
    current_level_id CHAR(36) NOT NULL,
    current_batch_id CHAR(36) NULL,
    enrollment_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_student_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL,
    CONSTRAINT fk_student_level FOREIGN KEY (current_level_id) REFERENCES academic_levels(id),
    CONSTRAINT fk_student_batch FOREIGN KEY (current_batch_id) REFERENCES class_batches(id) ON DELETE SET NULL
);
CREATE INDEX idx_student_status_batch ON students (status, current_batch_id);
CREATE INDEX idx_student_name ON students (last_name, first_name);

CREATE TABLE guardians (
    id CHAR(36) PRIMARY KEY,
    user_id CHAR(36) NULL UNIQUE,
    full_name VARCHAR(120) NOT NULL,
    relationship VARCHAR(20) NOT NULL,
    phone VARCHAR(30) NOT NULL,
    email VARCHAR(150),
    address TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_guardian_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);
CREATE INDEX idx_guardian_phone ON guardians (phone);

CREATE TABLE student_guardians (
    student_id CHAR(36) NOT NULL,
    guardian_id CHAR(36) NOT NULL,
    is_primary_contact BOOLEAN NOT NULL DEFAULT FALSE,
    PRIMARY KEY (student_id, guardian_id),
    CONSTRAINT fk_sg_student FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    CONSTRAINT fk_sg_guardian FOREIGN KEY (guardian_id) REFERENCES guardians(id) ON DELETE CASCADE
);

CREATE TABLE attendance_sessions (
    id CHAR(36) PRIMARY KEY,
    batch_id CHAR(36) NOT NULL,
    session_date DATE NOT NULL,
    topic VARCHAR(200),
    marked_by_user_id CHAR(36) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_session_batch_date UNIQUE (batch_id, session_date),
    CONSTRAINT fk_as_batch FOREIGN KEY (batch_id) REFERENCES class_batches(id) ON DELETE RESTRICT,
    CONSTRAINT fk_as_marker FOREIGN KEY (marked_by_user_id) REFERENCES users(id) ON DELETE RESTRICT
);

CREATE TABLE attendance_records (
    id CHAR(36) PRIMARY KEY,
    session_id CHAR(36) NOT NULL,
    student_id CHAR(36) NOT NULL,
    status VARCHAR(20) NOT NULL,
    remarks VARCHAR(255),
    marked_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_record_session_student UNIQUE (session_id, student_id),
    CONSTRAINT fk_ar_session FOREIGN KEY (session_id) REFERENCES attendance_sessions(id) ON DELETE CASCADE,
    CONSTRAINT fk_ar_student FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE
);
CREATE INDEX idx_ar_student_status ON attendance_records (student_id, status);
