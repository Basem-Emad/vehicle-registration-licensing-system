CREATE TABLE roles (
    id BIGSERIAL PRIMARY KEY,
    role_name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO roles (role_name, description) VALUES
('ROLE_ADMIN', 'System Administrator'),
('ROLE_INSPECTOR', 'Vehicle Inspector'),
('ROLE_OFFICER', 'Law Enforcement Officer'),
('ROLE_USER', 'Regular User');

CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    national_id VARCHAR(50) UNIQUE,
    phone_number VARCHAR(20) NOT NULL,
    address VARCHAR(255),
    city VARCHAR(100),
    state VARCHAR(100),
    postal_code VARCHAR(20),
    country VARCHAR(100),
    date_of_birth DATE,
    is_active BOOLEAN DEFAULT TRUE,
    is_email_verified BOOLEAN DEFAULT FALSE,
    email_verification_token VARCHAR(255),
    password_reset_token VARCHAR(255),
    password_reset_expiry TIMESTAMP,
    last_login_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT
);

CREATE TABLE user_roles (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    assigned_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE,
    UNIQUE(user_id, role_id)
);

CREATE TABLE vehicles (
    id BIGSERIAL PRIMARY KEY,
    vin VARCHAR(50) NOT NULL UNIQUE,
    owner_id BIGINT NOT NULL,
    make VARCHAR(100) NOT NULL,
    model VARCHAR(100) NOT NULL,
    year INT NOT NULL,
    color VARCHAR(50),
    fuel_type VARCHAR(50),
    transmission VARCHAR(50),
    engine_capacity VARCHAR(50),
    chassis_number VARCHAR(100),
    registration_number VARCHAR(50),
    previous_registration_number VARCHAR(50),
    vehicle_type VARCHAR(50) NOT NULL,
    vehicle_class VARCHAR(50),
    gross_vehicle_weight_rating INT,
    seating_capacity INT,
    status VARCHAR(50) DEFAULT 'ACTIVE',
    is_imported BOOLEAN DEFAULT FALSE,
    import_date DATE,
    origin_country VARCHAR(100),
    documents_status VARCHAR(50) DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE RESTRICT
);

CREATE TABLE registrations (
    id BIGSERIAL PRIMARY KEY,
    vehicle_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    registration_number VARCHAR(50) UNIQUE,
    registration_date DATE NOT NULL,
    expiry_date DATE NOT NULL,
    renewal_date DATE,
    registration_type VARCHAR(50) NOT NULL,
    status VARCHAR(50) DEFAULT 'PENDING',
    fee_amount DECIMAL(10, 2),
    fee_paid BOOLEAN DEFAULT FALSE,
    payment_method VARCHAR(50),
    payment_date TIMESTAMP,
    transaction_id VARCHAR(100),
    issued_by BIGINT,
    rejection_reason VARCHAR(500),
    rejection_date TIMESTAMP,
    notes VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (vehicle_id) REFERENCES vehicles(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (issued_by) REFERENCES users(id) ON DELETE SET NULL
);

CREATE TABLE licenses (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    license_number VARCHAR(50) UNIQUE,
    license_class VARCHAR(20) NOT NULL,
    issue_date DATE NOT NULL,
    expiry_date DATE NOT NULL,
    renewal_date DATE,
    status VARCHAR(50) DEFAULT 'PENDING',
    license_type VARCHAR(50) NOT NULL,
    restrictions VARCHAR(255),
    medical_certification_required BOOLEAN DEFAULT FALSE,
    medical_certification_expiry DATE,
    issued_by BIGINT,
    fee_amount DECIMAL(10, 2),
    fee_paid BOOLEAN DEFAULT FALSE,
    payment_method VARCHAR(50),
    payment_date TIMESTAMP,
    transaction_id VARCHAR(100),
    rejection_reason VARCHAR(500),
    rejection_date TIMESTAMP,
    notes VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (issued_by) REFERENCES users(id) ON DELETE SET NULL
);

CREATE TABLE inspections (
    id BIGSERIAL PRIMARY KEY,
    vehicle_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    inspection_number VARCHAR(50) UNIQUE,
    inspection_type VARCHAR(50) NOT NULL,
    inspection_date DATE,
    appointment_date DATE,
    appointment_time TIME,
    inspection_location VARCHAR(255),
    status VARCHAR(50) DEFAULT 'SCHEDULED',
    pass_status VARCHAR(50),
    result BOOLEAN,
    mileage INT,
    engine_condition VARCHAR(100),
    body_condition VARCHAR(100),
    interior_condition VARCHAR(100),
    electrical_system VARCHAR(100),
    brakes_condition VARCHAR(100),
    tire_condition VARCHAR(100),
    lights_condition VARCHAR(100),
    emission_level DECIMAL(5, 2),
    notes VARCHAR(500),
    inspector_id BIGINT NOT NULL,
    certification_number VARCHAR(100),
    next_inspection_date DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (vehicle_id) REFERENCES vehicles(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (inspector_id) REFERENCES users(id) ON DELETE RESTRICT
);

CREATE TABLE fines (
    id BIGSERIAL PRIMARY KEY,
    vehicle_id BIGINT,
    user_id BIGINT NOT NULL,
    fine_number VARCHAR(50) UNIQUE,
    violation_type VARCHAR(100) NOT NULL,
    violation_description VARCHAR(500),
    violation_date DATE NOT NULL,
    violation_location VARCHAR(255),
    fine_amount DECIMAL(10, 2) NOT NULL,
    penalty_amount DECIMAL(10, 2),
    total_amount DECIMAL(10, 2),
    status VARCHAR(50) DEFAULT 'ISSUED',
    payment_status VARCHAR(50) DEFAULT 'UNPAID',
    payment_method VARCHAR(50),
    payment_date TIMESTAMP,
    transaction_id VARCHAR(100),
    due_date DATE NOT NULL,
    issued_by BIGINT NOT NULL,
    issued_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    notes VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (vehicle_id) REFERENCES vehicles(id) ON DELETE SET NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (issued_by) REFERENCES users(id) ON DELETE RESTRICT
);

CREATE TABLE audit_log (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT,
    entity_type VARCHAR(100),
    entity_id BIGINT,
    action VARCHAR(50),
    old_values TEXT,
    new_values TEXT,
    ip_address VARCHAR(50),
    user_agent VARCHAR(500),
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);

CREATE TABLE notifications (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    notification_type VARCHAR(50),
    title VARCHAR(255),
    message VARCHAR(1000),
    is_read BOOLEAN DEFAULT FALSE,
    read_at TIMESTAMP,
    related_entity_type VARCHAR(100),
    related_entity_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_national_id ON users(national_id);
CREATE INDEX idx_vehicles_vin ON vehicles(vin);
CREATE INDEX idx_vehicles_owner_id ON vehicles(owner_id);
CREATE INDEX idx_registrations_vehicle_id ON registrations(vehicle_id);
CREATE INDEX idx_registrations_user_id ON registrations(user_id);
CREATE INDEX idx_registrations_status ON registrations(status);
CREATE INDEX idx_licenses_user_id ON licenses(user_id);
CREATE INDEX idx_licenses_status ON licenses(status);
CREATE INDEX idx_fines_user_id ON fines(user_id);
CREATE INDEX idx_fines_payment_status ON fines(payment_status);
CREATE INDEX idx_inspections_vehicle_id ON inspections(vehicle_id);
CREATE INDEX idx_inspections_user_id ON inspections(user_id);
CREATE INDEX idx_inspections_status ON inspections(status);
CREATE INDEX idx_audit_log_user_id ON audit_log(user_id);
CREATE INDEX idx_notifications_user_id ON notifications(user_id);