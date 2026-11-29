import java.util.ArrayList;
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
