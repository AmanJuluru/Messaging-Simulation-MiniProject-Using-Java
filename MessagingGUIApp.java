import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.*;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

/**
 * Main class to run the graphical user interface (GUI) for the messaging system.
 * Uses Java Swing for the front-end and Serialization for data persistence.
 */
public class MessagingGUIApp extends JFrame {

    // --- Data Storage and Persistence ---
    private static final String DATA_FILE = "messaging_data.ser";
    private Map<String, User> userRegistry = new HashMap<>();
    private User activeUser;

    // --- GUI Components ---
    private JComboBox<User> userSelector;
    private JComboBox<User> recipientSelector;
    
    private JList<Message> messageList;
    private DefaultListModel<Message> listModel; 
    
    private JTextField searchField;
    private JButton deleteButton;
    
    private JTextField messageInputField;
    private JLabel statusLabel;

    public MessagingGUIApp() {
        super("Java Messaging Mini-Project (Search, Delete, Persistence)");
        
        loadData(); // Attempt to load data on startup
        
        if (userRegistry.isEmpty()) {
            setupDefaultUsers();
        }

        setupGUI();
        
        // Set the first user as active upon starting
        if (!userRegistry.isEmpty()) {
            activeUser = userRegistry.values().iterator().next();
            updateGUIState();
        }
    }

    /** Initializes the predefined users only if no saved data is found. */
    private void setupDefaultUsers() {
        // Updated to use Aman, Swarupa, and Aravind
        registerUser("Aman");
        registerUser("Swarupa");
        registerUser("Aravind");
        System.out.println("Default users initialized: Aman, Swarupa, Aravind.");
    }

    /** Registers a new user and adds them to the central user registry. */
    private User registerUser(String username) {
        User newUser = new User(username);
        userRegistry.put(newUser.getUserId(), newUser);
        return newUser;
    }
    
    // --- Persistence Methods ---

    /** Attempts to load the user registry from a serialized file. */
    @SuppressWarnings("unchecked")
    private void loadData() {
        try (FileInputStream fileIn = new FileInputStream(DATA_FILE);
             ObjectInputStream objIn = new ObjectInputStream(fileIn)) {
            
            userRegistry = (Map<String, User>) objIn.readObject();
            System.out.println("Data loaded successfully from " + DATA_FILE);
        } catch (FileNotFoundException e) {
            System.out.println("Data file not found. Starting with new data.");
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading data: " + e.getMessage());
            userRegistry = new HashMap<>(); 
        }
    }

    /** Saves the current user registry to a serialized file. */
    private void saveData() {
        try (FileOutputStream fileOut = new FileOutputStream(DATA_FILE);
             ObjectOutputStream objOut = new ObjectOutputStream(fileOut)) {
            
            objOut.writeObject(userRegistry);
            System.out.println("Data saved successfully to " + DATA_FILE);
        } catch (IOException e) {
            System.err.println("Error saving data: " + e.getMessage());
        }
    }

    /** Sets up all the Swing components and lays them out. */
    private void setupGUI() {
        // Use DO_NOTHING_ON_CLOSE to manually handle saving data before exiting
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE); 
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                saveData();
                System.exit(0);
            }
        });

        setSize(950, 600);
        setLayout(new BorderLayout(10, 10));

        // --- 1. Top Panel (User Selection & Status) ---
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        topPanel.setBorder(BorderFactory.createTitledBorder("Current User (Sender)"));

        userSelector = new JComboBox<>();
        userSelector.setPreferredSize(new Dimension(150, 30));
        for (User user : userRegistry.values()) {
            userSelector.addItem(user);
        }
        userSelector.addActionListener(e -> {
            activeUser = (User) userSelector.getSelectedItem();
            updateGUIState();
        });

        statusLabel = new JLabel("Status: Ready");
        statusLabel.setForeground(Color.BLUE);
        topPanel.add(userSelector);
        topPanel.add(statusLabel);
        add(topPanel, BorderLayout.NORTH);

        // --- 2. Center Panel (Message Display, Search, and Delete) ---
        
        listModel = new DefaultListModel<>();
        messageList = new JList<>(listModel);
        messageList.setFont(new Font("Monospaced", Font.PLAIN, 12));
        messageList.setBackground(new Color(240, 248, 255));
        JScrollPane scrollPane = new JScrollPane(messageList);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Conversation Log (Select a message to delete)"));

        // Search and Delete Controls
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchField = new JTextField(25);
        
        JButton searchButton = new JButton("Search");
        searchButton.setBackground(new Color(255, 165, 0)); // Orange
        searchButton.setForeground(Color.WHITE);
        searchButton.addActionListener(e -> updateGUIState());
        
        deleteButton = new JButton("Delete Selected");
        deleteButton.setBackground(new Color(220, 20, 60)); // Crimson
        deleteButton.setForeground(Color.WHITE);
        deleteButton.addActionListener(this::handleDelete);
        
        controlPanel.add(new JLabel("Search Text:"));
        controlPanel.add(searchField);
        controlPanel.add(searchButton);
        controlPanel.add(deleteButton);
        
        JPanel centerPanel = new JPanel(new BorderLayout(5, 5));
        centerPanel.add(controlPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        
        add(centerPanel, BorderLayout.CENTER);


        // --- 3. Bottom Panel (Input and Sending) ---
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BorderLayout(5, 5));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        
        recipientSelector = new JComboBox<>();
        recipientSelector.setPreferredSize(new Dimension(150, 30));
        for (User user : userRegistry.values()) {
            recipientSelector.addItem(user);
        }

        messageInputField = new JTextField(40);
        JButton sendButton = new JButton("Send");
        sendButton.setBackground(new Color(60, 179, 113));
        sendButton.setForeground(Color.WHITE);
        sendButton.setFocusPainted(false);
        sendButton.addActionListener(this::handleSend);

        inputPanel.add(new JLabel("To:"));
        inputPanel.add(recipientSelector);
        inputPanel.add(new JLabel("Message:"));
        inputPanel.add(messageInputField);
        inputPanel.add(sendButton);
        
        bottomPanel.add(inputPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        setLocationRelativeTo(null);
        setVisible(true);
    }
    
    /** Handles the logic when the Delete button is clicked. */
    private void handleDelete(ActionEvent e) {
        Message selectedMessage = messageList.getSelectedValue();
        if (selectedMessage == null) {
            JOptionPane.showMessageDialog(this, "Please select a message to delete from the list.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Delete the message from ALL user logs to keep chat history consistent.
        for (User user : userRegistry.values()) {
            user.deleteMessage(selectedMessage);
        }
        
        saveData(); 
        updateGUIState();
        statusLabel.setText("Status: Message permanently deleted and data saved.");
        statusLabel.setForeground(Color.RED);
    }

    /** Handles the logic when the Send button is clicked. */
    private void handleSend(ActionEvent e) {
        if (activeUser == null) return;

        User recipient = (User) recipientSelector.getSelectedItem();
        String content = messageInputField.getText().trim();

        if (recipient == null || content.isEmpty()) {
            statusLabel.setText("Status: Select recipient and enter message.");
            statusLabel.setForeground(Color.RED);
            return;
        }
        
        if (recipient.getUserId().equals(activeUser.getUserId())) {
            statusLabel.setText("Status: Cannot send message to yourself.");
            statusLabel.setForeground(Color.ORANGE);
            return;
        }

        sendMessage(activeUser.getUserId(), recipient.getUserId(), content);

        messageInputField.setText("");
        statusLabel.setText("Status: Message sent to " + recipient.getUsername() + "!");
        statusLabel.setForeground(new Color(0, 128, 0));
        saveData(); // Save data after every send operation
        updateGUIState();
    }
    
    /**
     * Updates the message display area (JList) based on the currently active user 
     * and the content of the search field.
     */
    private void updateGUIState() {
        if (activeUser == null) {
            listModel.clear();
            return;
        }

        // 1. Recipient Selector Update (Filter out active user)
        recipientSelector.removeAllItems();
        for (User user : userRegistry.values()) {
            if (!user.getUserId().equals(activeUser.getUserId())) {
                recipientSelector.addItem(user);
            }
        }
        
        // 2. Message List (Search/Filter Logic)
        listModel.clear();
        String searchTerm = searchField.getText().trim().toLowerCase();
        
        // Sort messages by timestamp before displaying
        List<Message> allMessages = activeUser.getInbox();
        allMessages.sort(Comparator.comparing(Message::getTimestamp));

        boolean foundMessages = false;
        
        for (Message msg : allMessages) {
            // Filter: check if content or sender matches the search term
            if (searchTerm.isEmpty() || 
                msg.getContent().toLowerCase().contains(searchTerm) || 
                msg.toString().toLowerCase().contains(searchTerm)) 
            {
                listModel.addElement(msg);
                foundMessages = true;
            }
        }
        
        // Display status messages if the list is empty
        if (!foundMessages && activeUser.getInbox().isEmpty()) {
             listModel.addElement(new Message("System", "Conversation log is empty."));
        } else if (!foundMessages && !searchTerm.isEmpty()) {
             listModel.addElement(new Message("System", "No messages match the search term '" + searchTerm + "'."));
        }


        // 3. Status Update
        statusLabel.setText("Status: Logged in as " + activeUser.getUsername());
        statusLabel.setForeground(Color.BLUE);
    }
    
    /** Core logic to simulate sending a message from one user to another. */
    public void sendMessage(String senderId, String recipientId, String content) {
        User recipient = userRegistry.get(recipientId);
        User sender = userRegistry.get(senderId);

        if (recipient == null || sender == null) {
            System.err.println("[ERROR] Recipient or Sender not found: " + recipientId + "/" + senderId);
            return;
        }

        Message newMessage = new Message(senderId, content);
        
        // Store the message in both the recipient's and sender's logs
        recipient.receiveMessage(newMessage);
        sender.receiveMessage(newMessage); 
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MessagingGUIApp::new);
    }
}