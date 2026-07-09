# Level 2 - Project 1: Student Management System

A desktop GUI application built in Java Swing and backed by a local SQLite database for student record administration.

## Features
- **Modern User Interface**: Left-aligned form fields with a clean GridBagLayout and custom, color-coded operation buttons.
- **Data Grid Grid View**: Displays records in a `JTable` inside a scroll pane. Supports sorting.
- **Row Selection Binding**: Clicking a row dynamically populates the input fields and temporarily disables Roll Number modification.
- **Form Validations**:
  - Rejects blank fields.
  - Rejects duplicate Roll Numbers.
  - Restricts Marks to integers between 0 and 100.
- **Safe SQL Integration**: Prepared statements used to protect against SQL injections.

## Run Instructions

1. Compile the application (include SQLite JDBC library in classpath):
   ```bash
   javac -cp "lib/sqlite-jdbc.jar" src/*.java -d bin
   ```

2. Run the application:
   ```bash
   java -cp "lib/sqlite-jdbc.jar;bin" StudentUI
   ```
