package app;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class AssetForm extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(AssetForm.class.getName());
    private final Connect db;
    private final AssetRepository assetRepo;
    private List<Asset> assets = new ArrayList<>();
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
        tableModel.setRowCount(0);
        for (Asset a : data) {
            tableModel.addRow(a.getProperties());
        }
        lblCount.setText("Показани: " + data.size() + " от " + assets.size());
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

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Активи");

        lblType.setText("Вид актив:");

        cmbType.addActionListener(this::cmbTypeActionPerformed);

        jScrollPane1.setViewportView(tblAssets);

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
                        .addComponent(lblCount, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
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
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void cmbTypeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbTypeActionPerformed
        applyFilter();
    }//GEN-LAST:event_cmbTypeActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<String> cmbType;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblCount;
    private javax.swing.JLabel lblType;
    private javax.swing.JTable tblAssets;
    // End of variables declaration//GEN-END:variables
}
