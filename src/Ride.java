/**
 * A ride: the kind of attraction that only runs when somebody is waiting for
 * it.
 *
 * <p>Everything a ride shares with a show — the identifier, the waiting line,
 * the history, the operator — lives in {@link Attraction}. What is added here
 * is what makes a ride a ride: the type of ride, a minimum height for safety,
 * and the fact that it must be closed while staff inspect it.</p>
 *
 * <p>A ride is inspectable, so it implements {@link Inspectable}. The
 * bookkeeping that goes with being inspected is not repeated in this class: it
 * is delegated to an {@link InspectionRecord}, which is the same object a
 * {@link Toilet} uses. A ride and a toilet are not related by inheritance, but
 * they can still share the behaviour, and this is how.</p>
 *
 * @author Zihao Wang (25259382)
 * @version 1.0
 */
public class Ride extends Attraction implements Inspectable {

    /** Shortest ride type name accepted. */
    private static final int MIN_RIDE_TYPE_LENGTH = 3;

    /** Lowest minimum height accepted, in centimetres. */
    private static final int MIN_HEIGHT_CM = 0;

    /** Highest minimum height accepted, in centimetres. */
    private static final int MAX_HEIGHT_CM = 200;

    /** What kind of ride this is, for example "Roller coaster". */
    private final String rideType;

    /** The shortest visitor, in centimetres, allowed on this ride. */
    private final int minimumHeightCm;

    /** Shared inspection bookkeeping: closed while inspecting, plus result. */
    private final InspectionRecord inspection = new InspectionRecord();

    /**
     * Creates a ride.
     *
     * @param attractionId        the unique identifier, letters and digits
     * @param name                the name visitors know it by
     * @param maxVisitorsPerCycle how many visitors one dispatch takes
     * @param rideType            what kind of ride this is
     * @param minimumHeightCm     the shortest visitor allowed on, in cm
     * @throws IllegalArgumentException if any argument is missing or invalid
     */
    public Ride(String attractionId, String name, int maxVisitorsPerCycle,
                String rideType, int minimumHeightCm) {
        super(attractionId, name, maxVisitorsPerCycle);
        this.rideType = checkRideType(rideType);
        this.minimumHeightCm = checkMinimumHeight(minimumHeightCm);
    }

    /**
     * Returns what kind of ride this is.
     *
     * @return the ride type
     */
    public String getRideType() {
        return rideType;
    }

    /**
     * Returns the minimum height for this ride.
     *
     * @return the minimum height in centimetres
     */
    public int getMinimumHeightCm() {
        return minimumHeightCm;
    }

    /**
     * Returns the kind of attraction this is.
     *
     * @return "Ride"
     */
    @Override
    public String getAttractionType() {
        return "Ride";
    }

    /**
     * Returns why this ride cannot dispatch right now, or null when it can. A
     * ride runs only when it has an operator, somebody is waiting, and it is
     * not closed for inspection.
     *
     * @return a printable reason, or null when a cycle may run
     */
    @Override
    protected String checkReadiness() {
        if (getOperator() == null) {
            return "no operator has been assigned";
        }
        if (isClosed()) {
            return "it is closed for inspection";
        }
        if (getWaitingCount() == 0) {
            return "nobody is waiting";
        }
        return null;
    }

    /**
     * Describes dispatching one visitor on this ride.
     *
     * @param visitor the visitor being dispatched
     * @return a description of the dispatch
     */
    @Override
    protected String describeServing(Visitor visitor) {
        return "dispatched " + visitor.getName() + " (ID " + visitor.getId()
                + ") on the " + rideType.toLowerCase();
    }

    /**
     * Returns a description of this ride for the inspection log.
     *
     * @return a description such as "ride Thunder Run (R101)"
     */
    @Override
    public String getInspectionTargetName() {
        return "ride " + getName() + " (" + getAttractionId() + ")";
    }

    /**
     * Closes this ride for the duration of an inspection.
     */
    @Override
    public void beginInspection() {
        inspection.begin(getInspectionTargetName());
    }

    /**
     * Records the outcome of the inspection under way.
     *
     * @param outcome a short description of the result
     */
    @Override
    public void recordInspection(String outcome) {
        inspection.record(outcome);
    }

    /**
     * Reopens this ride when the inspection is finished.
     */
    @Override
    public void endInspection() {
        inspection.end(getInspectionTargetName());
    }

    /**
     * Reports whether this ride is closed for inspection.
     *
     * @return true while the ride may not be used
     */
    @Override
    public boolean isClosed() {
        return inspection.isInProgress();
    }

    /**
     * Returns a description of the current state of this ride.
     *
     * @return "open", or "closed for inspection" with the last result
     */
    @Override
    public String getStatus() {
        if (inspection.isInProgress()) {
            return "closed for inspection";
        }
        return "open (last inspection: " + inspection.getLastResult() + ")";
    }

    /**
     * Returns the outcome of the most recent inspection of this ride.
     *
     * @return the last recorded outcome, or "never inspected"
     */
    @Override
    public String getLastInspectionResult() {
        return inspection.getLastResult();
    }

    /**
     * Puts the inspection state back when a backup is loaded.
     *
     * @param closed     whether the ride was closed when it was saved
     * @param lastResult the outcome of its last inspection
     */
    void restoreInspectionState(boolean closed, String lastResult) {
        inspection.restore(closed, lastResult);
    }

    /**
     * Returns all of the details of this ride on one line.
     *
     * @return the shared details plus the ride type, height limit and status
     */
    @Override
    public String toString() {
        return super.toString() + " | " + rideType
                + " | min height " + minimumHeightCm + "cm"
                + " | " + getStatus();
    }

    /**
     * Validates the description of the ride type.
     *
     * @param rideType the description to check
     * @return the description with surrounding space removed
     * @throws IllegalArgumentException if the description is missing or too
     *                                  short
     */
    private static String checkRideType(String rideType) {
        if (rideType == null) {
            throw new IllegalArgumentException("a ride type is required");
        }
        String trimmed = rideType.trim();
        if (trimmed.length() < MIN_RIDE_TYPE_LENGTH) {
            throw new IllegalArgumentException(
                    "a ride type needs at least " + MIN_RIDE_TYPE_LENGTH
                            + " characters, got \"" + rideType + "\"");
        }
        return trimmed;
    }

    /**
     * Validates the minimum height for the ride.
     *
     * @param minimumHeightCm the height to check, in centimetres
     * @return the same height
     * @throws IllegalArgumentException if the height is outside the accepted
     *                                  range
     */
    private static int checkMinimumHeight(int minimumHeightCm) {
        if (minimumHeightCm < MIN_HEIGHT_CM || minimumHeightCm > MAX_HEIGHT_CM) {
            throw new IllegalArgumentException(
                    "a minimum height must be between " + MIN_HEIGHT_CM
                            + " and " + MAX_HEIGHT_CM + "cm, got "
                            + minimumHeightCm);
        }
        return minimumHeightCm;
    }
}
