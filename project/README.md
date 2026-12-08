# Howard University Event Registration System

CSCI 363 · Large Scale Programming · Semester capstone, Option 2

Student Affairs staff can create, revise, close and cancel campus events. The service keeps an attendee directory, reserves and releases seats, and answers two questions: who is registered for an event, and which events is a person attending?

## Compile and run the project

The entry point for evaluation is the JUnit Jupiter suite. Each test creates an empty service and exercises its public methods. Data is held in memory for the life of that service instance.

1. Install a JDK with Java 17 or newer. Both `java -version` and `javac -version` should report version 17 or later.
2. Extract `LSP_Project.zip` into an empty directory and open a terminal there. The current directory should contain `src` and `test`. The same commands also work from the course repository root.
3. On macOS or Linux, run these commands. They download the JUnit Platform standalone runner, compile only the capstone files, and execute the project tests.

```sh
mkdir -p build/classes
JUNIT_JAR=build/junit-platform-console-standalone-1.10.2.jar
curl -fL https://repo.maven.apache.org/maven2/org/junit/platform/junit-platform-console-standalone/1.10.2/junit-platform-console-standalone-1.10.2.jar -o "$JUNIT_JAR"

javac --release 17 -cp "$JUNIT_JAR" -d build/classes \
  src/org/howard/edu/lsp/project/*.java \
  test/org/howard/edu/lsp/project/*.java

java -jar "$JUNIT_JAR" execute --class-path build/classes \
  --select-class org.howard.edu.lsp.project.EventRegistrationSystemTest \
  --fail-if-no-tests
```

A successful run reports **19 tests successful** and **0 tests failed**. To run in Eclipse, use a Java 17+ project, add `src` and `test` as source folders and add the JUnit 5 library to the build path. Select `EventRegistrationSystemTest` and choose **Run As → JUnit Test**.

## How the service behaves

| Operation | Result |
| --- | --- |
| Create or edit an event | Staff supply a unique ID and a listing. Edits must occur before the original start time, keep the revised start in the future, and leave room for every active registration. |
| Close an event | Current attendees keep their seats. The event stays on their schedules. |
| Cancel an event | The event and its active registrations become canceled together. Other events and their rosters are unaffected. |
| Register an attendee | Both IDs must exist, the event must be open, and a seat must be available. Duplicate active bookings are rejected. |
| Cancel a registration | The seat becomes available. If the attendee later registers again, the same registration ID is reactivated with a new reservation timestamp. |
| Look up a roster or schedule | Reports return immutable snapshots of active registrations. Unknown identifiers raise an `EventSystemException`. |

`EventRegistrationSystem` coordinates operations across the three record types. `EventDetails` groups the editable listing fields so staff can submit a complete revision in one call. Instants give both event times and reservation timestamps an unambiguous meaning. A clock supplied to the service makes start-time boundaries reproducible in tests.

Staff-only methods take a role from a trusted caller. The cloud proposal describes how a web layer would establish that role. The course implementation runs entirely in one Java process and requires no AWS account.

## Deliverables

- `src/org/howard/edu/lsp/project/` — Java application source.
- `test/org/howard/edu/lsp/project/` — JUnit 5 tests.
- `project/LSP_Project.zip` — official grading copy containing only those two source trees.
- `project/CloudArchitecture.pdf` — proposed AWS deployment and architecture diagram.
