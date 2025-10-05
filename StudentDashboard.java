import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;


public class StudentDashboard extends javax.swing.JFrame {
     private int studentId;
    private CourseDAO courseDAO = new CourseDAO();
    private RegistrationDAO regDAO = new RegistrationDAO();

    // UI components reused
    private DefaultTableModel availableModel, myCoursesModel, dropModel;

    public StudentDashboard(int studentId) {
        this.studentId = studentId;
        setTitle("Student Dashboard - ID " + studentId);
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("View Courses", createViewCoursesPanel());
        tabs.addTab("Register", createRegisterPanel());
        tabs.addTab("Drop", createDropPanel());
        tabs.addTab("My Courses", createMyCoursesPanel());
        tabs.addTab("Irregular Registration", createIrregularPanel());

        add(tabs, BorderLayout.CENTER);
        // load data
        loadAvailableCourses();
        loadMyCourses();
    }

    private JPanel createViewCoursesPanel() {
        JPanel p = new JPanel(new BorderLayout());
        availableModel = new DefaultTableModel(new String[]{"ID","Code","Title","Units","Professor"}, 0);
        JTable t = new JTable(availableModel);
        p.add(new JScrollPane(t), BorderLayout.CENTER);
        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> loadAvailableCourses());
        p.add(refresh, BorderLayout.SOUTH);
        return p;
    }

    private JPanel createRegisterPanel() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JComboBox<String> courseCombo = new JComboBox<>();
        JButton registerBtn = new JButton("Register");
        p.add(new JLabel("Course:")); p.add(courseCombo); p.add(registerBtn);

        // populate
        courseCombo.removeAllItems();
        for (Course c : courseDAO.getAllCourses()) {
            courseCombo.addItem(c.getCourseId() + " - " + c.getCode() + " : " + c.getTitle());
        }

        registerBtn.addActionListener(e -> {
            String sel = (String) courseCombo.getSelectedItem();
            if (sel == null) return;
            int courseId = Integer.parseInt(sel.split(" - ")[0]);
            boolean ok = regDAO.registerStudent(studentId, courseId);
            JOptionPane.showMessageDialog(this, ok ? "Registered." : "Already registered / error.");
            loadMyCourses();
            loadAvailableCourses();
        });

        return p;
    }

    private JPanel createDropPanel() {
        JPanel p = new JPanel(new BorderLayout());
        dropModel = new DefaultTableModel(new String[]{"CourseID","Code","Title","Professor"},0);
        JTable t = new JTable(dropModel);
        p.add(new JScrollPane(t), BorderLayout.CENTER);
        JButton btn = new JButton("Drop Selected Course");
        btn.addActionListener(e -> {
            int row = t.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(this, "Select a row"); return; }
            int courseId = (int) dropModel.getValueAt(row, 0);
            boolean ok = regDAO.dropStudent(studentId, courseId);
            JOptionPane.showMessageDialog(this, ok ? "Dropped." : "Error dropping.");
            loadMyCourses();
            loadAvailableCourses();
        });
        p.add(btn, BorderLayout.SOUTH);
        return p;
    }

    private JPanel createMyCoursesPanel() {
        JPanel p = new JPanel(new BorderLayout());
        myCoursesModel = new DefaultTableModel(new String[]{"CourseID","Code","Title","Professor"},0);
        JTable t = new JTable(myCoursesModel);
        p.add(new JScrollPane(t), BorderLayout.CENTER);
        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> loadMyCourses());
        p.add(refresh, BorderLayout.SOUTH);
        return p;
    }

    private JPanel createIrregularPanel() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField otherStudentId = new JTextField(6);
        JComboBox<String> courses = new JComboBox<>();
        for (Course c : courseDAO.getAllCourses()) courses.addItem(c.getCourseId() + " - " + c.getTitle());
        JButton regBtn = new JButton("Register Student (Irregular)");
        p.add(new JLabel("Student ID:")); p.add(otherStudentId);
        p.add(new JLabel("Course:")); p.add(courses);
        p.add(regBtn);

        regBtn.addActionListener(e -> {
            String sId = otherStudentId.getText().trim();
            if (sId.isEmpty()) { JOptionPane.showMessageDialog(this, "Enter student id"); return; }
            int sid = Integer.parseInt(sId);
            String sel = (String) courses.getSelectedItem();
            int courseId = Integer.parseInt(sel.split(" - ")[0]);
            boolean ok = regDAO.registerStudent(sid, courseId);
            JOptionPane.showMessageDialog(this, ok ? "Registered successfully." : "Already registered / error.");
        });

        return p;
    }

    private void loadAvailableCourses() {
        availableModel.setRowCount(0);
        List<Course> list = courseDAO.getAllCourses();
        for (Course c : list) {
            availableModel.addRow(new Object[]{c.getCourseId(), c.getCode(), c.getTitle(),
                    c.getUnits(), c.getProfessor() == null ? "TBA" : c.getProfessor().getName()});
        }
    }

    private void loadMyCourses() {
        myCoursesModel.setRowCount(0);
        dropModel.setRowCount(0);
        List<Course> list = regDAO.getCoursesByStudent(studentId);
        for (Course c : list) {
            Object[] row = new Object[]{c.getCourseId(), c.getCode(), c.getTitle(),
                    c.getProfessor() == null ? "TBA" : c.getProfessor().getName()};
            myCoursesModel.addRow(row);
            dropModel.addRow(row);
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
