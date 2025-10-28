# AccessControlAndAdminTests — End‑to‑End Documentation

This document explains the full flow from SQL schema and queries → Java code and helpers → manual test cases and outputs for `src/AccessControlAndAdminTests.java` in the BusinessSchedule project.

## 1. Purpose and Functionality

`AccessControlAndAdminTests` is a self-contained manual test runner (no JUnit) that validates calendar and event functionality against the Groups database while respecting the existing ERD and SQL schema. It covers:

- User edits their own event and sees updated details reflected in both the DB and schedule view.
- Employee views colleague calendars restricted to the same manager group.
- Administrator manages system calendars (create, edit, delete) and updates a user’s `time_zone` when available.

The class uses prepared SQL statements aligned with the existing tables: `login`, `users`, `calendar_info`, `calendar`, `event_list`, and `manager_list`. All operations preserve current function names/signatures and do not introduce new tables/columns (except the allowed `users.time_zone`).

## 2. SQL Queries: Inputs and Outputs

All queries are executed via prepared statements. Parameters are listed in order of binding (`?`) and outputs reflect result columns.

### Identity and Membership

- `SELECT user_id FROM login WHERE username = ?`

  - Input: `username` (e.g., `"AnyUser4"`)
  - Output: `user_id` string; `null` if not found.

- `SELECT id_manager FROM manager_list WHERE id_employee = ? LIMIT 1`

  - Input: `id_employee` (string `user_id`)
  - Output: `id_manager` string; `null` if not found.

- `SELECT id_employee FROM manager_list WHERE id_manager = ?`

  - Input: `id_manager` (string `user_id`)
  - Output: Row set of `id_employee` strings (0..n).

- `SELECT user_id FROM users WHERE user_id NOT IN (SELECT id_employee FROM manager_list WHERE id_manager = ?)`
  - Input: `id_manager`
  - Output: User IDs not in the manager’s group.

### Calendars and Events

- `SELECT 1 FROM calendar_info WHERE user_id = ? AND cal_name = ?`

  - Inputs: `user_id`, `cal_name` (e.g., `"Personal"`)
  - Output: A single row presence indicates the schedule exists (boolean via `rs.next()`).

- `SELECT cal_id FROM calendar_info WHERE user_id = ? AND cal_name = ? LIMIT 1`

  - Inputs: `user_id`, `cal_name`
  - Output: `cal_id` integer; `-1` if not found.

- `SELECT e.event_id, e.event_name, e.start_date, e.start_time, e.end_date, e.end_time, e.location FROM event_list e JOIN calendar c ON c.event_id = e.event_id JOIN calendar_info ci ON ci.cal_id = c.cal_id WHERE ci.user_id = ? AND ci.cal_name = ? AND e.event_name = ? AND e.start_date = ? LIMIT 1`

  - Inputs: `user_id`, `cal_name`, `event_name`, `start_date`
  - Output: One event row if present; `null` otherwise.

- `INSERT INTO event_list (event_name, start_date, start_time, end_date, end_time, reoccur, location) VALUES (?, ?, ?, ?, ?, 0, ?)`

  - Inputs: `event_name`, `start_date`, `start_time`, `end_date`, `end_time`, `location`
  - Output: New `event_id` via generated keys; throws if insert fails.

- `INSERT INTO calendar (cal_id, event_id) VALUES (?, ?)`

  - Inputs: `cal_id`, `event_id`
  - Output: Link row created; throws if insert fails.

- `UPDATE event_list SET event_name = ?, start_time = ?, end_time = ?, end_date = ?, location = ? WHERE event_id = ?`

  - Inputs: `event_name`, `start_time`, `end_time`, `end_date`, `location`, `event_id`
  - Output: Update count; throws if `0` rows affected.

- `SELECT 1 FROM event_list WHERE event_id = ? AND event_name = ? AND start_date = ? AND start_time = ?`

  - Inputs: `event_id`, `event_name`, `start_date`, `start_time`
  - Output: Boolean existence check for updated event attributes.

- `SELECT 1 FROM event_list WHERE event_id = ?`

  - Input: `event_id`
  - Output: Boolean existence check for the event.

- `DELETE FROM calendar WHERE event_id = ?`

  - Input: `event_id`
  - Output: Removes calendar link rows for the event.

- `DELETE FROM event_list WHERE event_id = ?`

  - Input: `event_id`
  - Output: Deletes the event itself.

- `SELECT e.event_id, e.event_name, e.start_date, e.start_time, e.end_date, e.end_time, e.location FROM event_list e JOIN calendar c ON c.event_id = e.event_id JOIN calendar_info ci ON ci.cal_id = c.cal_id WHERE ci.user_id = ? AND ci.cal_name = ? ORDER BY e.start_date, e.start_time`
  - Inputs: `user_id`, `cal_name`
  - Output: List of events in the schedule ordered by date/time.

### Time Zone (Allowed Column)

- `SELECT time_zone FROM users WHERE user_id = ?`

  - Input: `user_id`
  - Output: `time_zone` string or `null` if not set. If the column is absent in the connected DB, operations are skipped gracefully in tests.

- `UPDATE users SET time_zone = ? WHERE user_id = ?`
  - Inputs: `time_zone`, `user_id`
  - Output: Update count; returns `true` if `> 0`. If the column is absent, test code logs and proceeds with calendar operations.

> Seed/migration example (tested in `sql/test_seed_data.sql`):
>
> ```sql
> ALTER TABLE users ADD COLUMN time_zone VARCHAR(50) DEFAULT 'UTC';
> ```

## 3. Java Code Structure

### Class: `AccessControlAndAdminTests`

- Purpose: Manual test runner validating user access and admin operations against the Groups DB.
- Entry points:
  - `runAllAccessTests()` — orchestrates DB connectivity check and runs three test cases.
  - `main(String[] args)` — runs the manual tests.

### Key Helpers (Parameters → Return)

- Identity

  - `getUserIdByUsername(String username) → String userId`
  - `getManagerForEmployee(String employeeUserId) → String managerUserId`
  - `getEmployeesForManager(String managerUserId) → List<String> employeeIds`
  - `getEmployeesNotInManagerGroup(String managerUserId) → List<String> otherUserIds`

- Access Policy

  - `canViewEmployeeCalendar(String requesterUserId, String targetUserId) → boolean`
    - Encodes “same manager only” visibility based on `manager_list`.

- Calendars

  - `scheduleExists(String userId, String scheduleName) → boolean`
  - `getCalIdByUserAndName(Connection con, String userId, String scheduleName) → int calId`

- Events

  - `findEventByNameAndDate(String userId, String scheduleName, String eventName, String eventDate) → Event | null`
  - `createEvent(String userId, String scheduleName, String eventName, String startDateStr, String startTimeStr, int durationMinutes, String location) → Event`
  - `updateEvent(int eventId, String newEventName, String newStartTimeStr, String newLocation, String ignoredDescription) → Event`
  - `getEventsInSchedule(String userId, String scheduleName) → List<Event>`
  - `getEventById(Connection con, int eventId) → Event | null`
  - `verifyEventInDatabase(int eventId, String eventName, String eventDate, String eventTime) → boolean`
  - `eventExists(int eventId) → boolean`
  - `deleteEventById(int eventId) → void`

- Time Zone
  - `getUserTimeZone(String userId) → String tz | null`
  - `updateUserTimeZone(String userId, String timeZone) → boolean`
  - In test cases, time_zone operations are wrapped to continue if the column is missing on the connected DB.

### Data Model: `Event`

```java
public static class Event {
  private final int eventId;
  private final String eventName;
  private final LocalDate startDate;
  private final LocalTime startTime;
  private final LocalDate endDate;
  private final LocalTime endTime;
  private final String location;
  // getters for all fields
}
```

## 4. Test Cases: Scenarios and Edge Coverage

### Test Case 1: User Edits Own Event (`AnyUser4`)

- Preconditions:
  - `login` → resolve `user_id` by `username`.
  - `calendar_info` → ensure `Personal` schedule exists.
  - `event_list` → ensure a seed event exists (create if missing).
  - `users.time_zone` (optional) → read/update to a default when present.
- Action:
  - `updateEvent` changes event name and start time.
- Verification:
  - `verifyEventInDatabase` confirms updated fields in `event_list`.
  - `getEventsInSchedule` confirms visibility in schedule view.
- Edge cases covered:
  - Missing seed event → created.
  - Missing `time_zone` column → tests continue with info logs.
  - Invalid eventId or schedule name → graceful failure with clear messages.

### Test Case 2: Employee Views Manager‑Group Calendars (`Employee1`)

- Preconditions:
  - `login` → resolve `employeeId`.
  - `manager_list` → resolve `managerId` and group colleagues.
- Action:
  - Enumerate each colleague’s `Personal` calendar when present; list event counts.
- Verification:
  - Requires at least one displayable calendar.
  - Ensures non‑group employees aren’t visible via `canViewEmployeeCalendar` policy.
- Edge cases covered:
  - No colleagues → FAIL with explicit message.
  - Missing schedules or empty calendars → still valid as long as at least one is displayable.

### Test Case 3: Administrator Manages System Calendars (`Administrator2` → target `AnyUser4`)

- Preconditions:
  - `login` → resolve `adminId`.
  - `calendar_info` → ensure target’s `Personal` schedule exists.
  - `users.time_zone` (optional) → update and verify when present.
- Actions:
  - `createEvent` → inserts into `event_list`, links via `calendar`.
  - `updateEvent` → updates name/time/location.
  - `deleteEventById` → removes both link and event rows.
- Verification:
  - Post‑delete `eventExists == false`.
- Edge cases covered:
  - Missing `time_zone` → proceed with calendar ops.
  - Event linkage integrity ensured via `calendar(cal_id, event_id)`.

## 5. Setup Instructions and Dependencies

### Prerequisites

- Java 8+ (JDK) installed on Windows
- MySQL Server accessible (Groups DB configured)
- JDBC driver: `lib/mysql-connector-j-9.4.0.jar`
- Project jars: `lib/junit-4.13.2.jar`, `lib/hamcrest-core-1.3.jar` (not used by manual runner but present)

### Database

- Ensure the Groups DB matches the ERD and SQL files provided in `sql/`.
- Optional/allowed schema change for time zones:
  - `ALTER TABLE users ADD COLUMN time_zone VARCHAR(50) DEFAULT 'UTC';`
- Seed/fixtures: run `sql/test_seed_data.sql` to populate essential data and add `time_zone` if desired.

### Build and Run

From the `BusinessSchedule` directory:

```bash
javac -cp ".;lib/*" "src/ConnectionUtility.java" "src/AccessControlAndAdminTests.java"
java -cp ".;lib/*;src" AccessControlAndAdminTests
```

## 6. Usage Examples and Expected Behaviors

### Running the Manual Tests

- The runner prints preconditions, actions, verifications, and final `PASS`/`FAIL` for each case:

Example condensed output:

```
=== Test Case 1: User edits their own calendar event ===
Given: User 'AnyUser4' is logged in
Preconditions: ✓ userId found => 4
Preconditions: ✓ time_zone => America/New_York
Preconditions: ✓ Schedule 'Personal' exists
Setup: ✓ Seed event already present => 900
When: Attempting to modify event => 900
Verification: ✓ DB shows updated name/time
Verification: ✓ Calendar view includes updated event
Result: PASS

=== Test Case 2: Employee views colleague's calendars (same manager group) ===
Given: Employee 'Employee1' is logged in...
Preconditions: ✓ Manager group colleagues => [101, 102, 103]
Calendar for user=101, schedule='Personal', eventsCount=0
...
Then: ✓ Calendars displayed for manager group colleagues
Verification: ✓ Only manager-group calendars considered visible
Result: PASS

=== Test Case 3: Administrator manages system calendars ===
Preconditions: ✓ Target user and schedule exist
Preconditions: ✓ Admin set time_zone from America/New_York to America/Los_Angeles
Step: ✓ Created event => 901
Step: ✓ Edited event time/name => 901
Step: ✓ Deleted event => 901
Then: ✓ Event not found after delete
Result: PASS
```

### Interpreting Results

- A test `PASS` indicates all SQL operations, Java helpers, and functional constraints matched expectations.
- If the `users.time_zone` column is not present, tests log informational messages and continue; calendar operations remain fully validated.

### Common Troubleshooting

- `SQLSyntaxErrorException: Unknown column 'time_zone'`: run the allowed migration (`ALTER TABLE users ADD COLUMN time_zone ...`) and re-run.
- Connection failures: verify DB credentials in `ConnectionUtility.java` and driver jar on classpath.
- Empty calendars: seed data may not contain events; Test Case 1 auto-creates a seed event when needed.

---

## File Locations

- Java: `src/AccessControlAndAdminTests.java`
- Docs (this file): `documentation/AccessControlAndAdminTests.md`
- SQL Assets: `sql/test_seed_data.sql`

## Compliance With Constraints

- Single database (“Groups”) used throughout via `ConnectionUtility`.
- Strict adherence to existing ERD and SQL (no renames or new tables/columns beyond the permitted `users.time_zone`).
- Function names/signatures kept intact; only internal logic aligned to schema.
