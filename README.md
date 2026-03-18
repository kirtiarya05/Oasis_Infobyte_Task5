# Task 5: NexLib - Digital Library Management System

NexLib is a comprehensive, digitized library automation solution designed for the Oasis Infobyte Internship. It streamlines book-keeping, member management, and circulation processes through a high-fidelity interface.

## System Modules

### 1. Admin Module (\u2611 Full Control)
- **Inventory Management**: Add, update, and delete books from the library collection.
- **Member Oversight**: Track registered members and their status.
- **Dynamic Reports**: Generate real-time statistics on total books, issued items, and active member counts.
- **Data Persistence**: All changes are automatically synchronized with the central database file.

### 2. User Module (\u2611 Limited Access)
- **Smart Catalog**: Browse and search through books by title or category.
- **Circulation**: 
    - **Issue Books**: Students can issue available books instantly.
    - **Return Books**: Return issued books with just a few clicks.
- **Automatic Fine Generation**: The system automatically calculates fines based on overdue days (\u20B95 per day).
- **Communication**: Integrated query option to send messages to the librarian.

## Technical Highlights
- **Architecture**: Object-Oriented Design with separate domains for Books, Members, and Library UI.
- **Database Simulation**: Uses serialized objects (`library_data.dat`) to provide persistent storage across sessions.
- **Modern UI**: Built with Java Swing featuring a card-layout design, custom indigo theme, and interactive tables.

## Credentials for Demo
| Role | Username | Password |
| :--- | :--- | :--- |
| **Admin** | `admin` | `admin123` |
| **Member** | `user1` | `pass123` |

## How to Run
1.  **Compile**:
    ```bash
    javac DigitalLibraryManagement.java
    ```
2.  **Run**:
    ```bash
    java DigitalLibraryManagement
    ```
