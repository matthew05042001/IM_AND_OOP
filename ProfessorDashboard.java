import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;


public class ProfessorDashboard extends javax.swing.JFrame {
     private int professorId;
    private CourseDAO courseDAO = new CourseDAO();
    private RegistrationDAO regDAO = new RegistrationDAO();

    public ProfessorDashboard(int professorId) {
        this.professorId = professorId;
        setTitle("Professor Dashboard - ID " + professorId);
        setSize(900,600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Assigned Courses", createAssignedPanel());
        tabs.addTab("Enrolled Students", createEnrolledPanel());

        add(tabs);
        loadAssignedCourses();
    }

    private DefaultTableModel assignedModel;
    private JComboBox<String> courseComboForStudents;
    private DefaultTableModel studentsModel;

    private JPanel createAssignedPanel() {
        JPanel p = new JPanel(new BorderLayout());
        assignedModel = new DefaultTableModel(new String[]{"ID","Code","Title","Units"},0);
        JTable t = new JTable(assignedModel);
        p.add(new JScrollPane(t), BorderLayout.CENTER);
        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> loadAssignedCourses());
        p.add(refresh, BorderLayout.SOUTH);
        return p;
    }

    private JPanel createEnrolledPanel() {
        JPanel p = new JPanel(new BorderLayout());
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        courseComboForStudents = new JComboBox<>();
        JButton loadBtn = new JButton("Load Students");
        top.add(new JLabel("Course:")); top.add(courseComboForStudents); top.add(loadBtn);
        p.add(top, BorderLayout.NORTH);

        studentsModel = new DefaultTableModel(new String[]{"StudentID","Name","Year"},0);
        JTable t = new JTable(studentsModel);
        p.add(new JScrollPane(t), BorderLayout.CENTER);

        loadBtn.addActionListener(e -> {
            String sel = (String) courseComboForStudents.getSelectedItem();
            if (sel == null) return;
            int courseId = Integer.parseInt(sel.split(" - ")[0]);
            List<Student> list = regDAO.getStudentsByCourse(courseId);
            studentsModel.setRowCount(0);
            for (Student s : list) studentsModel.addRow(new Object[]{s.getStudentId(), s.getName(), s.getYearLevel()});
        });

        return p;
    }

    private void loadAssignedCourses() {
        assignedModel.setRowCount(0);
        courseComboForStudents.removeAllItems();
        List<Course> list = courseDAO.getCoursesByProfessor(professorId);
        for (Course c : list) {
            assignedModel.addRow(new Object[]{c.getCourseId(), c.getCode(), c.getTitle(), c.getUnits()});
            courseComboForStudents.addItem(c.getCourseId() + " - " + c.getTitle());
        }
    }
    
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    
    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
