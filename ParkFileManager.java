import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Writes the whole park to a file and reads it back after a restart.
 *
 * <p>Module 5: file input/output and exception handling. One record per line,
 * values separated by commas. A missing file, a file that cannot be opened and
 * a malformed line are each handled separately: a single bad line is skipped
 * and reported, but it never stops the rest of the park from loading. All
 * streams are closed automatically with try-with-resources.</p>
 *
 * <p>Record formats:</p>
 * <ul>
 *   <li>{@code ATTR,type,id,name,batchSize,runCount,opId,opName,opAge,opJob}</li>
 *   <li>{@code ATTR,type,id,name,batchSize,runCount,NONE} when there is no operator</li>
 *   <li>{@code WAIT,attrId,visitorId,name,age,ticketType}</li>
 *   <li>{@code HIST,attrId,visitorId,name,age,ticketType}</li>
 * </ul>
 */
public class ParkFileManager {

    private static final String COMMA = ",";

    /**
     * Saves the park: attractions, their operators, waiting visitors and
     * served histories.
     *
     * @param park     the park to save
     * @param filePath the file to write to
     */
    public void save(Park park, String filePath) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            for (Attraction attraction : park.getAttractions().values()) {
                String type = "SHOW";
                if (attraction instanceof Ride) {
                    type = "RIDE";
                }
                Staff operator = attraction.getOperator();
                String opField = "NONE";
                if (operator != null) {
                    opField = operator.getId() + COMMA + operator.getName() + COMMA
                            + operator.getAge() + COMMA + operator.getJobTitle();
                }
                writer.write("ATTR" + COMMA + type + COMMA + attraction.getId() + COMMA
                        + attraction.getName() + COMMA + attraction.getBatchSize() + COMMA
                        + attraction.getRunCount() + COMMA + opField);
                writer.newLine();

                for (Visitor v : attraction.getWaitingQueue()) {
                    writer.write("WAIT" + COMMA + attraction.getId() + COMMA + v.getId() + COMMA
                            + v.getName() + COMMA + v.getAge() + COMMA + v.getTicketType());
                    writer.newLine();
                }
                for (Visitor v : attraction.getServedHistory()) {
                    writer.write("HIST" + COMMA + attraction.getId() + COMMA + v.getId() + COMMA
                            + v.getName() + COMMA + v.getAge() + COMMA + v.getTicketType());
                    writer.newLine();
                }
            }
            System.out.println("[Backup] Park successfully saved to: " + filePath);
        } catch (IOException e) {
            System.out.println("[Backup] Failed to save park to " + filePath + ": " + e.getMessage());
        }
    }

    /**
     * Rebuilds a complete, working park from a file.
     *
     * <p>A missing file, an unreadable file and individual malformed lines are
     * all tolerated, so the caller always receives a usable park.</p>
     *
     * @param filePath the file to read
     * @return the restored park, empty when nothing could be read
     */
    public Park load(String filePath) {
        Park park = new Park();
        File file = new File(filePath);

        if (!file.exists()) {
            System.out.println("[Restore] Backup file not found: " + filePath
                    + ". Started from an empty park.");
            return park;
        }

        Map<String, Attraction> byId = new HashMap<String, Attraction>();
        int badLines = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine();
            while (line != null) {
                if (line.trim().isEmpty() || line.startsWith("#")) {
                    line = reader.readLine();
                    continue;
                }
                try {
                    String[] fields = line.split(COMMA, -1);
                    String tag = fields[0];
                    if (tag.equals("ATTR")) {
                        loadAttraction(fields, park, byId);
                    } else if (tag.equals("WAIT")) {
                        Attraction attraction = byId.get(fields[1]);
                        if (attraction != null) {
                            attraction.addToQueue(buildVisitor(fields));
                        }
                    } else if (tag.equals("HIST")) {
                        Attraction attraction = byId.get(fields[1]);
                        if (attraction != null) {
                            attraction.addToHistory(buildVisitor(fields));
                        }
                    } else {
                        throw new IllegalArgumentException("unknown record tag: " + tag);
                    }
                } catch (RuntimeException e) {
                    badLines++;
                    System.out.println("[Restore] Skipping malformed line ("
                            + e.getMessage() + "): " + line);
                }
                line = reader.readLine();
            }
        } catch (FileNotFoundException e) {
            System.out.println("[Restore] File could not be opened: " + filePath);
            return park;
        } catch (IOException e) {
            System.out.println("[Restore] Could not read file " + filePath + ": " + e.getMessage());
            return park;
        }

        // Rebuild the park-wide set of distinct visitors from the restored histories.
        for (Attraction a : park.getAttractions().values()) {
            for (Visitor v : a.getServedHistory()) {
                park.recordVisitor(v);
            }
        }

        System.out.println("[Restore] Finished loading " + filePath + ". Malformed lines skipped: "
                + badLines + ".");
        return park;
    }

    /**
     * Rebuilds one attraction, its identifier, its cycle counter and its
     * operator from an ATTR record.
     *
     * <p>A valid record has either seven fields (no operator, last field NONE)
     * or ten fields (four extra operator fields).</p>
     *
     * @param fields the split fields of the record
     * @param park   the park being rebuilt
     * @param byId   a map used to attach later WAIT and HIST records
     */
    private void loadAttraction(String[] fields, Park park, Map<String, Attraction> byId) {
        if (fields.length != 7 && fields.length != 10) {
            throw new IllegalArgumentException("ATTR record needs 7 or 10 fields, got "
                    + fields.length);
        }
        String type = fields[1];
        String id = fields[2];
        String name = fields[3];
        int batchSize = Integer.parseInt(fields[4]);
        int runCount = Integer.parseInt(fields[5]);

        Attraction attraction;
        if (type.equals("RIDE")) {
            attraction = new Ride(name, batchSize);
        } else {
            attraction = new Show(name, batchSize);
        }
        attraction.restoreId(id);
        attraction.restoreRunCount(runCount);

        if (fields.length == 10) {
            Staff staff = new Staff(Integer.parseInt(fields[6]), fields[7],
                    Integer.parseInt(fields[8]), fields[9]);
            attraction.assignOperator(staff);
        }

        park.register(attraction);
        byId.put(id, attraction);
    }

    /**
     * Rebuilds a visitor from a WAIT or HIST record.
     * Fields: tag, attrId, id, name, age, ticket type.
     *
     * @param fields the split fields of the record
     * @return the visitor described by the record
     */
    private Visitor buildVisitor(String[] fields) {
        return new Visitor(Integer.parseInt(fields[2]), fields[3],
                Integer.parseInt(fields[4]), fields[5]);
    }
}