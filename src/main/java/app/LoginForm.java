package app;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Color;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;

/**
 * Начален прозорец — вход в приложението.
 * Тук е main(): отваря базата веднъж и я подава на следващите форми.
 */
public class LoginForm extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(LoginForm.class.getName());
    private Color normalBg;
    private final Connect db;
    private final UserRepository userRepo;

    public LoginForm(Connect db) {
        this.db = db;
        userRepo = new UserRepository(this.db);
        initComponents();
        setLocationRelativeTo(null);
        normalBg = txtUser.getBackground();
        loadIcon();
    }

    // картинките са в src/main/resources и се зареждат с getResource
    private void loadIcon() {
        java.net.URL url = getClass().getResource("/images/lock.png");
        if (url != null) {
            setIconImage(new ImageIcon(url).getImage());
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        lblUser = new javax.swing.JLabel();
        lblPass = new javax.swing.JLabel();
        txtUser = new javax.swing.JTextField();
        pwdPass = new javax.swing.JPasswordField();
        btnLogin = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Вход");

        lblUser.setText("Потребител");

        lblPass.setText("Парола");

        btnLogin.setText("Вход");
        btnLogin.addActionListener(this::btnLoginActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(142, 142, 142)
                        .addComponent(btnLogin, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                        .addGap(40, 40, 40)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblPass, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblUser))
                        .addGap(36, 36, 36)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(txtUser, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(pwdPass, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(56, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(42, 42, 42)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblUser)
                    .addComponent(txtUser, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPass)
                    .addComponent(pwdPass, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(50, 50, 50)
                .addComponent(btnLogin)
                .addContainerGap(44, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnLoginActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLoginActionPerformed
        String userName = txtUser.getText().trim();
        char[] pass = pwdPass.getPassword();
        txtUser.setBackground(normalBg);
        pwdPass.setBackground(normalBg);

        User user;
        try {
            user = userRepo.login(userName, pass);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Грешка в базата", JOptionPane.ERROR_MESSAGE);
            return;
        } finally {
            Arrays.fill(pass, '\0'); // паролата не остава в паметта
        }

        if (user == null) {
            txtUser.setBackground(Color.red);
            pwdPass.setBackground(Color.red);
            JOptionPane.showMessageDialog(this,
                    "Грешно име или парола",
                    "Грешка",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // TODO: отворете администраторската или клиентската част, например:
        //   if (user.isAdmin()) new AdminForm(db).setVisible(true);
        //   else new PortfolioForm(db, user).setVisible(true);
        //   dispose();
        JOptionPane.showMessageDialog(this,
                "Добре дошли, " + user.getFullName() + "!\nРоля: " + user.getStatus(),
                "Вход", JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_btnLoginActionPerformed

    public static void main(String[] args) {
        FlatLightLaf.setup();
        java.awt.EventQueue.invokeLater(() -> {
            Path file = Path.of(Connect.DB_FILE);
            if (!Files.exists(file)) {
                JOptionPane.showMessageDialog(null,
                        "Няма файл с база:\n" + file.toAbsolutePath(),
                        "Грешка при стартиране", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Connect db;
            try {
                db = new Connect();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(null,
                        "Няма връзка с базата.\n" + ex.getMessage(),
                        "Грешка при стартиране", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Runtime.getRuntime().addShutdownHook(new Thread(() -> db.close()));
            new LoginForm(db).setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLogin;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JLabel lblPass;
    private javax.swing.JLabel lblUser;
    private javax.swing.JPasswordField pwdPass;
    private javax.swing.JTextField txtUser;
    // End of variables declaration//GEN-END:variables
}
