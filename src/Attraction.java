import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * The state and behaviour that every attraction in the park has in common,
 * whatever kind it is.
 *
 * <p>A ride and a show look very different to a visitor, but to the park they
 * share the same machinery: an identifier, a name, a waiting line, a record of
 * who has been served, the member of staff operating them, a limit on how many
 * visitors one cycle takes, and a count of the cycles run today. All of that is
 * written here once so that neither {@link Ride} nor {@link Show} has to repeat
 * it, and so that the park can hold both kinds through this one type.</p>
 *
 * <p>The class is abstract on purpose. A "generic attraction" that is neither a
 * ride nor a show has no meaning in the park, so it cannot be instantiated;
 * every concrete subclass must say what kind of attraction it is and supply its
 * own rule for whether a cycle may run.</p>
 *
 * <p>The waiting line is a {@link Queue} backed by a {@link LinkedList}: the
 * behaviour wanted is first in, first out with no fixed capacity. The history
 * is a {@link List} because the same visitor may legitimately be served more
 * than once and every visit has to be kept. Both are managed in Parts 3 and 4;
 * they are declared here because they are part of what every attraction is.</p>
 *
 * @author Zihao Wang (25259382)
 * @version 1.0
 */
public abstract class Attraction {

    /** Shortest identifier accepted. */
    private static final int MIN_ID_LENGTH = 3;

    /** Longest identifier accepted, so it stays readable in the backup file. */
    private static final int MAX_ID_LENGTH = 12;

    /** Fewest visitors an attraction may take in one cycle. */
    private static final int MIN_VISITORS_PER_CYCLE = 1;

    /** Most visitors an attraction may take in one cycle. */
    private static final int MAX_VISITORS_PER_CYCLE = 60;

    /** The unique identifier of this attraction, for example "R101". */
    private final String attractionId;

    /** The name visitors know this attraction by. */
    private final String name;

    /** How many visitors one cycle serves. */
    private final int maxVisitorsPerCycle;

    /** The member of staff operating this attraction, or null if nobody is. */
    private Staff operator;

    /** The visitors waiting for this attraction, oldest arrival at the head. */
    private final Queue<Visitor> waitingLine = new LinkedList<>();

    /** Everyone this attraction has served today, in the order they were served. */
    private final List<Visitor> history = new ArrayList<>();

    /** How many cycles this attraction has run today. */
    private int cyclesRun;

    /**
     * Creates an attraction.
     *
     * @param attractionId        the unique identifier, letters and digits
     * @param name                the name visitors know it by
     * @param maxVisitorsPerCycle how many visitors one cycle serves
     * @throws IllegalArgumentException if any argument is missing or invalid
     */
    protected Attraction(String attractionId, String name, int maxVisitorsPerCycle) {
        this.attractionId = checkAttractionId(attractionId);
        this.name = checkName(name);
        this.maxVisitorsPerCycle = checkVisitorsPerCycle(maxVisitorsPerCycle);
    }

    /**
     * Returns the identifier of this attraction.
     *
     * @return the identifier, letters and digits only
     */
    public String getAttractionId() {
        return attractionId;
    }

    /**
     * Returns the name of this attraction.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns how many visitors one cycle of this attraction serves.
     *
     * @return the number of visitors per cycle
     */
    public int getMaxVisitorsPerCycle() {
        return maxVisitorsPerCycle;
    }

    /**
     * Returns the member of staff operating this attraction.
     *
     * @return the operator, or null when nobody has been assigned
     */
    public Staff getOperator() {
        return operator;
    }

    /**
     * Assigns a member of staff to operate this attraction, replacing whoever
     * was there before.
     *
     * @param staff the member of staff taking over
     * @throws IllegalArgumentException if the staff member is null
     */
    public void assignOperator(Staff staff) {
        if (staff == null) {
            throw new IllegalArgumentException("an operator is required");
        }
        if (operator != null) {
            System.out.println("[OPERATOR] " + name + ": " + operator.getName()
                    + " hands over to " + staff.getName());
        } else {
            System.out.println("[OPERATOR] " + name + " is now operated by "
                    + staff.getName() + " (" + staff.getJobTitle() + ")");
        }
        this.operator = staff;
    }

    /**
     * Removes the operator from this attraction, leaving it unmanned.
     */
    public void removeOperator() {
        if (operator == null) {
            System.out.println("[OPERATOR] " + name + " has no operator to remove");
            return;
        }
        System.out.println("[OPERATOR] " + operator.getName()
                + " has been removed from " + name);
        this.operator = null;
    }

    /**
     * Returns how many cycles this attraction has run today.
     *
     * @return the number of completed cycles
     */
    public int getCyclesRun() {
        return cyclesRun;
    }

    // ------------------------------------------------------------------
    // Part 3: the waiting line
    // ------------------------------------------------------------------

    /**
     * Adds a visitor to the back of the waiting line. Visitors decide for
     * themselves whether to join, so there is no limit on how many may wait.
     *
     * @param visitor the visitor joining the line
     * @throws IllegalArgumentException if the visitor is null
     */
    public void addVisitorToLine(Visitor visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException("a visitor is required to join the line");
        }
        waitingLine.offer(visitor);
        System.out.println("[QUEUE] " + visitor.getName() + " (ID " + visitor.getId()
                + ") joined the line for " + name
                + " - " + waitingLine.size() + " waiting");
    }

    /**
     * Removes and returns the visitor at the front of the waiting line, which
     * is the one who has waited longest.
     *
     * @return the next visitor to be served, or null when nobody is waiting
     */
    public Visitor removeNextVisitor() {
        Visitor next = waitingLine.poll();
        if (next == null) {
            System.out.println("[QUEUE] nobody is waiting for " + name
                    + ", so there is nobody to serve");
            return null;
        }
        System.out.println("[QUEUE] " + next.getName() + " (ID " + next.getId()
                + ") left the front of the line for " + name
                + " - " + waitingLine.size() + " still waiting");
        return next;
    }

    /**
     * Prints everyone waiting for this attraction, in the order they joined.
     */
    public void displayWaitingLine() {
        if (waitingLine.isEmpty()) {
            System.out.println("[QUEUE] nobody is waiting for " + name);
            return;
        }
        System.out.println("[QUEUE] waiting for " + name
                + " (first in line is served first):");
        int place = 1;
        for (Visitor visitor : waitingLine) {
            System.out.println("  " + place + ". " + visitor.getName()
                    + " (age " + visitor.getAge() + ", ID " + visitor.getId() + ")");
            place++;
        }
    }

    /**
     * Returns how many visitors are waiting for this attraction.
     *
     * @return the number of visitors in the waiting line
     */
    public int getWaitingCount() {
        return waitingLine.size();
    }

    // ------------------------------------------------------------------
    // Part 4: the visit history
    // ------------------------------------------------------------------

    /**
     * Records that this attraction has served a visitor. The same visitor may
     * be recorded more than once, because being served twice is two visits.
     *
     * @param visitor the visitor who was served
     * @throws IllegalArgumentException if the visitor is null
     */
    public void recordVisit(Visitor visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException("a visitor is required to record a visit");
        }
        history.add(visitor);
        System.out.println("[HISTORY] " + name + " recorded a visit by "
                + visitor.getName() + " (ID " + visitor.getId() + ") - "
                + history.size() + " visit(s) recorded today");
    }

    /**
     * Reports whether a particular visitor already appears in this
     * attraction's history. The check uses {@link Visitor#equals(Object)}, so
     * two visitor objects for the same person are recognised as the same
     * person.
     *
     * @param visitor the visitor to look for
     * @return true when this visitor appears in the history
     */
    public boolean hasVisited(Visitor visitor) {
        boolean found = visitor != null && history.contains(visitor);
        String who = visitor == null ? "null" : visitor.getName();
        System.out.println("[HISTORY] " + who + (found ? " appears" : " does not appear")
                + " in the history of " + name);
        return found;
    }

    /**
     * Returns how many visits this attraction has recorded today.
     *
     * @return the number of entries in the history
     */
    public int getHistoryCount() {
        return history.size();
    }

    /**
     * Prints the history in the order the visitors were served.
     */
    public void displayHistory() {
        if (history.isEmpty()) {
            System.out.println("[HISTORY] " + name + " has not served anybody yet");
            return;
        }
        System.out.println("[HISTORY] everyone " + name
                + " has served, in the order they were served:");
        int seat = 1;
        for (Visitor visitor : history) {
            System.out.println("  " + seat + ". " + visitor.getName()
                    + " (age " + visitor.getAge() + ", ID " + visitor.getId() + ")");
            seat++;
        }
    }

    /**
     * Prints the history ordered by the visitors' age, youngest first. This
     * uses the natural ordering that {@link Visitor} implements.
     */
    public void displayHistoryByAge() {
        if (history.isEmpty()) {
            System.out.println("[HISTORY] " + name + " has not served anybody yet");
            return;
        }
        // The history has to keep the order the visits happened in, so the
        // sorting is done on a copy.
        List<Visitor> ordered = new ArrayList<>(history);
        Collections.sort(ordered);
        System.out.println("[HISTORY] " + name
                + " ordered by age (youngest first):");
        for (Visitor visitor : ordered) {
            System.out.println("  " + visitor.getName()
                    + " (age " + visitor.getAge() + ")");
        }
    }

    /**
     * Prints the history ordered by name, with age deciding the order for
     * visitors who share a name. This uses a {@link Comparator} supplied from
     * outside the visitor class, so it is completely independent of the age
     * ordering above.
     */
    public void displayHistoryByNameThenAge() {
        if (history.isEmpty()) {
            System.out.println("[HISTORY] " + name + " has not served anybody yet");
            return;
        }
        List<Visitor> ordered = new ArrayList<>(history);
        Collections.sort(ordered, new VisitorNameComparator());
        System.out.println("[HISTORY] " + name
                + " ordered by name, then age:");
        for (Visitor visitor : ordered) {
            System.out.println("  " + visitor.getName()
                    + " (age " + visitor.getAge() + ")");
        }
    }

    /**
     * Returns a copy of the visitors currently waiting, in order. A copy is
     * returned so that callers can read the line without being able to change
     * it.
     *
     * @return a new list of the waiting visitors
     */
    public List<Visitor> getWaitingVisitors() {
        return new ArrayList<>(waitingLine);
    }

    /**
     * Returns a copy of the visitors this attraction has served, in the order
     * they were served. A copy is returned so that callers can read the
     * history without being able to change it.
     *
     * @return a new list of the served visitors
     */
    public List<Visitor> getHistory() {
        return new ArrayList<>(history);
    }

    /**
     * Puts a visitor back into the waiting line when a backup is loaded. The
     * method is package-private on purpose: restoring is the storage class's
     * job, and the rest of the program has no business adding to a line without
     * the log message that {@link #addVisitorToLine(Visitor)} prints.
     *
     * @param visitor the visitor to put back
     */
    void restoreWaitingVisitor(Visitor visitor) {
        waitingLine.offer(visitor);
    }

    /**
     * Puts a visit back into the history when a backup is loaded.
     *
     * @param visitor the visitor to put back
     */
    void restoreHistoryVisitor(Visitor visitor) {
        history.add(visitor);
    }

    /**
     * Puts the cycle count back when a backup is loaded.
     *
     * @param cyclesRun the number of cycles already run
     */
    void restoreCyclesRun(int cyclesRun) {
        this.cyclesRun = Math.max(0, cyclesRun);
    }

    // ------------------------------------------------------------------
    // Part 5: operating an attraction
    // ------------------------------------------------------------------

    /**
     * Runs one cycle of this attraction: takes the next visitors from the front
     * of the waiting line, records them in the history and counts the cycle.
     *
     * <p>The sequence is the same for every kind of attraction, so it is
     * written here once and marked {@code final}: a subclass cannot replace it
     * and forget to record a visit. What the subclasses supply instead are the
     * two decisions that genuinely differ — whether a cycle may run at all, and
     * how to describe serving a visitor.</p>
     *
     * @return how many visitors this cycle served, which is zero when the
     *         attraction refused to run or when a show performed to an empty
     *         house
     */
    public final int runCycle() {
        String refusal = checkReadiness();
        if (refusal != null) {
            System.out.println("[CYCLE] " + attractionId + " \"" + name
                    + "\" refused to run: " + refusal);
            return 0;
        }

        int served = 0;
        while (served < maxVisitorsPerCycle && !waitingLine.isEmpty()) {
            Visitor visitor = removeNextVisitor();
            recordVisit(visitor);
            System.out.println("[CYCLE] " + attractionId + " "
                    + describeServing(visitor));
            served++;
        }

        cyclesRun++;
        if (served == 0) {
            // Only a show can get this far with nobody waiting: a performance
            // goes ahead to an empty house and still counts as a cycle.
            System.out.println("[CYCLE] " + attractionId + " \"" + name
                    + "\" performed to an empty house - cycle " + cyclesRun
                    + ", 0 visitors served");
        } else {
            System.out.println("[CYCLE] " + attractionId + " \"" + name
                    + "\" completed cycle " + cyclesRun + " with " + served
                    + " visitor(s) served");
        }
        return served;
    }

    /**
     * Returns why this attraction cannot run a cycle right now, or null when it
     * can. This is the rule each kind of attraction supplies for itself.
     *
     * @return a printable reason, or null when a cycle may run
     */
    protected abstract String checkReadiness();

    /**
     * Returns a description of serving one visitor, in the words that suit this
     * kind of attraction: a ride dispatches, a show admits.
     *
     * @param visitor the visitor being served
     * @return a description of the visitor being served
     */
    protected abstract String describeServing(Visitor visitor);

    /**
     * Returns the kind of attraction this is, for example "Ride" or "Show".
     * Used in the console output and in the backup file.
     *
     * @return the kind of attraction
     */
    public abstract String getAttractionType();

    /**
     * Returns all of the details of this attraction on one line, without the
     * parts that are specific to a ride or a show. Subclasses extend this.
     *
     * @return a readable description of this attraction
     */
    @Override
    public String toString() {
        String operatorName = operator == null ? "nobody" : operator.getName();
        return getAttractionType() + " " + attractionId + " \"" + name + "\""
                + " | max " + maxVisitorsPerCycle + " per cycle"
                + " | operator " + operatorName
                + " | waiting " + waitingLine.size()
                + " | served " + history.size()
                + " | cycles " + cyclesRun;
    }

    /**
     * Validates an attraction identifier: letters and digits only, long enough
     * to be unique and short enough to read.
     *
     * @param attractionId the identifier to check
     * @return the identifier with surrounding space removed
     * @throws IllegalArgumentException if the identifier is missing, the wrong
     *                                  length, or contains anything other than
     *                                  letters and digits
     */
    private static String checkAttractionId(String attractionId) {
        if (attractionId == null) {
            throw new IllegalArgumentException("an attraction identifier is required");
        }
        String trimmed = attractionId.trim().toUpperCase();
        if (trimmed.length() < MIN_ID_LENGTH || trimmed.length() > MAX_ID_LENGTH) {
            throw new IllegalArgumentException(
                    "an attraction identifier must be " + MIN_ID_LENGTH + " to "
                            + MAX_ID_LENGTH + " characters, got \"" + attractionId + "\"");
        }
        for (int i = 0; i < trimmed.length(); i++) {
            char character = trimmed.charAt(i);
            if (!Character.isLetterOrDigit(character)) {
                throw new IllegalArgumentException(
                        "an attraction identifier may only contain letters and digits, got \""
                                + attractionId + "\"");
            }
        }
        return trimmed;
    }

    /**
     * Validates the name of an attraction.
     *
     * @param name the name to check
     * @return the name with surrounding space removed
     * @throws IllegalArgumentException if the name is missing or blank
     */
    private static String checkName(String name) {
        if (name == null) {
            throw new IllegalArgumentException("an attraction name is required");
        }
        String trimmed = name.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("an attraction name cannot be blank");
        }
        return trimmed;
    }

    /**
     * Validates how many visitors one cycle may serve.
     *
     * @param maxVisitorsPerCycle the number to check
     * @return the same number
     * @throws IllegalArgumentException if the number is outside the accepted
     *                                  range
     */
    private static int checkVisitorsPerCycle(int maxVisitorsPerCycle) {
        if (maxVisitorsPerCycle < MIN_VISITORS_PER_CYCLE
                || maxVisitorsPerCycle > MAX_VISITORS_PER_CYCLE) {
            throw new IllegalArgumentException(
                    "visitors per cycle must be between " + MIN_VISITORS_PER_CYCLE
                            + " and " + MAX_VISITORS_PER_CYCLE
                            + ", got " + maxVisitorsPerCycle);
        }
        return maxVisitorsPerCycle;
    }
}
