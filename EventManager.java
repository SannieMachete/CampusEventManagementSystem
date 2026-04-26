import java.io.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

public class EventManager {
    private Map<Integer, Event> events;
    private Map<String, User> users;
    private static final String EVENTS_FILE = "events.dat";
    private static final String USERS_FILE = "users.dat";

    public EventManager() {
        events = new HashMap<>();
        users = new HashMap<>();
        loadAllData();
        initializeDefaultUsers();
    }

    private void initializeDefaultUsers() {
        if (users.isEmpty()) {
            users.put("S001", new Student("S001", "Thabisile Thwala"));
            users.put("S002", new Student("S002", "Jane Smith"));
            users.put("S003", new Student("S003", "Bob Williams"));
            users.put("ST001", new Staff("ST001", "Prof. Dumisani"));
            users.put("ST002", new Staff("ST002", "Dr. King"));
            saveAllData();
        }
    }

    // Authentication
    public User authenticate(String userId, String role) {
        User user = users.get(userId);
        if (user != null && user.getRole().equalsIgnoreCase(role)) {
            return user;
        }
        return null;
    }

    // Event CRUD operations
    public boolean createEvent(int eventId, String name, LocalDate date,
                               LocalTime time, String location, int maxParticipants) {
        if (events.containsKey(eventId)) {
            return false; // Event ID already exists
        }

        Event event = new Event(eventId, name, date, time, location, maxParticipants);
        events.put(eventId, event);
        saveAllData();
        return true;
    }

    public boolean updateEvent(int eventId, String name, LocalTime time, String location) {
        Event event = events.get(eventId);
        if (event == null) return false;

        if (name != null && !name.trim().isEmpty()) event.setEventName(name);
        if (time != null) event.setEventTime(time);
        if (location != null && !location.trim().isEmpty()) event.setLocation(location);

        saveAllData();
        return true;
    }

    public boolean cancelEvent(int eventId) {
        Event removed = events.remove(eventId);
        if (removed != null) {
            saveAllData();
            return true;
        }
        return false;
    }

    public Event getEvent(int eventId) {
        return events.get(eventId);
    }

    public Collection<Event> getAllEvents() {
        return events.values();
    }

    // Registration operations
    public String registerForEvent(int eventId, String studentId) {
        Event event = events.get(eventId);
        if (event == null) {
            return "Event not found!";
        }

        // Check if already registered or waitlisted
        String status = event.getRegistrationStatus(studentId);
        if (!status.equals("Not registered")) {
            return "You are already " + status.toLowerCase() + " for this event!";
        }

        boolean registered = event.registerStudent(studentId);
        saveAllData();

        if (registered) {
            return "Successfully registered for " + event.getEventName() + "!";
        } else {
            return "Event is full. You have been added to the waitlist for " + event.getEventName() + "!";
        }
    }

    public String cancelRegistration(int eventId, String studentId) {
        Event event = events.get(eventId);
        if (event == null) {
            return "Event not found!";
        }

        String oldStatus = event.getRegistrationStatus(studentId);
        if (oldStatus.equals("Not registered")) {
            return "You are not registered for this event!";
        }

        boolean cancelled = event.cancelRegistration(studentId);
        if (cancelled) {
            saveAllData();

            // Start background thread for waitlist promotion
            if (oldStatus.equals("Registered")) {
                WaitlistPromotionThread promotionThread = new WaitlistPromotionThread(event, studentId, this);
                promotionThread.start();
                return "Registration cancelled successfully!";
            } else {
                return "Removed from waitlist successfully!";
            }
        }

        return "Failed to cancel registration!";
    }

    public String getRegistrationStatus(int eventId, String studentId) {
        Event event = events.get(eventId);
        if (event == null) {
            return "Event not found!";
        }
        return event.getRegistrationStatus(studentId);
    }

    // View participants and waitlists (for staff)
    public void viewEventParticipants(int eventId) {
        Event event = events.get(eventId);
        if (event == null) {
            System.out.println("Event not found!");
            return;
        }
        System.out.println(event.getFullDetails());
    }

    // Search operations
    public List<Event> searchByName(String searchTerm) {
        List<Event> results = new ArrayList<>();
        String lowerSearch = searchTerm.toLowerCase().trim();

        for (Event event : events.values()) {
            if (event.getEventName().toLowerCase().contains(lowerSearch)) {
                results.add(event);
            }
        }
        return results;
    }

    public List<Event> searchByDate(LocalDate date) {
        List<Event> results = new ArrayList<>();

        for (Event event : events.values()) {
            if (event.getEventDate().equals(date)) {
                results.add(event);
            }
        }
        return results;
    }

    // Sort operations
    public List<Event> sortEventsByName() {
        List<Event> sortedList = new ArrayList<>(events.values());
        sortedList.sort(Comparator.comparing(Event::getEventName));
        return sortedList;
    }

    public List<Event> sortEventsByDate() {
        List<Event> sortedList = new ArrayList<>(events.values());
        sortedList.sort(Comparator.comparing(Event::getEventDate));
        return sortedList;
    }

    // Display methods
    public void displayAllEvents() {
        if (events.isEmpty()) {
            System.out.println("\nNo events found.");
            return;
        }

        System.out.println("\n=== All Events ===");
        for (Event event : events.values()) {
            System.out.println(event);
        }
    }

    public void displayEvents(List<Event> eventList) {
        if (eventList.isEmpty()) {
            System.out.println("\nNo events found.");
            return;
        }

        for (Event event : eventList) {
            System.out.println(event);
        }
    }

    // Data persistence
    @SuppressWarnings("unchecked")
    private void loadAllData() {
        loadEvents();
        loadUsers();
    }

    private void loadEvents() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(EVENTS_FILE))) {
            events = (Map<Integer, Event>) ois.readObject();
            System.out.println("Events loaded successfully.");
        } catch (FileNotFoundException e) {
            System.out.println("No existing events file found. Starting fresh.");
            events = new HashMap<>();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error loading events: " + e.getMessage());
            events = new HashMap<>();
        }
    }

    @SuppressWarnings("unchecked")
    private void loadUsers() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(USERS_FILE))) {
            users = (Map<String, User>) ois.readObject();
            System.out.println("Users loaded successfully.");
        } catch (FileNotFoundException e) {
            System.out.println("No existing users file found. Starting fresh.");
            users = new HashMap<>();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error loading users: " + e.getMessage());
            users = new HashMap<>();
        }
    }

    public void saveAllData() {
        saveEvents();
        saveUsers();
    }

    private void saveEvents() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(EVENTS_FILE))) {
            oos.writeObject(events);
        } catch (IOException e) {
            System.out.println("Error saving events: " + e.getMessage());
        }
    }

    private void saveUsers() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(USERS_FILE))) {
            oos.writeObject(users);
        } catch (IOException e) {
            System.out.println("Error saving users: " + e.getMessage());
        }
    }
}