# A2-25259382

PROG2004 Object Oriented Programming, Assessment 2.

Zihao Wang (王子豪), student number 25259382.

Unit assessor: Jing Sun.

A theme park backbone. Staff run attractions, visitors queue for them, the
attractions serve visitors in cycles, and the whole day can be written to a file
and loaded back. Java only, and there is no interface: no menu, no login, so
`AssignmentTwo.main` plays the part of the park and prints what it does. The
console is the only view into the system, so anything that changes state writes
a line about it.

`docs/sample-output.txt` is one complete run, start to finish.

## What is where

Everything is in `src/`, default package.

| File | What it does |
| --- | --- |
| `AssignmentTwo.java` | `main`, the scripted demonstration for Parts 1 to 8 |
| `Person.java` | Abstract base: ID, name, age, all checked once in the constructor |
| `Visitor.java` | Person with a ticket; `Comparable` by age; `equals` on the ID |
| `Staff.java` | Person with a job title; `performInspection` for anything inspectable |
| `Attraction.java` | Abstract base: ID, name, line, history, operator, `runCycle` |
| `Ride.java` | Runs only when somebody is waiting; can be inspected |
| `Show.java` | Performs whether or not anybody is waiting |
| `Inspectable.java` | What a ride and a toilet have in common |
| `InspectionRecord.java` | Closed-while-checking state, shared by those two |
| `Toilet.java` | Not an attraction, still inspected |
| `VisitorNameComparator.java` | Second order for the history: name, then age |
| `Park.java` | Attractions by ID, seats served, distinct visitors, park total |
| `ParkStorage.java` | Save the park to a text file, load it back |
| `AttractionRunner.java` | One attraction's cycles, on a worker thread |

## Running it

```bash
javac -d bin src/*.java
java -cp bin AssignmentTwo
```

Or import the folder into Eclipse. `.project` and `.classpath` are there and the
compiler level is JavaSE-21. Part 7 writes `data/park-backup.txt`, so start the
program from the project folder. It makes the folder if it is missing.

## The choices behind it

**One place for the shared attraction code.** `Attraction` holds what a ride and
a show both have: ID, name, line, history, operator, seats per cycle, cycles
run. It is abstract, so nobody can make a plain attraction that is neither of
the two kinds. `runCycle()` is `final` on purpose. Taking visitors off the front
of a queue, recording them and counting the cycle is the same job every time,
and a subclass that overrode it could leave half of that out. The two things
that actually differ are left abstract: `checkReadiness()` says why it cannot
run, `describeServing()` says how to word it. Ride answers "no operator, nobody
waiting, or closed for inspection". Show answers "no operator" and nothing else,
which is why it performs to an empty house.

**Inspection does not fit in the family.** A ride needs inspecting. A toilet
needs inspecting and is not an attraction, and a show is an attraction and needs
no inspection at all. There is no sane superclass for that, so it is an
interface. The state that goes with it, closed while the check runs plus the last
result, sits in `InspectionRecord`, and Ride and Toilet each hold one instead of
copying the same four fields and the same messages. `Staff.performInspection`
takes an `Inspectable`, so Part 2 can hand it a ride and then a toilet and it
never asks which is which.

**Collections, and why each one.** The choice matters more than the syntax here.

| Where | Collection | Why that one |
| --- | --- | --- |
| Waiting line | `Queue` on `LinkedList` | first in, first out, no size limit, nothing to index into |
| Visit history | `List` on `ArrayList` | a repeat visit is a real second entry, so duplicates have to stay |
| Second order | `Comparator` | a class can only have one natural order, and that one is age |
| Attractions by ID | `LinkedHashMap` | one-step lookup, and registration order kept for reports and the file |
| Distinct visitors | `HashSet` | the park wants each person once; the set does the removing |

The distinct count only works because `Visitor` has `equals` and `hashCode` on
the ID. Without them a `HashSet` compares references, and the same person at two
attractions counts twice.

**The backup file.** One file, one record per line, values split on `|`. Not a
comma: attraction names and venues are typed by hand and could contain one. Every
line starts with what kind of record it is, so the park, its operators, the
waiting visitors and the served visitors all fit in one file, which is also one
thing to open and one to report on. The lines are read into a list first, so the
park can be built with its saved name, and a line that makes no sense is reported
and skipped instead of throwing the rest of the park away. A missing file comes
back as `null`.

Two details in that class. Everything is in try-with-resources, so the file
closes on the way out whether it worked or not. And `PrintWriter` swallows write
errors instead of throwing them, so `checkError()` has to be asked at the end.

**Running attractions at once.** `ExecutorService` with three workers, one
`AttractionRunner` per attraction, then `shutdown()` and `awaitTermination()` so
main does not read the total before the work is done. The park-wide total is an
`AtomicInteger`. Three threads add to it at the same moment, and
`total = total + seats` on a plain field is three steps that another thread can
walk into the middle of.

## What each part of main shows

| Part | Method | What happens |
| --- | --- | --- |
| 1 | `partOnePeople` | staff and visitors printed in full, visitors sorted by age |
| 2 | `partTwoAttractions` | ride, show, toilet; operator added and removed; ride and toilet inspected |
| 3 | `partThreeWaitingLine` | line joined, printed, served first-in-first-out, then emptied |
| 4 | `partFourHistory` | visits recorded, one visitor looked for, count, both orders |
| 5 | `partFiveOperatingAnAttraction` | cycles run; ride refuses three ways; show plays to an empty house |
| 6 | `partSixManagingThePark` | registration, lookup by ID, seats each, distinct visitors |
| 7 | `partSevenBackupAndRestore` | save, load into a fresh park, compare, missing file, damaged file |
| 8 | `partEightRunningThePark` | three attractions at once, one shared total |

## GenAI

This assessment is GenAI Level 2. The declaration submitted in the assessment
comments, and copied in `docs/genai-declaration.txt`:

> I acknowledge that I have used Generative AI tools to complete this
> assessment in accordance with the conditions outlined in the Assessment
> Brief. I used DeepSeek Harness to research design ideas for the class
> structure, to assist my learning of the collection and concurrency classes
> covered in Modules 3–6, and to assist with debugging compile-time and
> runtime errors in my program.
