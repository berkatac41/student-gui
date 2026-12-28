import java.util.*;

abstract class Person {
    final String firstName, lastName;
    private String email;
    Person(String first, String last, String email) {
        firstName = first;
        lastName = last;
        setEmail(email);
    }
    void setEmail(String value) {
        if (!value.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+"))
            throw new IllegalArgumentException("Enter a valid email address.");
        email = value;
    }
    String email() { return email; }
    String getFullName() { return firstName + " " + lastName; }
    abstract String getRole();
}

record Address(String street, String city, String postalCode, String country) {}

class Department {
    final String code, name;
    private final List<Student> members = new ArrayList<>();
    Department(String code, String name) { this.code = code; this.name = name; }
    void addStudent(Student s) { if (!members.contains(s)) members.add(s); }
    void removeStudent(Student s) { members.remove(s); }
    List<Student> getStudents() { return List.copyOf(members); }
    public String toString() { return name; }
}

class Course {
    final String code, title;
    final int credits, capacity;
    private final Map<String,Integer> counts = new HashMap<>();
    Course(String code, String title, int credits, int capacity) {
        if (credits < 1 || credits > 30 || capacity < 1)
            throw new IllegalArgumentException("Credits must be between 1 and 30. Capacity must be at least 1.");
        this.code = code;
        this.title = title;
        this.credits = credits;
        this.capacity = capacity;
    }
    int enrolledCount(String term) { return counts.getOrDefault(term, 0); }
    boolean hasSeat(String term) { return enrolledCount(term) < capacity; }
    void changeCount(String term, int delta) { counts.merge(term, delta, Integer::sum); }
    public String toString() { return code + "  ·  " + title; }
}

enum Grade {
    AA(4), BA(3.5), BB(3), CB(2.5), CC(2), DC(1.5), DD(1), FF(0);
    private final double points;
    Grade(double points) { this.points = points; }
    double getPoints() { return points; }
    boolean isPassing() { return this != FF; }
}

class Enrollment {
    final Student student;
    final Course course;
    final String semester;
    private Grade grade;
    Enrollment(Student student, Course course, String semester) {
        this.student = student;
        this.course = course;
        this.semester = semester;
    }
    void assignGrade(Grade value) { grade = value; }
    Grade grade() { return grade; }
    boolean isGraded() { return grade != null; }
}

class Student extends Person {
    static final int MAX_CREDITS_PER_SEMESTER = 30;
    final String studentId;
    final Address address;
    private Department department;
    private int year;
    private final List<Enrollment> records = new ArrayList<>();
    Student(String id, String first, String last, String email, int year, Department dept, Address address) {
        super(first, last, email);
        if (year < 1 || year > 6) throw new IllegalArgumentException("Year must be between 1 and 6.");
        if (!id.matches("[0-9]{7}")) throw new IllegalArgumentException("Student ID must contain exactly 7 digits.");
        for (String name : List.of(first,last))
            if (!name.matches("[\\p{L}\\p{M}]+(?:[ '’-][\\p{L}\\p{M}]+)*"))
                throw new IllegalArgumentException("Use letters in first and last names.");
        if (!address.postalCode().matches("[0-9]+"))
            throw new IllegalArgumentException("Postal code must contain only digits.");
        studentId = id;
        this.year = year;
        this.address = address;
        setDepartment(dept);
    }
    String getRole() { return "Student"; }
    int year() { return year; }
    Department department() { return department; }
    void promote() { if (year < 6) year++; }
    void setDepartment(Department dept) {
        if (department != null) department.removeStudent(this);
        department = dept;
        dept.addStudent(this);
    }
    List<Enrollment> enrollments() { return List.copyOf(records); }
    int creditsInSemester(String term) {
        return records.stream().filter(e -> e.semester.equals(term)).mapToInt(e -> e.course.credits).sum();
    }
    Enrollment enroll(Course c, String term) {
        if (records.stream().anyMatch(e -> e.course == c && e.semester.equals(term)))
            throw new IllegalStateException("This student is already enrolled in this course.");
        if (!c.hasSeat(term)) throw new IllegalStateException("This course is full.");
        if (creditsInSemester(term) + c.credits > MAX_CREDITS_PER_SEMESTER)
            throw new IllegalStateException("Students can take up to 30 credits per semester.");
        Enrollment e = new Enrollment(this, c, term);
        records.add(e);
        c.changeCount(term, 1);
        return e;
    }
    boolean drop(Course c, String term) {
        boolean removed = records.removeIf(e -> e.course == c && e.semester.equals(term));
        if (removed) c.changeCount(term, -1);
        return removed;
    }
    int completedCredits() {
        return records.stream().filter(e -> e.isGraded() && e.grade().isPassing())
            .mapToInt(e -> e.course.credits).sum();
    }
    double calculateGPA() {
        double total = 0;
        int credits = 0;
        for (Enrollment e : records) if (e.isGraded()) {
            total += e.course.credits * e.grade().getPoints();
            credits += e.course.credits;
        }
        return credits == 0 ? 0 : total / credits;
    }
    public String toString() { return studentId + "   " + getFullName(); }
}
