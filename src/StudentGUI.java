import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class StudentGUI extends JPanel {
    final Department[] departments = {
        new Department("BM","Bilgisayar Mühendisliği"),
        new Department("YM","Yazılım Mühendisliği"),
        new Department("EE","Elektrik Elektronik Mühendisliği")
    };
    final JComboBox<Student> students = new JComboBox<>();
    final JComboBox<Course> courses = new JComboBox<>();
    final JComboBox<String> terms = new JComboBox<>(new String[]{"2026 Güz","2027 Bahar","2027 Güz","2028 Bahar"});
    final JLabel profile = new JLabel(), stats = new JLabel(), seats = new JLabel();
    final DefaultTableModel rows = new DefaultTableModel(new String[]{"Kod","Ders","Kredi","Not"},0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    final JTable table = new JTable(rows);
    final ArrayList<Enrollment> visible = new ArrayList<>();

    StudentGUI() {
        super(new BorderLayout(0,14));
        setBorder(BorderFactory.createEmptyBorder(20,24,20,24));
        JPanel top = new JPanel(new GridLayout(0,1,0,5));
        JLabel title = new JLabel("Öğrenci  /  Ders kayıtları");
        title.setFont(new Font("Segoe UI",Font.BOLD,25));
        title.setForeground(new Color(25,60,106));
        top.add(title);
        top.add(line(new JLabel("Öğrenci"),students,button("+ Öğrenci",this::newStudent),
            new JLabel("Dönem"),terms));
        top.add(profile);
        top.add(line(new JLabel("Ders"),courses,button("+ Ders",this::newCourse),seats,
            button("Kaydet",() -> student().enroll(course(),term()))));
        add(top,BorderLayout.NORTH);
        table.setRowHeight(34);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(1).setPreferredWidth(330);
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(new Color(211,235,248));
        table.setSelectionForeground(Color.BLACK);
        add(new JScrollPane(table));
        JPanel bottom = new JPanel(new GridLayout(2,1));
        stats.setFont(new Font("Segoe UI",Font.BOLD,16));
        stats.setForeground(new Color(0,106,99));
        bottom.add(stats);
        bottom.add(line(button("Not gir / değiştir",this::grade),button("Dersi bırak",this::drop),
            button("Sınıf yükselt",this::promote)));
        add(bottom,BorderLayout.SOUTH);
        students.setPreferredSize(new Dimension(220,32));
        courses.setPreferredSize(new Dimension(285,32));
        courses.addItem(new Course("BM201","Nesne Yönelimli Programlama",5,30));
        courses.addItem(new Course("MAT101","Matematik I",4,40));
        courses.addItem(new Course("BM203","Veri Yapıları",6,25));
        students.addItem(new Student("24001","Ada","Yılmaz","ada@example.org",2,departments[0],
            new Address("Çınar Sokak","Ankara","06000","Türkiye")));
        students.addItem(new Student("25002","Can","Kaya","can@example.org",1,departments[1],
            new Address("Park Caddesi","İzmir","35000","Türkiye")));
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
        JOptionPane.showMessageDialog(this,message,"Uyarı",JOptionPane.WARNING_MESSAGE);
    }
    void refresh() {
        Student s = student();
        Course c = course();
        profile.setText(s.department()+"   •   "+s.year()+". sınıf   •   "+s.email()+"   •   "+s.address.city());
        seats.setText(c.credits+" kredi   •   Doluluk "+c.enrolledCount(term())+"/"+c.capacity);
        rows.setRowCount(0);
        visible.clear();
        for (Enrollment e : s.enrollments()) if (e.semester.equals(term())) {
            visible.add(e);
            rows.addRow(new Object[]{e.course.code,e.course.title,e.course.credits,e.isGraded()?e.grade():"Bekliyor"});
        }
        stats.setText(String.format("Dönem kredisi   %d / 30       Tamamlanan kredi   %d       Genel ortalama   %.2f / 4",
            s.creditsInSemester(term()),s.completedCredits(),s.calculateGPA()));
    }
    void form(String title,String[] names,JComponent extra,java.util.function.Consumer<String[]> save) {
        JPanel p = new JPanel(new GridLayout(0,2,8,7));
        JTextField[] fields = new JTextField[names.length];
        for (int i=0;i<names.length;i++) {
            p.add(new JLabel(names[i]));
            p.add(fields[i]=new JTextField(20));
        }
        if (extra!=null) { p.add(new JLabel("Bölüm")); p.add(extra); }
        while (JOptionPane.showConfirmDialog(this,p,title,JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE)==JOptionPane.OK_OPTION) {
            try {
                String[] values = new String[names.length];
                for (int i=0;i<names.length;i++) {
                    values[i]=fields[i].getText().strip();
                    if (values[i].isEmpty()) throw new IllegalArgumentException(names[i]+" alanını doldurun.");
                }
                save.accept(values);
                return;
            } catch (NumberFormatException ex) { warn("Sayısal alanlara tam sayı girin."); }
              catch (IllegalArgumentException ex) { warn(ex.getMessage()); }
        }
    }
    void newStudent() {
        JComboBox<Department> dept = new JComboBox<>(departments);
        form("Yeni öğrenci",new String[]{"Numara","Ad","Soyad","E-posta","Sınıf (1–4)","Sokak","Şehir","Posta kodu","Ülke"},dept,v -> {
            for (int i=0;i<students.getItemCount();i++)
                if (students.getItemAt(i).studentId.equalsIgnoreCase(v[0]))
                    throw new IllegalArgumentException("Bu numara kullanılıyor.");
            Student s = new Student(v[0],v[1],v[2],v[3],Integer.parseInt(v[4]),
                (Department)dept.getSelectedItem(),new Address(v[5],v[6],v[7],v[8]));
            students.addItem(s);
            students.setSelectedItem(s);
        });
    }
    void newCourse() {
        form("Yeni ders",new String[]{"Kod","Ders adı","Kredi","Kontenjan"},null,v -> {
            for (int i=0;i<courses.getItemCount();i++)
                if (courses.getItemAt(i).code.equalsIgnoreCase(v[0]))
                    throw new IllegalArgumentException("Bu ders kodu kullanılıyor.");
            Course c = new Course(v[0],v[1],Integer.parseInt(v[2]),Integer.parseInt(v[3]));
            courses.addItem(c);
            courses.setSelectedItem(c);
        });
    }
    Enrollment selected() {
        if (table.getSelectedRow()<0) throw new IllegalStateException("Tablodan bir ders seçin.");
        return visible.get(table.getSelectedRow());
    }
    void grade() {
        Enrollment e = selected();
        Grade g = (Grade)JOptionPane.showInputDialog(this,e.course.title,"Harf notu",
            JOptionPane.PLAIN_MESSAGE,null,Grade.values(),e.grade());
        if (g!=null) e.assignGrade(g);
    }
    void drop() {
        Enrollment e = selected();
        if (JOptionPane.showConfirmDialog(this,e.course.code+" kaydı ve notu silinsin mi?",
            "Dersi bırak",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)
            student().drop(e.course,term());
    }
    void promote() {
        if (student().year()==4) throw new IllegalStateException("Öğrenci son sınıfta.");
        if (JOptionPane.showConfirmDialog(this,student().getFullName()+" üst sınıfa geçsin mi?",
            "Sınıf yükselt",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION) student().promote();
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Öğrenci Bilgi Sistemi");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new StudentGUI());
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
