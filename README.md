# 💬 Chat Room - Real-Time Java Chat Application

A modern real-time chat application built with Java using a Client-Server architecture. The application supports authentication, chatrooms, multimedia messaging (text, images, audio), and MySQL data persistence.

## 📖 Overview

This project implements a complete chat system that allows multiple users to communicate in public or private chatrooms.

### Key Features

- 🔐 User Authentication (Login & Signup)
- 🏠 Chatroom Creation and Management
- 💬 Real-Time Messaging
- 🖼️ Image Sharing
- 🎤 Voice Message Support
- 👥 Join Request System
- 🗄️ MySQL Database Persistence
- 🎨 Modern Swing User Interface

## 🏗️ Architecture

The application follows a classic Client-Server architecture:

```text
Client (Java Swing)
        │
        ▼
TCP Socket Communication
        │
        ▼
Server (Java)
        │
        ▼
MySQL Database
```

## 📂 Project Structure

```text
chat_room/
│
├── src/
│   ├── Client/
│   │   ├── AuthDialog.java
│   │   ├── ChatClient.java
│   │   ├── ChatroomDialog.java
│   │   └── ServerConnection.java
│   │
│   └── serveur/
│       ├── ChatServer.java
│       └── DatabaseManager.java
│
├── database/
│   ├── chat_room.sql
│   └── add_join_requests_table.sql
│
├── lib/
│   └── mysql-connector-j-8.0.33.jar
│
└── README.md
```

## 🛠️ Technologies Used

### Backend
- Java
- TCP Sockets
- Multithreading
- JDBC

### Frontend
- Java Swing
- Custom UI Components

### Database
- MySQL
- Prepared Statements
- Transactions

## ✨ Features

### Authentication
- User Registration
- User Login
- Password Hashing (SHA-256)

### Chatrooms
- Create Chatrooms
- Join Existing Chatrooms
- View User Chatrooms
- Room Membership Management

### Messaging
- Real-Time Text Messages
- Image Messages
- Audio Messages
- Automatic Message Broadcasting

### Join Request System
- Request Access to a Chatroom
- Accept or Reject Requests
- Real-Time Notifications

## 🗄️ Database Schema

Main tables:

- users
- chatrooms
- user_chatrooms
- messages
- join_requests

## ⚙️ Installation

### Prerequisites

- Java 8+
- MySQL 5.7+
- MySQL Connector/J 8.0+

### 1. Clone the Repository

```bash
git clone https://github.com/your-username/chat_room.git
cd chat_room
```

### 2. Configure Database

Create a MySQL database:

```sql
CREATE DATABASE chat_room_db;
```

Import:

```bash
database/chat_room.sql
database/add_join_requests_table.sql
```

### 3. Configure Database Connection

Edit:

```java
DatabaseManager.java
```

```java
private static final String DB_URL = "jdbc:mysql://localhost:3306/chat_room_db";
private static final String DB_USER = "root";
private static final String DB_PASSWORD = "";
```

### 4. Start the Server

```bash
java serveur.ChatServer
```

Server default port:

```java
5000
```

### 5. Start the Client

```bash
java Client.ChatClient
```


## 🔒 Security

- SHA-256 Password Hashing
- SQL Injection Protection (Prepared Statements)
- User Permission Validation
- File Size Validation
- Error Handling & Logging

## 🚀 Future Improvements

- TLS / SSL Encryption
- Message History Synchronization
- Push Notifications
- Advanced User Roles
- Web Version
- Multi-language Support

## 👨‍💻 Authors

Developed as a Java Client-Server Networking Project.

## 📜 License

This project is licensed under the MIT License.