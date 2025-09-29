import static org.junit.Assert.assertThrows;

import java.sql.Connection;
import java.sql.SQLIntegrityConstraintViolationException;

import junit.framework.TestCase;

public class TestCasesSchedules extends TestCase {
    public static void main(String[] var0) throws Exception {
        Connection con = ConnectionUtility.getConnection();
        junit.textui.TestRunner.run(TestCasesSchedules.class);
    }

    public TestCasesSchedules(String name) {
        super(name);
    }

    /*
     * Sets up the test enivronment.
     * Deletes ALL schedules and events.
    */
    public void setUp() throws Exception {
        Connection con = ConnectionUtility.getConnection();
        con.prepareStatement("DELETE FROM event_list;").executeUpdate();
        con.prepareStatement("DELETE FROM calendar;").executeUpdate();
        con.prepareStatement("DELETE FROM calendar_info;").executeUpdate();
    }

    public void testAddSchedule() throws Exception {
        try {
            Schedules.addSchedule("johnsmith", "password", "Test Schedule");
        } catch (Exception e) {
            fail(e.getClass().getSimpleName() + " was thrown: " + e.getMessage());
        }
    }

    public void testAddScheduleNoDupes() throws Exception {
        Schedules.addSchedule("johnsmith", "password", "Test Schedule");

        assertThrows(SQLIntegrityConstraintViolationException.class,
        () -> { Schedules.addSchedule("johnsmith", "password", "Test Schedule"); });
    }

    public void testRemoveSchedule() throws Exception {
        Schedules.addSchedule("johnsmith", "password", "Test Schedule");
        
        try {
            Schedules.removeSchedule("johnsmith", "password", "Test Schedule");
        } catch (Exception e) {
            fail(e.getClass().getSimpleName() + " was thrown: " + e.getMessage());
        }
    }

    public void testRemoveScheduleNonExistant() throws Exception {

        assertThrows(Exception.class,
        () -> { Schedules.removeSchedule("johnsmith", "password", "Test Schedule"); });
    }
}
