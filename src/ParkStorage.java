import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

/**
 * Saves the park to a text file and reads it back, so that a day's work
 * survives a restart.
 *
 * <p>The backup is a single file with one record per line, and the values in a
 * record are separated by a vertical bar. A comma would have been the obvious
 * delimiter, but attraction names and venues are free text and may contain
 * commas; a bar keeps the splitting unambiguous. Each line starts with the kind
 * of record it is, so one file can hold the park, its attractions, their
 * operators, the visitors still waiting and the visitors already served:</p>
 *
 * <pre>
 * ATTR|R101|Thunder Run|RIDE|3|2|Roller coaster|120|false|passed
 * STAFF|R101|311|Nadia Rahman|29|Ride Operator
 * WAIT|R101|4001|Chloe Adams|24|Day Pass
 * HIST|R101|4001|Chloe Adams|24|Day Pass
 * </pre>
 *
 * <p>One file rather than one per attraction: the park is the unit that is
 * backed up and restored, and a single file means a single thing to open, to
 * close, and to report on. Lines are read into a list first, which lets the
 * park be created with the name it was saved under before any of its contents
 * are applied, and lets one bad line be reported and skipped without losing the
 * rest of the park.</p>
 *
 * <p>Everything that touches the disk uses try-with-resources, so the file is
 * closed whether the work succeeded or failed.</p>
 *
 * @author Zihao Wang (25259382)
 * @version 1.0
 */
public final class ParkStorage {

    /** Where the backup goes when the caller does not say. */
    public static final String DEFAULT_PATH = "data/park-backup.txt";

    /** What separates the values in one record. */
    private static final String DELIMITER = "|";

    /** The delimiter as a regular expression, for String.split. */
    private static final String SPLIT_REGEX = "\\|";

    /** First line of the file, so a human can tell what it is. */
    private static final String HEADER =
            "# PROG2004 A2 park backup - one record per line, values separated by |";

    /** Record type for the park itself. */
    private static final String PARK_RECORD = "PARK";

    /** Record type for an attraction. */
    private static final String ATTRACTION_RECORD = "ATTR";

    /** Record type for the member of staff operating an attraction. */
    private static final String STAFF_RECORD = "STAFF";

    /** Record type for a visitor still waiting in a line. */
    private static final String WAITING_RECORD = "WAIT";

    /** Record type for a visit already recorded in a history. */
    private static final String HISTORY_RECORD = "HIST";

    /**
     * Not instantiable: the class is a set of static operations over a park,
     * and has no state of its own.
     */
    private ParkStorage() {
    }

    /**
     * Saves a park to the default backup file.
     *
     * @param park the park to save
     * @return true when the file was written
     */
    public static boolean save(Park park) {
        return save(park, DEFAULT_PATH);
    }

    /**
     * Saves a park to a file: every attraction, the member of staff operating
     * it, the visitors still waiting in its line and the visitors in its
     * history.
     *
     * @param park the park to save
     * @param path the file to write
     * @return true when the file was written
     * @throws IllegalArgumentException if the park or the path is missing
     */
    public static boolean save(Park park, String path) {
        if (park == null) {
            throw new IllegalArgumentException("a park is required");
        }
        if (path == null || path.trim().isEmpty()) {
            throw new IllegalArgumentException("a file path is required");
        }
        File file = new File(path.trim());
        File folder = file.getParentFile();
        if (folder != null && !folder.isDirectory() && !folder.mkdirs()) {
            System.out.println("[STORAGE] could not create the folder " + folder
                    + ", so nothing was saved");
            return false;
        }

        try (PrintWriter writer = new PrintWriter(new BufferedWriter(new FileWriter(file)))) {
            writer.println(HEADER);
            writer.println(PARK_RECORD + DELIMITER + park.getParkName());

            for (Attraction attraction : park.getAttractions()) {
                writer.println(attractionRecord(attraction));
            }
            for (Attraction attraction : park.getAttractions()) {
                if (attraction.getOperator() != null) {
                    writer.println(staffRecord(attraction));
                }
                for (Visitor visitor : attraction.getWaitingVisitors()) {
                    writer.println(WAITING_RECORD + DELIMITER
                            + attraction.getAttractionId() + DELIMITER
                            + visitorFields(visitor));
                }
                for (Visitor visitor : attraction.getHistory()) {
                    writer.println(HISTORY_RECORD + DELIMITER
                            + attraction.getAttractionId() + DELIMITER
                            + visitorFields(visitor));
                }
            }

            // PrintWriter does not throw when a write fails; it records the
            // failure and carries on, so the error has to be asked for.
            if (writer.checkError()) {
                System.out.println("[STORAGE] something went wrong while writing "
                        + file.getPath() + ", the backup may be incomplete");
                return false;
            }
        } catch (IOException e) {
            System.out.println("[STORAGE] could not write " + file.getPath()
                    + ": " + e.getMessage());
            return false;
        }

        System.out.println("[STORAGE] saved " + park.getParkName() + " with "
                + park.size() + " attraction(s) to " + file.getPath());
        return true;
    }

    /**
     * Loads a park from a file. A missing or unreadable file is reported and
     * null is returned; a line that cannot be understood is reported, skipped,
     * and the rest of the park is restored.
     *
     * @param path the file to read
     * @return the restored park, or null when there was nothing to restore
     * @throws IllegalArgumentException if the path is missing
     */
    public static Park load(String path) {
        if (path == null || path.trim().isEmpty()) {
            throw new IllegalArgumentException("a file path is required");
        }
        File file = new File(path.trim());
        if (!file.isFile()) {
            System.out.println("[STORAGE] there is no backup at " + file.getPath()
                    + ", so there is nothing to restore");
            return null;
        }

        List<String> lines;
        try {
            lines = readAllLines(file);
        } catch (IOException e) {
            System.out.println("[STORAGE] could not read " + file.getPath()
                    + ": " + e.getMessage());
            return null;
        }

        Park park = new Park(parkNameIn(lines));
        int lineNumber = 0;
        int skipped = 0;
        int operators = 0;
        int waiting = 0;
        int visits = 0;

        for (String rawLine : lines) {
            lineNumber++;
            String line = rawLine.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            String[] fields = split(line);
            try {
                String recordType = fields[0];
                if (PARK_RECORD.equals(recordType)) {
                    continue; // already used for the park's name
                }
                if (ATTRACTION_RECORD.equals(recordType)) {
                    park.register(buildAttraction(fields));
                } else {
                    applyDetail(park, fields);
                    if (STAFF_RECORD.equals(recordType)) {
                        operators++;
                    } else if (WAITING_RECORD.equals(recordType)) {
                        waiting++;
                    } else if (HISTORY_RECORD.equals(recordType)) {
                        visits++;
                    }
                }
            } catch (RuntimeException e) {
                // One unusable line must not cost the rest of the park.
                skipped++;
                System.out.println("[STORAGE] line " + lineNumber + " skipped ("
                        + e.getMessage() + ")");
            }
        }

        System.out.println("[STORAGE] restored " + park.getParkName() + " from "
                + file.getPath() + ": " + park.size() + " attraction(s), "
                + operators + " operator assignment(s), " + waiting
                + " waiting visitor(s) and " + visits + " recorded visit(s)");
        if (skipped > 0) {
            System.out.println("[STORAGE] " + skipped
                    + " line(s) could not be read and were skipped; "
                    + "everything else was restored");
        }
        return park;
    }

    /**
     * Reads every line of a file into a list. Try-with-resources closes the
     * reader whether the read succeeds or fails.
     *
     * @param file the file to read
     * @return the lines of the file, in order
     * @throws IOException if the file cannot be opened or read
     */
    private static List<String> readAllLines(File file) throws IOException {
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        }
        return lines;
    }

    /**
     * Finds the park's name in the saved lines, falling back to the default
     * name when the header is missing or damaged.
     *
     * @param lines the lines of the backup
     * @return the saved park name, or the default name
     */
    private static String parkNameIn(List<String> lines) {
        for (String line : lines) {
            String[] fields = split(line.trim());
            if (fields.length >= 2 && PARK_RECORD.equals(fields[0])
                    && !fields[1].isEmpty()) {
                return fields[1];
            }
        }
        return Park.DEFAULT_NAME;
    }

    /**
     * Splits one line into its values, trimming each one. An empty value is
     * kept, so a missing field is detected as an empty value rather than
     * silently shifting the rest of the line along.
     *
     * @param line the line to split
     * @return the trimmed values of the line
     */
    private static String[] split(String line) {
        String[] fields = line.split(SPLIT_REGEX, -1);
        for (int i = 0; i < fields.length; i++) {
            fields[i] = fields[i].trim();
        }
        return fields;
    }

    /**
     * Builds the record for one attraction, including the values that only a
     * ride or a show has.
     *
     * @param attraction the attraction to describe
     * @return the line to write
     */
    private static String attractionRecord(Attraction attraction) {
        StringBuilder record = new StringBuilder(ATTRACTION_RECORD);
        record.append(DELIMITER).append(attraction.getAttractionId());
        record.append(DELIMITER).append(attraction.getName());
        record.append(DELIMITER).append(attraction.getAttractionType().toUpperCase());
        record.append(DELIMITER).append(attraction.getMaxVisitorsPerCycle());
        record.append(DELIMITER).append(attraction.getCyclesRun());
        if (attraction instanceof Ride) {
            Ride ride = (Ride) attraction;
            record.append(DELIMITER).append(ride.getRideType());
            record.append(DELIMITER).append(ride.getMinimumHeightCm());
            record.append(DELIMITER).append(ride.isClosed());
            record.append(DELIMITER).append(ride.getLastInspectionResult());
        } else if (attraction instanceof Show) {
            Show show = (Show) attraction;
            record.append(DELIMITER).append(show.getDurationMinutes());
            record.append(DELIMITER).append(show.getVenue());
        }
        return record.toString();
    }

    /**
     * Builds the record for the member of staff operating an attraction.
     *
     * @param attraction the attraction whose operator is saved
     * @return the line to write
     */
    private static String staffRecord(Attraction attraction) {
        Staff operator = attraction.getOperator();
        return STAFF_RECORD + DELIMITER + attraction.getAttractionId()
                + DELIMITER + operator.getId() + DELIMITER + operator.getName()
                + DELIMITER + operator.getAge() + DELIMITER
                + operator.getJobTitle();
    }

    /**
     * Builds the values that identify a visitor in a waiting or history record.
     *
     * @param visitor the visitor to describe
     * @return the visitor's values, separated by the delimiter
     */
    private static String visitorFields(Visitor visitor) {
        return visitor.getId() + DELIMITER + visitor.getName() + DELIMITER
                + visitor.getAge() + DELIMITER + visitor.getTicketType();
    }

    /**
     * Builds an attraction from its ATTR record.
     *
     * @param fields the values of the record, starting with "ATTR"
     * @return the attraction
     * @throws IllegalArgumentException if the record is incomplete or the type
     *                                  is not one this park knows
     */
    private static Attraction buildAttraction(String[] fields) {
        if (fields.length < 6) {
            throw new IllegalArgumentException("an attraction record needs 6 values");
        }
        String attractionId = fields[1];
        String name = fields[2];
        String type = fields[3].toUpperCase();
        int perCycle = Integer.parseInt(fields[4]);
        int cyclesRun = Integer.parseInt(fields[5]);

        if ("RIDE".equals(type)) {
            if (fields.length < 10) {
                throw new IllegalArgumentException(
                        "a ride record needs 10 values, got " + fields.length);
            }
            Ride ride = new Ride(attractionId, name, perCycle, fields[6],
                    Integer.parseInt(fields[7]));
            ride.restoreInspectionState(Boolean.parseBoolean(fields[8]), fields[9]);
            ride.restoreCyclesRun(cyclesRun);
            return ride;
        }
        if ("SHOW".equals(type)) {
            if (fields.length < 8) {
                throw new IllegalArgumentException(
                        "a show record needs 8 values, got " + fields.length);
            }
            Show show = new Show(attractionId, name, perCycle,
                    Integer.parseInt(fields[6]), fields[7]);
            show.restoreCyclesRun(cyclesRun);
            return show;
        }
        throw new IllegalArgumentException("unknown attraction type \"" + fields[3] + "\"");
    }

    /**
     * Applies a staff, waiting or history record to the attraction it names.
     *
     * @param park   the park being restored
     * @param fields the values of the record
     * @throws IllegalArgumentException if the record is incomplete or names an
     *                                  attraction the park does not have
     */
    private static void applyDetail(Park park, String[] fields) {
        if (fields.length < 2) {
            throw new IllegalArgumentException("a record must name its attraction");
        }
        Attraction home = park.getAttraction(fields[1]);
        if (home == null) {
            throw new IllegalArgumentException("no attraction has the identifier "
                    + fields[1]);
        }
        switch (fields[0]) {
            case STAFF_RECORD:
                if (fields.length < 6) {
                    throw new IllegalArgumentException("a staff record needs 6 values");
                }
                home.assignOperator(new Staff(fields[2], fields[3],
                        Integer.parseInt(fields[4]), fields[5]));
                break;
            case WAITING_RECORD:
                home.restoreWaitingVisitor(readVisitor(fields));
                break;
            case HISTORY_RECORD:
                home.restoreHistoryVisitor(readVisitor(fields));
                break;
            default:
                throw new IllegalArgumentException("unknown record type \"" + fields[0] + "\"");
        }
    }

    /**
     * Rebuilds a visitor from a waiting or history record.
     *
     * @param fields the values of the record, starting with "WAIT" or "HIST"
     * @return the visitor
     * @throws IllegalArgumentException if the record is incomplete or invalid
     */
    private static Visitor readVisitor(String[] fields) {
        if (fields.length < 5) {
            throw new IllegalArgumentException("a visitor record needs 5 values");
        }
        int age = Integer.parseInt(fields[4]);
        if (fields.length > 5 && !fields[5].isEmpty()) {
            return new Visitor(fields[2], fields[3], age, fields[5]);
        }
        return new Visitor(fields[2], fields[3], age);
    }
}
