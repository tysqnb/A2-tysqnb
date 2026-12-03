import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Assessment 2 demonstration program for the PROG2004 theme park system.
 *
 * <p>There is no user interface and no real staff or visitors, so this class
 * stands in for them: it creates the park's objects and exercises their
 * behaviour, printing a running commentary to the console. The console output
 * is the only window into the system, so every method that changes something
 * logs what it did.</p>
 *
 * <p>The demonstration is divided into the eight parts of the brief, each in
 * its own method and marked with a comment, so that each part can be read (and
 * marked) on its own.</p>
 *
 * @author Zihao Wang (25259382)
 * @version 1.0
 */
public class AssignmentTwo {

    /** Full width divider used between parts. */
    private static final String DIVIDER = "=".repeat(78);

    /** Thin divider used between records within a part. */
    private static final String THIN_DIVIDER = "-".repeat(78);

    /** Where Part 7 writes its backup. */
    private static final String BACKUP_FILE = "data/park-backup.txt";

    /** The deliberately damaged file Part 7 loads to show the error handling. */
    private static final String DAMAGED_FILE = "data/damaged-backup.txt";

    /**
     * Runs the demonstration. Not used by the assignment itself, but standard
     * for a Java entry point.
     *
     * @param args command line arguments, ignored
     */
    public static void main(String[] args) {
        partOnePeople();
        partTwoAttractions();
        partThreeWaitingLine();
        partFourHistory();
        partFiveOperatingAnAttraction();
        partSixManagingThePark();
        partSevenBackupAndRestore();
        partEightRunningThePark();

        System.out.println();
        System.out.println(DIVIDER);
        System.out.println("END OF DEMONSTRATION");
        System.out.println(DIVIDER);
    }

    // ------------------------------------------------------------------
    // Part 1: modelling the park's people
    // ------------------------------------------------------------------

    /**
     * Creates staff and visitors, prints all of their details, and shows that
     * visitors can be ordered by age.
     *
     * <p>Every object is built only through its constructor, and is then read
     * through getters: there is no setter anywhere, so the demonstration
     * cannot put an object into an invalid state even if it tried.</p>
     */
    private static void partOnePeople() {
        printHeading("PART 1 - THE PARK'S PEOPLE");

        // One of each kind of staff role the park needs today. The two-argument
        // style constructor is used for the attendant, who has no specialism.
        Staff operator = new Staff("311", "Nadia Rahman", 29, "Ride Operator");
        Staff inspector = new Staff("312", "Tom Whitfield", 41, "Safety Inspector");
        Staff attendant = new Staff("313", "Priya Nair", 22);

        // Visitors, including two of the same age so that the tie-break in
        // compareTo is visible in the ordered output below.
        Visitor visitorOne = new Visitor("4001", "Chloe Adams", 24);
        Visitor visitorTwo = new Visitor("4002", "Marcus Bell", 31, "Season Pass");
        Visitor visitorThree = new Visitor("4003", "Aisha Khan", 24, "Family Pass");
        Visitor visitorFour = new Visitor("4004", "Diego Ortiz", 17);
        Visitor visitorFive = new Visitor("4005", "Yuki Tanaka", 42, "Season Pass");

        System.out.println("Staff on duty:");
        System.out.println("  " + operator);
        System.out.println("  " + inspector);
        System.out.println("  " + attendant);

        System.out.println();
        System.out.println("Visitors admitted:");
        System.out.println("  " + visitorOne);
        System.out.println("  " + visitorTwo);
        System.out.println("  " + visitorThree);
        System.out.println("  " + visitorFour);
        System.out.println("  " + visitorFive);

        System.out.println();
        System.out.println("Visitors ordered by age (youngest first):");

        // Collections.sort works because Visitor implements Comparable and
        // says what "in order" means for a visitor. Sorting a copy keeps the
        // original list in admission order.
        List<Visitor> admitted = new ArrayList<>();
        admitted.add(visitorOne);
        admitted.add(visitorTwo);
        admitted.add(visitorThree);
        admitted.add(visitorFour);
        admitted.add(visitorFive);
        Collections.sort(admitted);

        for (Visitor visitor : admitted) {
            System.out.println("  " + visitor.getName()
                    + " (age " + visitor.getAge() + ")");
        }

        System.out.println();
        System.out.println("Two visitor objects for the same person compare equal: "
                + new Visitor("4001", "Chloe Adams", 24).equals(visitorOne));
    }

    // ------------------------------------------------------------------
    // Part 2: modelling the park's attractions
    // ------------------------------------------------------------------

    /**
     * Creates rides, a show and a toilet, assigns and removes an operator, and
     * has a member of staff inspect a ride and a toilet, showing that each is
     * closed while the inspection is under way and reopened afterwards.
     */
    private static void partTwoAttractions() {
        printHeading("PART 2 - ATTRACTIONS, OPERATORS AND INSPECTIONS");

        Ride thunderRun = new Ride("R101", "Thunder Run", 4, "Roller coaster", 120);
        Ride riverCarousel = new Ride("R102", "River Carousel", 6, "Carousel", 90);
        Show skyCircus = new Show("S201", "Sky Circus", 20, 45, "Big Top");
        Toilet northGate = new Toilet("F301", "North Gate");

        Staff operator = new Staff("311", "Nadia Rahman", 29, "Ride Operator");
        Staff inspector = new Staff("312", "Tom Whitfield", 41, "Safety Inspector");

        System.out.println("Attractions set up for today:");

        // Everything is held through the abstract Attraction type, so this
        // loop does not care which of them is a ride and which is a show.
        Attraction[] attractions = {thunderRun, riverCarousel, skyCircus};
        for (Attraction attraction : attractions) {
            System.out.println("  " + attraction);
        }
        System.out.println("  " + northGate);

        System.out.println();
        System.out.println("Operators:");
        thunderRun.assignOperator(operator);
        skyCircus.assignOperator(operator);
        thunderRun.removeOperator();
        thunderRun.assignOperator(operator);
        printThinDivider();

        System.out.println("Inspections:");
        inspector.performInspection(thunderRun);
        printThinDivider();

        // A toilet is not an attraction and shares no ancestor with a ride,
        // yet the same staff method inspects it: the parameter type is
        // Inspectable, not Attraction.
        inspector.performInspection(northGate,
                "passed, with a note about the soap dispensers");
        printThinDivider();

        System.out.println("A show has nothing mechanical to inspect, so Show does not");
        System.out.println("implement Inspectable and there is no inspection to call.");
        printThinDivider();

        System.out.println("State after the inspections:");
        System.out.println("  " + thunderRun);
        System.out.println("  " + northGate);
    }

    // ------------------------------------------------------------------
    // Part 3: the waiting line
    // ------------------------------------------------------------------

    /**
     * Adds several visitors to a ride's waiting line, prints the line, removes
     * the visitor who should be served next and prints the line again. It also
     * shows what happens when somebody asks to be served from an empty line.
     */
    private static void partThreeWaitingLine() {
        printHeading("PART 3 - THE WAITING LINE");

        Ride thunderRun = new Ride("R101", "Thunder Run", 3, "Roller coaster", 120);

        // Visitors are added in this order, and the order has to be preserved:
        // the first to join is the first to be served.
        Visitor chloe = new Visitor("4001", "Chloe Adams", 24);
        Visitor marcus = new Visitor("4002", "Marcus Bell", 31, "Season Pass");
        Visitor aisha = new Visitor("4003", "Aisha Khan", 24, "Family Pass");
        Visitor diego = new Visitor("4004", "Diego Ortiz", 17);

        System.out.println("Four visitors join the line for " + thunderRun.getName() + ":");
        thunderRun.addVisitorToLine(chloe);
        thunderRun.addVisitorToLine(marcus);
        thunderRun.addVisitorToLine(aisha);
        thunderRun.addVisitorToLine(diego);

        System.out.println();
        thunderRun.displayWaitingLine();
        printThinDivider();

        System.out.println("The queue decides who is served next, not the park:");
        Visitor next = thunderRun.removeNextVisitor();
        System.out.println("  served next: " + next.getName());
        printThinDivider();

        thunderRun.displayWaitingLine();
        printThinDivider();

        // Emptying the line must be handled, not crash. The ride has a limit
        // of three per cycle, so two more calls empty it and the third finds
        // nothing to serve.
        System.out.println("Emptying the rest of the line:");
        thunderRun.removeNextVisitor();
        thunderRun.removeNextVisitor();
        thunderRun.removeNextVisitor();
        printThinDivider();

        thunderRun.displayWaitingLine();
    }

    // ------------------------------------------------------------------
    // Part 4: the visit history
    // ------------------------------------------------------------------

    /**
     * Records several visitors in a show's history, including one who is
     * served twice, checks whether a given visitor appears, reports the count,
     * and displays the history in the two required orders.
     */
    private static void partFourHistory() {
        printHeading("PART 4 - THE VISIT HISTORY");

        Show skyCircus = new Show("S201", "Sky Circus", 20, 45, "Big Top");

        Visitor aisha = new Visitor("4003", "Aisha Khan", 24, "Family Pass");
        Visitor chloe = new Visitor("4001", "Chloe Adams", 24);
        Visitor marcus = new Visitor("4002", "Marcus Bell", 31, "Season Pass");
        Visitor yuki = new Visitor("4005", "Yuki Tanaka", 42, "Season Pass");

        // A second Chloe Adams: same name, different person, different age.
        // She is the reason the name order needs a second key.
        Visitor chloeSenior = new Visitor("4007", "Chloe Adams", 52);

        System.out.println("Recording who Sky Circus has served:");
        skyCircus.recordVisit(aisha);
        skyCircus.recordVisit(marcus);
        skyCircus.recordVisit(chloe);
        skyCircus.recordVisit(yuki);
        skyCircus.recordVisit(chloeSenior);
        // Aisha comes back for the second performance. The history is a list,
        // not a set, so the second visit is a second entry.
        skyCircus.recordVisit(aisha);

        System.out.println();
        System.out.println("Has Marcus been served?");
        skyCircus.hasVisited(marcus);

        Visitor stranger = new Visitor("4099", "Nobody In Particular", 30);
        System.out.println();
        System.out.println("Has a visitor who never came been served?");
        skyCircus.hasVisited(stranger);

        System.out.println();
        System.out.println("Number of visits recorded: " + skyCircus.getHistoryCount());
        printThinDivider();

        skyCircus.displayHistory();
        printThinDivider();

        skyCircus.displayHistoryByAge();
        printThinDivider();

        skyCircus.displayHistoryByNameThenAge();
    }

    // ------------------------------------------------------------------
    // Part 5: operating an attraction
    // ------------------------------------------------------------------

    /**
     * Sets up a ride and a show, runs cycles on both, and shows the cases where
     * each refuses: a ride with no operator, with nobody waiting, and closed for
     * inspection, and a show with no operator. It also shows a show performing
     * to an empty house and still counting the cycle.
     */
    private static void partFiveOperatingAnAttraction() {
        printHeading("PART 5 - OPERATING AN ATTRACTION");

        Ride thunderRun = new Ride("R101", "Thunder Run", 3, "Roller coaster", 120);
        Show skyCircus = new Show("S201", "Sky Circus", 4, 45, "Big Top");
        Staff nadia = new Staff("311", "Nadia Rahman", 29, "Ride Operator");
        Staff tom = new Staff("312", "Tom Whitfield", 41, "Show Manager");
        Staff inspector = new Staff("314", "Ines Duarte", 36, "Safety Inspector");

        System.out.println("State before any cycles run:");
        System.out.println("  " + thunderRun);
        System.out.println("  " + skyCircus);
        printThinDivider();

        System.out.println("A ride with no operator:");
        thunderRun.runCycle();
        thunderRun.assignOperator(nadia);
        System.out.println("A ride whose operator has just arrived, but nobody is waiting:");
        thunderRun.runCycle();
        printThinDivider();

        System.out.println("Five visitors join the line; the ride takes three per cycle:");
        thunderRun.addVisitorToLine(new Visitor("4001", "Chloe Adams", 24));
        thunderRun.addVisitorToLine(new Visitor("4002", "Marcus Bell", 31, "Season Pass"));
        thunderRun.addVisitorToLine(new Visitor("4003", "Aisha Khan", 24, "Family Pass"));
        thunderRun.addVisitorToLine(new Visitor("4004", "Diego Ortiz", 17));
        thunderRun.addVisitorToLine(new Visitor("4005", "Yuki Tanaka", 42, "Season Pass"));
        thunderRun.displayWaitingLine();
        printThinDivider();

        thunderRun.runCycle();
        thunderRun.runCycle();
        System.out.println("A third cycle is asked for, but the line is empty:");
        thunderRun.runCycle();
        printThinDivider();

        System.out.println("After the cycles:");
        thunderRun.displayWaitingLine();
        thunderRun.displayHistory();
        System.out.println("  cycles run: " + thunderRun.getCyclesRun());
        printThinDivider();

        System.out.println("A visitor joins, then the ride is closed for a safety check:");
        thunderRun.addVisitorToLine(new Visitor("4010", "Ravi Patel", 35));
        thunderRun.beginInspection();
        thunderRun.runCycle();
        thunderRun.recordInspection("failed: brake sensor on car 2");
        thunderRun.endInspection();
        System.out.println("The ride is reopened, so the cycle can run:");
        thunderRun.runCycle();
        System.out.println("  cycles run: " + thunderRun.getCyclesRun());
        printThinDivider();

        System.out.println("The show follows a different rule:");
        skyCircus.runCycle();
        skyCircus.assignOperator(tom);
        System.out.println("The house is empty, but the performance goes ahead:");
        skyCircus.runCycle();
        printThinDivider();

        System.out.println("Six visitors queue for the show, which admits four per performance:");
        skyCircus.addVisitorToLine(new Visitor("4002", "Marcus Bell", 31, "Season Pass"));
        skyCircus.addVisitorToLine(new Visitor("4003", "Aisha Khan", 24, "Family Pass"));
        skyCircus.addVisitorToLine(new Visitor("4005", "Yuki Tanaka", 42, "Season Pass"));
        skyCircus.addVisitorToLine(new Visitor("4011", "Elena Rossi", 38));
        skyCircus.addVisitorToLine(new Visitor("4012", "Sam Okafor", 9));
        skyCircus.addVisitorToLine(new Visitor("4013", "Grace Lim", 27));
        skyCircus.runCycle();
        skyCircus.runCycle();
        printThinDivider();

        skyCircus.displayHistory();
        System.out.println("  cycles run: " + skyCircus.getCyclesRun());
        System.out.println("  still waiting: " + skyCircus.getWaitingCount());
        printThinDivider();

        System.out.println("End of shift, so the ride gets its safety check:");
        inspector.performInspection(thunderRun, "passed, back in service tomorrow");
    }

    // ------------------------------------------------------------------
    // Part 6: managing the park
    // ------------------------------------------------------------------

    /**
     * Builds a park with three attractions, registers them, looks one up by its
     * identifier, reports the seats each one has served, and reports the number
     * of distinct visitors the park admitted. The same visitors go to more than
     * one attraction, so the two totals differ.
     */
    private static void partSixManagingThePark() {
        printHeading("PART 6 - MANAGING THE PARK");

        Park park = new Park("Wonderland Gardens");
        Ride thunderRun = new Ride("R101", "Thunder Run", 3, "Roller coaster", 120);
        Ride riverCarousel = new Ride("R102", "River Carousel", 6, "Carousel", 90);
        Show skyCircus = new Show("S201", "Sky Circus", 10, 45, "Big Top");

        Staff nadia = new Staff("311", "Nadia Rahman", 29, "Ride Operator");
        Staff tom = new Staff("312", "Tom Whitfield", 41, "Show Manager");

        System.out.println("Registering the park's attractions:");
        park.register(thunderRun);
        park.register(riverCarousel);
        park.register(skyCircus);

        // The same identifier twice would make the lookup ambiguous, so the
        // park refuses the second one instead of quietly replacing the first.
        System.out.println("Registering the same ride a second time:");
        park.register(thunderRun);
        printThinDivider();

        System.out.println("Looking an attraction up by its identifier:");
        Attraction found = park.findById("S201");
        System.out.println("  found: " + found);
        park.findById("R999");
        printThinDivider();

        // The same four people, spread across the three attractions. Chloe and
        // Aisha each go to two of them, so the park admitted fewer different
        // people than it served seats.
        Visitor chloe = new Visitor("4001", "Chloe Adams", 24);
        Visitor aisha = new Visitor("4003", "Aisha Khan", 24, "Family Pass");
        Visitor marcus = new Visitor("4002", "Marcus Bell", 31, "Season Pass");
        Visitor yuki = new Visitor("4005", "Yuki Tanaka", 42, "Season Pass");

        thunderRun.assignOperator(nadia);
        thunderRun.addVisitorToLine(chloe);
        thunderRun.addVisitorToLine(aisha);
        thunderRun.addVisitorToLine(marcus);
        thunderRun.runCycle();

        riverCarousel.assignOperator(nadia);
        riverCarousel.addVisitorToLine(aisha);
        riverCarousel.addVisitorToLine(chloe);
        riverCarousel.addVisitorToLine(yuki);
        riverCarousel.runCycle();

        skyCircus.assignOperator(tom);
        skyCircus.addVisitorToLine(chloe);
        skyCircus.addVisitorToLine(yuki);
        skyCircus.runCycle();
        printThinDivider();

        System.out.println("Seats served, attraction by attraction:");
        for (Attraction attraction : park.getAttractions()) {
            System.out.println("  " + attraction.getAttractionId() + " "
                    + attraction.getName() + ": " + attraction.getHistoryCount()
                    + " seat(s)");
        }
        System.out.println();
        System.out.println("Seats served at R101 by a single lookup: "
                + park.seatsServed("R101"));

        int totalSeats = 0;
        for (Attraction attraction : park.getAttractions()) {
            totalSeats += attraction.getHistoryCount();
        }
        System.out.println("Seats served across the park: " + totalSeats);
        System.out.println("Distinct visitors the park admitted: "
                + park.countDistinctVisitors());
        System.out.println("  (Chloe and Aisha each went to two attractions, so the");
        System.out.println("   number of people is smaller than the number of seats)");
        printThinDivider();

        park.displaySummary();
        System.out.println();
        System.out.println("By the way: " + park.size() + " attractions are registered.");
    }

    // ------------------------------------------------------------------
    // Part 7: backing up and restoring the park
    // ------------------------------------------------------------------

    /**
     * Builds a park with two attractions, some visitors waiting and some
     * already served, saves it, loads it into a fresh park and compares the
     * two. It then tries a file that does not exist and a damaged file, to show
     * that neither crashes the program.
     */
    private static void partSevenBackupAndRestore() {
        printHeading("PART 7 - BACKING UP AND RESTORING THE PARK");

        Park park = new Park("Wonderland Gardens");
        Ride thunderRun = new Ride("R101", "Thunder Run", 3, "Roller coaster", 120);
        Show skyCircus = new Show("S201", "Sky Circus", 10, 45, "Big Top");
        Staff nadia = new Staff("311", "Nadia Rahman", 29, "Ride Operator");
        Staff tom = new Staff("312", "Tom Whitfield", 41, "Show Manager");

        park.register(thunderRun);
        park.register(skyCircus);
        thunderRun.assignOperator(nadia);
        skyCircus.assignOperator(tom);

        // Five visitors ride, so the ride has served five and its line is
        // empty, then two more join and are left waiting for the backup.
        thunderRun.addVisitorToLine(new Visitor("4001", "Chloe Adams", 24));
        thunderRun.addVisitorToLine(new Visitor("4002", "Marcus Bell", 31, "Season Pass"));
        thunderRun.addVisitorToLine(new Visitor("4003", "Aisha Khan", 24, "Family Pass"));
        thunderRun.addVisitorToLine(new Visitor("4004", "Diego Ortiz", 17));
        thunderRun.addVisitorToLine(new Visitor("4005", "Yuki Tanaka", 42, "Season Pass"));
        thunderRun.runCycle();
        thunderRun.runCycle();
        thunderRun.addVisitorToLine(new Visitor("4006", "Elena Rossi", 38));
        thunderRun.addVisitorToLine(new Visitor("4007", "Sam Okafor", 9));

        skyCircus.addVisitorToLine(new Visitor("4002", "Marcus Bell", 31, "Season Pass"));
        skyCircus.addVisitorToLine(new Visitor("4003", "Aisha Khan", 24, "Family Pass"));
        skyCircus.addVisitorToLine(new Visitor("4010", "Grace Lim", 27));
        skyCircus.runCycle();
        skyCircus.addVisitorToLine(new Visitor("4011", "Ravi Patel", 35));

        System.out.println("The park before the backup:");
        park.displaySummary();
        System.out.println();
        System.out.println("  " + thunderRun);
        System.out.println("  " + skyCircus);
        printThinDivider();

        System.out.println("Saving the park to " + BACKUP_FILE + ":");
        if (!ParkStorage.save(park, BACKUP_FILE)) {
            System.out.println("  without a backup there is nothing to demonstrate, "
                    + "so this part stops here");
            return;
        }
        printThinDivider();

        System.out.println("Loading that file into a fresh park:");
        Park restored = ParkStorage.load(BACKUP_FILE);
        printThinDivider();

        System.out.println("Comparing the two parks:");
        if (restored == null) {
            System.out.println("  nothing was restored");
        } else {
            compareParks(park, restored);
        }
        printThinDivider();

        System.out.println("Restoring from a file that is not there:");
        Park missing = ParkStorage.load("data/no-such-backup.txt");
        System.out.println("  the load returned " + missing + ", and the program carried on");
        printThinDivider();

        System.out.println("Restoring from a damaged file:");
        writeDamagedBackup(DAMAGED_FILE);
        Park damaged = ParkStorage.load(DAMAGED_FILE);
        if (damaged != null) {
            System.out.println();
            damaged.displaySummary();
            System.out.println("  the two readable visits survived, the bad lines did not stop the load");
        }
    }

    // ------------------------------------------------------------------
    // Part 8: running the park
    // ------------------------------------------------------------------

    /**
     * Runs three attractions at the same time on a pool of worker threads,
     * waits for all of them to finish, and then reports the single park-wide
     * total of visitors served.
     */
    private static void partEightRunningThePark() {
        printHeading("PART 8 - RUNNING THE PARK CONCURRENTLY");

        Park park = new Park("Wonderland Gardens");
        Ride thunderRun = new Ride("R101", "Thunder Run", 2, "Roller coaster", 120);
        Ride riverCarousel = new Ride("R102", "River Carousel", 3, "Carousel", 90);
        Show skyCircus = new Show("S201", "Sky Circus", 10, 45, "Big Top");

        park.register(thunderRun);
        park.register(riverCarousel);
        park.register(skyCircus);

        thunderRun.assignOperator(new Staff("311", "Nadia Rahman", 29, "Ride Operator"));
        riverCarousel.assignOperator(new Staff("313", "Priya Nair", 22));
        skyCircus.assignOperator(new Staff("312", "Tom Whitfield", 41, "Show Manager"));

        // Enough visitors in each line for the cycles to have something to do.
        for (int i = 0; i < 8; i++) {
            thunderRun.addVisitorToLine(traveller(4100 + i));
        }
        for (int i = 0; i < 6; i++) {
            riverCarousel.addVisitorToLine(traveller(4200 + i));
        }
        for (int i = 0; i < 5; i++) {
            skyCircus.addVisitorToLine(traveller(4300 + i));
        }

        System.out.println("Before the concurrent run:");
        for (Attraction attraction : park.getAttractions()) {
            System.out.println("  " + attraction.getAttractionId() + " "
                    + attraction.getName() + ": " + attraction.getWaitingCount()
                    + " waiting, " + attraction.getHistoryCount() + " served");
        }
        printThinDivider();

        int rideCycles = 4;
        int carouselCycles = 3;
        int showCycles = 3;

        // Three workers, because three attractions are being run at once. The
        // pool is given the work and is then shut down; from that moment it
        // accepts nothing new and finishes what it already has.
        ExecutorService pool = Executors.newFixedThreadPool(3);
        long startedAt = System.currentTimeMillis();
        try {
            pool.submit(new AttractionRunner(park, thunderRun, rideCycles));
            pool.submit(new AttractionRunner(park, riverCarousel, carouselCycles));
            pool.submit(new AttractionRunner(park, skyCircus, showCycles));
        } finally {
            pool.shutdown();
        }

        try {
            // The main thread has nothing else to do, so it waits here until
            // every worker has finished, rather than reading the total early.
            if (!pool.awaitTermination(30, TimeUnit.SECONDS)) {
                System.out.println("[PARK] the attractions did not all finish in time");
                pool.shutdownNow();
            }
        } catch (InterruptedException e) {
            System.out.println("[PARK] interrupted while waiting for the attractions");
            pool.shutdownNow();
            Thread.currentThread().interrupt();
        }
        long elapsedMs = System.currentTimeMillis() - startedAt;

        printThinDivider();
        System.out.println("All attractions finished after about " + elapsedMs + " ms");
        System.out.println("Park-wide total of visitors served: "
                + park.getServedAcrossPark());

        int seatsInHistories = 0;
        for (Attraction attraction : park.getAttractions()) {
            seatsInHistories += attraction.getHistoryCount();
        }
        System.out.println("The attractions' own histories add up to "
                + seatsInHistories + " seat(s)");
        System.out.println(park.getServedAcrossPark() == seatsInHistories
                ? "  the shared total agrees with the histories, so no update was lost"
                : "  the shared total does NOT agree, which is the race the "
                        + "AtomicInteger exists to prevent");
        printThinDivider();

        park.displaySummary();
        System.out.println();
        System.out.println("Every runner added to the same AtomicInteger, so the");
        System.out.println("three threads could not overwrite each other's updates.");
    }

    /**
     * Builds a visitor for the concurrency demonstration, so the queues can be
     * filled in a loop without repeating the constructor eight times.
     *
     * @param number the number used to build the visitor's identifier
     * @return a visitor with that identifier and a generated name
     */
    private static Visitor traveller(int number) {
        String[] names = {"Chloe Adams", "Marcus Bell", "Aisha Khan",
            "Diego Ortiz", "Yuki Tanaka", "Elena Rossi", "Sam Okafor",
            "Grace Lim"};
        String name = names[number % names.length];
        String ticket = number % 3 == 0 ? "Season Pass" : "Day Pass";
        return new Visitor(String.valueOf(number), name, 12 + (number % 40), ticket);
    }

    // ------------------------------------------------------------------
    // Output helpers
    // ------------------------------------------------------------------

    /**
     * Compares two parks attraction by attraction and reports what differs.
     *
     * @param original the park that was saved
     * @param restored the park that was loaded back
     */
    private static void compareParks(Park original, Park restored) {
        boolean everythingMatches = original.size() == restored.size();
        for (Attraction attraction : original.getAttractions()) {
            Attraction other = restored.getAttraction(attraction.getAttractionId());
            if (other == null) {
                System.out.println("  " + attraction.getAttractionId()
                        + " is missing after the restore");
                everythingMatches = false;
                continue;
            }
            String before = describeState(attraction);
            String after = describeState(other);
            boolean same = before.equals(after);
            System.out.println("  " + (same ? "same" : "DIFF") + "  "
                    + attraction.getAttractionId() + ": " + before);
            if (!same) {
                System.out.println("        restored: " + after);
                everythingMatches = false;
            }
        }
        System.out.println("  distinct visitors: "
                + original.countDistinctVisitors() + " before, "
                + restored.countDistinctVisitors() + " after");
        System.out.println(everythingMatches
                ? "  every attraction came back exactly as it was saved"
                : "  something did not survive the round trip");
    }

    /**
     * Describes the parts of an attraction that the backup has to preserve.
     *
     * @param attraction the attraction to describe
     * @return the operator, the waiting line, the history and the cycle count
     */
    private static String describeState(Attraction attraction) {
        Staff operator = attraction.getOperator();
        return "operator " + (operator == null ? "nobody" : operator.getName())
                + " | waiting " + attraction.getWaitingCount()
                + " [" + names(attraction.getWaitingVisitors()) + "]"
                + " | history " + attraction.getHistoryCount()
                + " [" + names(attraction.getHistory()) + "]"
                + " | cycles " + attraction.getCyclesRun();
    }

    /**
     * Joins the names of a list of visitors, for the compact comparison above.
     *
     * @param visitors the visitors to name
     * @return the names separated by commas
     */
    private static String names(List<Visitor> visitors) {
        StringBuilder names = new StringBuilder();
        for (Visitor visitor : visitors) {
            if (names.length() > 0) {
                names.append(", ");
            }
            names.append(visitor.getName());
        }
        return names.toString();
    }

    /**
     * Writes a backup file with several kinds of damage in it: a value that is
     * not a number, a record that is too short, a visitor with an impossible
     * age and a record that names an attraction which is not there. The point
     * is to see the loader report each line and keep the rest.
     *
     * @param path the file to write
     */
    private static void writeDamagedBackup(String path) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(path))) {
            writer.println("# deliberately damaged backup, for Part 7's failure test");
            writer.println("PARK|Damaged Park");
            writer.println("ATTR|R101|Thunder Run|RIDE|3|2|Roller coaster|120|false|passed");
            writer.println("ATTR|R102|River Carousel|RIDE|six|0|Carousel|90|false|never inspected");
            writer.println("ATTR|S201|Sky Circus|SHOW|10|1");
            writer.println("WAIT|R101|4001|Chloe Adams|not-a-number|Day Pass");
            writer.println("WAIT|R999|4003|Aisha Khan|24|Family Pass");
            writer.println("HIST|R101|4002|Marcus Bell|31|Season Pass");
            writer.println("HIST|R101|4003|Aisha Khan|24|Family Pass");
            System.out.println("  wrote a deliberately damaged file to " + path);
        } catch (IOException e) {
            System.out.println("  could not write the damaged file: " + e.getMessage());
        }
    }

    /**
     * Prints a part heading, framed so that the console output can be followed
     * as one long narrative.
     *
     * @param title the heading to print
     */
    private static void printHeading(String title) {
        System.out.println();
        System.out.println(DIVIDER);
        System.out.println(title);
        System.out.println(DIVIDER);
    }

    /**
     * Prints a thin divider, used between the records within a part.
     */
    private static void printThinDivider() {
        System.out.println(THIN_DIVIDER);
    }
}
