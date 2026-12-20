import java.util.LinkedList;

public class MessageQueue {

    private LinkedList<Message> messages;

    public MessageQueue() {
        messages = new LinkedList<>();
    }

    public boolean isEmpty() {
        return messages.isEmpty();
    }

    public int length() {
        return messages.size();
    }

    public void enqueue(Message msg) {
        messages.addLast(msg);
    }

    public Message dequeue() {
        if (isEmpty()) {
            return null;
        }

        return messages.removeFirst();
    }

    public boolean contains(int msgId) {
        for (Message msg : messages) {
            if (msg.getId() == msgId) {
                return true;
            }
        }

        return false;
    }

    public void removeById(int msgId) {
        for (int i = 0; i < messages.size(); i++) {
            if (messages.get(i).getId() == msgId) {
                messages.remove(i);
                return;
            }
        }
    }

    public void displayAll() {
        if (isEmpty()) {
            System.out.println("No favorite messages.");
            return;
        }

        for (Message msg : messages) {
            System.out.println("Msg ID: " + msg.getId()
                    + " | From User ID: " + msg.getSenderId()
                    + " | Text: " + msg.getContent());
        }
    }

    public String getAllText() {
        if (isEmpty()) {
            return "No favorite messages.";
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

    public Message[] toArray() {
        return messages.toArray(new Message[0]);
    }
}