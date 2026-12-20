public class Contact {
    private int contactId;
    private int messagesCount;

    public Contact(int contactId, int messagesCount) {
        this.contactId = contactId;
        this.messagesCount = messagesCount;
    }

    public int getContactId() {
        return contactId;
    }

    public int getMessagesCount() {
        return messagesCount;
    }

    public void incrementMessages() {
        messagesCount++;
    }

    public void decrementMessages() {
        if (messagesCount > 0) {
            messagesCount--;
        }
    }
}
