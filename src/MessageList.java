
import java.util.ArrayList;

public class MessageList {

    private ArrayList<Message> messages;

    public MessageList() {
        messages = new ArrayList<>();
    }

    public void append(Message msg) {
        messages.add(msg);
    }

    public void deleteById(int msgId) {
        for (int i = 0; i < messages.size(); i++) {
            if (messages.get(i).getId() == msgId) {
                messages.remove(i);
                return;
            }
        }
    }

    public boolean hasMessageFrom(int senderId) {
        for (Message msg : messages) {
            if (msg.getSenderId() == senderId) {
                return true;
            }
        }
        return false;
    }

    public int countMessagesFrom(int senderId) {
        int total = 0;

        for (Message msg : messages) {
            if (msg.getSenderId() == senderId) {
                total++;
            }
        }

        return total;
    }

    public Message findById(int msgId) {
        for (Message msg : messages) {
            if (msg.getId() == msgId) {
                return msg;
            }
        }
        return null;
    }

    public void displayAll() {
        if (messages.isEmpty()) {
            System.out.println("No received messages.");
            return;
        }

        for (Message msg : messages) {
            System.out.println("Msg ID: " + msg.getId()
                    + " | From User ID: " + msg.getSenderId()
                    + " | Text: " + msg.getContent());
        }
    }

    public void displayFromSender(int senderId) {
        boolean found = false;

        for (Message msg : messages) {
            if (msg.getSenderId() == senderId) {
                System.out.println("Msg ID: " + msg.getId()
                        + " | From User ID: " + msg.getSenderId()
                        + " | Text: " + msg.getContent());

                found = true;
            }
        }

        if (!found) {
            System.out.println("No messages found from User ID: " + senderId);
        }
    }

    public String getAllText() {
        if (messages.isEmpty()) {
            return "No received messages.";
        }

        StringBuilder result = new StringBuilder();

        for (Message msg : messages) {
            result.append("Msg ID: ").append(msg.getId())
                    .append(" | From User ID: ").append(msg.getSenderId())
                    .append(" | Text: ").append(msg.getContent())
                    .append("\n");
        }

        return result.toString();
    }

    public String getFromSenderText(int senderId) {
        StringBuilder result = new StringBuilder();

        for (Message msg : messages) {
            if (msg.getSenderId() == senderId) {
                result.append("Msg ID: ").append(msg.getId())
                        .append(" | From User ID: ").append(msg.getSenderId())
                        .append(" | Text: ").append(msg.getContent())
                        .append("\n");
            }
        }

        if (result.length() == 0) {
            return "No messages found from User ID: " + senderId;
        }

        return result.toString();
    }

    public int length() {
        return messages.size();
    }

    public Message[] toArray() {
        return messages.toArray(new Message[0]);
    }
}
