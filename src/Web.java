import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

public class Web {
    private static UserList allUsers = new UserList();
    private static int nextUserId = 1;
    private static int nextMessageId = 100;
    private static User currentUser = null;

    public static void main(String[] args) throws IOException {
        nextUserId = FileManager.loadUsers(allUsers) + 1;
        nextMessageId = FileManager.loadMessages(allUsers) + 1;
        FileManager.loadContacts(allUsers);
        FileManager.loadFavorites(allUsers);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            FileManager.saveUsers(allUsers);
            FileManager.saveMessages(allUsers);
            FileManager.saveContacts(allUsers);
            FileManager.saveFavorites(allUsers);
        }));

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/", exchange -> serveStaticFile(exchange, "index.html", "text/html"));
        server.createContext("/style.css", exchange -> serveStaticFile(exchange, "style.css", "text/css"));
        server.createContext("/app.js", exchange -> serveStaticFile(exchange, "app.js", "application/javascript"));

        server.createContext("/api/register", Web::handleRegister);
        server.createContext("/api/login", Web::handleLogin);
        server.createContext("/api/logout", Web::handleLogout);
        server.createContext("/api/me", Web::handleMe);

        server.createContext("/api/contacts/add", Web::handleAddContact);
        server.createContext("/api/contacts/remove", Web::handleRemoveContact);
        server.createContext("/api/contacts/search", Web::handleSearchContact);
        server.createContext("/api/contacts/sorted", Web::handleSortedContacts);

        server.createContext("/api/messages/send", Web::handleSendMessage);
        server.createContext("/api/messages/undo", Web::handleUndoMessage);
        server.createContext("/api/messages/sent", Web::handleSentMessages);
        server.createContext("/api/messages/received", Web::handleReceivedMessages);
        server.createContext("/api/messages/received-from", Web::handleReceivedFrom);

        server.createContext("/api/favorites/add", Web::handleAddFavorite);
        server.createContext("/api/favorites/remove", Web::handleRemoveFavorite);
        server.createContext("/api/favorites/remove-oldest", Web::handleRemoveOldestFavorite);
        server.createContext("/api/favorites", Web::handleViewFavorites);

        server.setExecutor(null);
        server.start();
        System.out.println("Server running at: http://localhost:8080");
    }

    private static void sendMessageHelper(User sender, User receiver, String content) {
        Message msg = new Message(nextMessageId++, sender.getId(), receiver.getId(), content);
        sender.getSentMessages().push(msg);
        receiver.getReceivedMessages().append(msg);

        Contact cInSender = sender.getContacts().findContact(receiver.getId());
        if (cInSender != null) {
            cInSender.incrementMessages();
        }
        Contact cInReceiver = receiver.getContacts().findContact(sender.getId());
        if (cInReceiver != null) {
            cInReceiver.incrementMessages();
        }
    }

    private static void serveStaticFile(HttpExchange exchange, String fileName, String contentType) throws IOException {
        Path filePath = Paths.get("web", fileName);
        if (!Files.exists(filePath)) {
            String notFound = "File not found: " + filePath.toAbsolutePath();
            exchange.sendResponseHeaders(404, notFound.length());
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(notFound.getBytes(StandardCharsets.UTF_8));
            }
            return;
        }
        byte[] bytes = Files.readAllBytes(filePath);
        exchange.getResponseHeaders().set("Content-Type", contentType + "; charset=UTF-8");
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static Map<String, String> parseFormBody(HttpExchange exchange) throws IOException {
        InputStream is = exchange.getRequestBody();
        String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> params = new HashMap<>();
        if (body.isEmpty()) {
            return params;
        }
        String[] pairs = body.split("&");
        for (String pair : pairs) {
            String[] kv = pair.split("=", 2);
            String key = URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
            String value = kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "";
            params.put(key, value);
        }
        return params;
    }

    private static void sendJson(HttpExchange exchange, boolean ok, String message, String data) throws IOException {
        String json = "{\"ok\":" + ok
                + ",\"message\":\"" + escapeJson(message) + "\""
                + ",\"data\":" + data + "}";

        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(200, bytes.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
    private static String jsonString(String text) {
        return "\"" + escapeJson(text) + "\"";
    }
    private static String messageToJson(Message msg) {
        return "{"
                + "\"id\":" + msg.getId() + ","
                + "\"senderId\":" + msg.getSenderId() + ","
                + "\"receiverId\":" + msg.getReceiverId() + ","
                + "\"content\":\"" + escapeJson(msg.getContent()) + "\""
                + "}";
    }
    private static String messagesToJson(Message[] messages) {
        StringBuilder json = new StringBuilder("[");

        for (int i = 0; i < messages.length; i++) {
            json.append(messageToJson(messages[i]));

            if (i < messages.length - 1) {
                json.append(",");
            }
        }

        json.append("]");
        return json.toString();
    }
    private static String messagesFromSenderToJson(Message[] messages, int senderId) {
        StringBuilder json = new StringBuilder("[");
        boolean first = true;

        for (Message msg : messages) {
            if (msg.getSenderId() == senderId) {
                if (!first) {
                    json.append(",");
                }

                json.append(messageToJson(msg));
                first = false;
            }
        }

        json.append("]");
        return json.toString();
    }
    private static String escapeJson(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "")
                .replace("\t", "    ");
    }

    private static boolean checkAuth(HttpExchange exchange) throws IOException {
        if (currentUser == null) {
            sendJson(exchange, false, "Please login first.", "null");
            return false;
        }
        return true;
    }

    private static void handleRegister(HttpExchange exchange) throws IOException {
        Map<String, String> p = parseFormBody(exchange);
        String username = p.getOrDefault("username", "").trim();
        String password = p.getOrDefault("password", "").trim();

        if (username.isEmpty() || password.isEmpty()) {
            sendJson(exchange, false, "Username and password are required.", "null");
            return;
        }
        if (allUsers.findByUsername(username) != null) {
            sendJson(exchange, false, "Username already exists!", "null");
            return;
        }
        User newUser = new User(nextUserId++, username, password);
        allUsers.append(newUser);
        FileManager.saveAllData(allUsers);
        sendJson(exchange, true, "Registered successfully! Your User ID is: " + newUser.getId(), jsonString(""));
    }

    private static void handleLogin(HttpExchange exchange) throws IOException {
        Map<String, String> p = parseFormBody(exchange);

        String username = p.getOrDefault("username", "").trim();
        String password = p.getOrDefault("password", "").trim();

        User user = allUsers.login(username, password);

        if (user == null) {
            sendJson(exchange, false, "Invalid username or password.", "null");
            return;
        }

        currentUser = user;

        String userInfo = currentUser.getUsername() + " (ID: " + currentUser.getId() + ")";

        sendJson(exchange, true, userInfo,
                messagesToJson(currentUser.getReceivedMessages().toArray()));
    }

    private static void handleLogout(HttpExchange exchange) throws IOException {
        currentUser = null;
        sendJson(exchange, true, "Logged out.", "null");
    }

    private static void handleMe(HttpExchange exchange) throws IOException {
        if (currentUser == null) {
            sendJson(exchange, false, "", "null");
            return;
        }

        String userInfo = currentUser.getUsername() + " (ID: " + currentUser.getId() + ")";

        sendJson(exchange, true, userInfo,
                messagesToJson(currentUser.getReceivedMessages().toArray()));
    }
    private static void handleAddContact(HttpExchange exchange) throws IOException {
        if (!checkAuth(exchange)) return;
        Map<String, String> p = parseFormBody(exchange);
        try {
            int targetId = Integer.parseInt(p.getOrDefault("targetId", "").trim());
            if (targetId == currentUser.getId()) {
                sendJson(exchange, false, "You cannot add yourself.", "null");
                return;
            }
            User targetUser = allUsers.findById(targetId);
            if (targetUser == null) {
                sendJson(exchange, false, "User ID does not exist.", "null");
                return;
            }
            if (currentUser.getContacts().findContact(targetId) != null) {
                sendJson(exchange, false, "This user is already in your contacts.", "null");
                return;
            }
            if (!currentUser.getReceivedMessages().hasMessageFrom(targetId)) {
                sendJson(exchange, false, "Cannot add! This user has never sent you a message.", jsonString(""));
                return;
            }
            int totalBetween = currentUser.getReceivedMessages().countMessagesFrom(targetId)
                    + targetUser.getReceivedMessages().countMessagesFrom(currentUser.getId());
            currentUser.getContacts().insertLast(new Contact(targetId, totalBetween));
            FileManager.saveAllData(allUsers);
            sendJson(exchange, true, "Contact added successfully!",
                    jsonString("Contact ID: " + targetId + " | Total messages between you: " + totalBetween));
        } catch (NumberFormatException e) {
            sendJson(exchange, false, "Please enter a valid User ID.", "null");
        }
    }

    private static void handleRemoveContact(HttpExchange exchange) throws IOException {
        if (!checkAuth(exchange)) return;
        Map<String, String> p = parseFormBody(exchange);
        try {
            int targetId = Integer.parseInt(p.getOrDefault("targetId", "").trim());
            boolean removed = currentUser.getContacts().deleteById(targetId);
            if (removed) {
                FileManager.saveAllData(allUsers);

                sendJson(exchange, true, "Contact removed.",
                        jsonString("Contact ID " + targetId + " removed. Messages between you remain preserved."));
            } else {
                sendJson(exchange, false, "Contact not found in your list.", "null");
            }
        } catch (NumberFormatException e) {
            sendJson(exchange, false, "Please enter a valid Contact ID.", "null");
        }
    }

    private static void handleSearchContact(HttpExchange exchange) throws IOException {
        if (!checkAuth(exchange)) return;
        Map<String, String> p = parseFormBody(exchange);
        try {
            int targetId = Integer.parseInt(p.getOrDefault("targetId", "").trim());
            Contact[] arr = currentUser.getContacts().toArray();
            Contact found = Algorithms.binarySearchById(arr, targetId);
            if (found == null) {
                sendJson(exchange, true, "Search Result", jsonString("NOT FOUND"));
            } else {
                sendJson(exchange, true, "Search Result",
                        jsonString("Found -> Contact ID: " + found.getContactId()
                                + " | Messages Between You: " + found.getMessagesCount()));
            }
        } catch (NumberFormatException e) {
            sendJson(exchange, false, "Please enter a valid Contact ID.", "null");
        }
    }

    private static void handleSortedContacts(HttpExchange exchange) throws IOException {
        if (!checkAuth(exchange)) return;
        Contact[] arr = currentUser.getContacts().toArray();
        if (arr.length == 0) {
            sendJson(exchange, true, "Sorted Contacts", jsonString("Your contacts list is empty."));
            return;
        }
        Algorithms.insertionSortByMessagesDesc(arr);
        String result = "";
        for (int i = 0; i < arr.length; i++) {
            result += (i + 1) + ". Contact ID: " + arr[i].getContactId()
                    + " | Messages: " + arr[i].getMessagesCount() + "\n";
        }
        sendJson(exchange, true, "Contacts Sorted by Messages", jsonString(result));
    }

    private static void handleSendMessage(HttpExchange exchange) throws IOException {
        if (!checkAuth(exchange)) return;
        Map<String, String> p = parseFormBody(exchange);
        try {
            int receiverId = Integer.parseInt(p.getOrDefault("receiverId", "").trim());
            String content = p.getOrDefault("content", "").trim();

            if (receiverId == currentUser.getId()) {
                sendJson(exchange, false, "You cannot send a message to yourself.", "null");
                return;
            }
            User receiver = allUsers.findById(receiverId);
            if (receiver == null) {
                sendJson(exchange, false, "Receiver ID not found.", "null");
                return;
            }
            if (content.isEmpty()) {
                sendJson(exchange, false, "Message content cannot be empty.", "null");
                return;
            }
            sendMessageHelper(currentUser, receiver, content);
            FileManager.saveAllData(allUsers);
            sendJson(exchange, true, "Anonymous message sent!",
                    jsonString("Sent to User ID " + receiverId + ": \"" + content + "\""));
        } catch (NumberFormatException e) {
            sendJson(exchange, false, "Please enter a valid Receiver ID.", "null");
        }
    }

    private static void handleUndoMessage(HttpExchange exchange) throws IOException {
        if (!checkAuth(exchange)) return;
        Message undone = currentUser.getSentMessages().pop();
        if (undone == null) {
            sendJson(exchange, false, "No sent messages to undo.", "null");
            return;
        }
        User receiver = allUsers.findById(undone.getReceiverId());
        if (receiver != null) {
            receiver.getReceivedMessages().deleteById(undone.getId());
            receiver.getFavoriteMessages().removeById(undone.getId());

            Contact cInSender = currentUser.getContacts().findContact(receiver.getId());
            if (cInSender != null) cInSender.decrementMessages();

            Contact cInReceiver = receiver.getContacts().findContact(currentUser.getId());
            if (cInReceiver != null) cInReceiver.decrementMessages();
        }
        FileManager.saveAllData(allUsers);
        sendJson(exchange, true, "Last sent message undone!",
                jsonString("Removed message: \"" + undone.getContent() + "\""));
    }

    private static void handleSentMessages(HttpExchange exchange) throws IOException {
        if (!checkAuth(exchange)) return;

        sendJson(exchange, true, "All Sent Messages",
                messagesToJson(currentUser.getSentMessages().toArray()));
    }
    private static void handleReceivedMessages(HttpExchange exchange) throws IOException {
        if (!checkAuth(exchange)) return;

        sendJson(exchange, true, "All Received Messages",
                messagesToJson(currentUser.getReceivedMessages().toArray()));
    }
    private static void handleReceivedFrom(HttpExchange exchange) throws IOException {
        if (!checkAuth(exchange)) return;
        Map<String, String> p = parseFormBody(exchange);
        try {
            int senderId = Integer.parseInt(p.getOrDefault("senderId", "").trim());
            sendJson(exchange, true, "Received Messages from User ID: " + senderId,
                    messagesFromSenderToJson(
                            currentUser.getReceivedMessages().toArray(), senderId
                    ));
        } catch (NumberFormatException e) {
            sendJson(exchange, false, "Please enter a valid Sender ID.", "null");
        }
    }

    private static void handleAddFavorite(HttpExchange exchange) throws IOException {
        if (!checkAuth(exchange)) return;
        Map<String, String> p = parseFormBody(exchange);
        try {
            int msgId = Integer.parseInt(p.getOrDefault("msgId", "").trim());
            Message msg = currentUser.getReceivedMessages().findById(msgId);
            if (msg == null) {
                sendJson(exchange, false, "Message ID not found in your received messages.", "null");
                return;
            }
            if (currentUser.getFavoriteMessages().contains(msgId)) {
                sendJson(exchange, false, "Message is already in favorites.", "null");
                return;
            }


            currentUser.getFavoriteMessages().enqueue(msg);

            FileManager.saveAllData(allUsers);
            sendJson(exchange, true, "Added to favorites!",
                    jsonString("Message ID " + msgId + " added to Favorites Queue."));
        } catch (NumberFormatException e) {
            sendJson(exchange, false, "Please enter a valid Message ID.", "null");
        }
    }
    private static void handleRemoveFavorite(HttpExchange exchange) throws IOException {
        if (!checkAuth(exchange)) return;

        Map<String, String> p = parseFormBody(exchange);

        try {
            int msgId = Integer.parseInt(p.getOrDefault("msgId", "").trim());

            if (!currentUser.getFavoriteMessages().contains(msgId)) {
                sendJson(exchange, false, "Message is not in favorites.", "null");
                return;
            }

            currentUser.getFavoriteMessages().removeById(msgId);

            FileManager.saveAllData(allUsers);

            sendJson(exchange, true, "Removed from favorites!",
                    jsonString("Message ID " + msgId + " removed from Favorites."));
        } catch (NumberFormatException e) {
            sendJson(exchange, false, "Please enter a valid Message ID.", "null");
        }
    }
    private static void handleRemoveOldestFavorite(HttpExchange exchange) throws IOException {
        if (!checkAuth(exchange)) return;

        Message removed = currentUser.getFavoriteMessages().dequeue();

        if (removed == null) {
            sendJson(exchange, false, "Favorites list is empty.", "null");
            return;
        }

        FileManager.saveAllData(allUsers);

        sendJson(exchange, true, "Oldest favorite removed",
                jsonString("Removed: \"" + removed.getContent() + "\""));
    }
    private static void handleViewFavorites(HttpExchange exchange) throws IOException {
        if (!checkAuth(exchange)) return;

        String favoritesText = currentUser.getFavoriteMessages().getAllText();

        sendJson(exchange, true, "Favorite Messages",
                jsonString(favoritesText));
    }
}