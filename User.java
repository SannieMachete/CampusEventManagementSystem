import java.io.Serializable;

// Abstract base class for User demonstrating inheritance
public abstract class User implements Serializable {
    private static final long serialVersionUID = 1L;
    protected String userId;
    protected String name;
    protected String role;

    public User(String userId, String name, String role) {
        this.userId = userId;
        this.name = name;
        this.role = role;
    }

    // Getters
    public String getUserId() { return userId; }
    public String getName() { return name; }
    public String getRole() { return role; }

    // Abstract method for polymorphism
    public abstract void displayMenu();

    @Override
    public String toString() {
        return "ID: " + userId + " | Name: " + name + " | Role: " + role;
    }
}