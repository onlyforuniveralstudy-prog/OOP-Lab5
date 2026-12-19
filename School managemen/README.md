# ENSTA School Management System

A desktop school management application built with Java Swing (`javax.swing`). It provides a clean, tabbed graphical user interface for managing students, teachers, and grades in an organized academic environment.

## Features

* **Student Management:** Add, view, and delete student records (ID, Full Name, and Major).
* **Teacher Management:** Organize and manage teacher profiles (ID, Full Name, and Subject).
* **Grade Management:** Record and remove student grades (Student ID, Course, and Grade /20).
* **Graphical User Interface:** Built using `javax.swing` and `java.awt` with a tabbed layout (`JTabbedPane`), structured tables (`JTable`), and ENSTA logo integration.
* **Input Validation:** Alerts the user when required fields are left empty or when attempting to delete without selecting a row.
* **Object-Oriented Design:** Structured with dedicated inner classes (`Student`, `Teacher`, and `Grade`).

## Project Structure

```text
School managemen/
├── ENSTA_SchoolManagement.java
├── ENSTA_SchoolManagement.class
├── ENSTA_SchoolManagement$Student.class
├── ENSTA_SchoolManagement$Teacher.class
├── ENSTA_SchoolManagement$Grade.class
└── ensta_logo.jpg

```

## Screenshots

<img width="2484" height="1570" alt="Capture d’écran 2026-12-18 224134" src="https://github.com/user-attachments/assets/8c472bf0-ad81-4a9f-8884-e255815742bc" />
<img width="2516" height="1602" alt="Capture d’écran 2026-12-18 222706" src="https://github.com/user-attachments/assets/ccbfe811-671a-47fd-901b-651f66beb0fa" />


## How to Run

### Prerequisites

* Java Development Kit (JDK 16 or higher)

### Terminal / Command Prompt

1. Open the project directory:
```bash
cd "School managemen"

```


2. Compile the source code:
```bash
javac ENSTA_SchoolManagement.java

```


3. Run the application:
```bash
java ENSTA_SchoolManagement

```



Ensure `ensta_logo.jpg` remains in the same directory as `ENSTA_SchoolManagement.java` so the logo loads correctly.
