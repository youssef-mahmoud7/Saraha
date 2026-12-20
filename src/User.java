public class User {
    private int id;
    private String username;
    private String password;
    private ContactList contacts;
    private MessageList receivedMessages;
    private MessageStack sentMessages;
    private MessageQueue favoriteMessages;

    public User(int id, String username, String password) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.contacts = new ContactList();
        this.receivedMessages = new MessageList();
        this.sentMessages = new MessageStack();
        this.favoriteMessages = new MessageQueue();
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public ContactList getContacts() {
        return contacts;
    }

    public MessageList getReceivedMessages() {
        return receivedMessages;
    }

    public MessageStack getSentMessages() {
        return sentMessages;
    }

    public MessageQueue getFavoriteMessages() {
        return favoriteMessages;
    }
}