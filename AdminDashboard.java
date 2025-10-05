import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;


public class AdminDashboard extends javax.swing.JFrame {
    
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
  private CourseDAO courseDAO = new CourseDAO();
    private ProfessorDAO professorDAO = new ProfessorDAO();

    private DefaultTableModel courseModel;

    public AdminDashboard() {
        setTitle("Admin Dashboard");
        setSize(1000, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Manage Courses", createManageCoursesPanel());
        tabs.addTab("Assign Professor", createAssignPanel());
        add(tabs, BorderLayout.CENTER);
        loadCourses();
    }

    private JPanel createManageCoursesPanel() {
        JPanel p = new JPanel(new BorderLayout());
        courseModel = new DefaultTableModel(new String[]{"ID","Code","Title","Units","Professor"},0);
        JTable t = new JTable(courseModel);
        p.add(new JScrollPane(t), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(2,6,6,6));
        JTextField idF = new JTextField(); idF.setEditable(false);
        JTextField codeF = new JTextField(); JTextField titleF = new JTextField();
        JTextField unitsF = new JTextField(); JComboBox<String> profCombo = new JComboBox<>();
        JButton addBtn = new JButton("Add"); JButton updateBtn = new JButton("Update"); JButton delBtn = new JButton("Delete");

        form.add(new JLabel("ID:")); form.add(idF);
        form.add(new JLabel("Code:")); form.add(codeF);
        form.add(new JLabel("Title:")); form.add(titleF);
        form.add(new JLabel("Units:")); form.add(unitsF);
        form.add(new JLabel("Professor:")); form.add(profCombo);
        form.add(addBtn); form.add(updateBtn);
        form.add(delBtn);

        // row click -> populate
        t.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int r = t.getSelectedRow();
                if (r >= 0) {
                    idF.setText(String.valueOf(courseModel.getValueAt(r, 0)));
                    codeF.setText(String.valueOf(courseModel.getValueAt(r, 1)));
                    titleF.setText(String.valueOf(courseModel.getValueAt(r, 2)));
                    unitsF.setText(String.valueOf(courseModel.getValueAt(r, 3)));
                    // select professor in combo by name
                    String profName = String.valueOf(courseModel.getValueAt(r,4));
                    for (int i=0;i<profCombo.getItemCount();i++) {
                        if (profCombo.getItemAt(i).endsWith(profName)) {
                            profCombo.setSelectedIndex(i);
                            break;
                        }
                    }
                }
            }
        });

        // populate prof combo
        profCombo.removeAllItems();
        // load professors from DB
        try {
            List<Professor> profs = getAllProfessors();
            for (Professor pff : profs) {
                profCombo.addItem(pff.getProfessorId() + " - " + pff.getName());
            }
        } catch (Exception ex) { ex.printStackTrace(); }

        addBtn.addActionListener(e -> {
            try {
                Integer profId = null;
                if (profCombo.getSelectedItem() != null) {
                    profId = Integer.parseInt(((String)profCombo.getSelectedItem()).split(" - ")[0]);
                }
                courseDAO.addCourse(codeF.getText(), titleF.getText(), Integer.parseInt(unitsF.getText()), profId);
                JOptionPane.showMessageDialog(this, "Course added.");
                loadCourses();
            } catch (Exception ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this, "Error."); }
        });

        updateBtn.addActionListener(e -> {
            try {
                int cid = Integer.parseInt(idF.getText());
                Integer profId = null;
                if (profCombo.getSelectedItem() != null) profId = Integer.parseInt(((String)profCombo.getSelectedItem()).split(" - ")[0]);
                courseDAO.updateCourse(cid, codeF.getText(), titleF.getText(), Integer.parseInt(unitsF.getText()), profId);
                JOptionPane.showMessageDialog(this, "Course updated.");
                loadCourses();
            } catch (Exception ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this, "Error."); }
        });

        delBtn.addActionListener(e -> {
            try {
                int cid = Integer.parseInt(idF.getText());
                courseDAO.deleteCourse(cid);
                JOptionPane.showMessageDialog(this, "Deleted.");
                loadCourses();
            } catch (Exception ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this, "Error."); }
        });

        p.add(form, BorderLayout.SOUTH);
        return p;
    }

    private JPanel createAssignPanel() {
        JPanel p = new JPanel(new BorderLayout());
        // simple UI: choose course, choose professor, assign
        JComboBox<String> courseCombo = new JComboBox<>();
        JComboBox<String> profCombo = new JComboBox<>();
        JButton assignBtn = new JButton("Assign");

        // load
        for (Course c : courseDAO.getAllCourses()) courseCombo.addItem(c.getCourseId() + " - " + c.getCode() + " : " + c.getTitle());
        for (Professor pr : getAllProfessors()) profCombo.addItem(pr.getProfessorId() + " - " + pr.getName());

        assignBtn.addActionListener(e -> {
            String csel = (String) courseCombo.getSelectedItem();
            String psel = (String) profCombo.getSelectedItem();
            if (csel == null || psel == null) return;
            int cid = Integer.parseInt(csel.split(" - ")[0]);
            int pid = Integer.parseInt(psel.split(" - ")[0]);
            try {
                courseDAO.updateCourse(cid, getCourseById(cid).getCode(), getCourseById(cid).getTitle(), getCourseById(cid).getUnits(), pid);
                JOptionPane.showMessageDialog(this, "Assigned.");
                loadCourses();
            } catch (Exception ex) { ex.printStackTrace(); }
        });

        p.add(new JLabel("Course:"), BorderLayout.WEST);
        JPanel cp = new JPanel(); cp.add(courseCombo); cp.add(profCombo); cp.add(assignBtn);
        p.add(cp, BorderLayout.CENTER);
        return p;
    }

    private void loadCourses() {
        courseModel.setRowCount(0);
        List<Course> list = courseDAO.getAllCourses();
        for (Course c : list) {
            String profName = c.getProfessor() == null ? "TBA" : c.getProfessor().getName();
            courseModel.addRow(new Object[]{c.getCourseId(), c.getCode(), c.getTitle(), c.getUnits(), profName});
        }
    }

    // helpers to get professors & course details
    private java.util.List<Professor> getAllProfessors() {
        java.util.List<Professor> list = new java.util.ArrayList<>();
        try {
            String sql = "SELECT professor_id, user_id, name, department FROM professors";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Professor(rs.getInt("professor_id"), rs.getInt("user_id"), rs.getString("name"), rs.getString("department")));
                }
            }
        } catch (Exception ex) { ex.printStackTrace(); }
        return list;
    }

    private Course getCourseById(int courseId) {
        try {
            String sql = "SELECT c.course_id, c.code, c.title, c.units, p.professor_id, p.name, p.department " +
                         "FROM courses c LEFT JOIN professors p ON c.professor_id=p.professor_id WHERE c.course_id=?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, courseId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        Professor prof = null;
                        if (rs.getInt("professor_id") != 0) prof = new Professor(rs.getInt("professor_id"), 0, rs.getString("name"), rs.getString("department"));
                        return new Course(rs.getInt("course_id"), rs.getString("code"), rs.getString("title"), rs.getInt("units"), prof);
                    }
                }
            }
        } catch (Exception ex) { ex.printStackTrace(); }
        return null;
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
