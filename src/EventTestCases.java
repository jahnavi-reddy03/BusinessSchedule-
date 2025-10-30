import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Comprehensive test cases for calendar event management functionalities
 * Tests both ANYUSER-EVENT-CREATE and ANYUSER-EVENT-EDIT scenarios
 */
public class EventTestCases {

    // Test data constants
    private static final String TEST_USER_ID = "4"; // Aligns with seed data users.user_id
    private static final String TEST_SCHEDULE_NAME = "Personal";
    private static final String TEST_EVENT_NAME = "Team Meeting";
    private static final String TEST_EVENT_DATE = "2024-03-15";
    private static final String TEST_EVENT_TIME = "14:00";
    private static final int TEST_EVENT_DURATION = 60;
    private static final String UPDATED_EVENT_NAME = "Project Review";
    private static final String UPDATED_EVENT_TIME = "15:30";

    /**
     * Test Case: ANYUSER-EVENT-CREATE
     * Purpose: Verify that authenticated users can successfully create new events
     * in their calendar
     */
    public static void testAnyUserEventCreate() {
        System.out.println("\n=== ANYUSER-EVENT-CREATE Test Case ===");
        System.out.println(
                "Purpose: Verify that authenticated users can successfully create new events in their calendar");

        boolean testPassed = false;
        String eventId = null;

        try {
            // Precondition checks
            System.out.println("\n1. Checking preconditions...");

            // Check if user is logged in (exists in database)
            if (!verifyUserExists(TEST_USER_ID)) {
                System.out.println("❌ PRECONDITION FAILED: User " + TEST_USER_ID + " not found in database");
                return;
            }
            System.out.println("✓ User " + TEST_USER_ID + " exists and is authenticated");

            // Check if "Personal" schedule exists
            if (!verifyScheduleExists(TEST_USER_ID, TEST_SCHEDULE_NAME)) {
                System.out.println("❌ PRECONDITION FAILED: Schedule '" + TEST_SCHEDULE_NAME + "' not found for user");
                return;
            }
            System.out.println("✓ Schedule '" + TEST_SCHEDULE_NAME + "' exists for user");

            // Test Steps
            System.out.println("\n2. Executing test steps...");

            // Step 1: Select the "Personal" schedule (verified above)
            System.out.println("Step 1: ✓ Selected 'Personal' schedule");

            // Step 2: Execute the "Create event" command
            System.out.println("Step 2: Creating event with details:");
            System.out.println("  - Event title: " + TEST_EVENT_NAME);
            System.out.println("  - Date: " + TEST_EVENT_DATE);
            System.out.println("  - Time: " + TEST_EVENT_TIME);
            System.out.println("  - Duration: " + TEST_EVENT_DURATION + " minutes");

            // Step 3: Create the event using EventManager
            EventManager.Event createdEvent = EventManager.createEvent(
                    TEST_USER_ID,
                    TEST_SCHEDULE_NAME,
                    TEST_EVENT_NAME,
                    TEST_EVENT_DATE,
                    TEST_EVENT_TIME,
                    TEST_EVENT_DURATION,
                    "Conference Room A",
                    "Weekly team meeting to discuss project progress");

            eventId = createdEvent.getEventId();
            final String finalEventId = eventId; // Make effectively final for lambda
            System.out.println("Step 3: ✓ Event created with ID: " + eventId);

            // Expected Results Verification
            System.out.println("\n3. Verifying expected results...");

            // Result 1: New event "Team Meeting" is created in the "Personal" schedule
            if (createdEvent.getEventName().equals(TEST_EVENT_NAME)) {
                System.out.println("✓ Event name matches: " + createdEvent.getEventName());
            } else {
                System.out.println("❌ Event name mismatch. Expected: " + TEST_EVENT_NAME + ", Got: "
                        + createdEvent.getEventName());
                return;
            }

            // Result 2: Event appears correctly in the calendar view
            List<EventManager.Event> eventsInSchedule = EventManager.getEventsInSchedule(TEST_USER_ID,
                    TEST_SCHEDULE_NAME);
            boolean eventFoundInSchedule = eventsInSchedule.stream()
                    .anyMatch(e -> e.getEventId().equals(finalEventId) && e.getEventName().equals(TEST_EVENT_NAME));

            if (eventFoundInSchedule) {
                System.out.println("✓ Event appears in calendar view for 'Personal' schedule");
            } else {
                System.out.println("❌ Event not found in calendar view");
                return;
            }

            // Result 3: Event details are persisted in the database
            if (verifyEventInDatabase(finalEventId, TEST_EVENT_NAME, TEST_EVENT_DATE, TEST_EVENT_TIME)) {
                System.out.println("✓ Event details are properly persisted in database");
            } else {
                System.out.println("❌ Event details not found in database");
                return;
            }

            // Additional validations
            if (verifyEventInCalendar(TEST_USER_ID, eventId)) {
                System.out.println("✓ Event is properly linked to user's calendar");
            } else {
                System.out.println("❌ Event not found in user's calendar");
                return;
            }

            testPassed = true;
            System.out.println("\n🎉 ANYUSER-EVENT-CREATE Test Case: PASSED");
            System.out.println("All expected results verified successfully!");

        } catch (Exception e) {
            System.out.println("❌ ANYUSER-EVENT-CREATE Test Case: FAILED");
            System.out.println("Error: " + e.getMessage());
            e.printStackTrace();
        }

        // Store event ID for potential cleanup or further testing
        if (testPassed && eventId != null) {
            System.out.println("Created event ID for potential cleanup: " + eventId);
        }
    }

    /**
     * Test Case: ANYUSER-EVENT-EDIT
     * Purpose: Verify that users can modify existing calendar events
     */
    public static void testAnyUserEventEdit() {
        System.out.println("\n=== ANYUSER-EVENT-EDIT Test Case ===");
        System.out.println("Purpose: Verify that users can modify existing calendar events");

        boolean testPassed = false;
        EventManager.Event originalEvent = null;

        try {
            // Precondition checks
            System.out.println("\n1. Checking preconditions...");

            // Check if user is logged in
            if (!verifyUserExists(TEST_USER_ID)) {
                System.out.println("❌ PRECONDITION FAILED: User " + TEST_USER_ID + " not found in database");
                return;
            }
            System.out.println("✓ User " + TEST_USER_ID + " exists and is authenticated");

            // Check if "Personal" schedule exists
            if (!verifyScheduleExists(TEST_USER_ID, TEST_SCHEDULE_NAME)) {
                System.out.println("❌ PRECONDITION FAILED: Schedule '" + TEST_SCHEDULE_NAME + "' not found for user");
                return;
            }
            System.out.println("✓ Schedule '" + TEST_SCHEDULE_NAME + "' exists for user");

            // Check if existing event "Team Meeting" exists on 2024-03-15 at 14:00
            originalEvent = EventManager.findEventByNameAndDate(TEST_USER_ID, TEST_SCHEDULE_NAME, TEST_EVENT_NAME,
                    TEST_EVENT_DATE);
            if (originalEvent == null) {
                System.out.println(
                        "❌ PRECONDITION FAILED: Event '" + TEST_EVENT_NAME + "' on " + TEST_EVENT_DATE + " not found");
                System.out.println("Note: Run ANYUSER-EVENT-CREATE test first to create the required event");
                return;
            }
            System.out.println("✓ Existing event '" + TEST_EVENT_NAME + "' found on " + TEST_EVENT_DATE + " at "
                    + originalEvent.getStartTime());

            // Test Steps
            System.out.println("\n2. Executing test steps...");

            // Step 1: Select the "Team Meeting" event
            System.out.println(
                    "Step 1: ✓ Selected event '" + TEST_EVENT_NAME + "' (ID: " + originalEvent.getEventId() + ")");

            // Step 2: Execute the "Edit event" command
            System.out.println("Step 2: Editing event with new details:");
            System.out.println("  - Updated title: " + UPDATED_EVENT_NAME);
            System.out.println("  - Updated time: " + UPDATED_EVENT_TIME);

            // Step 3: Update the title and time fields
            EventManager.Event updatedEvent = EventManager.updateEvent(
                    originalEvent.getEventId(),
                    UPDATED_EVENT_NAME,
                    UPDATED_EVENT_TIME,
                    "Conference Room B", // Updated location
                    "Updated: Project review meeting to discuss current status");

            System.out.println("Step 3: ✓ Event updated successfully");

            // Expected Results Verification
            System.out.println("\n3. Verifying expected results...");

            // Result 1: Event is successfully updated with new title "Project Review"
            if (updatedEvent.getEventName().equals(UPDATED_EVENT_NAME)) {
                System.out.println("✓ Event title updated successfully: " + updatedEvent.getEventName());
            } else {
                System.out.println("❌ Event title not updated. Expected: " + UPDATED_EVENT_NAME + ", Got: "
                        + updatedEvent.getEventName());
                return;
            }

            // Result 2: Event time is changed to 15:30 (ignore seconds if present)
            String actualUpdatedTime = updatedEvent.getStartTime().toString();
            if (actualUpdatedTime.startsWith(UPDATED_EVENT_TIME)) {
                System.out.println("✓ Event time updated successfully: " + actualUpdatedTime);
            } else {
                System.out.println("❌ Event time not updated. Expected: " + UPDATED_EVENT_TIME + ", Got: "
                        + actualUpdatedTime);
                return;
            }

            // Result 3: All modifications are properly saved in the database
            if (verifyEventInDatabase(updatedEvent.getEventId(), UPDATED_EVENT_NAME, TEST_EVENT_DATE,
                    UPDATED_EVENT_TIME)) {
                System.out.println("✓ All modifications are properly saved in database");
            } else {
                System.out.println("❌ Modifications not saved in database");
                return;
            }

            // Additional validations
            // Verify the event still appears in the schedule
            List<EventManager.Event> eventsInSchedule = EventManager.getEventsInSchedule(TEST_USER_ID,
                    TEST_SCHEDULE_NAME);
            boolean updatedEventFoundInSchedule = eventsInSchedule.stream()
                    .anyMatch(e -> e.getEventId().equals(updatedEvent.getEventId())
                            && e.getEventName().equals(UPDATED_EVENT_NAME));

            if (updatedEventFoundInSchedule) {
                System.out.println("✓ Updated event still appears in 'Personal' schedule");
            } else {
                System.out.println("❌ Updated event not found in schedule");
                return;
            }

            // Verify end time was recalculated correctly
            if (updatedEvent.getEndTime().equals(updatedEvent.getStartTime().plusMinutes(TEST_EVENT_DURATION))) {
                System.out.println("✓ End time recalculated correctly based on duration");
            } else {
                System.out.println("❌ End time not recalculated correctly");
                return;
            }

            testPassed = true;
            System.out.println("\n🎉 ANYUSER-EVENT-EDIT Test Case: PASSED");
            System.out.println("All expected results verified successfully!");

        } catch (Exception e) {
            System.out.println("❌ ANYUSER-EVENT-EDIT Test Case: FAILED");
            System.out.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Comprehensive test runner that executes both test cases
     */
    public static void runAllEventTests() {
        System.out.println("========================================");
        System.out.println("   CALENDAR EVENT MANAGEMENT TESTS");
        System.out.println("========================================");

        // Test database connection first
        try {
            Connection con = ConnectionUtility.getConnection();
            if (con != null) {
                System.out.println("✓ Database connection established successfully");
                con.close();
            } else {
                System.out.println("❌ Failed to establish database connection");
                return;
            }
        } catch (Exception e) {
            System.out.println("❌ Database connection error: " + e.getMessage());
            return;
        }

        // Run test cases
        testAnyUserEventCreate();
        testAnyUserEventEdit();

        System.out.println("\n========================================");
        System.out.println("   ALL EVENT TESTS COMPLETED");
        System.out.println("========================================");
    }

    // Helper methods for validation

    /**
     * Verifies if a user exists in the database
     */
    private static boolean verifyUserExists(String userId) {
        Connection con = null;
        try {
            con = ConnectionUtility.getConnection();
            String sql = "SELECT user_id FROM users WHERE user_id = ?";
            PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setString(1, userId);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            System.out.println("Error verifying user: " + e.getMessage());
            return false;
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
     * Verifies if a schedule exists for a user
     */
    private static boolean verifyScheduleExists(String userId, String scheduleName) {
        Connection con = null;
        try {
            con = ConnectionUtility.getConnection();
            String sql = "SELECT cal_id FROM calendar_info WHERE user_id = ? AND cal_name = ?";
            PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setString(1, userId);
            stmt.setString(2, scheduleName);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            System.out.println("Error verifying schedule: " + e.getMessage());
            return false;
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
     * Verifies if an event exists in the database with specific details
     */
    private static boolean verifyEventInDatabase(String eventId, String eventName, String eventDate, String eventTime) {
        Connection con = null;
        try {
            con = ConnectionUtility.getConnection();
            String sql = "SELECT * FROM event_list WHERE event_id = ? AND event_name = ? AND start_date = ? AND start_time = ?";
            PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setInt(1, Integer.parseInt(eventId));
            stmt.setString(2, eventName);
            stmt.setDate(3, java.sql.Date.valueOf(eventDate));
            stmt.setTime(4, java.sql.Time.valueOf(eventTime + ":00"));
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            System.out.println("Error verifying event in database: " + e.getMessage());
            return false;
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
     * Verifies if an event is linked to a user's calendar
     */
    private static boolean verifyEventInCalendar(String userId, String eventId) {
        Connection con = null;
        try {
            con = ConnectionUtility.getConnection();
            // Find cal_id for user's schedule
            String calSql = "SELECT cal_id FROM calendar_info WHERE user_id = ? AND cal_name = ?";
            PreparedStatement calStmt = con.prepareStatement(calSql);
            calStmt.setString(1, userId);
            calStmt.setString(2, TEST_SCHEDULE_NAME);
            ResultSet calRs = calStmt.executeQuery();
            if (!calRs.next())
                return false;
            String calId = calRs.getString("cal_id");

            // Verify link exists in calendar (cal_id, event_id)
            String sql = "SELECT 1 FROM calendar WHERE cal_id = ? AND event_id = ?";
            PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setString(1, calId);
            stmt.setInt(2, Integer.parseInt(eventId));
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            System.out.println("Error verifying event in calendar: " + e.getMessage());
            return false;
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
     * Main method to run the tests
     */
    public static void main(String[] args) {
        runAllEventTests();
    }
}