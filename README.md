#  Simple Hotel Booking System

A console-based Hotel Booking System built with Java that allows an admin to manage hotel rooms through a simple login-protected menu interface.

##  Features
- Secure login system with username and password authentication
- Add, view, update, and delete hotel rooms
- Object-oriented design using inheritance and abstraction
- Input validation with exception handling

##  Technologies Used
- Java (JDK 8+)
- Object-Oriented Programming (OOP)
- Console-based UI

##  Project Structure
├── Main.java            # Entry point
├── Login.java           # Authentication logic
├── Menu.java            # Main menu and navigation
├── BookingService.java  # Room management (CRUD)
├── Room.java            # Room model
├── Person.java          # Abstract base class
├── Customer.java        # Customer class (extends Person)
└── User.java            # Admin user model

##  How to Run

1. Compile all files:
javac *.java

2. Run the program:
java Main

3. Login credentials:
Username: admin
Password: 1234

##  How to Use
1. Login with the credentials above
2. Choose from the menu:
   - Home — Welcome screen
   - About — Project info
   - Perform Actions — Add, view, update, or delete rooms
   - Exit — Close the program

##  OOP Concepts Used
- Inheritance — Customer and User extend base classes
- Abstraction — Person is an abstract class
- Encapsulation — Private fields with getters/setters
- Exception Handling — Login validation throws and catches exceptions
