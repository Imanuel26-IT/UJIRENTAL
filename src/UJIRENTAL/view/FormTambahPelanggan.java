/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package UJIRENTAL.view;

import UJIRENTAL.controller.PelangganController;
import UJIRENTAL.model.Pelanggan;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.sql.SQLException;

/**
 *
 * @author kwi
 */
public class FormTambahPelanggan extends javax.swing.JDialog {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FormTambahPelanggan.class.getName());
    private final PelangganController customerController = new PelangganController();
    private boolean dataSaved = false;

    /**
     * Creates new form FormTambahPelanggan
     */
    public FormTambahPelanggan(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        setLocationRelativeTo(parent);
        attachButtonListeners();
    }
    
    public boolean isDataSaved() {
        return dataSaved;
    }
    
    private void attachButtonListeners() {
        // TODO: Hubungkan tombol Pilih & Clear SIM dan Foto Pelanggan yang belum punya handler di initComponents()
        btnPilihSIM.addActionListener(evt -> chooseImageFile(txtfSIM, "Pilih Foto SIM"));
        btnClearSIM.addActionListener(evt -> clearTextField(txtfSIM));
        btnPilihFotoPelanggan.addActionListener(evt -> chooseImageFile(txtfFoto, "Pilih Foto Pelanggan"));
    }
    
    private void chooseImageFile(JTextField targetField, String dialogTitle) {
        // TODO: Buka JFileChooser gambar dan masukkan path file terpilih ke targetField
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(dialogTitle);
        chooser.setFileFilter(new FileNameExtensionFilter(
                "File Gambar (JPG, JPEG, PNG)", "jpg", "jpeg", "png"
        ));

        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = chooser.getSelectedFile();
            if (selectedFile != null) {
                targetField.setText(selectedFile.getAbsolutePath());
            }
        }
    }
    
    private void clearTextField(JTextField targetField) {
        // TODO: Kosongkan isi text field file/path
        targetField.setText("");
    }
    
    private String copyImageToProjectUploads(String sourcePath, String targetSubFolder, String prefix) {
        if (sourcePath == null || sourcePath.isBlank()) {
            return null;
        }

        File sourceFile = new File(sourcePath);
        if (!sourceFile.exists() || !sourceFile.isFile()) {
            return sourcePath;
        }

        try {
            // TODO: Sesuaikan folder tujuan bila aplikasi dijalankan di luar root folder proyek
            Path targetDir = Paths.get("uploads", targetSubFolder);
            Files.createDirectories(targetDir);

            String fileName = sourceFile.getName();
            int dotIndex = fileName.lastIndexOf('.');
            String extension = (dotIndex >= 0) ? fileName.substring(dotIndex).toLowerCase() : ".jpg";

            String uniqueName = prefix + "_" + System.currentTimeMillis() + "_" + (int) (Math.random() * 1000) + extension;
            Path targetFile = targetDir.resolve(uniqueName);

            Files.copy(
                    sourceFile.toPath(),
                    targetFile,
                    StandardCopyOption.REPLACE_EXISTING
            );

            // Hasil path relatif: "uploads/fotoKTP/ktp_1732....jpg"
            return targetFile.toString().replace('\\', '/');
        } catch (IOException ex) {
            logger.log(java.util.logging.Level.WARNING, "Gagal menyalin file ke folder uploads", ex);
            return sourcePath;
        }
    }
    
    private void saveNewCustomer() {
        // TODO: Validasi input dan simpan data pelanggan baru melalui PelangganController
        String nama = txtfNama.getText().trim();
        String nik = txtfNIK.getText().trim();
        String noHp = txtfHP.getText().trim();
        String alamat = txtfAlamat.getText().trim();
        String email = txtfEmail.getText().trim();

        if (nama.isEmpty() || nik.isEmpty() || noHp.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Nama Pelanggan, NIK, dan No. HP wajib diisi.",
                    "Validasi Data",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (!email.isEmpty() && !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            JOptionPane.showMessageDialog(
                    this,
                    "Format email tidak valid.",
                    "Validasi Data",
                    JOptionPane.WARNING_MESSAGE
            );
            txtfEmail.requestFocusInWindow();
            return;
        }

        String savedKtpPath = copyImageToProjectUploads(txtfKTP.getText().trim(), "fotoKTP", "ktp");
        String savedSimPath = copyImageToProjectUploads(txtfSIM.getText().trim(), "fotoSIM", "sim");
        String savedFotoPath = copyImageToProjectUploads(txtfFoto.getText().trim(), "fotoPelanggan", "pelanggan");

        Pelanggan newCustomer = new Pelanggan();
        newCustomer.setNamaPelanggan(nama);
        newCustomer.setNik(nik);
        newCustomer.setNoTelepon(noHp);
        newCustomer.setAlamat(alamat);
        newCustomer.setEmail(email);
        newCustomer.setFotoKtp(savedKtpPath);
        newCustomer.setFotoSim(savedSimPath);
        newCustomer.setFotoPelanggan(savedFotoPath);

        try {
            boolean inserted = customerController.tambahPelanggan(newCustomer);
            if (inserted) {
                dataSaved = true;
                JOptionPane.showMessageDialog(this, "Data pelanggan baru berhasil ditambahkan.");
                dispose();
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Gagal menambahkan pelanggan. Periksa kembali NIK (tidak boleh duplikat) dan koneksi database.",
                        "Gagal Simpan",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        } catch (SQLException ex) {
            logger.log(java.util.logging.Level.SEVERE, "Error SQL saat menyimpan pelanggan baru", ex);
            JOptionPane.showMessageDialog(
                    this,
                    "Terjadi kesalahan database saat menyimpan pelanggan: " + ex.getMessage(),
                    "Error Database",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        txtForm = new javax.swing.JLabel();
        txtNamaPelanggan = new javax.swing.JLabel();
        txtfNama = new javax.swing.JTextField();
        txtNIK = new javax.swing.JLabel();
        txtfNIK = new javax.swing.JTextField();
        txtHp = new javax.swing.JLabel();
        txtAlamat = new javax.swing.JLabel();
        txtFotoKTP = new javax.swing.JLabel();
        txtSIM = new javax.swing.JLabel();
        txtFotoPelanggan = new javax.swing.JLabel();
        txtfHP = new javax.swing.JTextField();
        txtfAlamat = new javax.swing.JTextField();
        txtfKTP = new javax.swing.JTextField();
        txtfSIM = new javax.swing.JTextField();
        txtfFoto = new javax.swing.JTextField();
        btnPilihKTP = new javax.swing.JButton();
        btnClearKTP = new javax.swing.JButton();
        btnPilihSIM = new javax.swing.JButton();
        btnPilihFotoPelanggan = new javax.swing.JButton();
        btnClearSIM = new javax.swing.JButton();
        btnClearFotoPelanggan = new javax.swing.JButton();
        btnTambahPelanggan = new javax.swing.JButton();
        txtEmail = new javax.swing.JLabel();
        txtfEmail = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        txtForm.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtForm.setText("Form Input Data Pelanggan Baru");

        txtNamaPelanggan.setText("Nama Pelanggan:");

        txtNIK.setText("NIK:");

        txtHp.setText("No. HP:");

        txtAlamat.setText("Alamat:");

        txtFotoKTP.setText("Foto KTP:");

        txtSIM.setText("Foto SIM:");

        txtFotoPelanggan.setText("Foto Pelanggan:");

        txtfHP.addActionListener(this::txtfHPActionPerformed);

        txtfAlamat.addActionListener(this::txtfAlamatActionPerformed);

        btnPilihKTP.setText("Pilih");
        btnPilihKTP.addActionListener(this::btnPilihKTPActionPerformed);

        btnClearKTP.setText("Clear");
        btnClearKTP.addActionListener(this::btnClearKTPActionPerformed);

        btnPilihSIM.setText("Pilih");

        btnPilihFotoPelanggan.setText("Pilih");

        btnClearSIM.setText("Clear");

        btnClearFotoPelanggan.setText("Clear");
        btnClearFotoPelanggan.addActionListener(this::btnClearFotoPelangganActionPerformed);

        btnTambahPelanggan.setText("Tambah Pelanggan");
        btnTambahPelanggan.addActionListener(this::btnTambahPelangganActionPerformed);

        txtEmail.setText("Email:");

        txtfEmail.addActionListener(this::txtfEmailActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtFotoKTP)
                            .addComponent(txtSIM)
                            .addComponent(txtFotoPelanggan))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(txtForm)
                                .addGap(0, 0, Short.MAX_VALUE))
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtNamaPelanggan)
                                    .addComponent(txtNIK)
                                    .addComponent(txtHp)
                                    .addComponent(txtAlamat)
                                    .addComponent(txtEmail))
                                .addGap(18, 18, 18)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                            .addComponent(txtfFoto, javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(txtfSIM, javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(txtfKTP, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 198, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                            .addComponent(btnPilihSIM, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 1, Short.MAX_VALUE)
                                            .addComponent(btnPilihKTP, javax.swing.GroupLayout.PREFERRED_SIZE, 66, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(btnPilihFotoPelanggan, javax.swing.GroupLayout.PREFERRED_SIZE, 66, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                            .addComponent(btnClearSIM, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 1, Short.MAX_VALUE)
                                            .addComponent(btnClearKTP, javax.swing.GroupLayout.PREFERRED_SIZE, 66, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(btnClearFotoPelanggan, javax.swing.GroupLayout.PREFERRED_SIZE, 66, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGap(0, 0, Short.MAX_VALUE))
                                    .addComponent(txtfEmail)
                                    .addComponent(txtfNIK, javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(txtfNama)
                                    .addComponent(txtfAlamat)
                                    .addComponent(txtfHP)))
                            .addComponent(btnTambahPelanggan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(23, 23, 23))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(35, 35, 35)
                .addComponent(txtForm)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtNamaPelanggan)
                    .addComponent(txtfNama, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtNIK)
                    .addComponent(txtfNIK, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtHp)
                    .addComponent(txtfHP, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtAlamat)
                    .addComponent(txtfAlamat, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtEmail)
                    .addComponent(txtfEmail, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtFotoKTP)
                    .addComponent(txtfKTP, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnPilihKTP)
                    .addComponent(btnClearKTP))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtSIM)
                    .addComponent(txtfSIM, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnPilihSIM)
                    .addComponent(btnClearSIM))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtFotoPelanggan)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(txtfFoto, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnPilihFotoPelanggan)
                        .addComponent(btnClearFotoPelanggan)))
                .addGap(18, 18, 18)
                .addComponent(btnTambahPelanggan, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(32, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnPilihKTPActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPilihKTPActionPerformed
        // TODO: Pilih file gambar KTP
        chooseImageFile(txtfKTP, "Pilih Foto KTP");
    }//GEN-LAST:event_btnPilihKTPActionPerformed

    private void btnClearKTPActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearKTPActionPerformed
        // TODO: Bersihkan kolom path Foto KTP
        clearTextField(txtfKTP);
    }//GEN-LAST:event_btnClearKTPActionPerformed

    private void btnClearFotoPelangganActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClearFotoPelangganActionPerformed
        // TODO: Bersihkan kolom path Foto Pelanggan
        clearTextField(txtfFoto);
    }//GEN-LAST:event_btnClearFotoPelangganActionPerformed

    private void txtfHPActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtfHPActionPerformed
        // TODO: Fokuskan ke kolom Alamat saat menekan Enter di No. HP
        txtfAlamat.requestFocusInWindow();
    }//GEN-LAST:event_txtfHPActionPerformed

    private void txtfAlamatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtfAlamatActionPerformed
        // TODO: Fokuskan ke kolom Foto KTP saat menekan Enter di Alamat
        txtfKTP.requestFocusInWindow();
    }//GEN-LAST:event_txtfAlamatActionPerformed

    private void btnTambahPelangganActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahPelangganActionPerformed
        // TODO: txtfKTP.requestFocusInWindow();
        saveNewCustomer();
    }//GEN-LAST:event_btnTambahPelangganActionPerformed

    private void txtfEmailActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtfEmailActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtfEmailActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                FormTambahPelanggan dialog = new FormTambahPelanggan(new javax.swing.JFrame(), true);
                dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosing(java.awt.event.WindowEvent e) {
                        System.exit(0);
                    }
                });
                dialog.setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnClearFotoPelanggan;
    private javax.swing.JButton btnClearKTP;
    private javax.swing.JButton btnClearSIM;
    private javax.swing.JButton btnPilihFotoPelanggan;
    private javax.swing.JButton btnPilihKTP;
    private javax.swing.JButton btnPilihSIM;
    private javax.swing.JButton btnTambahPelanggan;
    private javax.swing.JLabel txtAlamat;
    private javax.swing.JLabel txtEmail;
    private javax.swing.JLabel txtForm;
    private javax.swing.JLabel txtFotoKTP;
    private javax.swing.JLabel txtFotoPelanggan;
    private javax.swing.JLabel txtHp;
    private javax.swing.JLabel txtNIK;
    private javax.swing.JLabel txtNamaPelanggan;
    private javax.swing.JLabel txtSIM;
    private javax.swing.JTextField txtfAlamat;
    private javax.swing.JTextField txtfEmail;
    private javax.swing.JTextField txtfFoto;
    private javax.swing.JTextField txtfHP;
    private javax.swing.JTextField txtfKTP;
    private javax.swing.JTextField txtfNIK;
    private javax.swing.JTextField txtfNama;
    private javax.swing.JTextField txtfSIM;
    // End of variables declaration//GEN-END:variables
}
