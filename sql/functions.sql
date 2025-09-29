DROP FUNCTION IF EXISTS `csc678`.`deleteCalendar`;
DELIMITER //
CREATE FUNCTION deleteCalendar(user_id INT, cal_name VARCHAR(45)) RETURNS INT DETERMINISTIC
BEGIN
	DECLARE del_id INT;
	(SELECT calendar_info.cal_id FROM calendar_info WHERE calendar_info.user_id = user_id and calendar_info.cal_name = cal_name) INTO del_id;
    
    DELETE FROM event_list WHERE event_id IN (SELECT event_id FROM calendar WHERE cal_id = 1);
	DELETE FROM calendar WHERE cal_id = del_id;
	DELETE FROM calendar_info WHERE cal_id = del_id;
    
	RETURN del_id;
END 
//
DELIMITER ;