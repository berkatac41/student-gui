import javax.swing.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;

class Test {
    static void reject(Runnable op) {
        try { op.run(); throw new AssertionError(); }
        catch (IllegalStateException expected) {}
    }
    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            StudentGUI ui = new StudentGUI();
            Student s = ui.student();
            String t = ui.term();
            assert ui.rows.getRowCount()==2 && s.calculateGPA()==3.5 && s.completedCredits()==5;
            assert ui.catalog.getRowCount()==3 && ui.history.getRowCount()==2;
            assert ui.history.getValueAt(0,5).equals(17.5);
            assert ui.directory.getRowCount()==2;
            if (args.length>0) {
                String[] names = {"preview","students","courses","transcript"};
                for (JTable grid : new JTable[]{ui.table,ui.people,ui.offerings,ui.transcript})
                    ((JScrollPane)grid.getParent().getParent()).setColumnHeaderView(grid.getTableHeader());
                ui.setSize(1030,550);
                for (int i=0;i<names.length;i++) {
                    ui.tabs.setSelectedIndex(i);
                    layout(ui);
                    BufferedImage img = new BufferedImage(1030,550,BufferedImage.TYPE_INT_RGB);
                    var graphics = img.createGraphics();
                    graphics.setRenderingHint(java.awt.RenderingHints.KEY_TEXT_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    ui.printAll(graphics);
                    graphics.dispose();
                    try { ImageIO.write(img,"png",new File(args[0],names[i]+".png")); }
                    catch(Exception e) { throw new RuntimeException(e); }
                }
                ui.tabs.setSelectedIndex(0);
            }
            ui.people.setRowSelectionInterval(1,1);
            assert ui.student()==ui.students.getItemAt(1);
            ui.people.setRowSelectionInterval(0,0);
            assert ui.student()==s;
            for (String id : new String[]{"123","123456x","12345678"}) {
                try {
                    new Student(id,"Ada","Hill","test@example.org",1,s.department(),s.address);
                    throw new AssertionError();
                } catch (IllegalArgumentException expected) {}
            }
            try { s.setEmail("invalid"); throw new AssertionError(); }
            catch (IllegalArgumentException expected) {}
            assert s.email().equals("ada@example.org");
            Department old = s.department();
            s.setDepartment(ui.departments[2]);
            assert !old.getStudents().contains(s) && s.department().getStudents().contains(s);
            for (int i=0;i<8;i++) s.promote();
            assert s.year()==6;
            Enrollment math = s.enrollments().get(1);
            math.assignGrade(Grade.AA);
            ui.refresh();
            assert ui.stats.getText().contains("3.72") && s.completedCredits()==9;
            math.assignGrade(null);
            reject(() -> s.enroll(ui.course(),t));
            Course c = new Course("X","Test",21,1);
            s.enroll(c,t).assignGrade(Grade.FF);
            assert s.creditsInSemester(t)==30 && s.completedCredits()==5;
            assert Math.abs(s.calculateGPA()-17.5/26)<0.00001;
            reject(() -> s.enroll(ui.courses.getItemAt(2),t));
            reject(() -> ui.students.getItemAt(1).enroll(c,t));
            assert s.drop(c,t) && c.hasSeat(t);
            ui.terms.setSelectedIndex(1);
            assert ui.rows.getRowCount()==0;
            ui.students.setSelectedIndex(1);
            ui.student().enroll(c,ui.term());
            ui.refresh();
            assert ui.rows.getRowCount()==1;
            ui.students.setSelectedIndex(0);
            assert ui.history.getRowCount()==2 && ui.rows.getRowCount()==0;
            ui.removeCurrent();
            assert ui.course().enrolledCount(t)==0 && ui.directory.getRowCount()==1;
            assert !s.department().getStudents().contains(s);
            reject(ui::removeCurrent);
            assert ui.student().enroll(c,t).course==c;
            assert !c.hasSeat(t) && !c.hasSeat(ui.term());
            System.out.println("OK");
        });
    }
    static void layout(java.awt.Container c) {
        c.doLayout();
        for (var child:c.getComponents()) if(child instanceof java.awt.Container nested) layout(nested);
    }
}
