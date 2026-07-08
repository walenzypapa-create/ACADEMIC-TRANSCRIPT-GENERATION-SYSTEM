# Academic Transcript Generation System

A desktop GUI application built with **Java Swing** for managing student
academic records and automatically generating official transcripts —
developed for INF811D (Object Oriented Programming).

## Features
- Register students with validated personal and programme details
- Maintain a course catalog (code, title, credit hours)
- Record grades per student, per course, per semester
- Automatically compute semester GPA and cumulative CGPA (4.0 scale)
- Generate a formatted, printable transcript for any student
- Visual dashboard: stat cards, classification pie chart, per-programme CGPA bar chart
- Data persists between sessions (saved to `transcript_data.dat` on exit)

## OOP Concepts Demonstrated
| Concept | Where |
|---|---|
| **Encapsulation** | `Person`, `Student`, `Course` keep all fields `private` with validating getters/setters; `Student`'s grade history is only exposed as a defensive copy |
| **Inheritance** | `Student extends Person` |
| **Polymorphism** | `Student` overrides `getRole()`, `toString()`, and implements `generateReport()` from the `Reportable` interface with transcript-specific formatting |
| **Abstraction** | `Person` is abstract; `Reportable` is an interface contract |
| **Exception Handling** | Custom checked exceptions: `InvalidInputException`, `DuplicateRecordException`, `RecordNotFoundException`, `InsufficientDataException` |
| **Collections** | `LinkedHashMap<String, Student>` and `LinkedHashMap<String, Course>` for indexed storage; `ArrayList<GradeRecord>` for grade history |
| **Event-driven programming** | `ActionListener`s on all Swing buttons |

## Project Structure
```
src/transcriptsystem/
├── Main.java
├── model/        (Person, Student, Course, GradeRecord, Grade, Semester, Reportable)
├── exceptions/   (custom checked exceptions)
├── service/      (TranscriptManager - business logic + persistence)
└── gui/          (MainFrame + dashboard widgets)
```

## How to Run
1. Ensure JDK 11+ is installed.
2. Compile:
   ```
   cd src
   javac transcriptsystem/*.java transcriptsystem/*/*.java
   ```
3. Run:
   ```
   java transcriptsystem.Main
   ```

## Author
kOJO ABAM ANTWI — MSc Information Technology, University of Cape Coast, CoDE
