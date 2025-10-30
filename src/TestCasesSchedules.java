import static org.junit.Assert.assertThrows;

import java.sql.Connection;
import java.sql.SQLIntegrityConstraintViolationException;

import org.junit.Before;
import org.junit.Test;

import com.mysql.cj.jdbc.exceptions.MysqlDataTruncation;

import junit.framework.TestCase;

public class TestCasesSchedules extends TestCase {

    public static void main(String[] var0) throws Exception {
        junit.textui.TestRunner.run(TestCasesSchedules.class);
    }

    public TestCasesSchedules(String name) {
        super(name);
    }

    /*
     * Sets up the test enivronment.
     * Deletes ALL schedules and events.
     * Ran before each test case.
    */
    @Before
    public void setUp() throws Exception {
        System.out.println(this.getName());
        Connection con = ConnectionUtility.getConnection();
        con.prepareStatement("DELETE FROM calendar;").executeUpdate();
        con.prepareStatement("DELETE FROM event_list;").executeUpdate();
        
        con.prepareStatement("DELETE FROM calendar_info;").executeUpdate();
    }

    /*
     * Attempts to add a schedule for the user "johnsmith" named "Test Schedule".
     * Fails if any exception is thrown.
    */
    @Test
    public void testAddSchedule() throws Exception {
        try {
            Schedules.addSchedule("johnsmith", "password", "Test Schedule");
        } catch (Exception e) {
            fail(e.getClass().getSimpleName() + " was thrown: " + e.getMessage());
        }
    }

    /*
     * Attempts to add a schedule for the user "johnsmith" named "Test Schedule" twice.
     * The second attempt should fail with a SQLIntegrityConstraintViolationException.
    */
    @Test
    public void testAddScheduleNoDupes() throws Exception {
        Schedules.addSchedule("johnsmith", "password", "Test Schedule");

        assertThrows(SQLIntegrityConstraintViolationException.class,
        () -> { Schedules.addSchedule("johnsmith", "password", "Test Schedule"); });
    }

    @Test
    public void testAddScheduleLongName() throws Exception {
        assertThrows(MysqlDataTruncation.class, () -> {Schedules.addSchedule("johnsmith", "password", "The Quick Brown Fox Jumps Over The Lazy Dog and Bird"); } );
        assertFalse(Schedules.validScheduleName("The Quick Brown Fox Jumps Over The Lazy Dog and Bird"));
    }

    @Test
    public void testAddScheduleBadCharacters() throws Exception {
        assertFalse(Schedules.validScheduleName("$This Should Not Work$"));
    }

    /*
     * Attempts to remove a schedule for the user "johnsmith" named "Test Schedule".
     * Fails if any exception is thrown.
    */
    @Test
    public void testRemoveSchedule() throws Exception {
        Schedules.addSchedule("johnsmith", "password", "Test Schedule");
        
        try {
            Schedules.removeSchedule("johnsmith", "password", "Test Schedule");
        } catch (Exception e) {
            fail(e.getClass().getSimpleName() + " was thrown: " + e.getMessage());
        }
    }

    /*
     * Attempts to remove a non-existant schedule for the user "johnsmith" named "Test Schedule".
     * Should fail with a generic Exception.
    */
    @Test
    public void testRemoveScheduleNonExistant() throws Exception {

        assertThrows(Exception.class,
        () -> { Schedules.removeSchedule("johnsmith", "password", "Test Schedule"); });
    }

    /*
     * Attempts to make a schedule from user "johnsmith" public to other users (password "password").
     * The schedule's name is "Personal".
     */
    @Test
    public void testScheduleMakeVisible() throws Exception {
        Schedules.addSchedule("johnsmith", "password", "Personal");

        try {
            Schedules.scheduleSetVisible("johnsmith", "password", "Personal", true);
        } catch (Exception e) {
            fail(e.getClass().getSimpleName() + " was thrown: " + e.getMessage());
        }
    }

    /*
     * Attempts to make a non-existant schedule from user "johnsmith" public to other users (password "password").
     * The schedule's name is "Not Real".
     */
    @Test
    public void testScheduleMakeNotRealVisible() throws Exception {
        assertThrows(Exception.class,
        () -> { Schedules.scheduleSetVisible("johnsmith", "password", "Not Real", true); });
    }

    /*
     * Attempts to make a already public schedule from user "johnsmith" public again (password "password").
     * The schedule's name is "Personal".
     */
    @Test
    public void testScheduleMakeVisibleAgain() throws Exception {
        Schedules.addSchedule("johnsmith", "password", "Personal");
        
        Schedules.scheduleSetVisible("johnsmith", "password", "Personal", true);

        assertThrows(Exception.class,
        () -> { Schedules.scheduleSetVisible("johnsmith", "password", "Personal", true); });
    }

    /*
     * Attempts to make a public schedule from user "johnsmith" private (password "password").
     * The schedule's name is "Personal".
     */
    @Test
    public void testScheduleMakeUnVisible() throws Exception {
        Schedules.addSchedule("johnsmith", "password", "Personal");

        Schedules.scheduleSetVisible("johnsmith", "password", "Personal", true);

        try {
            Schedules.scheduleSetVisible("johnsmith", "password", "Personal", false);
        } catch (Exception e) {
            fail(e.getClass().getSimpleName() + " was thrown: " + e.getMessage());
        }
    }

    /*
     * Attempts to make a non-existant schedule from user "johnsmith" private (password "password").
     * The schedule's name is "Not Real".
     */
    @Test
    public void testScheduleMakeNotRealUnVisible() throws Exception {
        assertThrows(Exception.class,
        () -> { Schedules.scheduleSetVisible("johnsmith", "password", "Not Real", false); });
    }

    /*
     * Attempts to make a already private schedule from user "johnsmith" private again (password "password").
     * The schedule's name is "Personal".
     */
    @Test
    public void testScheduleMakeUnVisibleAgain() throws Exception {
        Schedules.addSchedule("johnsmith", "password", "Personal");

        assertThrows(Exception.class,
        () -> { Schedules.scheduleSetVisible("johnsmith", "password", "Personal", false); });
    }

    @Test
    public void testScheduleSeeManagerSchedule() throws Exception {
        Schedules.addSchedule("Manager1", "ManagerPass1", "Test");

        try {
            assertEquals(1, Schedules.listSchedules("Employee1", "Password1"));
        } catch (Exception e) {
            fail(e.getClass().getSimpleName() + " was thrown: " + e.getMessage());
        }
    }
}
