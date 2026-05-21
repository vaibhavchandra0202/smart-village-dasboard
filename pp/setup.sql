-- ═══════════════════════════════════════════════════════════
--  Smart Village Dashboard — MySQL Setup Script
--  Run this once before starting the Java backend
--  mysql -u root -p < database/setup.sql
-- ═══════════════════════════════════════════════════════════

-- 1. Create database
CREATE DATABASE IF NOT EXISTS smart_village
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE smart_village;

-- 2. Create user (optional — or just use root)
-- CREATE USER IF NOT EXISTS 'village_user'@'localhost' IDENTIFIED BY 'village@2024';
-- GRANT ALL PRIVILEGES ON smart_village.* TO 'village_user'@'localhost';
-- FLUSH PRIVILEGES;

-- ─── Citizens ────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS citizens (
    id              VARCHAR(10)  PRIMARY KEY,
    name            VARCHAR(100) NOT NULL,
    ward            VARCHAR(20),
    aadhaar_status  VARCHAR(20)  DEFAULT 'Pending',
    scheme          VARCHAR(50)  DEFAULT 'None',
    last_updated    DATE,
    status          VARCHAR(15)  DEFAULT 'active'
);

-- ─── Grievances ───────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS grievances (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    citizen_id  VARCHAR(10),
    title       VARCHAR(200),
    category    VARCHAR(50),
    description TEXT,
    priority    VARCHAR(10)  DEFAULT 'medium',
    status      VARCHAR(20)  DEFAULT 'open',
    created_at  TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (citizen_id) REFERENCES citizens(id)
);

-- ─── Government Schemes ───────────────────────────────────────
CREATE TABLE IF NOT EXISTS schemes (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    name            VARCHAR(100),
    beneficiaries   INT          DEFAULT 0,
    target          INT          DEFAULT 0,
    budget_lakhs    DECIMAL(10,2),
    status          VARCHAR(20)  DEFAULT 'active'
);

-- ─── KPI Snapshots ────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS kpi_snapshot (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    snapshot_date   DATE UNIQUE,
    population      INT,
    water_coverage  DECIMAL(5,2),
    electrification DECIMAL(5,2),
    open_grievances INT
);

-- ─── Sample Data ─────────────────────────────────────────────
INSERT IGNORE INTO citizens VALUES
  ('VLG001','Ramesh Yadav',    'Ward 1','Linked',    'PM Awas', '2024-05-10','active'),
  ('VLG002','Savita Devi',     'Ward 2','Pending',   'Ujjwala', '2024-05-08','pending'),
  ('VLG003','Mohan Lal',       'Ward 1','Linked',    'None',    '2024-04-28','active'),
  ('VLG004','Pushpa Singh',    'Ward 3','Not Linked','PM Awas', '2024-05-01','offline'),
  ('VLG005','Suresh Prajapati','Ward 2','Linked',    'MNREGA',  '2024-05-12','active'),
  ('VLG006','Anita Kumari',    'Ward 3','Pending',   'PM Awas', '2024-05-07','pending');

INSERT IGNORE INTO schemes (name,beneficiaries,target,budget_lakhs,status) VALUES
  ('PM Awas Yojana', 320, 450, 45.50, 'active'),
  ('Ujjwala Yojana', 185, 200, 12.00, 'active'),
  ('MNREGA',         410, 500, 68.00, 'active'),
  ('PM Kisan Samman',290, 350, 52.20, 'active');

INSERT IGNORE INTO kpi_snapshot (snapshot_date,population,water_coverage,electrification,open_grievances)
  VALUES ('2024-05-15', 3842, 87.00, 94.00, 12);

INSERT IGNORE INTO grievances (citizen_id,title,category,priority,status) VALUES
  ('VLG001','Handpump not working in Ward 1',      'Water',         'high',   'open'),
  ('VLG002','Street light broken near main road',  'Infrastructure','medium', 'open'),
  ('VLG003','PM Awas application pending review',  'Scheme',        'low',    'pending'),
  ('VLG004','Road damaged after rain',             'Road',          'high',   'open');

SELECT 'Smart Village database setup complete! ✓' AS message;
