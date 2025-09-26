import static org.junit.Assert.fail;

public class TestCasesSchedules {
    public static void main(String[] var0) throws Exception {
        try {
            Schedules.addSchedule(1, "Test Schedule");
        } catch (Exception e) {
            fail(e.getClass().getSimpleName() + " was thrown");
        }
    }
}
