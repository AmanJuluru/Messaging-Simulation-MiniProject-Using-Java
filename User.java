import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Represents a user within the messaging system.
 * This class must be Serializable to be saved to disk.
 */
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String userId;
    private final String username;
    private final List<Message> inbox; // Stores both sent and received messages

    /**
     * Constructor for creating a new User.
     * @param username The display name of the user.
     */
    public User(String username) {
        // Generates a unique ID
        this.userId = UUID.randomUUID().toString(); 
        this.username = username;
        this.inbox = new ArrayList<>();
    }

    // --- Core Methods ---

    /**
     * Adds a message to this user's inbox/conversation log.
     * @param message The Message object received or sent.
     */
    public void receiveMessage(Message message) {
        inbox.add(message);
    }
    
    /**
     * Removes a specific message object from the user's conversation log.
     * @param message The Message object to remove.
     */
    public void deleteMessage(Message message) {
        inbox.remove(message);
    }

    // --- Getters ---

    public String getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public List<Message> getInbox() {
        return inbox;
    }

    /**
     * Override toString to display username in GUI components (like JComboBox).
     */
    @Override
    public String toString() {
        return username;
    }
}