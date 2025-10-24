import org.junit.Before;
import org.junit.Test;
import junit.framework.TestCase;

public class TestCasesMainMenu extends TestCase {
    private static String username = "johnsmith";
    private static String password = "password";
    public static void main(String[] var0) throws Exception {
        junit.textui.TestRunner.run(TestCasesMainMenu.class);
    }

    public TestCasesMainMenu(String name) {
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
    }

    @Test
    public void testMainMenuWrongCommand() throws Exception {
        assertEquals(MainMenu.checkCommand("NotReal", username, password, 0), -1);
    }
    @Test
    public void testMainMenuExit() throws Exception {
        assertEquals(MainMenu.checkCommand("quit", username, password, 0), 0);
        assertEquals(MainMenu.checkCommand("exit", username, password, 0), 0);
    }
    @Test
    public void testMainMenuSchedules() throws Exception {
        assertEquals(MainMenu.checkCommand("Schedules", username, password, 0), 1);
    }
}
