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

## Explore the four tabs

| Tab | Features |
| --- | --- |
| Enrollment & Grades | Register for a course, assign or change a grade, and drop a course. |
| Students | Select a student, view their address under Edit Profile, change email or department, advance a year, or delete a profile. |
| Course Catalog | Compare capacity, enrollment, remaining seats and availability for the current semester. |
| Transcript | Review every enrollment across semesters, including pending grades and weighted points. |

![Student directory](students.png)
![Semester availability](courses.png)
![Student transcript](transcript.png)

## Validation and data integrity

- Each student needs a unique seven-digit ID, a name, an email address, a year from 1 to 6 and an address with a numeric postal code.
- Course codes are unique regardless of case. Each course carries 1 to 30 credits and has a positive capacity.
- A department transfer updates both membership lists. Deleting a student releases all their seats after confirmation. The interface keeps at least one student available.

## Academic rules

Each student can take up to 30 credits per semester. The application checks course capacity and prevents duplicate registrations within each semester.

The cumulative GPA is the credit-weighted average of all graded courses. An FF contributes zero grade points and earns no credits. Pending grades do not affect GPA.

| Grade | AA | BA | BB | CB | CC | DC | DD | FF |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Points per credit | 4.0 | 3.5 | 3.0 | 2.5 | 2.0 | 1.5 | 1.0 | 0.0 |

### Try the sample data

Select Ada Miller in Fall 2026. The 5-credit CE201 course has a BA, so the starting GPA is 3.50. Assign AA to the 4-credit MATH101 course. The transcript now shows 17.5 + 16 weighted points. Dividing by 9 credits gives a GPA of 3.72. Switch to Spring 2027 to see zero semester credits while the cumulative GPA stays at 3.72.

## Class diagram

~~~mermaid
classDiagram
    class Person {
        <<abstract>>
        +getFullName()
        +setEmail(email)
        +getRole()
    }
    class Student {
        studentId
        year
        +enroll(course, semester)
        +drop(course, semester)
        +calculateGPA()
        +completedCredits()
        +creditsInSemester(semester)
        +promote()
        +setDepartment(department)
    }
    class Course {
        code
        title
        credits
        capacity
        +hasSeat(semester)
    }
    class Enrollment {
        semester
        +assignGrade(grade)
        +isGraded()
    }
    class Grade {
        <<enumeration>>
        +getPoints()
        +isPassing()
    }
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
