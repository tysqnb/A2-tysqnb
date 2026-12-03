Video plan - PROG2004 Assessment 2
Zihao Wang (25259382)

Five minutes. One take is fine. The marking wants two things: the four pillars
pointed at in the code, and the collections named with a reason. Talk over the
code, do not read Javadoc out loud.

Before recording
- Tabs open in this order: AssignmentTwo, Attraction, Ride, Park, ParkStorage,
  AttractionRunner.
- Font 16pt or bigger. No zooming around mid-take.
- docs/sample-output.txt open in a second window for the Part 7 bit.

0:00  What it is
      "A theme park backbone. Staff run attractions, visitors queue, the park
      can be saved and reloaded. main is one scripted day in eight parts." Point
      at the eight calls at the top of main while saying it.

0:30  Encapsulation, then abstraction
      Person: fields private and final, all the checking in the constructor,
      getters out. Nothing can be edited into a bad state afterwards. Show
      checkId while saying it.
      Attraction is abstract, so there is no generic attraction to instantiate.
      runCycle is final and I say why: pulling visitors off the line, recording
      them and counting the cycle must not be re-done in a subclass.

1:15  Inheritance
      Ride and Show extend Attraction and get the line, history, operator, seat
      limit and cycle count without writing any of it. In Ride, show only the
      two overrides and say the rest is inherited.

1:45  Polymorphism
      Park holds Attraction and loops over them calling historyCount and
      runCycle without caring which kind it is.
      Better example: Staff.performInspection(Inspectable), called with a ride
      and then with a toilet in Part 2. Unrelated classes, same call. Say why it
      is an interface and not a superclass, and that InspectionRecord is the bit
      they share without inheriting.

2:45  Collections, one reason each
      Queue on LinkedList for the line: first in first out, unbounded, no index.
      List on ArrayList for the history: duplicates are real visits, serve order
      kept.
      LinkedHashMap in Park: lookup by ID in one step, registration order kept so
      reports and the backup come out the same each run.
      HashSet for distinct visitors: uniqueness is the point, and it only works
      because equals/hashCode are on the visitor ID.
      Comparator for the second history order, which is why Visitor's own
      Comparable stays on age.

3:45  Part 7, thirty seconds
      One file, one record per line, "|" because names can have commas.
      try-with-resources, checkError on PrintWriter, missing file gives null, bad
      line skipped and reported. Show the damaged-file output.

4:15  Part 8, twenty seconds
      ExecutorService with three workers, shutdown then awaitTermination, and an
      AtomicInteger for the shared total.

4:40  Close
      "Eight parts, one class per idea, each collection picked for the job."
      Stop there. Do not stretch it to five minutes.

If they ask
- Why not a Set for the history? Same visitor twice is two visits; a set would
  quietly drop the second one.
- Why is runCycle final? So the shared sequence cannot be half replaced.
- New inspectable type? Implement Inspectable. Staff and the rest do not change.
- New attraction type? Extend Attraction and answer checkReadiness and
  describeServing. Park and main do not change.
- What breaks with a plain int total? Two runners add at once and one update
  goes missing.
- Where is the file closed if a read throws? try-with-resources. Say it straight.
