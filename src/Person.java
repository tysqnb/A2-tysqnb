/**
 * The state and behaviour shared by every person the park knows about: the
 * staff who run its attractions and the visitors who queue for them.
 *
 * <p>Both kinds of person have a numeric identifier, a name and an age, so
 * that much is written here once and inherited by {@link Staff} and
 * {@link Visitor}. The class is abstract because the park only ever deals
 * with concrete kinds of person; a "plain person" would have no role in the
 * system and no reason to exist.</p>
 *
 * <p>Every field is private and set once by the constructor, which rejects
 * any value that would leave the object invalid. The only way out afterwards
 * is through read-only getters, so an object cannot be pushed into an invalid
 * state once it has been created.</p>
 *
 * @author Zihao Wang (25259382)
 * @version 1.0
 */
public abstract class Person {

    /** Shortest identifier accepted, so IDs stay readable in the console. */
    private static final int MIN_ID_DIGITS = 3;

    /** Oldest age accepted; keeps typos such as 252 out of the system. */
    private static final int MAX_AGE = 110;

    /** Youngest age accepted: the park does not admit babies on their own. */
    private static final int MIN_AGE = 3;

    /** Longest name accepted, to keep the printed tables lined up. */
    private static final int MAX_NAME_LENGTH = 60;

    /** The unique identifier of this person, digits only. */
    private final String id;

    /** The full name of this person. */
    private final String name;

    /** The age of this person in whole years. */
    private final int age;

    /**
     * Creates a person. Called by the subclasses only, because only they know
     * what a complete person of their kind looks like.
     *
     * @param id   the identifier, digits only
     * @param name the person's full name
     * @param age  the person's age in years
     * @throws IllegalArgumentException if any argument is missing or invalid
     */
    protected Person(String id, String name, int age) {
        this.id = checkId(id);
        this.name = checkName(name);
        this.age = checkAge(age);
    }

    /**
     * Returns the identifier of this person.
     *
     * @return the identifier, digits only
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the name of this person.
     *
     * @return the full name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the age of this person.
     *
     * @return the age in whole years
     */
    public int getAge() {
        return age;
    }

    /**
     * Validates an identifier: digits only, and long enough to be unique in
     * practice. Surrounding spaces are trimmed before the check.
     *
     * @param id the identifier to check
     * @return the identifier with surrounding space removed
     * @throws IllegalArgumentException if the identifier is missing, too
     *                                  short, or contains anything other than
     *                                  digits
     */
    protected static String checkId(String id) {
        if (id == null) {
            throw new IllegalArgumentException("an identifier is required");
        }
        String trimmed = id.trim();
        if (trimmed.length() < MIN_ID_DIGITS) {
            throw new IllegalArgumentException(
                    "an identifier needs at least " + MIN_ID_DIGITS
                            + " digits, got \"" + id + "\"");
        }
        for (int i = 0; i < trimmed.length(); i++) {
            if (!Character.isDigit(trimmed.charAt(i))) {
                throw new IllegalArgumentException(
                        "an identifier may only contain digits, got \"" + id + "\"");
            }
        }
        return trimmed;
    }

    /**
     * Validates a name, trimming surrounding space and rejecting blanks.
     *
     * @param name the name to check
     * @return the name with surrounding space removed
     * @throws IllegalArgumentException if the name is missing, blank or too
     *                                  long
     */
    protected static String checkName(String name) {
        if (name == null) {
            throw new IllegalArgumentException("a name is required");
        }
        String trimmed = name.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("a name cannot be blank");
        }
        if (trimmed.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException(
                    "a name may be at most " + MAX_NAME_LENGTH + " characters");
        }
        return trimmed;
    }

    /**
     * Validates an age against the range the park can reasonably deal with.
     *
     * @param age the age to check
     * @return the same age
     * @throws IllegalArgumentException if the age is outside the accepted range
     */
    protected static int checkAge(int age) {
        if (age < MIN_AGE || age > MAX_AGE) {
            throw new IllegalArgumentException(
                    "an age must be between " + MIN_AGE + " and " + MAX_AGE
                            + ", got " + age);
        }
        return age;
    }

    /**
     * Returns all of the details of this person on one line. Subclasses add
     * their own details by calling this method and appending to the result,
     * which keeps the common part in one place.
     *
     * @return a readable description of this person
     */
    @Override
    public String toString() {
        return "ID " + id + " | " + name + " | age " + age;
    }
}
