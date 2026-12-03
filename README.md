# A2-25259382

PROG2004 Object Oriented Programming, Assessment 2.

Zihao Wang (王子豪), student number 25259382.

The backbone of a theme park attraction and visitor management system: staff
operate attractions, visitors queue for them, attractions serve them in cycles,
and the whole day can be saved to a file and loaded back. Java only, and no
interface: there is no menu and no real user, so `AssignmentTwo.main` stands in
for the park and prints what it does. The console output is the only window
into the system, so every method that changes something logs it.

`docs/sample-output.txt` is one complete run, start to finish.

## Layout

Everything lives in `src/` in the default package.

| File | What it does |
| --- | --- |
| `AssignmentTwo.java` | `main`, the scripted demonstration for Parts 1 to 8 |
| `Person.java` | Abstract base: numeric ID, name, age, all validated once |
| `Visitor.java` | A person with a ticket; `Comparable` on age; `equals` on ID |
| `Staff.java` | A person with a job title; `performInspection` for anything inspectable |
| `Attraction.java` | Abstract base: ID, name, waiting line, history, operator, `runCycle` |
| `Ride.java` | A ride: runs only when somebody is waiting; can be inspected |
| `Show.java` | A show: performs whether or not anyone is waiting |
| `Inspectable.java` | The contract shared by a ride and a toilet |
| `InspectionRecord.java` | Closed-while-inspecting bookkeeping, shared by both |
| `Toilet.java` | A facility, not an attraction, that is still inspected |
| `VisitorNameComparator.java` | Second ordering: name, then age |
| `Park.java` | All attractions by ID, seats served, distinct visitors, park total |
| `ParkStorage.java` | Save the park to a text file and load it back |
| `AttractionRunner.java` | One attraction's cycles, run on a worker thread |

## Running it

```bash
javac -d bin src/*.java
java -cp bin AssignmentTwo
```

Or import the folder into Eclipse: `.project` and `.classpath` are included and
the compiler level is JavaSE-21. The program writes `data/park-backup.txt` when
Part 7 runs, so it needs to be started from the project folder; it creates the
folder if it is not there.

## Design notes

**Shared attraction machinery.** `Attraction` holds everything a ride and a
show have in common and is abstract, so a "generic attraction" cannot be
created. `runCycle()` is `final`: taking visitors off the front of a queue,
putting them in the history and counting the cycle is the same every time, and
a subclass that overrode it could forget half of it. The two things that really
differ are left abstract — `checkReadiness()` (why it may not run) and
`describeServing()` (dispatching or admitting).

**Inspection.** A ride must be inspected and a toilet must be inspected, but a
toilet is not an attraction and shares no ancestor with a ride, so inspection
is an interface rather than a superclass. The state that goes with it — closed
while the inspection is under way, with the last result kept — lives in
`InspectionRecord`, which both classes hold and delegate to. `Staff
.performInspection(Inspectable)` therefore works on a ride and on a toilet
without knowing what either of them is. A show does not implement the
interface at all.

**Collections.** Each one is chosen for the job, not by habit:

| Where | Collection | Why |
| --- | --- | --- |
| Waiting line | `Queue` (`LinkedList`) | first in, first out, no fixed size, nothing needs indexing |
| Visit history | `List` (`ArrayList`) | the same visitor may be served twice, so duplicates must survive; ordering by two keys |
| Ordering by name | `Comparator` | a second order that must not disturb the age order built into `Visitor` |
| Attractions by ID | `Map` (`LinkedHashMap`) | one-step lookup by identifier; insertion order kept so reports and the backup are stable |
| Distinct visitors | `Set` (`HashSet`) | the park wants each person once, however many attractions they went to |

**Identity.** A visitor is the same person when the ID matches, so `Visitor`
overrides `equals` and `hashCode` on the ID. Without that, `contains` on a
history and the `HashSet` behind the distinct count would compare references
and count the same person twice.

**Storage.** One file, one record per line, values separated by `|` rather than
a comma because names and venues are free text. `try`-with-resources closes the
file on every path; `PrintWriter` hides write errors, so `checkError()` is
asked. A missing file is reported and returns `null`; a bad line is reported
and skipped, and the rest of the park is restored.

**Concurrency.** `ExecutorService` runs one `AttractionRunner` per attraction,
so the cycles overlap instead of queueing; `shutdown()` then
`awaitTermination()` is how the main thread waits for all of them. The park-wide
total is an `AtomicInteger` because three threads add to it at once.

## What each part of `main` demonstrates

| Part | Method | What it shows |
| --- | --- | --- |
| 1 | `partOnePeople` | staff and visitors printed in full; visitors sorted by age |
| 2 | `partTwoAttractions` | ride, show and toilet; operator assigned and removed; ride and toilet inspected |
| 3 | `partThreeWaitingLine` | line joined, displayed, served first-in-first-out, emptied |
| 4 | `partFourHistory` | visits recorded, a visitor found, count, history in both orders |
| 5 | `partFiveOperatingAnAttraction` | cycles run; ride refuses with no operator, empty line or closed for inspection; show performs to an empty house |
| 6 | `partSixManagingThePark` | attractions registered, one found by ID, seats per attraction, distinct visitors |
| 7 | `partSevenBackupAndRestore` | save, load into a fresh park, compare, missing file, damaged file |
| 8 | `partEightRunningThePark` | three attractions at once on a thread pool, one park-wide total |

## GenAI declaration

See `docs/genai-declaration.txt`. The declaration is also pasted into the
assessment comments, as the brief requires.
