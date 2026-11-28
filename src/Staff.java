/**
 * A member of the park's staff: somebody who operates an attraction and, when
 * the job calls for it, inspects the things that have to be checked for
 * safety.
 *
 * <p>A staff member is a {@link Person} plus a job title, which is the extra
 * information that says what they actually do in the park. The title is what
 * the console output uses to explain who is doing what, for example
 * "Operator" or "Safety Inspector".</p>
 *
 * @author Zihao Wang (25259382)
 * @version 1.0
 */
public class Staff extends Person {

    /** Job title used when the caller does not supply one. */
    public static final String DEFAULT_JOB_TITLE = "Attraction Attendant";

    /** Shortest job title accepted. */
    private static final int MIN_TITLE_LENGTH = 3;

    /** What this member of staff does in the park. */
    private final String jobTitle;

    /**
     * Creates a member of staff with the default job title. This is the
     * convenience constructor for the general attendant; staff with a
     * specialised role use the four-argument version.
     *
     * @param id   the staff member's identifier, digits only
     * @param name the staff member's full name
     * @param age  the staff member's age in years
     * @throws IllegalArgumentException if any argument is missing or invalid
     */
    public Staff(String id, String name, int age) {
        this(id, name, age, DEFAULT_JOB_TITLE);
    }

    /**
     * Creates a member of staff with an explicit job title.
     *
     * @param id       the staff member's identifier, digits only
     * @param name     the staff member's full name
     * @param age      the staff member's age in years
     * @param jobTitle what the staff member does, for example "Operator"
     * @throws IllegalArgumentException if any argument is missing or invalid
     */
    public Staff(String id, String name, int age, String jobTitle) {
        super(id, name, age);
        this.jobTitle = checkJobTitle(jobTitle);
    }

    /**
     * Returns the job title of this staff member.
     *
     * @return the job title
     */
    public String getJobTitle() {
        return jobTitle;
    }

    /**
     * Returns all of the details of this staff member on one line.
     *
     * @return the identifier, name, age and job title
     */
    @Override
    public String toString() {
        return "Staff   " + super.toString() + " | " + jobTitle;
    }

    /**
     * Validates a job title, trimming surrounding space and rejecting blanks.
     *
     * @param jobTitle the job title to check
     * @return the job title with surrounding space removed
     * @throws IllegalArgumentException if the job title is missing, blank or
     *                                  too short
     */
    private static String checkJobTitle(String jobTitle) {
        if (jobTitle == null) {
            throw new IllegalArgumentException("a job title is required");
        }
        String trimmed = jobTitle.trim();
        if (trimmed.length() < MIN_TITLE_LENGTH) {
            throw new IllegalArgumentException(
                    "a job title needs at least " + MIN_TITLE_LENGTH
                            + " characters, got \"" + jobTitle + "\"");
        }
        return trimmed;
    }
}
