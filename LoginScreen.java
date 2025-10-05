import javax.swing.*;
import java.awt.*;


public class LoginScreen extends javax.swing.JFrame {
     private JTextField usernameField;
    private JPasswordField passwordField;
    private UserDAO userDAO = new UserDAO();
    private StudentDAO studentDAO = new StudentDAO();
    private ProfessorDAO professorDAO = new ProfessorDAO();

    public LoginScreen() {
        setTitle("Login - University");
        setSize(360, 220);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel p = new JPanel(new GridLayout(4,2,8,8));
        p.add(new JLabel("Username:")); usernameField = new JTextField(); p.add(usernameField);
        p.add(new JLabel("Password:")); passwordField = new JPasswordField(); p.add(passwordField);
        p.add(new JLabel("")); JButton loginBtn = new JButton("Login"); p.add(loginBtn);

        add(p, BorderLayout.CENTER);

        loginBtn.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();
            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter username and password");
                return;
            }
            User user = userDAO.login(username, password);
            if (user == null) {
                JOptionPane.showMessageDialog(this, "Invalid credentials");
                return;
            }

            // open dashboard for role
            switch (user.getRole()) {
                case "student":
                    Student student = studentDAO.findByUserId(user.getUserId());
                    if (student == null) { JOptionPane.showMessageDialog(this, "Student record not found"); return; }
                    new StudentDashboard(student.getStudentId()).setVisible(true);
                    break;
                case "professor":
                    Professor prof = professorDAO.findByUserId(user.getUserId());
                    if (prof == null) { JOptionPane.showMessageDialog(this,"Professor record not found"); return; }
                    new ProfessorDashboard(prof.getProfessorId()).setVisible(true);
                    break;
                case "admin":
                    new AdminDashboard().setVisible(true);
                    break;
            }
            dispose();
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginScreen().setVisible(true));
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
