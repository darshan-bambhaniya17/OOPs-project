import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class AiRegisterPage extends JFrame implements ActionListener {

    JLabel title, lname, luser, lpass;
    JTextField tname, tuser;
    JPasswordField tpass;
    JButton register, reset;

    public AiRegisterPage() {

        setTitle("Register Page");
        setSize(400, 300);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        // 🔷 TITLE
        title = new JLabel("Create Account", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        add(title, BorderLayout.NORTH);

        // 🔷 FORM PANEL
        JPanel panel = new JPanel(new GridLayout(4,2,10,10));
        panel.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));

        lname = new JLabel("Name:");
        luser = new JLabel("Username:");
        lpass = new JLabel("Password:");

        tname = new JTextField();
        tuser = new JTextField();
        tpass = new JPasswordField();

        panel.add(lname); panel.add(tname);
        panel.add(luser); panel.add(tuser);
        panel.add(lpass); panel.add(tpass);

        // 🔷 BUTTONS
        register = new JButton("Register");
        reset = new JButton("Reset");

        panel.add(register);
        panel.add(reset);

        add(panel, BorderLayout.CENTER);

        // 🔷 STYLE
        register.setBackground(new Color(0,153,76));
        register.setForeground(Color.WHITE);

        reset.setBackground(new Color(204,0,0));
        reset.setForeground(Color.WHITE);

        // 🔷 EVENTS
        register.addActionListener(this);
        reset.addActionListener(this);
    }

    public void actionPerformed(ActionEvent e) {

        String username = tuser.getText();
        String password = String.valueOf(tpass.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Fill all fields ❗");
            return;
        }

        if (e.getSource() == register) {

            try {
                Connection con = DBManager.getConnection();

                if (con == null) {
                    JOptionPane.showMessageDialog(this, "DB not connected ❌");
                    return;
                }

                // CHECK USER EXISTS
                String checkQuery = "SELECT * FROM users WHERE username=?";
                PreparedStatement checkPs = con.prepareStatement(checkQuery);
                checkPs.setString(1, username);

                ResultSet rs = checkPs.executeQuery();

                if (rs.next()) {
                    JOptionPane.showMessageDialog(this, "User already exists ❌");
                } else {

                    // INSERT USER
                    String insertQuery = "INSERT INTO users(username, password) VALUES(?,?)";
                    PreparedStatement ps = con.prepareStatement(insertQuery);

                    ps.setString(1, username);
                    ps.setString(2, password);

                    ps.executeUpdate();

                    JOptionPane.showMessageDialog(this, "Registration Successful ✅");
                    this.dispose(); // close window
                }

                rs.close();
                checkPs.close();
                con.close();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }

        if (e.getSource() == reset) {
            tname.setText("");
            tuser.setText("");
            tpass.setText("");
        }
    }
}