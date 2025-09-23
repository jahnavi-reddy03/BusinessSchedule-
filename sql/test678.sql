use csc678;

-- Drop existing tables if they exist (for clean setup)
DROP TABLE IF EXISTS calendar;
DROP TABLE IF EXISTS manager_list;
DROP TABLE IF EXISTS login;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS event_list;

-- Users table
CREATE Table users (
user_id varchar(10),
user_role smallint,
first_name varchar(10),
last_name varchar(10),
primary key (user_id)
);

-- Login table
CREATE Table login(
login_id varchar(10),
username varchar(20) unique,
pword varchar(32) unique,
primary key(login_id),
foreign key(login_id)
references users(user_id)
);

-- Manager list table with corrected column names for test case DB-TABLE-MANAGER
CREATE Table manager_list(
id_manager varchar(10),
id_employee varchar(10),
primary key(id_manager, id_employee),
foreign key(id_manager)
references users(user_id),
foreign key(id_employee)
references users(user_id),
CHECK(id_manager != id_employee)
);

-- Event list table
Create Table event_list(
event_id varchar(10),
event_name varchar(20),
start_date date,
start_time time,
end_date date,
end_time time,
reoccur smallint,
location varchar(32),
primary key(event_id),
check(start_date <= end_date),
check((start_date = end_date) and (start_time < end_time))
);

-- Calendar table
CREATE Table calendar(
cal_id varchar(10),
user_id varchar(10),
event_id varchar(10),
primary key(cal_id),
foreign key (event_id) references event_list(event_id),
foreign key (user_id) references users(user_id)
);

-- Insert test data for DB-JAVA-CONNECTION test case
INSERT INTO users (user_id, user_role, first_name, last_name) VALUES 
('U001', 1, 'John', 'Doe'),
('U002', 2, 'Jane', 'Smith'),
('U003', 1, 'Bob', 'Johnson');

-- Insert login data for ExampleUser (required for DB-JAVA-CONNECTION test)
INSERT INTO login (login_id, username, pword) VALUES 
('U001', 'ExampleUser', 'Password');

-- Insert manager-employee relationships for testing
INSERT INTO manager_list (id_manager, id_employee) VALUES 
('U002', 'U001'),
('U002', 'U003');

-- Insert sample events
INSERT INTO event_list (event_id, event_name, start_date, start_time, end_date, end_time, reoccur, location) VALUES 
('1234567890', 'test1', '2025-12-31', '10:30:00', '2025-12-31', '10:31:00', 0, 'here'),
('1234567891', 'test2', '2025-01-15', '09:00:00', '2025-01-15', '10:00:00', 0, 'conference room');

-- Insert calendar entries
INSERT INTO calendar (cal_id, user_id, event_id) VALUES 
('C001', 'U001', '1234567890'),
('C002', 'U001', '1234567891');

-- Test queries to verify setup
SELECT 'Testing manager_list table structure:' as test_info;
DESCRIBE manager_list;

SELECT 'Testing ExampleUser data:' as test_info;
SELECT u.first_name, l.username 
FROM users u 
JOIN login l ON u.user_id = l.login_id 
WHERE l.username = 'ExampleUser';