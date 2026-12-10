package app;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class TransactionForm extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(TransactionForm.class.getName());
    private final Connect db;
    private final User user;
    private final TransactionRepository transactionRepo;
    private final AssetRepository assetRepo;
    private List<Transaction> transactions = new ArrayList<>();
    private List<Transaction> shown = new ArrayList<>();
    private String[] COLUMNS = {"Дата", "Символ", "Актив", "Вид", "Брой", "Цена", "Такса", "Валута", "Бележка"};
    private DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public TransactionForm(Connect db, User user) {
        this.db = db;
        this.user = user;
        transactionRepo = new TransactionRepository(this.db);
        assetRepo = new AssetRepository(this.db);
        initComponents();
        setLocationRelativeTo(null);
        tblTransactions.setModel(tableModel);
        tblTransactions.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lblUser.setText("Портфолио на " + user.getFullName());
        loadFromDb();
        cmbType.addItem("Всички");
        cmbType.addItem("BUY");
        cmbType.addItem("SELL");
    }

    private void loadFromDb() {
        try {
            transactions = transactionRepo.loadByUser(user.getUserID());
            show(transactions);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Грешка в базата", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void show(List<Transaction> data) {
        shown = data;
        tableModel.setRowCount(0);
        for (Transaction t : data) {
            tableModel.addRow(t.getProperties());
        }
        lblCount.setText("Показани: " + data.size() + " от " + transactions.size());
    }

    private String selectedType() {
        if (cmbType.getSelectedIndex() <= 0) {
            return null;
        }
        return (String) cmbType.getSelectedItem();
    }

    private void applyFilter() {
        try {
            List<Transaction> result = transactionRepo.loadByUserFiltered(
                    user.getUserID(), selectedType(), txtSymbol.getText());
            show(result);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Грешка в базата", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refresh() {
        try {
            transactions = transactionRepo.loadByUser(user.getUserID());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Грешка в базата", JOptionPane.ERROR_MESSAGE);
        }
        applyFilter();
    }

    private Transaction selected() {
        int row = tblTransactions.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Изберете сделка от таблицата.",
                    "Няма избрана сделка", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return shown.get(row);
    }

    private double parseNumber(String text, String field) {
        double value;
        try {
            value = Double.parseDouble(text.trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Полето „" + field + "“ трябва да е число.",
                    "Невалидни данни", JOptionPane.WARNING_MESSAGE);
            return -1;
        }
        if (value < 0) {
            JOptionPane.showMessageDialog(this, "Полето „" + field + "“ не може да е отрицателно.",
                    "Невалидни данни", JOptionPane.WARNING_MESSAGE);
            return -1;
        }
        return value;
    }

    private Transaction askTransaction(String title, Transaction old) {
        List<Asset> assets;
        try {
            assets = assetRepo.loadAll();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Грешка в базата", JOptionPane.ERROR_MESSAGE);
            return null;
        }

        JComboBox<Asset> cmbAsset = new JComboBox<>();
        for (Asset a : assets) {
            cmbAsset.addItem(a);
        }
        JComboBox<String> cmbBuySell = new JComboBox<>();
        cmbBuySell.addItem("BUY");
        cmbBuySell.addItem("SELL");
        JTextField txtQuantity = new JTextField();
        JTextField txtPrice = new JTextField();
        JTextField txtFee = new JTextField("0");
        JTextField txtDate = new JTextField(LocalDate.now().toString());
        JTextField txtNote = new JTextField();

        if (old != null) {
            for (Asset a : assets) {
                if (a.getId() == old.getAssetId()) {
                    cmbAsset.setSelectedItem(a);
                }
            }
            cmbBuySell.setSelectedItem(old.getType());
            txtQuantity.setText(String.valueOf(old.getQuantity()));
            txtPrice.setText(String.valueOf(old.getPrice()));
            txtFee.setText(String.valueOf(old.getFee()));
            txtDate.setText(old.getTradeDate());
            if (old.getNote() != null) {
                txtNote.setText(old.getNote());
            }
        }

        Object[] fields = {
            "Актив:", cmbAsset,
            "Вид:", cmbBuySell,
            "Брой:", txtQuantity,
            "Цена за 1 брой:", txtPrice,
            "Такса:", txtFee,
            "Дата (ГГГГ-ММ-ДД):", txtDate,
            "Бележка:", txtNote
        };
        int choice = JOptionPane.showConfirmDialog(this, fields, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) {
            return null;
        }

        Asset asset = (Asset) cmbAsset.getSelectedItem();
        if (asset == null || txtQuantity.getText().isBlank() || txtPrice.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Актив, брой и цена са задължителни.",
                    "Непълни данни", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        double quantity = parseNumber(txtQuantity.getText(), "Брой");
        if (quantity < 0) {
            return null;
        }
        if (quantity == 0) {
            JOptionPane.showMessageDialog(this, "Броят трябва да е по-голям от 0.",
                    "Невалидни данни", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        double price = parseNumber(txtPrice.getText(), "Цена");
        if (price < 0) {
            return null;
        }
        double fee = 0;
        if (!txtFee.getText().isBlank()) {
            fee = parseNumber(txtFee.getText(), "Такса");
            if (fee < 0) {
                return null;
            }
        }

        String date = txtDate.getText().trim();
        try {
            LocalDate.parse(date);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Датата трябва да е във формат ГГГГ-ММ-ДД.",
                    "Невалидни данни", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        return new Transaction(0, user.getUserID(), asset.getId(),
                (String) cmbBuySell.getSelectedItem(), quantity, price, fee,
                date, txtNote.getText().trim());
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblUser = new javax.swing.JLabel();
        lblType = new javax.swing.JLabel();
        cmbType = new javax.swing.JComboBox<>();
        lblSymbol = new javax.swing.JLabel();
        txtSymbol = new javax.swing.JTextField();
        btnSearch = new javax.swing.JButton();
        lblCount = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblTransactions = new javax.swing.JTable();
        btnAdd = new javax.swing.JButton();
        btnEdit = new javax.swing.JButton();
        btnDelete = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Моите сделки");

        lblType.setText("Сделка:");

        cmbType.addActionListener(this::cmbTypeActionPerformed);

        lblSymbol.setText("Символ:");

        txtSymbol.addActionListener(this::txtSymbolActionPerformed);

        btnSearch.setText("Търси");
        btnSearch.addActionListener(this::btnSearchActionPerformed);

        jScrollPane1.setViewportView(tblTransactions);

        btnAdd.setText("Нова сделка");
        btnAdd.addActionListener(this::btnAddActionPerformed);

        btnEdit.setText("Редакция");
        btnEdit.addActionListener(this::btnEditActionPerformed);

        btnDelete.setText("Изтрий");
        btnDelete.addActionListener(this::btnDeleteActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblUser, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 780, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblType)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbType, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(lblSymbol)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtSymbol, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnSearch)
                        .addGap(18, 18, 18)
                        .addComponent(lblCount, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnAdd)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnEdit)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnDelete)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblUser)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblType)
                    .addComponent(cmbType, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblSymbol)
                    .addComponent(txtSymbol, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSearch)
                    .addComponent(lblCount))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 360, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAdd)
                    .addComponent(btnEdit)
                    .addComponent(btnDelete))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void cmbTypeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbTypeActionPerformed
        applyFilter();
    }//GEN-LAST:event_cmbTypeActionPerformed

    private void txtSymbolActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSymbolActionPerformed
        applyFilter();
    }//GEN-LAST:event_txtSymbolActionPerformed

    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed
        applyFilter();
    }//GEN-LAST:event_btnSearchActionPerformed

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        Transaction t = askTransaction("Нова сделка", null);
        if (t == null) {
            return;
        }
        try {
            transactionRepo.insert(t);
            refresh();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Грешка в базата", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnAddActionPerformed

    private void btnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditActionPerformed
        Transaction selected = selected();
        if (selected == null) {
            return;
        }
        Transaction t = askTransaction("Редакция на сделка", selected);
        if (t == null) {
            return;
        }
        t.setId(selected.getId());
        try {
            transactionRepo.update(t);
            refresh();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Грешка в базата", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnEditActionPerformed

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
        Transaction selected = selected();
        if (selected == null) {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "Да изтрия ли сделката " + selected + "?", "Изтриване",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            transactionRepo.delete(selected.getId());
            refresh();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Грешка в базата", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnDeleteActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnEdit;
    private javax.swing.JButton btnSearch;
    private javax.swing.JComboBox<String> cmbType;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblCount;
    private javax.swing.JLabel lblSymbol;
    private javax.swing.JLabel lblType;
    private javax.swing.JLabel lblUser;
    private javax.swing.JTable tblTransactions;
    private javax.swing.JTextField txtSymbol;
    // End of variables declaration//GEN-END:variables
}
