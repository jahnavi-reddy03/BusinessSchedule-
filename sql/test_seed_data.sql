-- Test seed data aligned to current schema (users, login, manager_list, calendar_info, calendar, event_list)
-- Target DB: csc678 on 45.45.237.140
-- This script populates consistent IDs and relationships per the provided schema diagram.

START TRANSACTION;

USE csc678;

-- Ensure new column exists per requirement, re-add this line if required
-- ALTER TABLE users ADD COLUMN time_zone VARCHAR(50) DEFAULT 'UTC';

-- Users (INT ids, SMALLINT roles, first/last name VARCHAR(10))
-- Role mapping: 0=User, 1=Employee, 2=Admin, 3=Manager
INSERT INTO users (user_id, user_role, first_name, last_name, time_zone) VALUES
  (4,   0, 'Any',        'User4',       'America/New_York'),
  (5,   0, 'john',       'smith',       'America/Chicago'),
  (101, 1, 'Emp',        'Loyee1',      'America/New_York'),
  (102, 1, 'Emp',        'Loyee2',      'America/New_York'),
  (103, 1, 'Emp',        'Loyee3',      'America/New_York'),
  (201, 2, 'Admin',      'Istrator2',   'UTC'),
  (301, 3, 'Man',        'Ager1',       'America/Denver')
ON DUPLICATE KEY UPDATE user_role=VALUES(user_role), first_name=VALUES(first_name), last_name=VALUES(last_name), time_zone=VALUES(time_zone);

-- Login (user_id INT PK, username UNIQUE, pword VARCHAR(32))
INSERT INTO login (user_id, username, pword) VALUES
  (4,   'AnyUser4',      'Password4'),
  (5,   'johnsmith',     'password'),
  (101, 'Employee1',     'Password1'),
  (102, 'Employee2',     'Password2'),
  (103, 'Employee3',     'Password3'),
  (201, 'Administrator2','AdminPass2'),
  (301, 'Manager1',      'ManagerPass1')
ON DUPLICATE KEY UPDATE username=VALUES(username), pword=VALUES(pword);

-- Manager relationships (composite PK: id_manager + id_employee)
INSERT INTO manager_list (id_manager, id_employee) VALUES
  (301, 101),
  (301, 102),
  (301, 103)
ON DUPLICATE KEY UPDATE id_manager=VALUES(id_manager), id_employee=VALUES(id_employee);

-- Calendar info (calendars owned by users)
-- cal_id INT (auto_increment permitted, but set explicitly for deterministic linking)
-- public_access: 1=true, 0=false
INSERT INTO calendar_info (cal_id, user_id, cal_name, public_access) VALUES
  (1004, 4,   'Personal', 1),
  (1101, 101, 'Personal', 1),
  (1102, 102, 'Personal', 1),
  (1103, 103, 'Personal', 1)
ON DUPLICATE KEY UPDATE user_id=VALUES(user_id), cal_name=VALUES(cal_name), public_access=VALUES(public_access);

-- Events (INT event_id auto_increment; here set explicitly for reproducibility)
INSERT INTO event_list (event_id, event_name, start_date, start_time, end_date, end_time, reoccur, location) VALUES
  (900, 'Team Meeting', DATE('2024-03-15'), TIME('14:00:00'), DATE('2024-03-15'), TIME('15:00:00'), 0, 'Conference Room A')
ON DUPLICATE KEY UPDATE
  event_name=VALUES(event_name),
  start_date=VALUES(start_date),
  start_time=VALUES(start_time),
  end_date=VALUES(end_date),
  end_time=VALUES(end_time),
  reoccur=VALUES(reoccur),
  location=VALUES(location);

-- Link event to AnyUser4's calendar via calendar table (cal_id ↔ event_id)
INSERT INTO calendar (cal_id, event_id) VALUES
  (1004, 900)
ON DUPLICATE KEY UPDATE event_id=VALUES(event_id);

COMMIT;