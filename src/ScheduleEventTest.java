import java.util.*;

class ScheduleEvent {
    private String title;
    private String date;
    private String time;
    private int durationMinutes;

    public ScheduleEvent(String title, String date, String time, int durationMinutes) {
        this.title = title;
        this.date = date;
        this.time = time;
        this.durationMinutes = durationMinutes;
    }

    public String getTitle() { return title; }
    public String getDate() { return date; }
    public String getTime() { return time; }
    public int getDurationMinutes() { return durationMinutes; }

    @Override
    public String toString() {
        return String.format("Event: %s | Date: %s | Time: %s | Duration: %d minutes", 
            title, date, time, durationMinutes);
    }
}

class Schedule {
    private String name;
    private List<ScheduleEvent> events;

    public Schedule(String name) {
        this.name = name;
        this.events = new ArrayList<>();
    }

    public String getName() { return name; }

    public void addEvent(ScheduleEvent event) {
        events.add(event);
    }

    public List<ScheduleEvent> getEvents() {
        return events;
    }

    public void showCalendarView() {
        System.out.println("Calendar View for schedule: " + name);
        for (ScheduleEvent event : events) {
            System.out.println(event);
        }
    }
}

//Users
class User {
    private String username;
    private boolean loggedIn;
    private Map<String, Schedule> schedules;

    public User(String username) {
        this.username = username;
        this.loggedIn = false;
        this.schedules = new HashMap<>();
    }

    public void login() {
        loggedIn = true;
    }

    public boolean isLoggedIn() {
         return loggedIn;
    }

    public void addSchedule(Schedule schedule) {
        schedules.put(schedule.getName(), schedule);
    }

    public Schedule getSchedule(String name) {
        return schedules.get(name);
    }
}

public class ScheduleEventTest {
    public static void main(String[] args) {
        // Preconditions
        User user = new User("testuser");
        user.login();
        Schedule personalSchedule = new Schedule("Personal");
        user.addSchedule(personalSchedule);

        // Execution Steps
        if (user.isLoggedIn()) {
            Schedule schedule = user.getSchedule("Personal");
            if (schedule != null) {
                // Input Values
                String eventTitle = "Team Meeting";
                String eventDate = "2024-03-15";
                String eventTime = "14:00";
                int eventDuration = 60;

                ScheduleEvent newEvent = new ScheduleEvent(eventTitle, eventDate, eventTime, eventDuration);
                schedule.addEvent(newEvent);

                // Post Conditions: Show calendar view
                schedule.showCalendarView();
            } else {
                System.out.println("Schedule 'Personal' not found.");
            }
        } else {
            System.out.println("User is not logged in.");
        }
    }
}