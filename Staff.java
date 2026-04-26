public class Staff extends User {
    private static final long serialVersionUID = 1L;

    public Staff(String userId, String name) {
        super(userId, name, "Staff");
    }

    @Override
    public void displayMenu() {
        System.out.println("\n=== Staff Menu ===");
        System.out.println("1. Create Event");
        System.out.println("2. Update Event Details");
        System.out.println("3. Cancel Event");
        System.out.println("4. View All Events");
        System.out.println("5. View Participants & Waitlists");
        System.out.println("6. Search Events");
        System.out.println("7. Sort Events");
        System.out.println("8. Logout");
        System.out.print("Choose option: ");
    }
}