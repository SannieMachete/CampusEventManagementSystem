import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Scanner;

public class CampusEventManagementSystem {
    private static EventManager eventManager;
    private static Scanner scanner;
    private static User currentUser;

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("  CAMPUS EVENT MANAGEMENT SYSTEM");
        System.out.println("========================================");

        eventManager = new EventManager();
        scanner = new Scanner(System.in);

        while (true) {
            if (currentUser == null) {
                login();
            } else {
                currentUser.displayMenu();
                int choice = getIntInput();

                if (currentUser.getRole().equals("Student")) {
                    handleStudentMenu(choice);
                } else if (currentUser.getRole().equals("Staff")) {
                    handleStaffMenu(choice);
                }
            }
        }
    }

    private static void login() {
        System.out.println("\n--- Login ---");
        System.out.print("Enter User ID (e.g., S001 for Student, ST001 for Staff): ");
        String userId = scanner.nextLine().trim();

        System.out.print("Select Role (Student/Staff): ");
        String role = scanner.nextLine().trim();

        if (!InputValidator.isValidRole(role)) {
            System.out.println("Invalid role! Please enter 'Student' or 'Staff'.");
            return;
        }

        currentUser = eventManager.authenticate(userId, role);

        if (currentUser == null) {
            System.out.println("Authentication failed! Invalid User ID or Role.");
            System.out.println("Demo Users: S001, S002, S003 (Students) | ST001, ST002 (Staff)");
        } else {
            System.out.println("\nWelcome, " + currentUser.getName() + " (" + currentUser.getRole() + ")!");
        }
    }

    private static void handleStudentMenu(int choice) {
        switch (choice) {
            case 1:
                viewAvailableEvents();
                break;
            case 2:
                registerForEvent();
                break;
            case 3:
                cancelRegistration();
                break;
            case 4:
                viewRegistrationStatus();
                break;
            case 5:
                searchEvents();
                break;
            case 6:
                logout();
                break;
            default:
                System.out.println("Invalid option! Please try again.");
        }
    }

    private static void handleStaffMenu(int choice) {
        switch (choice) {
            case 1:
                createEvent();
                break;
            case 2:
                updateEvent();
                break;
            case 3:
                cancelEvent();
                break;
            case 4:
                viewAllEvents();
                break;
            case 5:
                viewParticipantsAndWaitlists();
                break;
            case 6:
                searchEvents();
                break;
            case 7:
                sortEvents();
                break;
            case 8:
                logout();
                break;
            default:
                System.out.println("Invalid option! Please try again.");
        }
    }

    private static void viewAvailableEvents() {
        System.out.println("\n=== Available Events ===");
        eventManager.displayAllEvents();
    }

    private static void registerForEvent() {
        eventManager.displayAllEvents();
        System.out.print("\nEnter Event ID to register: ");
        int eventId = getIntInput();

        String result = eventManager.registerForEvent(eventId, currentUser.getUserId());
        System.out.println(result);

        // Small delay to allow thread to show promotion notification if any
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static void cancelRegistration() {
        eventManager.displayAllEvents();
        System.out.print("\nEnter Event ID to cancel registration: ");
        int eventId = getIntInput();

        String result = eventManager.cancelRegistration(eventId, currentUser.getUserId());
        System.out.println(result);

        // Small delay to allow thread to show promotion notification if any
        try {
            Thread.sleep(1500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static void viewRegistrationStatus() {
        System.out.print("\nEnter Event ID: ");
        int eventId = getIntInput();

        String status = eventManager.getRegistrationStatus(eventId, currentUser.getUserId());
        System.out.println("Registration Status: " + status);
    }

    private static void createEvent() {
        System.out.println("\n=== Create New Event ===");

        // Event ID
        int eventId;
        while (true) {
            System.out.print("Event ID (unique integer): ");
            String input = scanner.nextLine().trim();
            if (InputValidator.isValidEventId(input)) {
                eventId = Integer.parseInt(input);
                if (eventManager.getEvent(eventId) == null) {
                    break;
                } else {
                    System.out.println("Event ID already exists! Please use a unique ID.");
                }
            } else {
                System.out.println("Invalid ID! Please enter a positive integer.");
            }
        }

        // Event Name
        String eventName;
        while (true) {
            System.out.print("Event Name: ");
            eventName = scanner.nextLine().trim();
            if (InputValidator.isNonEmpty(eventName)) {
                break;
            } else {
                System.out.println("Event name cannot be empty!");
            }
        }

        // Event Date
        LocalDate eventDate = null;
        while (eventDate == null) {
            System.out.print("Event Date (dd/mm/yyyy): ");
            String dateStr = scanner.nextLine().trim();
            if (InputValidator.isValidDate(dateStr)) {
                eventDate = InputValidator.parseDate(dateStr);
            } else {
                System.out.println("Invalid date format! Please use dd/mm/yyyy.");
            }
        }

        // Event Time
        LocalTime eventTime = null;
        while (eventTime == null) {
            System.out.print("Event Time (HH:mm): ");
            String timeStr = scanner.nextLine().trim();
            if (InputValidator.isValidTime(timeStr)) {
                eventTime = InputValidator.parseTime(timeStr);
            } else {
                System.out.println("Invalid time format! Please use HH:mm (24-hour format).");
            }
        }

        // Location
        String location;
        while (true) {
            System.out.print("Location: ");
            location = scanner.nextLine().trim();
            if (InputValidator.isNonEmpty(location)) {
                break;
            } else {
                System.out.println("Location cannot be empty!");
            }
        }

        // Max Participants
        int maxParticipants;
        while (true) {
            System.out.print("Maximum Participants: ");
            String input = scanner.nextLine().trim();
            if (InputValidator.isValidMaxParticipants(input)) {
                maxParticipants = Integer.parseInt(input);
                break;
            } else {
                System.out.println("Invalid input! Please enter a positive number.");
            }
        }

        boolean success = eventManager.createEvent(eventId, eventName, eventDate, eventTime, location, maxParticipants);
        if (success) {
            System.out.println("Event created successfully!");
        } else {
            System.out.println("Failed to create event!");
        }
    }

    private static void updateEvent() {
        eventManager.displayAllEvents();
        System.out.print("\nEnter Event ID to update: ");
        int eventId = getIntInput();

        Event event = eventManager.getEvent(eventId);
        if (event == null) {
            System.out.println("Event not found!");
            return;
        }

        System.out.println("Updating event: " + event.getEventName());
        System.out.print("New Name (press Enter to keep '" + event.getEventName() + "'): ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) name = null;

        LocalTime newTime = null;
        System.out.print("New Time (HH:mm) (press Enter to keep '" + event.getEventTime() + "'): ");
        String timeStr = scanner.nextLine().trim();
        if (!timeStr.isEmpty()) {
            if (InputValidator.isValidTime(timeStr)) {
                newTime = InputValidator.parseTime(timeStr);
            } else {
                System.out.println("Invalid time format! Keeping existing time.");
            }
        }

        System.out.print("New Location (press Enter to keep '" + event.getLocation() + "'): ");
        String location = scanner.nextLine().trim();
        if (location.isEmpty()) location = null;

        boolean success = eventManager.updateEvent(eventId, name, newTime, location);
        if (success) {
            System.out.println("Event updated successfully!");
        } else {
            System.out.println("Failed to update event!");
        }
    }

    private static void cancelEvent() {
        eventManager.displayAllEvents();
        System.out.print("\nEnter Event ID to cancel: ");
        int eventId = getIntInput();

        boolean success = eventManager.cancelEvent(eventId);
        if (success) {
            System.out.println("Event cancelled successfully!");
        } else {
            System.out.println("Event not found!");
        }
    }

    private static void viewAllEvents() {
        eventManager.displayAllEvents();
    }

    private static void viewParticipantsAndWaitlists() {
        eventManager.displayAllEvents();
        System.out.print("\nEnter Event ID to view details: ");
        int eventId = getIntInput();
        eventManager.viewEventParticipants(eventId);
    }

    private static void searchEvents() {
        System.out.println("\n=== Search Events ===");
        System.out.println("1. Search by Name");
        System.out.println("2. Search by Date");
        System.out.print("Choose search type: ");
        int choice = getIntInput();

        switch (choice) {
            case 1:
                System.out.print("Enter event name (or partial): ");
                String searchTerm = scanner.nextLine().trim();
                List<Event> nameResults = eventManager.searchByName(searchTerm);
                System.out.println("\nSearch Results:");
                eventManager.displayEvents(nameResults);
                break;
            case 2:
                System.out.print("Enter date (dd/mm/yyyy): ");
                String dateStr = scanner.nextLine().trim();
                if (InputValidator.isValidDate(dateStr)) {
                    LocalDate date = InputValidator.parseDate(dateStr);
                    List<Event> dateResults = eventManager.searchByDate(date);
                    System.out.println("\nSearch Results:");
                    eventManager.displayEvents(dateResults);
                } else {
                    System.out.println("Invalid date format!");
                }
                break;
            default:
                System.out.println("Invalid choice!");
        }
    }

    private static void sortEvents() {
        System.out.println("\n=== Sort Events ===");
        System.out.println("1. Sort by Name");
        System.out.println("2. Sort by Date");
        System.out.print("Choose sort type: ");
        int choice = getIntInput();

        List<Event> sortedEvents;
        switch (choice) {
            case 1:
                sortedEvents = eventManager.sortEventsByName();
                System.out.println("\nEvents sorted by Name:");
                eventManager.displayEvents(sortedEvents);
                break;
            case 2:
                sortedEvents = eventManager.sortEventsByDate();
                System.out.println("\nEvents sorted by Date:");
                eventManager.displayEvents(sortedEvents);
                break;
            default:
                System.out.println("Invalid choice!");
        }
    }

    private static void logout() {
        System.out.println("\nLogging out... Goodbye, " + currentUser.getName() + "!");
        currentUser = null;
    }

    private static int getIntInput() {
        while (true) {
            try {
                int input = Integer.parseInt(scanner.nextLine().trim());
                return input;
            } catch (NumberFormatException e) {
                System.out.print("Invalid input! Please enter a number: ");
            }
        }
    }
}