import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Main program for PROG2004 Assessment 2: a theme-park attraction and visitor
 * management system.
 *
 * <p>The program keeps one shared {@link Park} in memory. The top-level menu is
 * organised by the eight assessment parts: each menu number groups every
 * interaction that belongs to that part. A separate option replays the fixed
 * scripted demonstration for Parts 1-8 (used for the assessment video).</p>
 */
public class AssignmentTwo {

    private static final Scanner scanner = new Scanner(System.in);
    private static final ParkFileManager fileManager = new ParkFileManager();

    // Shared state used by the interactive menus.
    private static Park park = new Park();
    private static final List<Staff> staffList = new ArrayList<Staff>();
    private static final List<Visitor> visitorList = new ArrayList<Visitor>();
    private static final List<Restroom> restrooms = new ArrayList<Restroom>();

    public static void main(String[] args) {
        boolean running = true;

        while (running) {
            printMainMenu();

            if (!scanner.hasNextLine()) {
                System.out.println("No keyboard input available. Please run this program "
                        + "in a terminal (e.g. `java AssignmentTwo`).");
                break;
            }
            String choice = scanner.nextLine().trim();

            switch (choice) {
                // Part 1 - Modelling the park's people (staff and visitors)
                case "1":
                    part1Menu();
                    break;
                // Part 2 - Modelling the park's attractions and facilities
                case "2":
                    part2Menu();
                    break;
                // Part 3 - The waiting line (queue)
                case "3":
                    part3Menu();
                    break;
                // Part 4 - The visit history (record, search, order)
                case "4":
                    part4Menu();
                    break;
                // Part 5 - Operating an attraction (cycles)
                case "5":
                    part5Menu();
                    break;
                // Part 6 - Managing the park
                case "6":
                    part6Menu();
                    break;
                // Part 7 - Backing up and restoring the park
                case "7":
                    part7Menu();
                    break;
                // Part 8 - Running the park concurrently (thread pool)
                case "8":
                    part8Menu();
                    break;
                case "9":
                    runScriptedDemo();
                    break;
                case "0":
                    running = false;
                    System.out.println("Goodbye.");
                    break;
                default:
                    System.out.println("Invalid option, please try again.");
                    break;
            }
        }
        scanner.close();
    }

    // =====================================================================
    // Main menu (one entry per assessment part)
    // =====================================================================

    private static void printMainMenu() {
        System.out.println("\n========== Theme Park Management System ==========");
        System.out.println("1. Part 1 - Park people (staff and visitors)");
        System.out.println("2. Part 2 - Attractions and facilities (rides, shows, restrooms, inspection)");
        System.out.println("3. Part 3 - Waiting line (queue)");
        System.out.println("4. Part 4 - Visit history (record, search, order)");
        System.out.println("5. Part 5 - Operating an attraction (cycles)");
        System.out.println("6. Part 6 - Managing the park");
        System.out.println("7. Part 7 - Backup and restore");
        System.out.println("8. Part 8 - Run attractions concurrently");
        System.out.println("9. Scripted demonstration (Parts 1-8, fixed data)");
        System.out.println("0. Exit");
        System.out.print("Please choose an option: ");
    }

    // =====================================================================
    // Part 1 - Modelling the park's people
    // =====================================================================

    private static void part1Menu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n===== PART 1: PARK PEOPLE =====");
            System.out.println("1. Add staff member");
            System.out.println("2. Add visitor");
            System.out.println("3. List all staff");
            System.out.println("4. List visitors sorted by age");
            System.out.println("0. Back to main menu");
            String choice = readLine("Choose an option: ");
            switch (choice) {
                case "1":
                    addStaff();
                    break;
                case "2":
                    addVisitor();
                    break;
                case "3":
                    listStaff();
                    break;
                case "4":
                    listVisitorsByAge();
                    break;
                case "0":
                    back = true;
                    break;
                default:
                    System.out.println("Invalid option, please try again.");
                    break;
            }
        }
    }

    // =====================================================================
    // Part 2 - Modelling the park's attractions and facilities
    // =====================================================================

    private static void part2Menu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n===== PART 2: ATTRACTIONS AND FACILITIES =====");
            System.out.println("1. Add ride");
            System.out.println("2. Add show");
            System.out.println("3. Add restroom (toilet)");
            System.out.println("4. Assign operator to attraction");
            System.out.println("5. Remove operator from attraction");
            System.out.println("6. Inspect an item (ride or restroom)");
            System.out.println("7. List attractions and facilities");
            System.out.println("0. Back to main menu");
            String choice = readLine("Choose an option: ");
            switch (choice) {
                case "1":
                    addAttraction(true);
                    break;
                case "2":
                    addAttraction(false);
                    break;
                case "3":
                    addRestroom();
                    break;
                case "4":
                    assignOperator();
                    break;
                case "5":
                    removeOperator();
                    break;
                case "6":
                    inspectItem();
                    break;
                case "7":
                    listAttractionsAndFacilities();
                    break;
                case "0":
                    back = true;
                    break;
                default:
                    System.out.println("Invalid option, please try again.");
                    break;
            }
        }
    }

    // =====================================================================
    // Part 3 - The waiting line
    // =====================================================================

    private static void part3Menu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n===== PART 3: WAITING LINE =====");
            System.out.println("1. Add visitor to queue");
            System.out.println("2. Serve next visitor (remove from queue)");
            System.out.println("3. View waiting line");
            System.out.println("0. Back to main menu");
            String choice = readLine("Choose an option: ");
            switch (choice) {
                case "1":
                    addVisitorToQueue();
                    break;
                case "2":
                    serveNextVisitor();
                    break;
                case "3":
                    viewQueue();
                    break;
                case "0":
                    back = true;
                    break;
                default:
                    System.out.println("Invalid option, please try again.");
                    break;
            }
        }
    }

    // =====================================================================
    // Part 4 - The visit history
    // =====================================================================

    private static void part4Menu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n===== PART 4: VISIT HISTORY =====");
            System.out.println("1. Record a visitor into history");
            System.out.println("2. Check whether a visitor is already served");
            System.out.println("3. Report history count");
            System.out.println("4. View history (service order)");
            System.out.println("5. View history by age");
            System.out.println("6. View history by name, then ticket type");
            System.out.println("0. Back to main menu");
            String choice = readLine("Choose an option: ");
            switch (choice) {
                case "1":
                    recordVisitorToHistory();
                    break;
                case "2":
                    checkVisitorServed();
                    break;
                case "3":
                    showHistoryCount();
                    break;
                case "4":
                    viewHistory(1);
                    break;
                case "5":
                    viewHistory(2);
                    break;
                case "6":
                    viewHistory(3);
                    break;
                case "0":
                    back = true;
                    break;
                default:
                    System.out.println("Invalid option, please try again.");
                    break;
            }
        }
    }

    // =====================================================================
    // Part 5 - Operating an attraction
    // =====================================================================

    private static void part5Menu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n===== PART 5: OPERATING AN ATTRACTION =====");
            System.out.println("1. Run one cycle");
            System.out.println("2. View waiting line");
            System.out.println("3. View history");
            System.out.println("4. Show status (waiting, served, cycles run)");
            System.out.println("0. Back to main menu");
            String choice = readLine("Choose an option: ");
            switch (choice) {
                case "1":
                    runCycleAtAttraction();
                    break;
                case "2":
                    viewQueue();
                    break;
                case "3":
                    viewHistory(1);
                    break;
                case "4":
                    showAttractionStatus();
                    break;
                case "0":
                    back = true;
                    break;
                default:
                    System.out.println("Invalid option, please try again.");
                    break;
            }
        }
    }

    // =====================================================================
    // Part 6 - Managing the park
    // =====================================================================

    private static void part6Menu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n===== PART 6: MANAGING THE PARK =====");
            System.out.println("1. Find attraction by ID");
            System.out.println("2. Seats served per attraction");
            System.out.println("3. Distinct visitors across the park");
            System.out.println("4. Full park statistics");
            System.out.println("0. Back to main menu");
            String choice = readLine("Choose an option: ");
            switch (choice) {
                case "1":
                    findAttractionById();
                    break;
                case "2":
                    park.printServedCountPerAttraction();
                    break;
                case "3":
                    System.out.println("Distinct visitors admitted across the park: "
                            + park.getDistinctVisitorCount());
                    break;
                case "4":
                    parkStatistics();
                    break;
                case "0":
                    back = true;
                    break;
                default:
                    System.out.println("Invalid option, please try again.");
                    break;
            }
        }
    }

    // =====================================================================
    // Part 7 - Backup and restore
    // =====================================================================

    private static void part7Menu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n===== PART 7: BACKUP AND RESTORE =====");
            System.out.println("1. Save park to file");
            System.out.println("2. Load park from file");
            System.out.println("0. Back to main menu");
            String choice = readLine("Choose an option: ");
            switch (choice) {
                case "1":
                    savePark();
                    break;
                case "2":
                    loadPark();
                    break;
                case "0":
                    back = true;
                    break;
                default:
                    System.out.println("Invalid option, please try again.");
                    break;
            }
        }
    }

    // =====================================================================
    // Part 8 - Running the park concurrently
    // =====================================================================

    private static void part8Menu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n===== PART 8: RUNNING THE PARK CONCURRENTLY =====");
            System.out.println("1. Run all attractions concurrently");
            System.out.println("0. Back to main menu");
            String choice = readLine("Choose an option: ");
            switch (choice) {
                case "1":
                    runAllConcurrently();
                    break;
                case "0":
                    back = true;
                    break;
                default:
                    System.out.println("Invalid option, please try again.");
                    break;
            }
        }
    }

    // =====================================================================
    // Input helpers
    // =====================================================================

    private static String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            return "";
        }
        return scanner.nextLine().trim();
    }

    private static int readInt(String prompt) {
        while (true) {
            String input = readLine(prompt);
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a whole number.");
            }
        }
    }

    // =====================================================================
    // Part 1 actions
    // =====================================================================

    private static void addStaff() {
        System.out.println("\n-- Add staff member --");
        int id = readInt("Staff ID (numbers only): ");
        if (findStaffById(id) != null) {
            System.out.println("A staff member with ID " + id + " already exists.");
            return;
        }
        String name = readLine("Name: ");
        int age = readInt("Age: ");
        String role = readLine("Job title: ");
        staffList.add(new Staff(id, name, age, role));
        System.out.println("Staff added: " + staffList.get(staffList.size() - 1));
    }

    private static void addVisitor() {
        System.out.println("\n-- Add visitor --");
        int id = readInt("Visitor ID (numbers only): ");
        if (findVisitorById(id) != null) {
            System.out.println("A visitor with ID " + id + " already exists.");
            return;
        }
        String name = readLine("Name: ");
        int age = readInt("Age: ");
        String ticket = readLine("Ticket type (e.g. ADULT / CHILD): ");
        visitorList.add(new Visitor(id, name, age, ticket));
        System.out.println("Visitor added: " + visitorList.get(visitorList.size() - 1));
    }

    private static void listVisitorsByAge() {
        System.out.println("\n-- Visitors sorted by age --");
        if (visitorList.isEmpty()) {
            System.out.println("  (no visitors yet)");
            return;
        }
        List<Visitor> ordered = new ArrayList<Visitor>(visitorList);
        // Visitors are already Comparable by age, so no extra comparator is needed.
        Collections.sort(ordered);
        for (Visitor v : ordered) {
            System.out.println("  " + v);
        }
    }

    // =====================================================================
    // Part 2 actions
    // =====================================================================

    private static void addAttraction(boolean isRide) {
        if (isRide) {
            System.out.println("\n-- Add ride --");
        } else {
            System.out.println("\n-- Add show --");
        }
        String name = readLine("Attraction name: ");
        int batch = readInt("Maximum visitors per cycle: ");
        Attraction attraction;
        if (isRide) {
            attraction = new Ride(name, batch);
        } else {
            attraction = new Show(name, batch);
        }
        park.register(attraction);
    }

    private static void addRestroom() {
        System.out.println("\n-- Add restroom --");
        String id = readLine("Restroom ID (numbers only): ");
        String location = readLine("Location: ");
        Restroom restroom = new Restroom(id, location);
        restrooms.add(restroom);
        System.out.println("Restroom added: " + restroom);
    }

    private static void assignOperator() {
        System.out.println("\n-- Assign operator --");
        Attraction attraction = pickAttraction();
        if (attraction == null) {
            return;
        }
        Staff staff = pickStaff();
        if (staff == null) {
            return;
        }
        attraction.assignOperator(staff);
    }

    private static void removeOperator() {
        System.out.println("\n-- Remove operator --");
        Attraction attraction = pickAttraction();
        if (attraction != null) {
            attraction.removeOperator();
        }
    }

    private static void inspectItem() {
        System.out.println("\n-- Inspect an item --");
        Inspectable item = pickInspectable();
        if (item == null) {
            return;
        }
        Staff staff = pickStaff();
        if (staff == null) {
            return;
        }
        staff.performInspection(item);
    }

    private static void listAttractionsAndFacilities() {
        System.out.println("\n-- Attractions --");
        listAttractions();
        System.out.println("-- Restrooms --");
        if (restrooms.isEmpty()) {
            System.out.println("  (no restrooms yet)");
        } else {
            for (Restroom r : restrooms) {
                System.out.println("  " + r);
            }
        }
    }

    // =====================================================================
    // Part 3 actions
    // =====================================================================

    private static void addVisitorToQueue() {
        System.out.println("\n-- Add visitor to queue --");
        Attraction attraction = pickAttraction();
        if (attraction == null) {
            return;
        }
        Visitor visitor = pickVisitor();
        if (visitor == null) {
            return;
        }
        attraction.addToQueue(visitor);
    }

    private static void serveNextVisitor() {
        System.out.println("\n-- Serve next visitor --");
        Attraction attraction = pickAttraction();
        if (attraction != null) {
            attraction.pollNextVisitor();
        }
    }

    private static void viewQueue() {
        System.out.println("\n-- View queue --");
        Attraction attraction = pickAttraction();
        if (attraction != null) {
            attraction.printQueue();
        }
    }

    // =====================================================================
    // Part 4 actions
    // =====================================================================

    private static void recordVisitorToHistory() {
        System.out.println("\n-- Record visitor into history --");
        Attraction attraction = pickAttraction();
        if (attraction == null) {
            return;
        }
        Visitor visitor = pickVisitor();
        if (visitor == null) {
            return;
        }
        attraction.addToHistory(visitor);
    }

    private static void checkVisitorServed() {
        System.out.println("\n-- Check whether a visitor is served --");
        Attraction attraction = pickAttraction();
        if (attraction == null) {
            return;
        }
        Visitor visitor = pickVisitor();
        if (visitor == null) {
            return;
        }
        boolean served = attraction.hasServed(visitor);
        System.out.println("  " + visitor.getName() + " already served at "
                + attraction.getName() + "? " + served);
    }

    private static void showHistoryCount() {
        System.out.println("\n-- History count --");
        Attraction attraction = pickAttraction();
        if (attraction != null) {
            System.out.println("  History count for " + attraction.getName()
                    + ": " + attraction.getHistoryCount());
        }
    }

    /**
     * Views the history in a chosen order.
     *
     * @param order 1 = service order, 2 = by age, 3 = by name then ticket type
     */
    private static void viewHistory(int order) {
        System.out.println("\n-- View history --");
        Attraction attraction = pickAttraction();
        if (attraction == null) {
            return;
        }
        switch (order) {
            case 2:
                attraction.printHistoryByAge();
                break;
            case 3:
                attraction.printHistoryBySecondOrder();
                break;
            default:
                attraction.printHistory();
                break;
        }
    }

    // =====================================================================
    // Part 5 actions
    // =====================================================================

    private static void runCycleAtAttraction() {
        System.out.println("\n-- Run a cycle --");
        Attraction attraction = pickAttraction();
        if (attraction == null) {
            return;
        }
        int served = attraction.runCycle();
        // Add everyone served to the park-wide set (adding twice has no effect).
        for (Visitor v : attraction.getServedHistory()) {
            park.recordVisitor(v);
        }
        park.addServed(served);
    }

    private static void showAttractionStatus() {
        System.out.println("\n-- Attraction status --");
        Attraction attraction = pickAttraction();
        if (attraction != null) {
            System.out.println("  " + attraction.getName()
                    + " | waiting: " + attraction.getWaitingQueue().size()
                    + ", served: " + attraction.getHistoryCount()
                    + ", cycles run: " + attraction.getRunCount());
        }
    }

    // =====================================================================
    // Part 6 actions
    // =====================================================================

    private static void findAttractionById() {
        System.out.println("\n-- Find attraction by ID --");
        String id = readLine("Attraction ID: ");
        Attraction attraction = park.findById(id);
        if (attraction != null) {
            System.out.println(attraction);
        }
    }

    private static void parkStatistics() {
        System.out.println("\n-- Park statistics --");
        if (park.getAttractions().isEmpty()) {
            System.out.println("  (no attractions yet)");
            return;
        }
        park.printServedCountPerAttraction();
        System.out.println("Distinct visitors admitted across the park: "
                + park.getDistinctVisitorCount());
        park.printTotalServed();
    }

    // =====================================================================
    // Part 7 actions
    // =====================================================================

    private static void savePark() {
        System.out.println("\n-- Save park to file --");
        String file = readLine("File name (e.g. park-backup.csv): ");
        if (file.trim().isEmpty()) {
            System.out.println("File name cannot be blank.");
            return;
        }
        fileManager.save(park, file);
    }

    private static void loadPark() {
        System.out.println("\n-- Load park from file --");
        String file = readLine("File name (e.g. park-backup.csv): ");
        if (file.trim().isEmpty()) {
            System.out.println("File name cannot be blank.");
            return;
        }
        park = fileManager.load(file);
        rebuildPeopleAfterLoad();
        System.out.println("Park loaded. Attractions: " + park.getAttractions().size()
                + ", distinct visitors: " + park.getDistinctVisitorCount());
    }

    /**
     * Rebuilds the in-memory staff and visitor lists from the loaded park.
     */
    private static void rebuildPeopleAfterLoad() {
        staffList.clear();
        visitorList.clear();
        Set<Visitor> uniqueVisitors = new HashSet<Visitor>();
        for (Attraction a : park.getAttractions().values()) {
            if (a.getOperator() != null) {
                staffList.add(a.getOperator());
            }
            uniqueVisitors.addAll(a.getWaitingQueue());
            uniqueVisitors.addAll(a.getServedHistory());
        }
        visitorList.addAll(uniqueVisitors);
    }

    // =====================================================================
    // Part 8 action
    // =====================================================================

    private static void runAllConcurrently() {
        System.out.println("\n-- Run all attractions concurrently --");
        if (park.getAttractions().isEmpty()) {
            System.out.println("No attractions to run. Add some first.");
            return;
        }

        AtomicInteger parkWideTotal = new AtomicInteger(0);
        int poolSize = park.getAttractions().size();
        if (poolSize < 1) {
            poolSize = 1;
        }
        ExecutorService pool = Executors.newFixedThreadPool(poolSize);
        List<Future<Integer>> futures = new ArrayList<Future<Integer>>();

        for (Attraction attraction : park.getAttractions().values()) {
            futures.add(pool.submit(new AttractionTask(attraction, parkWideTotal)));
        }

        pool.shutdown();
        try {
            boolean finished = pool.awaitTermination(10, TimeUnit.SECONDS);
            System.out.println("All attractions finished? " + finished);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("[Concurrency] Wait was interrupted: " + e.getMessage());
        }

        int totalFromFutures = 0;
        for (Future<Integer> f : futures) {
            try {
                totalFromFutures += f.get().intValue();
            } catch (Exception e) {
                System.out.println("[Concurrency] Future error: " + e.getMessage());
            }
        }
        System.out.println("Park-wide visitors served (from cycles): " + totalFromFutures);
        System.out.println("Park-wide visitors served (atomic tally): " + parkWideTotal.get());
    }

    /**
     * One unit of concurrent work: run three cycles of a single attraction and
     * add its total to the shared tally.
     *
     * <p>This is written as a named class implementing {@link Callable} so the
     * task can be submitted to the thread pool and can return a result.</p>
     */
    private static class AttractionTask implements Callable<Integer> {

        private final Attraction attraction;
        private final AtomicInteger parkWideTotal;

        AttractionTask(Attraction attraction, AtomicInteger parkWideTotal) {
            this.attraction = attraction;
            this.parkWideTotal = parkWideTotal;
        }

        @Override
        public Integer call() {
            int served = 0;
            for (int cycle = 0; cycle < 3; cycle++) {
                served += attraction.runCycle();
            }
            for (Visitor v : attraction.getServedHistory()) {
                park.recordVisitor(v);
            }
            // Atomic, so parallel threads cannot lose an update.
            parkWideTotal.addAndGet(served);
            return Integer.valueOf(served);
        }
    }

    // =====================================================================
    // Lookup helpers
    // =====================================================================

    private static Staff findStaffById(int id) {
        for (Staff s : staffList) {
            if (s.getId() == id) {
                return s;
            }
        }
        return null;
    }

    private static Visitor findVisitorById(int id) {
        for (Visitor v : visitorList) {
            if (v.getId() == id) {
                return v;
            }
        }
        return null;
    }

    private static void listAttractions() {
        if (park.getAttractions().isEmpty()) {
            System.out.println("  (no attractions yet)");
            return;
        }
        for (Attraction a : park.getAttractions().values()) {
            System.out.println("  " + a);
        }
    }

    private static Attraction pickAttraction() {
        if (park.getAttractions().isEmpty()) {
            System.out.println("No attractions yet. Add one first.");
            return null;
        }
        listAttractions();
        String id = readLine("Attraction ID: ");
        return park.findById(id);
    }

    private static void listStaff() {
        if (staffList.isEmpty()) {
            System.out.println("  (no staff yet)");
            return;
        }
        for (Staff s : staffList) {
            System.out.println("  " + s);
        }
    }

    private static Staff pickStaff() {
        if (staffList.isEmpty()) {
            System.out.println("No staff yet. Add a staff member first.");
            return null;
        }
        listStaff();
        int id = readInt("Staff ID: ");
        Staff staff = findStaffById(id);
        if (staff == null) {
            System.out.println("No staff with ID " + id + ".");
        }
        return staff;
    }

    private static void listVisitors() {
        if (visitorList.isEmpty()) {
            System.out.println("  (no visitors yet)");
            return;
        }
        for (Visitor v : visitorList) {
            System.out.println("  " + v);
        }
    }

    private static Visitor pickVisitor() {
        if (visitorList.isEmpty()) {
            System.out.println("No visitors yet. Add a visitor first.");
            return null;
        }
        listVisitors();
        int id = readInt("Visitor ID: ");
        Visitor visitor = findVisitorById(id);
        if (visitor == null) {
            System.out.println("No visitor with ID " + id + ".");
        }
        return visitor;
    }

    private static Inspectable pickInspectable() {
        boolean any = false;
        for (Attraction a : park.getAttractions().values()) {
            if (a instanceof Ride) {
                System.out.println("  [Ride] " + a);
                any = true;
            }
        }
        for (Restroom r : restrooms) {
            System.out.println("  [Restroom] " + r);
            any = true;
        }
        if (!any) {
            System.out.println("No inspectable items yet. Add a ride or restroom first.");
            return null;
        }
        String id = readLine("Item ID: ");
        Attraction attraction = park.findById(id);
        if (attraction instanceof Ride) {
            return (Ride) attraction;
        }
        for (Restroom r : restrooms) {
            if (r.getId().equals(id)) {
                return r;
            }
        }
        System.out.println("No inspectable item with ID " + id + ".");
        return null;
    }

    // =====================================================================
    // Scripted demonstration (Parts 1-8, fixed data for the assessment video)
    // =====================================================================

    private static void runScriptedDemo() {
        System.out.println("\n########## SCRIPTED DEMONSTRATION (PARTS 1-8) ##########");
        part1();
        part2();
        part3();
        part4();
        part5();
        part6();
        part7();
        part8();
    }

    private static void part1() {
        System.out.println("\n================ PART 1: PARK PEOPLE ================");
        Staff anna = new Staff(1001, "Anna Lee", 34, "Senior Operator");
        Staff ben = new Staff(1002, "Ben Cole", 29, "Safety Inspector");
        System.out.println("Staff members:");
        System.out.println("  " + anna);
        System.out.println("  " + ben);

        Visitor tom = new Visitor(2001, "Tom Young", 12, "CHILD");
        List<Visitor> visitors = new ArrayList<Visitor>();
        visitors.add(tom);
        visitors.add(new Visitor(2002, "Sara Kim", 25, "ADULT"));
        visitors.add(new Visitor(2003, "Leo Wu", 40, "ADULT"));
        visitors.add(new Visitor(2004, "Mia Chen", 8, "CHILD"));
        visitors.add(new Visitor(2005, "Noah Li", 33, "ADULT"));
        visitors.add(new Visitor(2006, "Eva Sun", 17, "CHILD"));

        System.out.println("\nVisitors before ordering by age:");
        for (Visitor v : visitors) {
            System.out.println("  " + v);
        }

        Collections.sort(visitors);
        System.out.println("\nVisitors after ordering by age:");
        for (Visitor v : visitors) {
            System.out.println("  " + v);
        }

        Visitor duplicateTom = new Visitor(2001, "Tom Young", 12, "CHILD");
        System.out.println("\nIs Tom equal to the duplicate visitor with ID 2001? "
                + tom.equals(duplicateTom));
    }

    private static void part2() {
        System.out.println("\n================ PART 2: ATTRACTIONS ================");
        Staff anna = new Staff(1001, "Anna Lee", 34, "Senior Operator");
        Staff ben = new Staff(1002, "Ben Cole", 29, "Safety Inspector");

        Ride thunder = new Ride("Thunder Coaster", 3);
        Show magicStage = new Show("Magic Stage", 4);
        Restroom plazaRestroom = new Restroom("4001", "Main Plaza");

        System.out.println("\nCreated attractions and facility:");
        System.out.println("  " + thunder);
        System.out.println("  " + magicStage);
        System.out.println("  " + plazaRestroom);

        thunder.assignOperator(anna);
        thunder.removeOperator();

        System.out.println("\n-- Inspecting the ride --");
        ben.performInspection(thunder);
        System.out.println("Ride closed after inspection? " + thunder.isUnderInspection());

        System.out.println("\n-- Inspecting the restroom --");
        ben.performInspection(plazaRestroom);
        System.out.println("Restroom closed after inspection? " + plazaRestroom.isUnderInspection());
    }

    private static void part3() {
        System.out.println("\n================ PART 3: WAITING LINE ================");
        Staff anna = new Staff(1001, "Anna Lee", 34, "Senior Operator");
        Ride logFlume = new Ride("Log Flume", 2);
        logFlume.assignOperator(anna);

        logFlume.addToQueue(new Visitor(2001, "Tom Young", 12, "CHILD"));
        logFlume.addToQueue(new Visitor(2002, "Sara Kim", 25, "ADULT"));
        logFlume.addToQueue(new Visitor(2003, "Leo Wu", 40, "ADULT"));

        System.out.println("\nWaiting line after three visitors joined:");
        logFlume.printQueue();

        System.out.println("\nRemoving the next visitor to be served:");
        logFlume.pollNextVisitor();

        System.out.println("\nWaiting line after serving one visitor:");
        logFlume.printQueue();
    }

    private static void part4() {
        System.out.println("\n================ PART 4: VISIT HISTORY ================");
        Staff anna = new Staff(1001, "Anna Lee", 34, "Senior Operator");
        Ride ghostTrain = new Ride("Ghost Train", 4);
        ghostTrain.assignOperator(anna);

        Visitor sara = new Visitor(2002, "Sara Kim", 25, "ADULT");
        Visitor leo = new Visitor(2003, "Leo Wu", 40, "ADULT");
        Visitor noah = new Visitor(2005, "Noah Li", 33, "ADULT");
        Visitor mia = new Visitor(2004, "Mia Chen", 8, "CHILD");
        Visitor tom = new Visitor(2001, "Tom Young", 12, "CHILD");

        ghostTrain.addToHistory(sara);
        ghostTrain.addToHistory(leo);
        ghostTrain.addToHistory(noah);
        ghostTrain.addToHistory(mia);

        System.out.println("\nIs Tom already in the history? " + ghostTrain.hasServed(tom));
        System.out.println("Is Sara already in the history? " + ghostTrain.hasServed(sara));
        System.out.println("Number of visitors in history: " + ghostTrain.getHistoryCount());

        System.out.println("\nHistory in service order:");
        ghostTrain.printHistory();

        System.out.println("\nHistory ordered by age:");
        ghostTrain.printHistoryByAge();

        System.out.println("\nHistory ordered by name, then ticket type:");
        ghostTrain.printHistoryBySecondOrder();
    }

    private static void part5() {
        System.out.println("\n================ PART 5: RUNNING CYCLES ================");
        Staff anna = new Staff(1001, "Anna Lee", 34, "Senior Operator");
        Staff ben = new Staff(1002, "Ben Cole", 29, "Safety Inspector");

        Ride rafting = new Ride("River Rafting", 2);
        Show dolphinShow = new Show("Dolphin Show", 3);
        rafting.assignOperator(anna);
        dolphinShow.assignOperator(ben);

        rafting.addToQueue(new Visitor(2001, "Tom Young", 12, "CHILD"));
        rafting.addToQueue(new Visitor(2004, "Mia Chen", 8, "CHILD"));
        rafting.addToQueue(new Visitor(2006, "Eva Sun", 17, "CHILD"));
        dolphinShow.addToQueue(new Visitor(2002, "Sara Kim", 25, "ADULT"));

        System.out.println("\n-- Running a ride cycle --");
        rafting.runCycle();
        System.out.println("Ride waiting: " + rafting.getWaitingQueue().size()
                + ", served: " + rafting.getHistoryCount()
                + ", cycles run: " + rafting.getRunCount());

        System.out.println("\n-- Running a show cycle to a nearly empty house --");
        dolphinShow.runCycle();
        System.out.println("Show waiting: " + dolphinShow.getWaitingQueue().size()
                + ", served: " + dolphinShow.getHistoryCount()
                + ", cycles run: " + dolphinShow.getRunCount());

        System.out.println("\n-- Ride refuses: empty queue --");
        Ride emptyRide = new Ride("Old Carousel", 2);
        emptyRide.assignOperator(anna);
        emptyRide.runCycle();

        System.out.println("\n-- Ride refuses: closed for inspection --");
        emptyRide.startInspection();
        emptyRide.runCycle();
        emptyRide.finishInspection("Passed routine safety inspection");

        System.out.println("\n-- Show proceeds to an empty house --");
        Show emptyShow = new Show("Night Cabaret", 3);
        emptyShow.assignOperator(ben);
        emptyShow.runCycle();
    }

    private static void part6() {
        System.out.println("\n================ PART 6: PARK MANAGEMENT ================");
        Park demoPark = new Park();
        Ride ferris = new Ride("Ferris Wheel", 3);
        Show stage = new Show("Magic Stage", 4);
        Ride bumper = new Ride("Bumper Cars", 2);

        demoPark.register(ferris);
        demoPark.register(stage);
        demoPark.register(bumper);

        Attraction lookedUp = demoPark.findById(stage.getId());
        System.out.println("Looked-up attraction: " + lookedUp);

        Visitor tom = new Visitor(2001, "Tom Young", 12, "CHILD");
        Visitor mia = new Visitor(2004, "Mia Chen", 8, "CHILD");
        Visitor sara = new Visitor(2002, "Sara Kim", 25, "ADULT");
        Visitor leo = new Visitor(2003, "Leo Wu", 40, "ADULT");

        ferris.addToHistory(tom);
        ferris.addToHistory(mia);
        stage.addToHistory(sara);
        stage.addToHistory(tom);
        bumper.addToHistory(leo);

        demoPark.recordVisitor(tom);
        demoPark.recordVisitor(mia);
        demoPark.recordVisitor(sara);
        demoPark.recordVisitor(leo);

        System.out.println();
        demoPark.printServedCountPerAttraction();
        System.out.println("\nDistinct visitors admitted across the whole park: "
                + demoPark.getDistinctVisitorCount());
    }

    private static void part7() {
        System.out.println("\n================ PART 7: BACKUP AND RESTORE ================");
        Staff anna = new Staff(1001, "Anna Lee", 34, "Senior Operator");
        Staff ben = new Staff(1002, "Ben Cole", 29, "Safety Inspector");

        Park sourcePark = new Park();
        Ride shuttle = new Ride("Space Shuttle", 2);
        Show iceShow = new Show("Ice Show", 3);
        shuttle.assignOperator(anna);
        iceShow.assignOperator(ben);
        sourcePark.register(shuttle);
        sourcePark.register(iceShow);

        shuttle.addToQueue(new Visitor(2001, "Tom Young", 12, "CHILD"));
        shuttle.addToQueue(new Visitor(2006, "Eva Sun", 17, "CHILD"));
        shuttle.addToHistory(new Visitor(2004, "Mia Chen", 8, "CHILD"));
        shuttle.addToHistory(new Visitor(2003, "Leo Wu", 40, "ADULT"));
        iceShow.addToQueue(new Visitor(2002, "Sara Kim", 25, "ADULT"));
        iceShow.addToHistory(new Visitor(2005, "Noah Li", 33, "ADULT"));

        ParkFileManager demoFileManager = new ParkFileManager();
        String backupFile = "park-backup.csv";
        demoFileManager.save(sourcePark, backupFile);

        Park restoredPark = demoFileManager.load(backupFile);

        System.out.println("\n-- Comparing source and restored park --");
        for (Attraction source : sourcePark.getAttractions().values()) {
            Attraction restored = findByName(restoredPark, source.getName());
            if (restored == null) {
                System.out.println("  MISSING after restore: " + source.getName());
                continue;
            }
            boolean match = source.getWaitingQueue().size() == restored.getWaitingQueue().size()
                    && source.getHistoryCount() == restored.getHistoryCount();
            System.out.println("  " + source.getName()
                    + " | waiting now " + restored.getWaitingQueue().size()
                    + " (before saving: " + source.getWaitingQueue().size() + ")"
                    + " | served now " + restored.getHistoryCount()
                    + " (before saving: " + source.getHistoryCount() + ")"
                    + " | match=" + match);
        }

        System.out.println("\n-- Restoring from a missing file --");
        demoFileManager.load("does-not-exist.csv");

        System.out.println("\n-- Restoring from a corrupted file --");
        String corruptedFile = "corrupted-backup.csv";
        try {
            java.io.PrintWriter writer = new java.io.PrintWriter(corruptedFile);
            try {
                writer.println("ATTR,BROKEN,only-three-fields");
                writer.println("ATTR,SHOW,3999,Unknown Show,notanumber,1,NONE");
                writer.println("HIST,bad-id,2099,Bad Visitor,abc,ADULT");
            } finally {
                writer.close();
            }
        } catch (Exception e) {
            System.out.println("[Restore] Could not write corrupted test file: " + e.getMessage());
        }
        demoFileManager.load(corruptedFile);
    }

    private static Attraction findByName(Park park, String name) {
        for (Attraction a : park.getAttractions().values()) {
            if (a.getName().equals(name)) {
                return a;
            }
        }
        return null;
    }

    private static void part8() {
        System.out.println("\n================ PART 8: CONCURRENT PARK ================");
        Staff anna = new Staff(1001, "Anna Lee", 34, "Senior Operator");
        Staff ben = new Staff(1002, "Ben Cole", 29, "Safety Inspector");

        Ride speedCoaster = new Ride("Speed Coaster", 2);
        Show lightParade = new Show("Light Parade", 3);
        speedCoaster.assignOperator(anna);
        lightParade.assignOperator(ben);

        speedCoaster.addToQueue(new Visitor(2001, "Tom Young", 12, "CHILD"));
        speedCoaster.addToQueue(new Visitor(2004, "Mia Chen", 8, "CHILD"));
        speedCoaster.addToQueue(new Visitor(2006, "Eva Sun", 17, "CHILD"));
        lightParade.addToQueue(new Visitor(2002, "Sara Kim", 25, "ADULT"));
        lightParade.addToQueue(new Visitor(2005, "Noah Li", 33, "ADULT"));

        final AtomicInteger parkWideTotal = new AtomicInteger(0);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        List<Future<Integer>> futures = new ArrayList<Future<Integer>>();

        Attraction[] demoAttractions = {speedCoaster, lightParade};
        for (int i = 0; i < demoAttractions.length; i++) {
            final Attraction attraction = demoAttractions[i];
            futures.add(pool.submit(new Callable<Integer>() {
                @Override
                public Integer call() {
                    int served = 0;
                    for (int cycle = 0; cycle < 3; cycle++) {
                        served += attraction.runCycle();
                    }
                    parkWideTotal.addAndGet(served);
                    return Integer.valueOf(served);
                }
            }));
        }

        pool.shutdown();
        try {
            boolean finished = pool.awaitTermination(10, TimeUnit.SECONDS);
            System.out.println("\nAll attractions finished? " + finished);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("[Concurrency] Wait was interrupted: " + e.getMessage());
        }

        int totalFromFutures = 0;
        for (Future<Integer> f : futures) {
            try {
                totalFromFutures += f.get().intValue();
            } catch (Exception e) {
                System.out.println("[Concurrency] Future error: " + e.getMessage());
            }
        }
        System.out.println("Park-wide visitors served (from cycles): " + totalFromFutures);
        System.out.println("Park-wide visitors served (atomic tally): " + parkWideTotal.get());
    }
}