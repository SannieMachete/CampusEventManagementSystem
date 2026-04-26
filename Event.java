import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedList;
import java.util.Queue;
import java.util.ArrayList;

public class Event implements Serializable {
    private static final long serialVersionUID = 1L;
    private int eventId;
    private String eventName;
    private LocalDate eventDate;
    private LocalTime eventTime;
    private String location;
    private int maxParticipants;
    private ArrayList<String> registeredParticipants;
    private Queue<String> waitlist;

    // Constructor
    public Event(int eventId, String eventName, LocalDate eventDate,
                 LocalTime eventTime, String location, int maxParticipants) {
        this.eventId = eventId;
        this.eventName = eventName;
        this.eventDate = eventDate;
        this.eventTime = eventTime;
        this.location = location;
        this.maxParticipants = maxParticipants;
        this.registeredParticipants = new ArrayList<>();
        this.waitlist = new LinkedList<>();
    }

    // Getters and Setters
    public int getEventId() { return eventId; }
    public void setEventId(int eventId) { this.eventId = eventId; }

    public String getEventName() { return eventName; }
    public void setEventName(String eventName) { this.eventName = eventName; }

    public LocalDate getEventDate() { return eventDate; }
    public void setEventDate(LocalDate eventDate) { this.eventDate = eventDate; }

    public LocalTime getEventTime() { return eventTime; }
    public void setEventTime(LocalTime eventTime) { this.eventTime = eventTime; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public int getMaxParticipants() { return maxParticipants; }
    public void setMaxParticipants(int maxParticipants) { this.maxParticipants = maxParticipants; }

    public ArrayList<String> getRegisteredParticipants() { return registeredParticipants; }
    public Queue<String> getWaitlist() { return waitlist; }

    public int getCurrentRegistrations() { return registeredParticipants.size(); }
    public int getWaitlistSize() { return waitlist.size(); }
    public boolean isFull() { return registeredParticipants.size() >= maxParticipants; }

    // Register a student
    public boolean registerStudent(String studentId) {
        if (registeredParticipants.contains(studentId)) {
            return false;
        }

        if (!isFull()) {
            registeredParticipants.add(studentId);
            return true;
        } else {
            waitlist.add(studentId);
            return false;
        }
    }

    // Cancel registration
    public boolean cancelRegistration(String studentId) {
        if (registeredParticipants.remove(studentId)) {
            return true; // Was registered
        } else if (waitlist.remove(studentId)) {
            return true; // Was waitlisted
        }
        return false; // Not found
    }

    // Get registration status
    public String getRegistrationStatus(String studentId) {
        if (registeredParticipants.contains(studentId)) {
            return "Registered";
        } else if (waitlist.contains(studentId)) {
            return "Waitlisted (Position: " + getWaitlistPosition(studentId) + ")";
        }
        return "Not registered";
    }

    private int getWaitlistPosition(String studentId) {
        int position = 1;
        for (String id : waitlist) {
            if (id.equals(studentId)) {
                return position;
            }
            position++;
        }
        return -1;
    }

    // Promote next from waitlist
    public String promoteFromWaitlist() {
        if (!waitlist.isEmpty()) {
            String promotedStudent = waitlist.poll();
            registeredParticipants.add(promotedStudent);
            return promotedStudent;
        }
        return null;
    }

    @Override
    public String toString() {
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

        return String.format("ID: %d | %s | %s %s | %s | Registrations: %d/%d | Waitlist: %d",
                eventId, eventName, eventDate.format(dateFormatter),
                eventTime.format(timeFormatter), location,
                registeredParticipants.size(), maxParticipants, waitlist.size());
    }

    public String getFullDetails() {
        StringBuilder sb = new StringBuilder();
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

        sb.append("\n=== Event Details ===\n");
        sb.append("Event ID: ").append(eventId).append("\n");
        sb.append("Event Name: ").append(eventName).append("\n");
        sb.append("Date: ").append(eventDate.format(dateFormatter)).append("\n");
        sb.append("Time: ").append(eventTime.format(timeFormatter)).append("\n");
        sb.append("Location: ").append(location).append("\n");
        sb.append("Capacity: ").append(registeredParticipants.size()).append("/").append(maxParticipants).append("\n");
        sb.append("Waitlist Size: ").append(waitlist.size()).append("\n");

        if (!registeredParticipants.isEmpty()) {
            sb.append("\nRegistered Participants:\n");
            for (String id : registeredParticipants) {
                sb.append("  - ").append(id).append("\n");
            }
        }

        if (!waitlist.isEmpty()) {
            sb.append("\nWaitlist:\n");
            int pos = 1;
            for (String id : waitlist) {
                sb.append("  ").append(pos++).append(". ").append(id).append("\n");
            }
        }

        return sb.toString();
    }
}