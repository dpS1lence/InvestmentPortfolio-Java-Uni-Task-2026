package app;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Image;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class HoldingForm extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(HoldingForm.class.getName());
    private final Connect db;
    private final User user;
    private final HoldingRepository holdingRepo;
    private String[] COLUMNS = {"Символ", "Име", "Вид", "Брой", "Ср. цена", "Тек. цена", "Стойност", "Валута", "Печалба", "Печалба %"};
    private DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public HoldingForm(Connect db, User user) {
        this.db = db;
        this.user = user;
        holdingRepo = new HoldingRepository(this.db);
        initComponents();
        setLocationRelativeTo(null);
        tblHoldings.setModel(tableModel);
        tblHoldings.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setupProfitRenderers();
        loadIcon();
        lblUser.setText("Наличности на " + user.getFullName());
        loadFromDb();
    }

    private void loadIcon() {
        java.net.URL url = getClass().getResource("/images/avatar.png");
        if (url != null) {
            Image img = new ImageIcon(url).getImage();
            setIconImage(img);
            lblUser.setIcon(new ImageIcon(img.getScaledInstance(28, 28, Image.SCALE_SMOOTH)));
        }
    }

    private void setupProfitRenderers() {
        DefaultTableCellRenderer profitRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.RIGHT);
                setFont(getFont().deriveFont(Font.BOLD));
                if (value instanceof Number) {
                    double amount = ((Number) value).doubleValue();
                    String prefix = amount > 0 ? "+" : "";
                    String suffix = column == 9 ? "%" : "";
                    setText(prefix + String.format(Locale.US, "%.2f", amount) + suffix);
                    if (isSelected) {
                        setForeground(table.getSelectionForeground());
                    } else if (amount > 0) {
                        setForeground(new Color(0, 140, 60));
                    } else if (amount < 0) {
                        setForeground(new Color(200, 30, 30));
                    } else {
                        setForeground(table.getForeground());
                    }
                }
                return this;
            }
        };
        tblHoldings.getColumnModel().getColumn(8).setCellRenderer(profitRenderer);
        tblHoldings.getColumnModel().getColumn(9).setCellRenderer(profitRenderer);
    }

    private void loadFromDb() {
        try {
            List<Holding> holdings = holdingRepo.loadByUser(user.getUserID());
            tableModel.setRowCount(0);
            Map<String, Double> valueByCurrency = new LinkedHashMap<>();
            Map<String, Double> profitByCurrency = new LinkedHashMap<>();
            for (Holding h : holdings) {
                tableModel.addRow(h.getProperties());
                String curr = h.getCurrency();
                valueByCurrency.put(curr, valueByCurrency.getOrDefault(curr, 0.0) + h.getValue());
                profitByCurrency.put(curr, profitByCurrency.getOrDefault(curr, 0.0) + h.getProfit());
            }
            showSummary(holdings.size(), valueByCurrency, profitByCurrency);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Грешка в базата", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showSummary(int count, Map<String, Double> values, Map<String, Double> profits) {
        if (count == 0) {
            lblSummary.setText("Няма налични активи.");
            return;
        }
        StringBuilder sb = new StringBuilder("Позиции: " + count);
        for (String curr : values.keySet()) {
            double val = values.get(curr);
            double prof = profits.get(curr);
            String sign = prof > 0 ? "+" : "";
            sb.append("   |   ").append(curr).append(": ")
                    .append(String.format(Locale.US, "%.2f", val))
                    .append(" (").append(sign)
                    .append(String.format(Locale.US, "%.2f", prof)).append(")");
        }
        lblSummary.setText(sb.toString());
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        lblUser = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblHoldings = new javax.swing.JTable();
        lblSummary = new javax.swing.JLabel();
        btnClose = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Моето портфолио — Наличности");

        pnlHeader.setBackground(new java.awt.Color(230, 242, 250));

        lblUser.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblUser, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblUser, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        jScrollPane1.setViewportView(tblHoldings);

        lblSummary.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N

        btnClose.setText("Затвори");
        btnClose.addActionListener(this::btnCloseActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 860, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblSummary, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(18, 18, 18)
                        .addComponent(btnClose)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 350, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblSummary)
                    .addComponent(btnClose))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnCloseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCloseActionPerformed
        dispose();
    }//GEN-LAST:event_btnCloseActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnClose;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblSummary;
    private javax.swing.JLabel lblUser;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JTable tblHoldings;
    // End of variables declaration//GEN-END:variables
}
