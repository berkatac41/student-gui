import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class StudentGUI extends JPanel {
    final Department[] departments = {
        new Department("CE","Computer Engineering"),
        new Department("SE","Software Engineering"),
        new Department("EE","Electrical and Electronics Engineering")
    };
    final JComboBox<Student> students = new JComboBox<>();
    final JComboBox<Course> courses = new JComboBox<>();
    final JComboBox<String> terms = new JComboBox<>(new String[]{"Fall 2026","Spring 2027","Summer 2027","Fall 2027","Spring 2028","Summer 2028","Spring 2026","Summer 2026"});
    final JLabel profile = new JLabel(), stats = new JLabel(), seats = new JLabel();
    final DefaultTableModel rows = new DefaultTableModel(new String[]{"Code","Course","Credits","Grade"},0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    final JTable table = new JTable(rows);
    final ArrayList<Enrollment> visible = new ArrayList<>();

    final JTabbedPane tabs = new JTabbedPane();
    final DefaultTableModel directory = model("ID","Student","Department","Year","Email","City");
    final DefaultTableModel catalog = model("Code","Course","Credits","Capacity","Enrolled","Seats left","Status");
    final DefaultTableModel history = model("Semester","Code","Course","Credits","Grade","Points");
    final JTable people = new JTable(directory), offerings = new JTable(catalog), transcript = new JTable(history);
    static DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns,0) {
            public boolean isCellEditable(int r,int c) { return false; }
        };
    }
    JPanel page(JTable grid, JPanel actions) {
        JPanel panel = new JPanel(new BorderLayout(0,10));
        panel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        grid.setRowHeight(34);
        grid.setShowVerticalLines(false);
        grid.setGridColor(new Color(222,230,240));
        grid.setFillsViewportHeight(true);
        grid.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        grid.setSelectionBackground(new Color(211,235,248));
        grid.setSelectionForeground(Color.BLACK);
        grid.getTableHeader().setPreferredSize(new Dimension(0,34));
        grid.getTableHeader().setFont(new Font("Segoe UI",Font.BOLD,13));
        JScrollPane scroll = new JScrollPane(grid);
        scroll.setPreferredSize(new Dimension(940,270));
        panel.add(scroll);
        panel.add(actions,BorderLayout.SOUTH);
        return panel;
    }
    StudentGUI() {
        super(new BorderLayout(0,14));
        setBorder(BorderFactory.createEmptyBorder(20,24,20,24));
        JPanel top = new JPanel(new GridLayout(0,1,0,5));
        JLabel title = new JLabel("Student Registration");
        title.setFont(new Font("Segoe UI",Font.BOLD,25));
        title.setForeground(new Color(25,60,106));
        top.add(title);
        top.add(line(new JLabel("Student"),students,button("+ Add Student",this::newStudent),
            new JLabel("Semester"),terms));
        top.add(profile);
        add(top,BorderLayout.NORTH);
        JPanel register = page(table,line(button("Set Grade",this::grade),button("Drop Course",this::drop)));
        register.add(line(new JLabel("Course"),courses,button("+ Add Course",this::newCourse),seats,
            button("Enroll",() -> student().enroll(course(),term()))),BorderLayout.NORTH);
        tabs.addTab("Enrollment & Grades",register);
        tabs.addTab("Students",page(people,line(button("Edit Profile",this::editProfile),
            button("Advance Year",this::promote),button("Delete Student",this::deleteStudent))));
        tabs.addTab("Course Catalog",page(offerings,line(new JLabel("Availability for the selected semester"),
            button("+ Add Course",this::newCourse))));
        tabs.addTab("Transcript",page(transcript,line(new JLabel("All semesters   •   Points are weighted by course credits."))));
        table.getColumnModel().getColumn(1).setPreferredWidth(350);
        offerings.getColumnModel().getColumn(1).setPreferredWidth(310);
        people.getColumnModel().getColumn(2).setPreferredWidth(250);
        people.getColumnModel().getColumn(4).setPreferredWidth(170);
        transcript.getColumnModel().getColumn(2).setPreferredWidth(310);
        people.getSelectionModel().addListSelectionListener(e -> {
            int index = people.getSelectedRow();
            if (!e.getValueIsAdjusting() && index >= 0 && index != students.getSelectedIndex())
                students.setSelectedIndex(index);
        });
        add(tabs);
        stats.setFont(new Font("Segoe UI",Font.BOLD,16));
        stats.setForeground(new Color(0,106,99));
        add(stats,BorderLayout.SOUTH);
        students.setPreferredSize(new Dimension(220,32));
        courses.setPreferredSize(new Dimension(285,32));
        courses.addItem(new Course("CE201","Object-Oriented Programming",5,30));
        courses.addItem(new Course("MATH101","Mathematics I",4,40));
        courses.addItem(new Course("CE203","Data Structures",6,25));
        students.addItem(new Student("2024001","Ada","Miller","ada@example.org",2,departments[0],
            new Address("Maple Street","Boston","02108","United States")));
        students.addItem(new Student("2025002","Sam","Hill","sam@example.org",1,departments[1],
            new Address("Park Avenue","New York","10016","United States")));
        student().enroll(course(),term()).assignGrade(Grade.BA);
        student().enroll(courses.getItemAt(1),term());
        students.addActionListener(e -> refresh());
        courses.addActionListener(e -> refresh());
        terms.addActionListener(e -> refresh());
        refresh();
    }
    Student student() { return (Student)students.getSelectedItem(); }
    Course course() { return (Course)courses.getSelectedItem(); }
    String term() { return (String)terms.getSelectedItem(); }
    JPanel line(Component... parts) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT,7,0));
        for (Component part : parts) p.add(part);
        return p;
    }
    JButton button(String label,Runnable action) {
        JButton b = new JButton(label);
        b.addActionListener(e -> {
            try { action.run(); refresh(); }
            catch (IllegalArgumentException | IllegalStateException ex) { warn(ex.getMessage()); }
        });
        return b;
    }
    void warn(String message) {
        JOptionPane.showMessageDialog(this,message,"Warning",JOptionPane.WARNING_MESSAGE);
    }
    void refresh() {
        Student s = student();
        Course c = course();
        profile.setText(s.department()+"   •   Year "+s.year()+"   •   "+s.email()+"   •   "+s.address.city());
        seats.setText(c.credits+(c.credits == 1 ? " credit" : " credits")+"   •   Enrolled "+c.enrolledCount(term())+"/"+c.capacity);
        directory.setRowCount(0);
        for (int i=0;i<students.getItemCount();i++) {
            Student item = students.getItemAt(i);
            directory.addRow(new Object[]{item.studentId,item.getFullName(),item.department(),item.year(),item.email(),item.address.city()});
        }
        int index = students.getSelectedIndex();
        people.setRowSelectionInterval(index,index);
        catalog.setRowCount(0);
        for (int i=0;i<courses.getItemCount();i++) {
            Course item = courses.getItemAt(i);
            int used = item.enrolledCount(term());
            catalog.addRow(new Object[]{item.code,item.title,item.credits,item.capacity,used,item.capacity-used,
                item.hasSeat(term()) ? "Open" : "Full"});
        }
        history.setRowCount(0);
        for (Enrollment e : s.enrollments())
            history.addRow(new Object[]{e.semester,e.course.code,e.course.title,e.course.credits,
                e.isGraded()?e.grade():"Pending",e.isGraded()?e.grade().getPoints()*e.course.credits:"—"});
        rows.setRowCount(0);
        visible.clear();
        for (Enrollment e : s.enrollments()) if (e.semester.equals(term())) {
            visible.add(e);
            rows.addRow(new Object[]{e.course.code,e.course.title,e.course.credits,e.isGraded()?e.grade():"Pending"});
        }
        stats.setText(String.format(java.util.Locale.US, "Semester credits   %d / 30       Credits earned   %d       Cumulative GPA   %.2f / 4",
            s.creditsInSemester(term()),s.completedCredits(),s.calculateGPA()));
    }
    void form(String title,String[] names,JComponent extra,java.util.function.Consumer<String[]> save) {
        JPanel p = new JPanel(new GridLayout(0,2,8,7));
        JTextField[] fields = new JTextField[names.length];
        for (int i=0;i<names.length;i++) {
            p.add(new JLabel(names[i]));
            p.add(fields[i]=new JTextField(20));
        }
        if (extra!=null) { p.add(new JLabel("Department")); p.add(extra); }
        while (JOptionPane.showConfirmDialog(this,p,title,JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE)==JOptionPane.OK_OPTION) {
            try {
                String[] values = new String[names.length];
                for (int i=0;i<names.length;i++) {
                    values[i]=fields[i].getText().strip();
                    if (values[i].isEmpty()) throw new IllegalArgumentException(names[i]+" is required.");
                }
                save.accept(values);
                return;
            } catch (NumberFormatException ex) { warn("Enter whole numbers in numeric fields."); }
              catch (IllegalArgumentException ex) { warn(ex.getMessage()); }
        }
    }
    void editProfile() {
        Student s = student();
        JTextField email = new JTextField(s.email(),24);
        JComboBox<Department> dept = new JComboBox<>(departments);
        dept.setSelectedItem(s.department());
        Address a = s.address;
        Object[] fields = {s.getFullName(),a.street(),a.city()+" "+a.postalCode()+", "+a.country(),
            "Email",email,"Department",dept};
        while (JOptionPane.showConfirmDialog(this,fields,"Edit Profile",JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE)==JOptionPane.OK_OPTION) {
            try {
                s.setEmail(email.getText().strip());
                s.setDepartment((Department)dept.getSelectedItem());
                return;
            } catch (IllegalArgumentException ex) { warn(ex.getMessage()); }
        }
    }
    void deleteStudent() {
        if (JOptionPane.showConfirmDialog(this,"Delete "+student().getFullName()+" and all their enrollments?",
            "Delete Student",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION) removeCurrent();
    }
    void removeCurrent() {
        if (students.getItemCount()==1) throw new IllegalStateException("Keep at least one student in the system.");
        Student s = student();
        for (Enrollment e : s.enrollments()) s.drop(e.course,e.semester);
        s.department().removeStudent(s);
        students.removeItem(s);
        refresh();
    }
    void newStudent() {
        JComboBox<Department> dept = new JComboBox<>(departments);
        form("New Student",new String[]{"Student ID","First name","Last name","Email","Year (1–6)","Street","City","Postal code","Country"},dept,v -> {
            for (int i=0;i<students.getItemCount();i++)
                if (students.getItemAt(i).studentId.equalsIgnoreCase(v[0]))
                    throw new IllegalArgumentException("This student ID is already in use.");
            Student s = new Student(v[0],v[1],v[2],v[3],Integer.parseInt(v[4]),
                (Department)dept.getSelectedItem(),new Address(v[5],v[6],v[7],v[8]));
            students.addItem(s);
            students.setSelectedItem(s);
        });
    }
    void newCourse() {
        form("New Course",new String[]{"Code","Course title","Credits","Capacity"},null,v -> {
            for (int i=0;i<courses.getItemCount();i++)
                if (courses.getItemAt(i).code.equalsIgnoreCase(v[0]))
                    throw new IllegalArgumentException("This course code is already in use.");
            Course c = new Course(v[0],v[1],Integer.parseInt(v[2]),Integer.parseInt(v[3]));
            courses.addItem(c);
            courses.setSelectedItem(c);
        });
    }
    Enrollment selected() {
        if (table.getSelectedRow()<0) throw new IllegalStateException("Select a course in the table first.");
        return visible.get(table.getSelectedRow());
    }
    void grade() {
        Enrollment e = selected();
        Grade g = (Grade)JOptionPane.showInputDialog(this,e.course.title,"Grade",
            JOptionPane.PLAIN_MESSAGE,null,Grade.values(),e.grade());
        if (g!=null) e.assignGrade(g);
    }
    void drop() {
        Enrollment e = selected();
        if (JOptionPane.showConfirmDialog(this,"Drop "+e.course.code+" and remove its grade?",
            "Drop Course",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)
            student().drop(e.course,term());
    }
    void promote() {
        if (student().year()==6) throw new IllegalStateException("This student is already in the final year.");
        if (JOptionPane.showConfirmDialog(this,"Advance "+student().getFullName()+" to the next year?",
            "Advance Year",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION) student().promote();
    }
    public static void main(String[] args) {
        java.util.Locale.setDefault(java.util.Locale.US);
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Student Information System");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new StudentGUI());
            frame.pack();
            frame.setMinimumSize(new Dimension(985,540));
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
