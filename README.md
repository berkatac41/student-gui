# Student Information System

A Java 17 desktop application for course registration and grading. The Swing interface uses the relationships in the [reference UML diagram](https://github.com/alptugkarakas1/student-class-diagram).

![Student registration screen](preview.png)

## Run the application

Install JDK 17 or later. On Windows, double-click **Run.bat**. Alternatively, run these commands from the project directory.

~~~sh
javac -encoding UTF-8 -d build src/Student.java src/StudentGUI.java Test.java
java -cp build StudentGUI
~~~

## Register a student for a course

1. Select a student and semester. Use **+ Add Student** to create a student profile.
2. Select a course or create one with **+ Add Course**, then click **Enroll**.
3. Select a row in the table to **Set Grade** or **Drop Course**.
4. Use **Advance Year** to move the student up one academic year.

The application keeps records in memory. Restarting restores the sample data.

## Academic rules

Each student can take up to 30 credits per semester. The application checks course capacity and prevents duplicate registrations within each semester.

The cumulative GPA is the credit-weighted average of all graded courses. An FF contributes zero grade points and earns no credits. Pending grades do not affect GPA.

## Class diagram

~~~mermaid
classDiagram
    Person <|-- Student
    Student *-- "1" Address
    Department "1" o-- "0..*" Student
    Student "1" -- "0..*" Enrollment
    Enrollment "0..*" --> "1" Course
    Enrollment --> Grade
    StudentGUI ..> Student
~~~

## Tests

After compiling with the command above, run the following command to check enrollment, capacity, semester selection, credits and GPA. A successful run prints OK.

~~~sh
java -ea -cp build Test
~~~
