public class WaitlistPromotionThread extends Thread {
    private Event event;
    private String cancelledStudentId;
    private EventManager eventManager;

    public WaitlistPromotionThread(Event event, String cancelledStudentId, EventManager eventManager) {
        this.event = event;
        this.cancelledStudentId = cancelledStudentId;
        this.eventManager = eventManager;
    }

    @Override
    public void run() {
        try {
            // Simulate background processing delay
            Thread.sleep(1000);

            String promotedStudent = event.promoteFromWaitlist();
            if (promotedStudent != null) {
                System.out.println("\n=== NOTIFICATION ===");
                System.out.println("Registration cancelled. Student " + promotedStudent + " has been promoted from the waitlist to the event!");
                System.out.println("Event: " + event.getEventName());
                System.out.println("===================\n");

                // Save changes after promotion
                eventManager.saveAllData();
            }
        } catch (InterruptedException e) {
            System.out.println("Waitlist promotion thread interrupted: " + e.getMessage());
        }
    }
}