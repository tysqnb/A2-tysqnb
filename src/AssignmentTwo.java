import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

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
    // Output helpers
    // ------------------------------------------------------------------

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
