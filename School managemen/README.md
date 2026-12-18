# ENSTA School Management System

A desktop academic management application built with **JavaFX** and styled with **ENSTA** (École Nationale Supérieure des Technologies Avancées) branding. It streamlines student, teacher, and grade administration through a clean, modern graphical user interface.

## Features
- **ENSTA-Branded Interface:** Custom dashboard and login experience featuring the official school identity and logo.
- **Academic Grade Management:** Organized interface for recording, viewing, and managing student grades.
- **Dynamic Semester-Linked Modules (S1–S4):** Selecting a semester automatically updates the available modules/courses list, ensuring accurate data entry and navigation.
- **Structured OOP Architecture:** Built using Object-Oriented Programming principles in Java for clear separation of logic and UI components.

## Screenshots :
<!-- اسحبي صور الواجهات وأفلتيها هنا مباشرة -->
<img width="2516" height="1602" alt="Capture d’écran 2026-12-18 222706" src="https://github.com/user-attachments/assets/c5aa54da-2e15-4501-8937-793bfa1f04b6" />
<img width="2484" height="1570" alt="Capture d’écran 2026-12-18 224134" src="https://github.com/user-attachments/assets/003f8d99-6eb1-414d-8d8c-40d17d1e905c" />

## How to Run :
1. Make sure you have **Java (JDK)** and **JavaFX SDK** installed.
2. Compile and run the project with JavaFX modules configured in your IDE (or via terminal):
   ```bash
   javac --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls,javafx.fxml *.java
   java --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls,javafx.fxml Main
