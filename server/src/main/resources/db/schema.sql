-- Users
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    login VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) CHECK (role IN ('ADMIN', 'USER')) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX IF NOT EXISTS idx_one_admin ON users(role) WHERE role = 'ADMIN';

-- OTP configuration (exactly one row)
CREATE TABLE IF NOT EXISTS otp_config (
    id INT PRIMARY KEY DEFAULT 1,
    code_length INT DEFAULT 6 CHECK (code_length BETWEEN 4 AND 10),
    ttl_seconds INT DEFAULT 300 CHECK (ttl_seconds > 0),
    CONSTRAINT single_row CHECK (id = 1)
);

INSERT INTO otp_config DEFAULT VALUES
ON CONFLICT (id) DO NOTHING;

-- OTP codes
CREATE TABLE IF NOT EXISTS otp_codes (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(id) ON DELETE CASCADE,
    operation_id VARCHAR(255),
    code_hash VARCHAR(255) NOT NULL,
    status VARCHAR(20) DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE','EXPIRED','USED')),
    channel VARCHAR(50),
    recipient VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP NOT NULL,
    used_at TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_otp_user_status ON otp_codes(user_id, status);
CREATE INDEX IF NOT EXISTS idx_otp_active_expires ON otp_codes(expires_at)
    WHERE status = 'ACTIVE';
