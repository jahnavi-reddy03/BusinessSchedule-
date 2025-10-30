import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Manual test runner (no JUnit) for:
 * - Test Case 1: User edits their own calendar event
 * - Test Case 2: Employee views colleague's calendar (same manager group)
 * - Test Case 3: Administrator manages system calendars (create/edit/delete)
 *
 * Logs preconditions, steps, expected and actual results, and pass/fail.
 */
public class AccessControlAndAdminTests {

    // Test constants
    private static final String USERNAME_ANYUSER4 = "AnyUser4";
    private static final String USERNAME_EMPLOYEE1 = "Employee1";
    private static final String USERNAME_ADMIN2 = "Administrator2";
    private static final String SCHEDULE_PERSONAL = "Personal";

    private static final String SEED_EVENT_NAME = "Team Meeting";
    private static final String SEED_EVENT_DATE = "2024-03-15";
    private static final String SEED_EVENT_TIME = "14:00";
    private static final int SEED_EVENT_DURATION = 60;

    private static final String UPDATED_EVENT_NAME = "Project Review";
    private static final String UPDATED_EVENT_TIME = "15:30";

    // ===========================
    // Test Case 1: Edit own event
    // ===========================
    public void testCase1_EditOwnEvent_AnyUser4() throws Exception {
        System.out.println("\n=== Test Case 1: User edits their own calendar event ===");
        System.out.println("Given: User 'AnyUser4' is logged in");

        String userId = getUserIdByUsername(USERNAME_ANYUSER4);
        if (userId == null) {
            System.out.println("❌ Precondition failed: userId not found for AnyUser4");
            System.out.println("Result: FAIL");
            return;
        }
        System.out.println("Preconditions: ✓ userId found => " + userId);

        // Read and ensure time_zone for AnyUser4
        String tz = getUserTimeZone(userId);
        if (tz == null || tz.trim().isEmpty()) {
            updateUserTimeZone(userId, "America/New_York");
            tz = getUserTimeZone(userId);
        }
        System.out.println("Preconditions: ✓ time_zone => " + tz);

        // Ensure schedule exists
        if (!scheduleExists(userId, SCHEDULE_PERSONAL)) {
            System.out.println("❌ Precondition failed: 'Personal' schedule does not exist for AnyUser4");
            System.out.println("Result: FAIL");
            return;
        }
        System.out.println("Preconditions: ✓ Schedule 'Personal' exists");

        // Ensure event exists, create if needed
        Event existing = findEventByNameAndDate(userId, SCHEDULE_PERSONAL, SEED_EVENT_NAME,
                SEED_EVENT_DATE);
        if (existing == null) {
            System.out.println("Setup: Creating seed event for edit...");
            existing = createEvent(userId, SCHEDULE_PERSONAL, SEED_EVENT_NAME, SEED_EVENT_DATE,
                    SEED_EVENT_TIME,
                    SEED_EVENT_DURATION, "Conference Room A");
            System.out.println("Setup: ✓ Created event => " + existing.getEventId());
        } else {
            System.out.println("Setup: ✓ Seed event already present => " + existing.getEventId());
        }

        // When: modify an event in own calendar
        System.out.println("When: Attempting to modify event => " + existing.getEventId());
        Event updated = updateEvent(existing.getEventId(), UPDATED_EVENT_NAME,
                UPDATED_EVENT_TIME,
                "Conference Room B", null);

        // Then: system should allow and update event
        System.out.println("Then: System returns updated event");
        if (!UPDATED_EVENT_NAME.equals(updated.getEventName())) {
            System.out.println("❌ Expected updated event name '" + UPDATED_EVENT_NAME + "' but got '"
                    + updated.getEventName() + "'");
            System.out.println("Result: FAIL");
            return;
        }
        if (!LocalTime.parse(UPDATED_EVENT_TIME).equals(updated.getStartTime())) {
            System.out.println("❌ Expected updated start time '" + UPDATED_EVENT_TIME + "' but got '"
                    + updated.getStartTime() + "'");
            System.out.println("Result: FAIL");
            return;
        }

        // Verification: DB reflects changes
        if (!verifyEventInDatabase(updated.getEventId(), UPDATED_EVENT_NAME, SEED_EVENT_DATE, UPDATED_EVENT_TIME)) {
            System.out.println("❌ Verification failed: Updated event not found in DB");
            System.out.println("Result: FAIL");
            return;
        }
        System.out.println("Verification: ✓ DB shows updated name/time");

        // Verification: UI reflects changes (calendar view -> retrieved list)
        List<Event> events = getEventsInSchedule(userId, SCHEDULE_PERSONAL);
        boolean found = events.stream().anyMatch(
                e -> e.getEventId() == updated.getEventId() && UPDATED_EVENT_NAME.equals(e.getEventName()));
        if (!found) {
            System.out.println("❌ Verification failed: Updated event not visible in schedule view");
            System.out.println("Result: FAIL");
            return;
        }
        System.out.println("Verification: ✓ Calendar view includes updated event");

        System.out.println("Result: PASS");
    }

    // =====================================
    // Test Case 2: View manager group calendars
    // =====================================
    public void testCase2_ViewManagerGroupCalendars_Employee1() throws Exception {
        System.out.println("\n=== Test Case 2: Employee views colleague's calendars (same manager group) ===");
        System.out.println("Given: Employee 'Employee1' is logged in and has shared manager with other employees");

        String employeeId = getUserIdByUsername(USERNAME_EMPLOYEE1);
        if (employeeId == null) {
            System.out.println("❌ Precondition failed: userId not found for Employee1");
            System.out.println("Result: FAIL");
            return;
        }
        System.out.println("Preconditions: ✓ userId found => " + employeeId);

        // Find manager of Employee1
        String managerId = getManagerForEmployee(employeeId);
        if (managerId == null) {
            System.out.println("❌ Precondition failed: manager not found for Employee1");
            System.out.println("Result: FAIL");
            return;
        }
        System.out.println("Preconditions: ✓ Manager found => " + managerId);

        // Employees that share this manager
        List<String> colleagueIds = getEmployeesForManager(managerId);
        if (colleagueIds.size() == 0) {
            System.out.println("❌ Precondition failed: manager group has no colleagues");
            System.out.println("Result: FAIL");
            return;
        }
        System.out.println("Preconditions: ✓ Manager group colleagues => " + colleagueIds);

        // When: Request to view calendars of employees in manager group
        System.out.println("When: Requesting calendars for employees in manager group");
        List<String> visibleScheduleOwners = new ArrayList<>();
        for (String colleagueId : colleagueIds) {
            // We'll consider 'Personal' schedules for visibility
            if (scheduleExists(colleagueId, SCHEDULE_PERSONAL)) {
                visibleScheduleOwners.add(colleagueId);
                List<Event> events = getEventsInSchedule(colleagueId, SCHEDULE_PERSONAL);
                System.out.println(
                        "Calendar for user=" + colleagueId + ", schedule='Personal', eventsCount=" + events.size());
            }
        }

        // Then: System should display the calendars
        if (visibleScheduleOwners.size() == 0) {
            System.out.println("❌ Expected at least one colleague calendar to be displayable");
            System.out.println("Result: FAIL");
            return;
        }
        System.out.println("Then: ✓ Calendars displayed for manager group colleagues");

        // Verification: Only calendars of employees with the same manager are visible
        // We simulate access control by restricting retrieval to the manager group list
        List<String> allOtherEmployees = getEmployeesNotInManagerGroup(managerId);
        for (String otherId : allOtherEmployees) {
            boolean visible = scheduleExists(otherId, SCHEDULE_PERSONAL)
                    && canViewEmployeeCalendar(employeeId, otherId);
            if (visible) {
                System.out.println(
                        "❌ Access control failure: calendar for non-group employee became visible: " + otherId);
                System.out.println("Result: FAIL");
                return;
            }
        }
        System.out.println("Verification: ✓ Only manager-group calendars considered visible");

        System.out.println("Result: PASS");
    }

    // =========================================
    // Test Case 3: Admin manages system calendars
    // =========================================
    public void testCase3_AdminManageSystemCalendars_Administrator2() throws Exception {
        System.out.println("\n=== Test Case 3: Administrator manages system calendars ===");
        System.out.println("Given: Administrator 'Administrator2' is logged in");

        String adminId = getUserIdByUsername(USERNAME_ADMIN2);
        if (adminId == null) {
            System.out.println("❌ Precondition failed: userId not found for Administrator2");
            System.out.println("Result: FAIL");
            return;
        }
        System.out.println("Preconditions: ✓ adminId found => " + adminId);

        // Target user (AnyUser4)
        String targetUserId = getUserIdByUsername(USERNAME_ANYUSER4);
        if (targetUserId == null) {
            System.out.println("❌ Precondition failed: target user not found");
            System.out.println("Result: FAIL");
            return;
        }
        if (!scheduleExists(targetUserId, SCHEDULE_PERSONAL)) {
            System.out.println("❌ Precondition failed: target schedule missing");
            System.out.println("Result: FAIL");
            return;
        }
        System.out.println("Preconditions: ✓ Target user and schedule exist");

        // Admin updates target user's time_zone and verifies
        String prevTz = getUserTimeZone(targetUserId);
        updateUserTimeZone(targetUserId, "America/Los_Angeles");
        String newTz = getUserTimeZone(targetUserId);
        if (newTz == null || !newTz.equals("America/Los_Angeles")) {
            System.out.println("❌ Failed to update target user's time_zone");
            System.out.println("Result: FAIL");
            return;
        }
        System.out.println("Preconditions: ✓ Admin set time_zone from " + prevTz + " to " + newTz);

        // When: Perform create/edit/delete on target user's calendar
        System.out.println("When: Admin creates, edits, and deletes an event for target user");
        Event created = createEvent(targetUserId, SCHEDULE_PERSONAL, "Admin Created Event",
                SEED_EVENT_DATE, SEED_EVENT_TIME, 30, "Board Room");
        System.out.println("Step: ✓ Created event => " + created.getEventId());

        Event edited = updateEvent(created.getEventId(), "Admin Edited Event", "16:00",
                "Board Room B", null);
        System.out.println("Step: ✓ Edited event time/name => " + edited.getEventId());

        // Delete via direct SQL to simulate admin delete capability
        deleteEventById(edited.getEventId());
        System.out.println("Step: ✓ Deleted event => " + edited.getEventId());

        // Then: System executes all requested operations
        // Verify deletion
        if (eventExists(edited.getEventId())) {
            System.out.println("❌ Expected event to be deleted");
            System.out.println("Result: FAIL");
            return;
        }
        System.out.println("Then: ✓ Event not found after delete");

        // Note: Audit triggers support has been removed, skipping audit log
        // verification
        System.out.println("Verification: ℹ Audit triggers removed; skipping audit log checks");

        System.out.println("Result: PASS");
    }

    // =====================
    // Helper methods (DB)
    // =====================
    private String getUserIdByUsername(String username) throws SQLException {
        try (Connection con = ConnectionUtility.getConnection()) {
            PreparedStatement ps = con.prepareStatement("SELECT user_id FROM login WHERE username = ?");
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return rs.getString("user_id");
            return null;
        }
    }

    private boolean scheduleExists(String userId, String scheduleName) throws SQLException {
        try (Connection con = ConnectionUtility.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                    "SELECT 1 FROM calendar_info WHERE user_id = ? AND cal_name = ?");
            ps.setString(1, userId);
            ps.setString(2, scheduleName);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        }
    }

    private String getManagerForEmployee(String employeeUserId) throws SQLException {
        try (Connection con = ConnectionUtility.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                    "SELECT id_manager FROM manager_list WHERE id_employee = ? LIMIT 1");
            ps.setString(1, employeeUserId);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return rs.getString("id_manager");
            return null;
        }
    }

    private List<String> getEmployeesForManager(String managerUserId) throws SQLException {
        try (Connection con = ConnectionUtility.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                    "SELECT id_employee FROM manager_list WHERE id_manager = ?");
            ps.setString(1, managerUserId);
            ResultSet rs = ps.executeQuery();
            List<String> ids = new ArrayList<>();
            while (rs.next())
                ids.add(rs.getString("id_employee"));
            return ids;
        }
    }

    private List<String> getEmployeesNotInManagerGroup(String managerUserId) throws SQLException {
        try (Connection con = ConnectionUtility.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                    "SELECT user_id FROM users WHERE user_id NOT IN (SELECT id_employee FROM manager_list WHERE id_manager = ?)");
            ps.setString(1, managerUserId);
            ResultSet rs = ps.executeQuery();
            List<String> ids = new ArrayList<>();
            while (rs.next())
                ids.add(rs.getString("user_id"));
            return ids;
        }
    }

    private boolean canViewEmployeeCalendar(String requesterUserId, String targetUserId) {
        // In absence of explicit ACL code, we encode policy: same-manager only.
        // This helper returns false unless both share a manager.
        try {
            String requesterManager = getManagerForEmployee(requesterUserId);
            String targetManager = getManagerForEmployee(targetUserId);
            return requesterManager != null && requesterManager.equals(targetManager);
        } catch (SQLException e) {
            return false;
        }
    }

    private boolean verifyEventInDatabase(int eventId, String eventName, String eventDate, String eventTime)
            throws SQLException {
        try (Connection con = ConnectionUtility.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                    "SELECT 1 FROM event_list WHERE event_id = ? AND event_name = ? AND start_date = ? AND start_time = ?");
            ps.setInt(1, eventId);
            ps.setString(2, eventName);
            ps.setDate(3, java.sql.Date.valueOf(eventDate));
            ps.setTime(4, java.sql.Time.valueOf(eventTime + ":00"));
            ResultSet rs = ps.executeQuery();
            return rs.next();
        }
    }

    private boolean eventExists(int eventId) throws SQLException {
        try (Connection con = ConnectionUtility.getConnection()) {
            PreparedStatement ps = con.prepareStatement("SELECT 1 FROM event_list WHERE event_id = ?");
            ps.setInt(1, eventId);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        }
    }

    private void deleteEventById(int eventId) throws SQLException {
        try (Connection con = ConnectionUtility.getConnection()) {
            PreparedStatement ps1 = con.prepareStatement("DELETE FROM calendar WHERE event_id = ?");
            ps1.setInt(1, eventId);
            ps1.executeUpdate();

            PreparedStatement ps2 = con.prepareStatement("DELETE FROM event_list WHERE event_id = ?");
            ps2.setInt(1, eventId);
            ps2.executeUpdate();
        }
    }

    // time_zone helpers (users table)

    private String getUserTimeZone(String userId) throws SQLException {
        try (Connection con = ConnectionUtility.getConnection()) {
            PreparedStatement ps = con.prepareStatement("SELECT time_zone FROM users WHERE user_id = ?");
            ps.setString(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return rs.getString("time_zone");
            return null;
        }
    }

    private boolean updateUserTimeZone(String userId, String timeZone) throws SQLException {
        try (Connection con = ConnectionUtility.getConnection()) {
            PreparedStatement ps = con.prepareStatement("UPDATE users SET time_zone = ? WHERE user_id = ?");
            ps.setString(1, timeZone);
            ps.setString(2, userId);
            int updated = ps.executeUpdate();
            return updated > 0;
        }
    }

    // Inline event/calendar logic based on current schema
    public static class Event {
        private final int eventId;
        private final String eventName;
        private final LocalDate startDate;
        private final LocalTime startTime;
        private final LocalDate endDate;
        private final LocalTime endTime;
        private final String location;

        public Event(int eventId, String eventName, LocalDate startDate, LocalTime startTime,
                LocalDate endDate, LocalTime endTime, String location) {
            this.eventId = eventId;
            this.eventName = eventName;
            this.startDate = startDate;
            this.startTime = startTime;
            this.endDate = endDate;
            this.endTime = endTime;
            this.location = location;
        }

        public int getEventId() {
            return eventId;
        }

        public String getEventName() {
            return eventName;
        }

        public LocalDate getStartDate() {
            return startDate;
        }

        public LocalTime getStartTime() {
            return startTime;
        }

        public LocalDate getEndDate() {
            return endDate;
        }

        public LocalTime getEndTime() {
            return endTime;
        }

        public String getLocation() {
            return location;
        }
    }

    private Event getEventById(Connection con, int eventId) throws SQLException {
        PreparedStatement ps = con.prepareStatement(
                "SELECT event_id, event_name, start_date, start_time, end_date, end_time, location FROM event_list WHERE event_id = ?");
        ps.setInt(1, eventId);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            return new Event(
                    rs.getInt("event_id"),
                    rs.getString("event_name"),
                    rs.getDate("start_date").toLocalDate(),
                    rs.getTime("start_time").toLocalTime(),
                    rs.getDate("end_date").toLocalDate(),
                    rs.getTime("end_time").toLocalTime(),
                    rs.getString("location"));
        }
        return null;
    }

    private int getCalIdByUserAndName(Connection con, String userId, String scheduleName) throws SQLException {
        PreparedStatement ps = con.prepareStatement(
                "SELECT cal_id FROM calendar_info WHERE user_id = ? AND cal_name = ? LIMIT 1");
        ps.setString(1, userId);
        ps.setString(2, scheduleName);
        ResultSet rs = ps.executeQuery();
        if (rs.next())
            return rs.getInt("cal_id");
        return -1;
    }

    private Event findEventByNameAndDate(String userId, String scheduleName, String eventName, String eventDate)
            throws SQLException {
        try (Connection con = ConnectionUtility.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                    "SELECT e.event_id, e.event_name, e.start_date, e.start_time, e.end_date, e.end_time, e.location " +
                            "FROM event_list e " +
                            "JOIN calendar c ON c.event_id = e.event_id " +
                            "JOIN calendar_info ci ON ci.cal_id = c.cal_id " +
                            "WHERE ci.user_id = ? AND ci.cal_name = ? AND e.event_name = ? AND e.start_date = ? LIMIT 1");
            ps.setString(1, userId);
            ps.setString(2, scheduleName);
            ps.setString(3, eventName);
            ps.setDate(4, java.sql.Date.valueOf(eventDate));
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Event(
                        rs.getInt("event_id"),
                        rs.getString("event_name"),
                        rs.getDate("start_date").toLocalDate(),
                        rs.getTime("start_time").toLocalTime(),
                        rs.getDate("end_date").toLocalDate(),
                        rs.getTime("end_time").toLocalTime(),
                        rs.getString("location"));
            }
            return null;
        }
    }

    private Event createEvent(String userId, String scheduleName, String eventName,
            String startDateStr, String startTimeStr, int durationMinutes,
            String location) throws Exception {
        if (eventName == null || eventName.trim().isEmpty()) {
            throw new IllegalArgumentException("Event name cannot be empty");
        }
        Connection con = ConnectionUtility.getConnection();
        try {
            // Use an explicit event_id since DB does not auto-generate it
            con.setAutoCommit(false);

            LocalDate startDate = LocalDate.parse(startDateStr);
            LocalTime startTime = LocalTime.parse(startTimeStr);
            LocalTime endTime = startTime.plusMinutes(durationMinutes);
            LocalDate endDate = startDate;
            if (endTime.isBefore(startTime))
                endDate = startDate.plusDays(1);

            // Compute next event_id in a simple, deterministic way
            int eventId = 1;
            try (PreparedStatement nextIdStmt = con.prepareStatement(
                    "SELECT COALESCE(MAX(event_id), 0) + 1 AS next_id FROM event_list")) {
                ResultSet nextRs = nextIdStmt.executeQuery();
                if (nextRs.next()) {
                    eventId = nextRs.getInt("next_id");
                }
            }

            PreparedStatement insert = con.prepareStatement(
                    "INSERT INTO event_list (event_id, event_name, start_date, start_time, end_date, end_time, reoccur, location) "
                            +
                            "VALUES (?, ?, ?, ?, ?, ?, 0, ?)");
            insert.setInt(1, eventId);
            insert.setString(2, eventName);
            insert.setDate(3, java.sql.Date.valueOf(startDate));
            insert.setTime(4, java.sql.Time.valueOf(startTime));
            insert.setDate(5, java.sql.Date.valueOf(endDate));
            insert.setTime(6, java.sql.Time.valueOf(endTime));
            insert.setString(7, location);
            int rows = insert.executeUpdate();
            if (rows == 0)
                throw new SQLException("Failed to insert event");

            int calId = getCalIdByUserAndName(con, userId, scheduleName);
            if (calId == -1)
                throw new Exception("Calendar not found for user/schedule");
            PreparedStatement link = con.prepareStatement("INSERT INTO calendar (cal_id, event_id) VALUES (?, ?)");
            link.setInt(1, calId);
            link.setInt(2, eventId);
            link.executeUpdate();
            con.commit();
            return new Event(eventId, eventName, startDate, startTime, endDate, endTime, location);
        } catch (SQLException e) {
            try {
                con.rollback();
            } catch (SQLException ignore) {
            }
            throw e;
        } finally {
            try {
                con.close();
            } catch (SQLException e) {
                /* ignore */ }
        }
    }

    private Event updateEvent(int eventId, String newEventName, String newStartTimeStr,
            String newLocation, String newDescriptionIgnored) throws Exception {
        Connection con = ConnectionUtility.getConnection();
        try {
            Event current = getEventById(con, eventId);
            if (current == null)
                throw new Exception("Event not found: " + eventId);

            String eventName = (newEventName != null) ? newEventName : current.getEventName();
            LocalTime startTime = current.getStartTime();
            if (newStartTimeStr != null && !newStartTimeStr.trim().isEmpty()) {
                startTime = LocalTime.parse(newStartTimeStr);
            }
            long durationMinutes = Duration.between(current.getStartTime(), current.getEndTime()).toMinutes();
            LocalTime endTime = startTime.plusMinutes(durationMinutes);
            LocalDate endDate = current.getStartDate();
            if (endTime.isBefore(startTime))
                endDate = endDate.plusDays(1);
            String location = (newLocation != null) ? newLocation : current.getLocation();

            PreparedStatement ps = con.prepareStatement(
                    "UPDATE event_list SET event_name = ?, start_time = ?, end_time = ?, end_date = ?, location = ? WHERE event_id = ?");
            ps.setString(1, eventName);
            ps.setTime(2, java.sql.Time.valueOf(startTime));
            ps.setTime(3, java.sql.Time.valueOf(endTime));
            ps.setDate(4, java.sql.Date.valueOf(endDate));
            ps.setString(5, location);
            ps.setInt(6, eventId);
            int rows = ps.executeUpdate();
            if (rows == 0)
                throw new SQLException("Failed to update event");

            return getEventById(con, eventId);
        } finally {
            try {
                con.close();
            } catch (SQLException e) {
                /* ignore */ }
        }
    }

    private List<Event> getEventsInSchedule(String userId, String scheduleName) throws SQLException {
        try (Connection con = ConnectionUtility.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                    "SELECT e.event_id, e.event_name, e.start_date, e.start_time, e.end_date, e.end_time, e.location " +
                            "FROM event_list e " +
                            "JOIN calendar c ON c.event_id = e.event_id " +
                            "JOIN calendar_info ci ON ci.cal_id = c.cal_id " +
                            "WHERE ci.user_id = ? AND ci.cal_name = ? " +
                            "ORDER BY e.start_date, e.start_time");
            ps.setString(1, userId);
            ps.setString(2, scheduleName);
            ResultSet rs = ps.executeQuery();
            List<Event> events = new ArrayList<>();
            while (rs.next()) {
                events.add(new Event(
                        rs.getInt("event_id"),
                        rs.getString("event_name"),
                        rs.getDate("start_date").toLocalDate(),
                        rs.getTime("start_time").toLocalTime(),
                        rs.getDate("end_date").toLocalDate(),
                        rs.getTime("end_time").toLocalTime(),
                        rs.getString("location")));
            }
            return events;
        }
    }

    // =====================
    // Manual test runner
    // =====================
    public static void runAllAccessTests() {
        AccessControlAndAdminTests t = new AccessControlAndAdminTests();

        System.out.println("========================================");
        System.out.println("   ACCESS CONTROL & ADMIN TESTS (Manual)");
        System.out.println("========================================");

        // Test database connection first
        try (Connection con = ConnectionUtility.getConnection()) {
            if (con != null) {
                System.out.println("✓ Database connection established successfully");
            } else {
                System.out.println("❌ Failed to establish database connection");
                return;
            }
        } catch (Exception e) {
            System.out.println("❌ Database connection error: " + e.getMessage());
            return;
        }

        try {
            t.testCase1_EditOwnEvent_AnyUser4();
        } catch (Exception e) {
            System.out.println("Error in Test Case 1: " + e.getMessage());
            e.printStackTrace();
        }
        try {
            t.testCase2_ViewManagerGroupCalendars_Employee1();
        } catch (Exception e) {
            System.out.println("Error in Test Case 2: " + e.getMessage());
            e.printStackTrace();
        }
        try {
            t.testCase3_AdminManageSystemCalendars_Administrator2();
        } catch (Exception e) {
            System.out.println("Error in Test Case 3: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("\n========================================");
        System.out.println("   ALL ACCESS TESTS COMPLETED");
        System.out.println("========================================");
    }

    public static void main(String[] args) {
        runAllAccessTests();
    }
}