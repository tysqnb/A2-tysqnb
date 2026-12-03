Video plan - PROG2004 Assessment 2
Zihao Wang (25259382)

Five minutes, one take is fine. The marking wants two things: each of the four
OOP pillars pointed at in the code, and the collections named with a reason.
Talk while the code is on screen; do not read Javadoc out loud.

Setup before recording
- Open AssignmentTwo.java, then Attraction.java, Ride.java, Park.java,
  ParkStorage.java, AttractionRunner.java as tabs, in that order.
- Close the console panels you do not need. Font at 16pt or more, no zooming
  during the take.
- Have docs/sample-output.txt open in a second window for Part 7.

Timing

0:00  What it is
      "A theme park backbone. Staff run attractions, visitors queue, and the
      park can be saved and reloaded. main is one scripted day, in eight
      parts." Point at the eight calls at the top of main.

0:30  Encapsulation and abstraction, one breath each
      Person: every field private and final, all checking in the constructor,
      getters only, so an object cannot be edited into an invalid state. Show
      checkId.
      Attraction is abstract: no generic attraction, the subclasses must
      answer checkReadiness and describeServing. Show the final runCycle and
      say why it is final: the line-to-history move must not be reimplemented.

1:15  Inheritance
      Ride and Show extend Attraction and get the queue, history, operator,
      seat limit and cycle count for free. Open Ride.java and point at the two
      overrides only, then say the rest came from the parent.

1:45  Polymorphism
      Park holds Attraction, and loops call getAttractionType, historyCount and
      runCycle without caring which kind it is. Stronger example: Staff
      .performInspection(Inspectable) is called with a ride and with a toilet
      in Part 2 - different classes, no common ancestor, same call. Say why
      Inspectable is an interface rather than a superclass, and that
      InspectionRecord is the shared part without inheritance.

2:45  Collections, with the reason for each
      Queue (LinkedList) for the line: FIFO, unbounded, no indexing needed.
      List (ArrayList) for the history: duplicates are real visits, and it
      keeps serve order.
      Map (LinkedHashMap) in Park: one-step lookup by id, insertion order so
      reports and the backup file are stable.
      Set (HashSet) for distinct visitors: uniqueness is the whole point, and
      it only works because Visitor overrides equals/hashCode on the id.
      Comparator for the second history order; that is why Visitor's own
      Comparable stays on age.

3:45  Part 7 in thirty seconds
      One file, one record per line, "|" because names may contain commas.
      try-with-resources, checkError on PrintWriter, missing file returns null,
      bad line is skipped and reported. Show the damaged-file output.

4:15  Part 8 in twenty seconds
      ExecutorService with three workers, shutdown then awaitTermination, and
      an AtomicInteger for the park total because three threads add to it at
      once.

4:40  Close
      "Eight parts, one class per idea, each collection picked for its job."
      Stop. Do not pad to five minutes.

Questions to be ready for (the assessor may ask)
- Why not a set for the history? Because the same visitor attending twice is
  two visits, and a set would silently drop the second.
- Why is runCycle final? So the shared sequence cannot be half-replaced.
- Where would a new inspectable type go? Implement Inspectable; nothing else
  changes, including Staff.
- Where would a new attraction type go? Extend Attraction, implement
  checkReadiness and describeServing; Park and main do not change.
- What breaks if the park total were a plain int? Lost updates when two
  runners add at the same time.
- Where is the file closed if a read fails? try-with-resources; say it plainly.
