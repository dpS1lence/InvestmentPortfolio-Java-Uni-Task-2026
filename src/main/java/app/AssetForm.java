package app;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class AssetForm extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(AssetForm.class.getName());
    private final Connect db;
    private final AssetRepository assetRepo;
    private List<Asset> assets = new ArrayList<>();
    private List<Asset> shown = new ArrayList<>();
    private String[] COLUMNS = {"Символ", "Име", "Вид", "Цена", "Валута", "Обновена"};
    private DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public AssetForm(Connect db) {
        this.db = db;
        assetRepo = new AssetRepository(this.db);
        initComponents();
        setLocationRelativeTo(null);
        tblAssets.setModel(tableModel);
        tblAssets.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        loadFromDb();
        fillTypes();
    }

    private void loadFromDb() {
        try {
            assets = assetRepo.loadAll();
            show(assets);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Грешка в базата", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void fillTypes() {
        cmbType.addItem("Всички");
        try {
            List<String> types = assetRepo.loadTypes();
            for (String type : types) {
                cmbType.addItem(type);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Грешка в базата", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void show(List<Asset> data) {
        shown = data;
        tableModel.setRowCount(0);
        for (Asset a : data) {
            tableModel.addRow(a.getProperties());
        }
        lblCount.setText("Показани: " + data.size() + " от " + assets.size());
    }

    private void refresh() {
        try {
            assets = assetRepo.loadAll();
            List<Asset> result = assetRepo.loadByType(selectedType());
            show(result);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Грешка в базата", JOptionPane.ERROR_MESSAGE);
        }
    }

    private double parsePrice(String text) {
        double price;
        try {
            price = Double.parseDouble(text);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Цената трябва да е число.",
                    "Невалидни данни", JOptionPane.WARNING_MESSAGE);
            return -1;
        }
        if (Double.isNaN(price) || Double.isInfinite(price) || price < 0) {
            JOptionPane.showMessageDialog(this, "Цената не може да бъде отрицателна.",
                    "Невалидни данни", JOptionPane.WARNING_MESSAGE);
            return -1;
        }
        return price;
    }

    private String selectedType() {
        if (cmbType.getSelectedIndex() <= 0) {
            return null;
        }
        return (String) cmbType.getSelectedItem();
    }

    private void applyFilter() {
        try {
            List<Asset> result = assetRepo.loadByType(selectedType());
            show(result);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Грешка в базата", JOptionPane.ERROR_MESSAGE);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblType = new javax.swing.JLabel();
        cmbType = new javax.swing.JComboBox<>();
        lblCount = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblAssets = new javax.swing.JTable();
        btnAdd = new javax.swing.JButton();
        btnUpdatePrice = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Активи");

        lblType.setText("Вид актив:");

        cmbType.addActionListener(this::cmbTypeActionPerformed);

        jScrollPane1.setViewportView(tblAssets);

        btnAdd.setText("Нов актив");
        btnAdd.addActionListener(this::btnAddActionPerformed);

        btnUpdatePrice.setText("Промяна на цена");
        btnUpdatePrice.addActionListener(this::btnUpdatePriceActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 620, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblType)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbType, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(lblCount, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnAdd)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnUpdatePrice)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblType)
                    .addComponent(cmbType, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblCount))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 320, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAdd)
                    .addComponent(btnUpdatePrice))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void cmbTypeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbTypeActionPerformed
        applyFilter();
    }//GEN-LAST:event_cmbTypeActionPerformed

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        JTextField txtSymbol = new JTextField();
        JTextField txtName = new JTextField();
        JComboBox<String> cmbAssetType = new JComboBox<>();
        for (int i = 1; i < cmbType.getItemCount(); i++) {
            cmbAssetType.addItem(cmbType.getItemAt(i));
        }
        JTextField txtCurrency = new JTextField();
        JTextField txtPrice = new JTextField();

        Object[] fields = {
            "Символ:", txtSymbol,
            "Име:", txtName,
            "Вид:", cmbAssetType,
            "Валута:", txtCurrency,
            "Цена:", txtPrice
        };

        int choice = JOptionPane.showConfirmDialog(this, fields,
                "Нов актив", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        String symbol = txtSymbol.getText().trim().toUpperCase();
        String name = txtName.getText().trim();
        String type = (String) cmbAssetType.getSelectedItem();
        String currency = txtCurrency.getText().trim().toUpperCase();
        String priceText = txtPrice.getText().trim();

        if (symbol.isEmpty() || name.isEmpty() || type == null || currency.isEmpty() || priceText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Моля, попълнете всички полета.",
                    "Невалидни данни", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double price = parsePrice(priceText);
        if (price < 0) {
            return;
        }

        Asset asset = new Asset(0, symbol, name, type, currency, price, LocalDate.now().toString());
        try {
            assetRepo.insert(asset);
            refresh();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Грешка в базата", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnAddActionPerformed

    private void btnUpdatePriceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdatePriceActionPerformed
        int row = tblAssets.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Изберете актив от таблицата.",
                    "Няма избран актив", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Asset selected = shown.get(row);

        JTextField txtPrice = new JTextField(String.valueOf(selected.getCurrentPrice()));
        Object[] fields = {
            "Нова цена за " + selected.getSymbol() + " (" + selected.getCurrency() + "):",
            txtPrice
        };

        int choice = JOptionPane.showConfirmDialog(this, fields,
                "Промяна на цена", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        String priceText = txtPrice.getText().trim();
        if (priceText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Въведете цена.",
                    "Невалидни данни", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double price = parsePrice(priceText);
        if (price < 0) {
            return;
        }

        try {
            assetRepo.updatePrice(selected.getId(), price);
            refresh();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Грешка в базата", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnUpdatePriceActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnUpdatePrice;
    private javax.swing.JComboBox<String> cmbType;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblCount;
    private javax.swing.JLabel lblType;
    private javax.swing.JTable tblAssets;
    // End of variables declaration//GEN-END:variables
}
