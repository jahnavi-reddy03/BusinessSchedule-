import static org.junit.Assert.assertThrows;

import java.sql.SQLIntegrityConstraintViolationException;

import junit.framework.TestCase;

public class TestCasesSchedules extends TestCase {
    public static void main(String[] var0) throws Exception {
        junit.textui.TestRunner.run(TestCasesSchedules.class);
    }

    public TestCasesSchedules(String name) {
        super(name);
    }

    public void testAddSchedule() throws Exception {
        try {
            Schedules.addSchedule("johnsmith", "password", "Test Schedule");
        } catch (Exception e) {
            fail(e.getClass().getSimpleName() + " was thrown");
        }
    }

    public void testAddScheduleNoDupes() {
        assertThrows(SQLIntegrityConstraintViolationException.class,
        () -> { Schedules.addSchedule("johnsmith", "password", "Test Schedule"); });
    }
}
