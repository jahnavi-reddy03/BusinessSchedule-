import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * EventManager class provides comprehensive event management functionality
 * including creating, reading, updating, and deleting calendar events.
 */
public class EventManager {

    /**
     * Event class to represent calendar events
     */
    public static class Event {
        private String eventId;
        private String eventName;
        private LocalDate startDate;
        private LocalTime startTime;
        private LocalDate endDate;
        private LocalTime endTime;
        private int durationMinutes;
        private String location;
        private String description;
        private String scheduleId;

        // Constructors
        public Event() {
        }

        public Event(String eventId, String eventName, LocalDate startDate, LocalTime startTime,
                LocalDate endDate, LocalTime endTime, int durationMinutes, String location,
                String description, String scheduleId) {
            this.eventId = eventId;
            this.eventName = eventName;
            this.startDate = startDate;
            this.startTime = startTime;
            this.endDate = endDate;
            this.endTime = endTime;
            this.durationMinutes = durationMinutes;
            this.location = location;
            this.description = description;
            this.scheduleId = scheduleId;
        }

        // Getters and Setters
        public String getEventId() {
            return eventId;
        }

        public void setEventId(String eventId) {
            this.eventId = eventId;
        }

        public String getEventName() {
            return eventName;
        }

        public void setEventName(String eventName) {
            this.eventName = eventName;
        }

        public LocalDate getStartDate() {
            return startDate;
        }

        public void setStartDate(LocalDate startDate) {
            this.startDate = startDate;
        }

        public LocalTime getStartTime() {
            return startTime;
        }

        public void setStartTime(LocalTime startTime) {
            this.startTime = startTime;
        }

        public LocalDate getEndDate() {
            return endDate;
        }

        public void setEndDate(LocalDate endDate) {
            this.endDate = endDate;
        }

        public LocalTime getEndTime() {
            return endTime;
        }

        public void setEndTime(LocalTime endTime) {
            this.endTime = endTime;
        }

        public int getDurationMinutes() {
            return durationMinutes;
        }

        public void setDurationMinutes(int durationMinutes) {
            this.durationMinutes = durationMinutes;
        }

        public String getLocation() {
            return location;
        }

        public void setLocation(String location) {
            this.location = location;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public String getScheduleId() {
            return scheduleId;
        }

        public void setScheduleId(String scheduleId) {
            this.scheduleId = scheduleId;
        }

        @Override
        public String toString() {
            return String.format("Event[%s: %s on %s at %s]", eventId, eventName, startDate, startTime);
        }
    }

    /**
     * Creates a new event in the database
     * 
     * @param userId          The user creating the event
     * @param scheduleName    The name of the schedule to add the event to
     * @param eventName       The name of the event
     * @param startDate       The start date (YYYY-MM-DD format)
     * @param startTime       The start time (HH:MM format)
     * @param durationMinutes Duration in minutes
     * @param location        Event location (optional)
     * @param description     Event description (optional)
     * @return The created Event object
     * @throws Exception If creation fails
     */
    public static Event createEvent(String userId, String scheduleName, String eventName,
            String startDate, String startTime, int durationMinutes,
            String location, String description) throws Exception {

        // Validate inputs
        if (eventName == null || eventName.trim().isEmpty()) {
            throw new IllegalArgumentException("Event name cannot be empty");
        }
        if (eventName.length() > 50) {
            throw new IllegalArgumentException("Event name must be 50 characters or less");
        }
        if (durationMinutes <= 0) {
            throw new IllegalArgumentException("Duration must be positive");
        }

        Connection con = null;
        try {
            con = ConnectionUtility.getConnection();
            if (con == null) {
                throw new SQLException("Failed to establish database connection");
            }

            // Parse dates and times
            LocalDate parsedStartDate = LocalDate.parse(startDate, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            LocalTime parsedStartTime = LocalTime.parse(startTime, DateTimeFormatter.ofPattern("HH:mm"));

            // Calculate end time
            LocalTime endTime = parsedStartTime.plusMinutes(durationMinutes);
            LocalDate endDate = parsedStartDate;

            // If end time goes to next day
            if (endTime.isBefore(parsedStartTime)) {
                endDate = parsedStartDate.plusDays(1);
            }

            // Get schedule ID
            String scheduleId = getScheduleId(con, userId, scheduleName);
            if (scheduleId == null) {
                throw new Exception("Schedule '" + scheduleName + "' not found for user");
            }

            // Generate unique event ID
            String eventId = generateEventId(con);

            // Insert event
            String insertEventSql = "INSERT INTO event_list (event_id, event_name, start_date, start_time, " +
                    "end_date, end_time, duration_minutes, location, description, schedule_id) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            PreparedStatement eventStmt = con.prepareStatement(insertEventSql);
            eventStmt.setString(1, eventId);
            eventStmt.setString(2, eventName);
            eventStmt.setDate(3, java.sql.Date.valueOf(parsedStartDate));
            eventStmt.setTime(4, java.sql.Time.valueOf(parsedStartTime));
            eventStmt.setDate(5, java.sql.Date.valueOf(endDate));
            eventStmt.setTime(6, java.sql.Time.valueOf(endTime));
            eventStmt.setInt(7, durationMinutes);
            eventStmt.setString(8, location);
            eventStmt.setString(9, description);
            eventStmt.setString(10, scheduleId);

            int eventRows = eventStmt.executeUpdate();
            if (eventRows == 0) {
                throw new SQLException("Failed to create event");
            }

            // Add to calendar
            String calendarId = generateCalendarId(con);
            String insertCalendarSql = "INSERT INTO calendar (cal_id, user_id, event_id) VALUES (?, ?, ?)";

            PreparedStatement calStmt = con.prepareStatement(insertCalendarSql);
            calStmt.setString(1, calendarId);
            calStmt.setString(2, userId);
            calStmt.setString(3, eventId);

            int calRows = calStmt.executeUpdate();
            if (calRows == 0) {
                throw new SQLException("Failed to add event to calendar");
            }

            // Return created event
            return new Event(eventId, eventName, parsedStartDate, parsedStartTime,
                    endDate, endTime, durationMinutes, location, description, scheduleId);

        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date or time format: " + e.getMessage());
        } catch (SQLException e) {
            throw new Exception("Database error: " + e.getMessage());
        } finally {
            if (con != null) {
                try {
                    con.close();
                } catch (SQLException e) {
                    /* ignore */ }
            }
        }
    }

    /**
     * Updates an existing event
     * 
     * @param eventId        The ID of the event to update
     * @param newEventName   New event name (null to keep current)
     * @param newStartTime   New start time in HH:MM format (null to keep current)
     * @param newLocation    New location (null to keep current)
     * @param newDescription New description (null to keep current)
     * @return Updated Event object
     * @throws Exception If update fails
     */
    public static Event updateEvent(String eventId, String newEventName, String newStartTime,
            String newLocation, String newDescription) throws Exception {

        Connection con = null;
        try {
            con = ConnectionUtility.getConnection();
            if (con == null) {
                throw new SQLException("Failed to establish database connection");
            }

            // Get current event
            Event currentEvent = getEventById(con, eventId);
            if (currentEvent == null) {
                throw new Exception("Event not found: " + eventId);
            }

            // Prepare update values
            String eventName = (newEventName != null) ? newEventName : currentEvent.getEventName();
            LocalTime startTime = currentEvent.getStartTime();
            LocalTime endTime = currentEvent.getEndTime();
            LocalDate endDate = currentEvent.getEndDate();

            // Parse new start time if provided
            if (newStartTime != null && !newStartTime.trim().isEmpty()) {
                startTime = LocalTime.parse(newStartTime, DateTimeFormatter.ofPattern("HH:mm"));
                // Recalculate end time based on duration
                endTime = startTime.plusMinutes(currentEvent.getDurationMinutes());
                endDate = currentEvent.getStartDate();
                if (endTime.isBefore(startTime)) {
                    endDate = currentEvent.getStartDate().plusDays(1);
                }
            }

            String location = (newLocation != null) ? newLocation : currentEvent.getLocation();
            String description = (newDescription != null) ? newDescription : currentEvent.getDescription();

            // Validate event name
            if (eventName.length() > 50) {
                throw new IllegalArgumentException("Event name must be 50 characters or less");
            }

            // Update event
            String updateSql = "UPDATE event_list SET event_name = ?, start_time = ?, end_time = ?, " +
                    "end_date = ?, location = ?, description = ?, last_modified = CURRENT_TIMESTAMP " +
                    "WHERE event_id = ?";

            PreparedStatement stmt = con.prepareStatement(updateSql);
            stmt.setString(1, eventName);
            stmt.setTime(2, java.sql.Time.valueOf(startTime));
            stmt.setTime(3, java.sql.Time.valueOf(endTime));
            stmt.setDate(4, java.sql.Date.valueOf(endDate));
            stmt.setString(5, location);
            stmt.setString(6, description);
            stmt.setString(7, eventId);

            int rows = stmt.executeUpdate();
            if (rows == 0) {
                throw new SQLException("Failed to update event");
            }

            // Return updated event
            return new Event(eventId, eventName, currentEvent.getStartDate(), startTime,
                    endDate, endTime, currentEvent.getDurationMinutes(), location,
                    description, currentEvent.getScheduleId());

        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid time format: " + e.getMessage());
        } catch (SQLException e) {
            throw new Exception("Database error: " + e.getMessage());
        } finally {
            if (con != null) {
                try {
                    con.close();
                } catch (SQLException e) {
                    /* ignore */ }
            }
        }
    }

    /**
     * Retrieves an event by ID
     */
    private static Event getEventById(Connection con, String eventId) throws SQLException {
        String sql = "SELECT * FROM event_list WHERE event_id = ?";
        PreparedStatement stmt = con.prepareStatement(sql);
        stmt.setString(1, eventId);
        ResultSet rs = stmt.executeQuery();

        if (rs.next()) {
            return new Event(
                    rs.getString("event_id"),
                    rs.getString("event_name"),
                    rs.getDate("start_date").toLocalDate(),
                    rs.getTime("start_time").toLocalTime(),
                    rs.getDate("end_date").toLocalDate(),
                    rs.getTime("end_time").toLocalTime(),
                    rs.getInt("duration_minutes"),
                    rs.getString("location"),
                    rs.getString("description"),
                    rs.getString("schedule_id"));
        }
        return null;
    }

    /**
     * Gets schedule ID by user ID and schedule name
     */
    private static String getScheduleId(Connection con, String userId, String scheduleName) throws SQLException {
        String sql = "SELECT schedule_id FROM schedules WHERE user_id = ? AND schedule_name = ? AND is_active = true";
        PreparedStatement stmt = con.prepareStatement(sql);
        stmt.setString(1, userId);
        stmt.setString(2, scheduleName);
        ResultSet rs = stmt.executeQuery();

        if (rs.next()) {
            return rs.getString("schedule_id");
        }
        return null;
    }

    /**
     * Generates a unique event ID
     */
    private static String generateEventId(Connection con) throws SQLException {
        String sql = "SELECT COUNT(*) + 1 as next_id FROM event_list";
        PreparedStatement stmt = con.prepareStatement(sql);
        ResultSet rs = stmt.executeQuery();

        if (rs.next()) {
            return "EVT" + String.format("%03d", rs.getInt("next_id"));
        }
        return "EVT001";
    }

    /**
     * Generates a unique calendar ID
     */
    private static String generateCalendarId(Connection con) throws SQLException {
        String sql = "SELECT COUNT(*) + 1 as next_id FROM calendar";
        PreparedStatement stmt = con.prepareStatement(sql);
        ResultSet rs = stmt.executeQuery();

        if (rs.next()) {
            return "CAL" + String.format("%03d", rs.getInt("next_id"));
        }
        return "CAL001";
    }

    /**
     * Retrieves events for a user's schedule
     * 
     * @param userId       The user ID
     * @param scheduleName The schedule name
     * @return List of events in the schedule
     * @throws Exception If retrieval fails
     */
    public static List<Event> getEventsInSchedule(String userId, String scheduleName) throws Exception {
        Connection con = null;
        List<Event> events = new ArrayList<>();

        try {
            con = ConnectionUtility.getConnection();
            if (con == null) {
                throw new SQLException("Failed to establish database connection");
            }

            String sql = "SELECT e.* FROM event_list e " +
                    "JOIN schedules s ON e.schedule_id = s.schedule_id " +
                    "WHERE s.user_id = ? AND s.schedule_name = ? AND s.is_active = true " +
                    "ORDER BY e.start_date, e.start_time";

            PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setString(1, userId);
            stmt.setString(2, scheduleName);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Event event = new Event(
                        rs.getString("event_id"),
                        rs.getString("event_name"),
                        rs.getDate("start_date").toLocalDate(),
                        rs.getTime("start_time").toLocalTime(),
                        rs.getDate("end_date").toLocalDate(),
                        rs.getTime("end_time").toLocalTime(),
                        rs.getInt("duration_minutes"),
                        rs.getString("location"),
                        rs.getString("description"),
                        rs.getString("schedule_id"));
                events.add(event);
            }

        } catch (SQLException e) {
            throw new Exception("Database error: " + e.getMessage());
        } finally {
            if (con != null) {
                try {
                    con.close();
                } catch (SQLException e) {
                    /* ignore */ }
            }
        }

        return events;
    }

    /**
     * Finds an event by name and date in a user's schedule
     * 
     * @param userId       The user ID
     * @param scheduleName The schedule name
     * @param eventName    The event name to search for
     * @param eventDate    The event date (YYYY-MM-DD format)
     * @return The Event object if found, null otherwise
     * @throws Exception If search fails
     */
    public static Event findEventByNameAndDate(String userId, String scheduleName, String eventName, String eventDate)
            throws Exception {
        Connection con = null;

        try {
            con = ConnectionUtility.getConnection();
            if (con == null) {
                throw new SQLException("Failed to establish database connection");
            }

            LocalDate parsedDate = LocalDate.parse(eventDate, DateTimeFormatter.ofPattern("yyyy-MM-dd"));

            String sql = "SELECT e.* FROM event_list e " +
                    "JOIN schedules s ON e.schedule_id = s.schedule_id " +
                    "WHERE s.user_id = ? AND s.schedule_name = ? AND e.event_name = ? AND e.start_date = ? " +
                    "AND s.is_active = true";

            PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setString(1, userId);
            stmt.setString(2, scheduleName);
            stmt.setString(3, eventName);
            stmt.setDate(4, java.sql.Date.valueOf(parsedDate));
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new Event(
                        rs.getString("event_id"),
                        rs.getString("event_name"),
                        rs.getDate("start_date").toLocalDate(),
                        rs.getTime("start_time").toLocalTime(),
                        rs.getDate("end_date").toLocalDate(),
                        rs.getTime("end_time").toLocalTime(),
                        rs.getInt("duration_minutes"),
                        rs.getString("location"),
                        rs.getString("description"),
                        rs.getString("schedule_id"));
            }

        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date format: " + e.getMessage());
        } catch (SQLException e) {
            throw new Exception("Database error: " + e.getMessage());
        } finally {
            if (con != null) {
                try {
                    con.close();
                } catch (SQLException e) {
                    /* ignore */ }
            }
        }

        return null;
    }
}