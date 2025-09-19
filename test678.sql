use csc678;

CREATE Table users (
user_id varchar(10),
user_role smallint,
first_name varchar(10),
last_name varchar(10),
primary key (user_id)
);

CREATE Table login(
login_id varchar(10),
username varchar(10) unique,
pword varchar(32) unique,
primary key(login_id),
foreign key(login_id)
references users(user_id)
);

CREATE Table manager_list(
manager_id varchar(10),
employee_id varchar(10),
primary key(manager_id),
foreign key(manager_id)
references users(user_id),
foreign key(employee_id)
references users(user_id),
CHECK(manager_id != employee_id)
);
#CHECK(manager_id != employee_id),
#CHECK (user_role from users where user_id = manager_id and user_role = 2)
#CHECK(select user_role from users where user_id = employee_id and user_role = 1)

CREATE Table calendar(
cal_id varchar(10),
user_id varchar(10),
event_id varchar(10),
primary key(cal_id),
foreign key (event_id) references event_list(event_id),
foreign key (user_id) references users(user_id)
);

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

insert into event_list (event_id,event_name,start_date,start_time,end_date,end_time,reoccur,location)
VALUES ("1234567890","test1","2025-12-31","10:30:00","2025-12-31","10:31:00","0","here");
insert into event_list (event_id,event_name,start_date,start_time,end_date,end_time,reoccur,location)
VALUES ("1234567891","test2","2025-12-31","10:30:00","2025-12-31","10:30:00","0","here");
insert into event_list (event_id,event_name,start_date,start_time,end_date,end_time,reoccur,location)
VALUES ("1234567891","test2","2025-12-31","10:30:00","2025-12-30","10:30:01","0","here");
select * from event_list;