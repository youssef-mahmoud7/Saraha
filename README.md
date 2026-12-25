## Saraha Website
Click Here => [Live Preview](https://youssef-mahmoud7.github.io/Saraha/) 

# Saraha

**No names, no fear. Just honest thoughts.**



Saraha is an anonymous messaging application developed using **Java** as part of a **Data Structures and Algorithms** university project.

The idea behind this project is to provide a simple way for users to communicate anonymously while applying different data structures and algorithms to real application features.

Users can create accounts, send and receive anonymous messages, manage their contacts, save favorite messages, and undo their last sent message.

The application can be used in two different ways:

1. **Console Application:** An interactive command-line interface using `Main.java`.
2. **Web Application:** A responsive web interface with a dark theme, powered by Java's built-in HTTP server through `Web.java`.

---

## Features

### 1. User Authentication
- Register new accounts with automatically generated User IDs.
- Log in using existing account credentials.
- Store user information locally.

### 2. Anonymous Messaging
- Send anonymous messages to other users using their User IDs.
- View received messages.
- View sent messages, starting with the most recent.
- Filter received messages by Sender ID.
- Undo the last sent message. This also removes it from the receiver's inbox and favorites, and updates the related contact message counts.

### 3. Contacts Management
- Add users to your contact list, provided they have sent you at least one message.
- Remove contacts without deleting their message history.
- Search for contacts by ID using **Binary Search**.
- Display contacts sorted by the number of exchanged messages using **Insertion Sort**.

### 4. Favorites
- Save received messages to a favorites list.
- Remove a specific favorite message by its ID through the Web Application.
- Remove the oldest favorite using the FIFO principle.

### 5. Data Persistence
- Save users, messages, contacts, and favorites in local `.txt` files.
- Load saved data when the application starts, so information is preserved between sessions.

---

## Data Structures & Algorithms

One of the main goals of this project is to apply data structures and algorithms to practical features rather than using them only in isolated examples.

| Component | Data Structure / Algorithm | Purpose |
|---|---|---|
| `UserList.java` | Singly Linked List (Custom) | Stores registered users and supports user lookup and login validation. |
| `MessageStack.java` | Stack (Custom Linked List) | Stores sent messages and supports the Undo operation using `pop()`. |
| `MessageQueue.java` | Queue (`LinkedList`) | Manages favorite messages using `enqueue()` and `dequeue()` (FIFO). |
| `MessageList.java` | `ArrayList` | Stores received messages and supports searching, deletion, and counting messages by sender. |
| `ContactList.java` | `ArrayList` | Stores contacts and tracks the number of exchanged messages. |
| `Algorithms.java` | Insertion Sort & Binary Search | Sorts contacts by message count and searches for contacts by ID. |

---

## Project Structure

```text
Saraha/
│
├── src/
│   ├── Algorithms.java      # Sorting and searching algorithms
│   ├── Contact.java         # Contact model
│   ├── ContactList.java     # Contact management
│   ├── FileManager.java     # Reading and writing application data
│   ├── Main.java            # Console application entry point
│   ├── Message.java         # Message model
│   ├── MessageList.java     # Received messages management
│   ├── MessageQueue.java    # Favorites queue
│   ├── MessageStack.java    # Sent messages stack and Undo
│   ├── User.java            # User model
│   ├── UserList.java        # Custom singly linked list
│   └── Web.java             # Web application entry point
│
├── web/
│   ├── index.html           # Web interface structure
│   ├── style.css            # Styling and responsive design
│   └── app.js               # Frontend logic and API integration
│
├── .gitignore
└── README.md
```

---

## How to Run

Make sure you have **Java JDK** installed on your machine.

### 1. Console Application

Run the `Main.java` file from your IDE, or compile and run it from the terminal.

### 2. Web Application

Run the `Web.java` file from your IDE. The Java HTTP server will start and serve the web application.

Open the local address displayed in the console in your browser to access the application.

---

## Technologies Used

- **Java** – Application logic and backend.
- **HTML** – Web interface structure.
- **CSS** – Styling and responsive dark-mode design.
- **JavaScript** – Frontend interactions and API communication.
- **Java HTTP Server** – Handles HTTP requests for the Web Application.
- **Text Files (.txt)** – Local data storage.

---

## Project Goal

This project was developed to demonstrate how fundamental data structures and algorithms can be used to build a functional application.

Instead of implementing each concept separately, the project connects them to actual features such as message management, undo operations, contact searching, sorting, and favorites management.

