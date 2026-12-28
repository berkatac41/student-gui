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
            if (args.length>0) {
                ui.setSize(930,520);
                ((JScrollPane)ui.table.getParent().getParent()).setColumnHeaderView(ui.table.getTableHeader());
                layout(ui);
                BufferedImage img = new BufferedImage(930,520,BufferedImage.TYPE_INT_RGB);
                ui.printAll(img.createGraphics());
                try { ImageIO.write(img,"png",new File(args[0])); }
                catch(Exception e) { throw new RuntimeException(e); }
            }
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
            System.out.println("OK");
        });
    }
    static void layout(java.awt.Container c) {
        c.doLayout();
        for (var child:c.getComponents()) if(child instanceof java.awt.Container nested) layout(nested);
    }
}

