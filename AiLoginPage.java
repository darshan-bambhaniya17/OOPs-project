import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class AiLoginPage extends JFrame implements ActionListener {

    JLabel title, luser, lpass;
    JTextField tuser;
    JPasswordField tpass;
    JButton login, reset, register;

    public AiLoginPage() {

        setTitle("Login Page");
        setSize(400, 300);
        setLocationRelativeTo(null); // center
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // MAIN LAYOUT
        setLayout(new BorderLayout());

        // 🔷 TITLE
        title = new JLabel("Login System", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(title, BorderLayout.NORTH);

        // 🔷 CENTER PANEL (FORM)
        JPanel panel = new JPanel(new GridLayout(4,2,10,10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        luser = new JLabel("Username:");
        lpass = new JLabel("Password:");

        tuser = new JTextField();
        tpass = new JPasswordField();

        panel.add(luser);
        panel.add(tuser);
        panel.add(lpass);
        panel.add(tpass);

        // 🔷 BUTTONS
        login = new JButton("Login");
        reset = new JButton("Reset");
        register = new JButton("Register");

        panel.add(login);
        panel.add(reset);
        panel.add(new JLabel("New user?"));
        panel.add(register);

        add(panel, BorderLayout.CENTER);

        // 🔷 STYLE
        Font f = new Font("Arial", Font.PLAIN, 14);
        luser.setFont(f);
        lpass.setFont(f);
        tuser.setFont(f);
        tpass.setFont(f);

        login.setBackground(new Color(0,153,76));
        login.setForeground(Color.WHITE);

        reset.setBackground(new Color(204,0,0));
        reset.setForeground(Color.WHITE);

        register.setBackground(new Color(0,102,204));
        register.setForeground(Color.WHITE);

        // 🔷 EVENTS
        login.addActionListener(this);
        reset.addActionListener(this);
        register.addActionListener(this);
    }

    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == login) {

            String username = tuser.getText();
            String password = String.valueOf(tpass.getPassword());

            try {
                Connection con = DBManager.getConnection();

                if (con == null) {
                    JOptionPane.showMessageDialog(this, "DB not connected ❌");
                    return;
                }

                String query = "SELECT * FROM users WHERE username=? AND password=?";
                PreparedStatement ps = con.prepareStatement(query);

                ps.setString(1, username);
                ps.setString(2, password);

                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    JOptionPane.showMessageDialog(this, "Login Successful ✅");
                } else {
                    JOptionPane.showMessageDialog(this, "Login Failed ❌");
                }

                rs.close();
                ps.close();
                con.close();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }

        if (e.getSource() == reset) {
            tuser.setText("");
            tpass.setText("");
        }

        if (e.getSource() == register) {
            new AiRegisterPage().setVisible(true);
        }
    }

    public static void main(String[] args) {
        new AiLoginPage().setVisible(true);
    }
}