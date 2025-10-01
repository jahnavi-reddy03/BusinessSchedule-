use csc678;

-- Drop existing tables if they exist (for clean setup)
-- Drop in reverse order of dependencies to avoid foreign key constraint errors
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS calendar;
DROP TABLE IF EXISTS calendar_info;
DROP TABLE IF EXISTS schedules;
DROP TABLE IF EXISTS event_list;
DROP TABLE IF EXISTS manager_list;
DROP TABLE IF EXISTS login;
DROP TABLE IF EXISTS users;
SET FOREIGN_KEY_CHECKS = 1;

-- Users table
CREATE TABLE users (
    user_id varchar(10),
    user_role smallint,
    first_name varchar(20),
    last_name varchar(20),
    primary key (user_id)
);

-- Login table
CREATE TABLE login(
    login_id varchar(10),
    username varchar(20) unique,
    pword varchar(32) unique,
    primary key(login_id),
    foreign key(login_id) references users(user_id)
);

-- Manager list table
CREATE TABLE manager_list(
    id_manager varchar(10),
    id_employee varchar(10),
    primary key(id_manager, id_employee),
    foreign key(id_manager) references users(user_id),
    foreign key(id_employee) references users(user_id),
    CHECK(id_manager != id_employee)
);

-- Schedules table for organizing events
CREATE TABLE schedules (
    schedule_id varchar(10),
    schedule_name varchar(45),
    user_id varchar(10),
    description varchar(255),
    created_date timestamp DEFAULT CURRENT_TIMESTAMP,
    is_active boolean DEFAULT true,
    primary key (schedule_id),
    foreign key (user_id) references users(user_id),
    UNIQUE KEY unique_schedule_per_user (user_id, schedule_name)
);

-- Enhanced Event list table with duration and schedule support
CREATE TABLE event_list(
    event_id varchar(10),
    event_name varchar(50),
    start_date date,
    start_time time,
    end_date date,
    end_time time,
    duration_minutes int,
    reoccur smallint DEFAULT 0,
    location varchar(50),
    description varchar(255),
    schedule_id varchar(10),
    created_date timestamp DEFAULT CURRENT_TIMESTAMP,
    last_modified timestamp DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    primary key(event_id),
    foreign key (schedule_id) references schedules(schedule_id),
    check(start_date <= end_date),
    check((start_date = end_date) and (start_time < end_time))
);

-- Calendar table linking users to events
CREATE TABLE calendar(
    cal_id varchar(10),
    user_id varchar(10),
    event_id varchar(10),
    primary key(cal_id),
    foreign key (event_id) references event_list(event_id) ON DELETE CASCADE,
    foreign key (user_id) references users(user_id)
);

-- Insert test users
INSERT INTO users (user_id, user_role, first_name, last_name) VALUES 
('U001', 1, 'John', 'Doe'),
('U002', 2, 'Jane', 'Smith'),
('U003', 1, 'Bob', 'Johnson'),
('U004', 1, 'Alice', 'Wilson');

-- Insert login data
INSERT INTO login (login_id, username, pword) VALUES 
('U001', 'ExampleUser', 'Password'),
('U002', 'janesmith', 'password123'),
('U003', 'bobjohnson', 'mypass'),
('U004', 'alicewilson', 'alice123');

-- Insert manager-employee relationships
INSERT INTO manager_list (id_manager, id_employee) VALUES 
('U002', 'U001'),
('U002', 'U003'),
('U002', 'U004');

-- Insert test schedules
INSERT INTO schedules (schedule_id, schedule_name, user_id, description) VALUES 
('SCH001', 'Personal', 'U001', 'Personal events and appointments'),
('SCH002', 'Work', 'U001', 'Work-related meetings and tasks'),
('SCH003', 'Personal', 'U002', 'Jane personal schedule'),
('SCH004', 'Team Management', 'U002', 'Team meetings and management tasks');

-- Insert sample events for testing
INSERT INTO event_list (event_id, event_name, start_date, start_time, end_date, end_time, duration_minutes, location, description, schedule_id) VALUES 
('EVT001', 'Team Meeting', '2024-03-15', '14:00:00', '2024-03-15', '15:00:00', 60, 'Conference Room A', 'Weekly team sync meeting', 'SCH001'),
('EVT002', 'Doctor Appointment', '2024-03-20', '10:00:00', '2024-03-20', '11:00:00', 60, 'Medical Center', 'Annual checkup', 'SCH001'),
('EVT003', 'Project Review', '2024-03-18', '15:30:00', '2024-03-18', '16:30:00', 60, 'Meeting Room B', 'Quarterly project review', 'SCH002');

-- Insert calendar entries
INSERT INTO calendar (cal_id, user_id, event_id) VALUES 
('CAL001', 'U001', 'EVT001'),
('CAL002', 'U001', 'EVT002'),
('CAL003', 'U001', 'EVT003');

-- Create indexes for better performance
CREATE INDEX idx_events_schedule ON event_list(schedule_id);
CREATE INDEX idx_events_date ON event_list(start_date);
CREATE INDEX idx_calendar_user ON calendar(user_id);
CREATE INDEX idx_schedules_user ON schedules(user_id);

-- Test queries to verify setup
SELECT 'Testing schedules table:' as test_info;
SELECT s.schedule_name, u.first_name, u.last_name 
FROM schedules s 
JOIN users u ON s.user_id = u.user_id 
WHERE s.schedule_name = 'Personal';

SELECT 'Testing events in Personal schedule:' as test_info;
SELECT e.event_name, e.start_date, e.start_time, s.schedule_name
FROM event_list e 
JOIN schedules s ON e.schedule_id = s.schedule_id 
WHERE s.schedule_name = 'Personal' AND s.user_id = 'U001';