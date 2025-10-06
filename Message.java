import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Represents a single message in the system.
 * This class must be Serializable to be saved to disk, enabling persistence.
 */
public class Message implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String senderId;
    private final String content;
    private final LocalDateTime timestamp;

    /**
     * Constructor for creating a new Message.
     * @param senderId The ID of the user who sent the message.
     * @param content The text content of the message.
     */
    public Message(String senderId, String content) {
        this.senderId = senderId;
        this.content = content;
        // Automatically set the timestamp upon creation
        this.timestamp = LocalDateTime.now();
    }

    // --- Getters ---

    public String getSenderId() {
        return senderId;
    }

    public String getContent() {
        return content;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    /**
     * Provides a readable string representation of the Message object for the JList.
     */
    @Override
    public String toString() {
        // Use the first 8 characters of the sender ID for display reference
        String shortSenderId = senderId.length() >= 8 ? senderId.substring(0, 8) : senderId; 
        
        return String.format(
            "[%s] From: %s | Content: \"%s\"",
            timestamp.toLocalTime().withNano(0), // Clean up timestamp for display
            shortSenderId,
            content
        );
    }
}