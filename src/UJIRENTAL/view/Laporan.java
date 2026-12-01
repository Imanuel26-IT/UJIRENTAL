/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package UJIRENTAL.view;

import UJIRENTAL.controller.TransaksiController;
import UJIRENTAL.model.Transaksi;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import javax.swing.DefaultComboBoxModel;
import javax.swing.table.DefaultTableModel;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 *
 * @author IMANUEL VALEN LINGGI
 */
public class Laporan extends javax.swing.JPanel {

    // Nama kolom tabel
    private static final String[] KOLOM_LAPORAN = {
        "ID", "Pelanggan", "Mobil", "Tanggal Sewa", "Tanggal Kembali",
        "Lama Sewa", "Total", "Denda", "Status"
    };

    private final TransaksiController transaksiController = new TransaksiController();

    // Format tanggal dan uang
    private final SimpleDateFormat formatTanggal = new SimpleDateFormat("dd-MM-yyyy");
    private final NumberFormat formatMataUang = NumberFormat.getCurrencyInstance(new Locale("in", "ID"));

    // Model tabel
    private final DefaultTableModel modelLaporan = new DefaultTableModel(KOLOM_LAPORAN, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    /**
     * Creates new form Laporan
     */
    public Laporan() {
        initComponents();
        siapkanTabel();
        siapkanFilter();
        aturPeriodeAwal();
        muatLaporan();
    }

    private void siapkanTabel() {
        tblDetailLaporan.setModel(modelLaporan);
    }

    private void siapkanFilter() {
        String[] jenisLaporan = {
            "Semua Transaksi", "Sedang Berjalan", "Selesai", "Dibatalkan", "Gratis Loyalty"
        };
        cmbJenisLaporan.setModel(new DefaultComboBoxModel<>(jenisLaporan));

        formatTanggal.setLenient(false);

        pasangListenerPeriode(txtPeriode1);
        pasangListenerPeriode(txtPeriode2);
    }

    private void pasangListenerPeriode(JTextField txtPeriode) {
        txtPeriode.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent evt) {
                muatLaporan();
            }
        });
    }
    
    private void exportLaporanKeExcel() {
        if (modelLaporan.getRowCount() == 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Tidak ada data laporan yang dapat diexport.",
                    "Data Kosong",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        try {
            Path folderLaporan = Paths.get("excel-download", "Laporan");
            if (!Files.exists(folderLaporan) && Files.exists(Paths.get("UJIRENTAL", "excel-download", "Laporan"))) {
                folderLaporan = Paths.get("UJIRENTAL", "excel-download", "Laporan");
            }
            Files.createDirectories(folderLaporan);

            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String namaFile = "Laporan_" + timestamp + ".xls";
            File fileTarget = folderLaporan.resolve(namaFile).toFile();

            StringBuilder xml = new StringBuilder();
            xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            xml.append("<?mso-application progid=\"Excel.Sheet\"?>\n");
            xml.append("<Workbook xmlns=\"urn:schemas-microsoft-com:office:spreadsheet\"\n");
            xml.append(" xmlns:ss=\"urn:schemas-microsoft-com:office:spreadsheet\">\n");
            xml.append("  <Worksheet ss:Name=\"Laporan\">\n");
            xml.append("    <Table>\n");

            xml.append("      <Row>");
            tulisSelXmlLaporan(xml, "Jenis Laporan");
            tulisSelXmlLaporan(xml, String.valueOf(cmbJenisLaporan.getSelectedItem()));
            xml.append("</Row>\n");

            xml.append("      <Row>");
            tulisSelXmlLaporan(xml, "Periode");
            tulisSelXmlLaporan(xml, txtPeriode1.getText().trim() + " s/d " + txtPeriode2.getText().trim());
            xml.append("</Row>\n");

            xml.append("      <Row>");
            tulisSelXmlLaporan(xml, "Total Pendapatan");
            tulisSelXmlLaporan(xml, lblTotalPendapatan.getText().trim());
            tulisSelXmlLaporan(xml, "Total Transaksi");
            tulisSelXmlLaporan(xml, lblTotalTransaksi.getText().trim());
            tulisSelXmlLaporan(xml, "Mobil Tersewa");
            tulisSelXmlLaporan(xml, lblMobilTersewa.getText().trim());
            tulisSelXmlLaporan(xml, "Gratis Loyalty");
            tulisSelXmlLaporan(xml, lblGratisLoyalty.getText().trim());
            xml.append("</Row>\n");

            xml.append("      <Row></Row>\n");

            xml.append("      <Row>");
            for (int col = 0; col < modelLaporan.getColumnCount(); col++) {
                tulisSelXmlLaporan(xml, modelLaporan.getColumnName(col));
            }
            xml.append("</Row>\n");

            for (int row = 0; row < modelLaporan.getRowCount(); row++) {
                xml.append("      <Row>");
                for (int col = 0; col < modelLaporan.getColumnCount(); col++) {
                    Object val = modelLaporan.getValueAt(row, col);
                    tulisSelXmlLaporan(xml, val != null ? val.toString() : "");
                }
                xml.append("</Row>\n");
            }

            xml.append("    </Table>\n");
            xml.append("  </Worksheet>\n");
            xml.append("</Workbook>\n");

            try (BufferedWriter bw = new BufferedWriter(
                    new OutputStreamWriter(new FileOutputStream(fileTarget), StandardCharsets.UTF_8))) {
                bw.write(xml.toString());
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Laporan Excel berhasil disimpan ke:\n" + fileTarget.getPath(),
                    "Export Excel Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal mengexport laporan Excel: " + ex.getMessage(),
                    "Export Excel Gagal",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void tulisSelXmlLaporan(StringBuilder sb, String nilai) {
        String aman = (nilai == null) ? "" : nilai
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
        sb.append("<Cell><Data ss:Type=\"String\">").append(aman).append("</Data></Cell>");
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        cmbJenisLaporan = new javax.swing.JComboBox<>();
        txtPeriode1 = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        txtPeriode2 = new javax.swing.JTextField();
        jPanel2 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        lblGratisLoyalty = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        lblTotalTransaksi = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        lblMobilTersewa = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        lblTotalPendapatan = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblDetailLaporan = new javax.swing.JTable();
        btnNotifikasi = new javax.swing.JButton();
        btnExportExcel = new javax.swing.JButton();

        jLabel1.setText("Jenis Laporan :");

        jLabel2.setText("Periode :");

        cmbJenisLaporan.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cmbJenisLaporan.addActionListener(this::cmbJenisLaporanActionPerformed);

        txtPeriode1.setText("jTextField1");
        txtPeriode1.addActionListener(this::txtPeriode1ActionPerformed);

        jLabel3.setText("s/d");

        txtPeriode2.setText("jTextField1");
        txtPeriode2.addActionListener(this::txtPeriode2ActionPerformed);

        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jPanel3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jLabel7.setText("Gratis Loyalty");

        lblGratisLoyalty.setText("jLabel11");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel7)
                    .addComponent(lblGratisLoyalty))
                .addContainerGap(128, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblGratisLoyalty)
                .addContainerGap(19, Short.MAX_VALUE))
        );

        jPanel4.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jLabel5.setText("Total Transaksi");

        lblTotalTransaksi.setText("jLabel9");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel5)
                    .addComponent(lblTotalTransaksi))
                .addContainerGap(121, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblTotalTransaksi)
                .addContainerGap(19, Short.MAX_VALUE))
        );

        jPanel5.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jLabel6.setText("Mobil Tersewa");

        lblMobilTersewa.setText("jLabel10");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel6)
                    .addComponent(lblMobilTersewa))
                .addContainerGap(121, Short.MAX_VALUE))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblMobilTersewa)
                .addContainerGap(19, Short.MAX_VALUE))
        );

        jPanel6.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jLabel4.setText("Total Pendapatan");

        lblTotalPendapatan.setText("jLabel8");

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel4)
                    .addComponent(lblTotalPendapatan))
                .addContainerGap(105, Short.MAX_VALUE))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblTotalPendapatan)
                .addContainerGap(19, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(27, 27, 27)
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(27, 27, 27)
                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(29, 29, 29)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel7.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jScrollPane2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jScrollPane2MouseClicked(evt);
            }
        });

        tblDetailLaporan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane2.setViewportView(tblDetailLaporan);

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane2)
                .addContainerGap())
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 245, Short.MAX_VALUE)
                .addContainerGap())
        );

        btnNotifikasi.setText("Notifikasi");
        btnNotifikasi.addActionListener(this::btnNotifikasiActionPerformed);

        btnExportExcel.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnExportExcel.setText("Export to Excel");
        btnExportExcel.addActionListener(this::btnExportExcelActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(cmbJenisLaporan, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtPeriode1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtPeriode2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnExportExcel, javax.swing.GroupLayout.PREFERRED_SIZE, 141, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnNotifikasi))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addContainerGap(243, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(jLabel2)
                    .addComponent(cmbJenisLaporan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtPeriode1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3)
                    .addComponent(txtPeriode2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnExportExcel)
                    .addComponent(btnNotifikasi))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(426, Short.MAX_VALUE))
        );

        jScrollPane1.setViewportView(jPanel1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 968, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 553, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents

    private void jScrollPane2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jScrollPane2MouseClicked
    }//GEN-LAST:event_jScrollPane2MouseClicked

    private void cmbJenisLaporanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbJenisLaporanActionPerformed
        muatLaporan();
    }//GEN-LAST:event_cmbJenisLaporanActionPerformed

    private void txtPeriode1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtPeriode1ActionPerformed
        muatLaporan();
    }//GEN-LAST:event_txtPeriode1ActionPerformed

    private void txtPeriode2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtPeriode2ActionPerformed
        muatLaporan();
    }//GEN-LAST:event_txtPeriode2ActionPerformed

    private void btnNotifikasiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNotifikasiActionPerformed
        String sql = "SELECT COUNT(*) AS jumlah FROM transaksi WHERE status_transaksi = 'Sedang Berjalan' AND tanggal_kembali < CURDATE()";

        try (java.sql.Connection conn = UJIRENTAL.util.Koneksi.getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(sql);
             java.sql.ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                int totalTelat = rs.getInt("jumlah");
                if (totalTelat > 0) {
                    JOptionPane.showMessageDialog(this,
                        "PERINGATAN: Ada " + totalTelat + " mobil yang melewati batas tanggal pengembalian!",
                        "Notifikasi Rental",
                        JOptionPane.WARNING_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this,
                        "Aman! Tidak ada transaksi yang melewati batas waktu pengembalian.",
                        "Notifikasi Rental",
                        JOptionPane.INFORMATION_MESSAGE);
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal mengecek notifikasi: " + e.getMessage());
        }
    }//GEN-LAST:event_btnNotifikasiActionPerformed

    private void btnExportExcelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportExcelActionPerformed
        // TODO: Melakukan Export Laporan dalam bentuk Excel
        exportLaporanKeExcel();
    }//GEN-LAST:event_btnExportExcelActionPerformed

    private void aturPeriodeAwal() {
        Calendar awalBulan = Calendar.getInstance();
        awalBulan.set(Calendar.DAY_OF_MONTH, 1);

        txtPeriode1.setText(formatTanggal.format(awalBulan.getTime()));
        txtPeriode2.setText(formatTanggal.format(Calendar.getInstance().getTime()));
    }

    private void muatLaporan() {
        modelLaporan.setRowCount(0);

        Date tanggalAwal = parseTanggal(txtPeriode1.getText());
        Date tanggalAkhir = parseTanggal(txtPeriode2.getText());
        if (tanggalAwal == null || tanggalAkhir == null || tanggalAwal.after(tanggalAkhir)) {
            resetRingkasan();
            return;
        }

        List<Transaksi> semua;
        try {
            semua = transaksiController.getAllTransaksi();
        } catch (SQLException ex) {
            resetRingkasan();
            JOptionPane.showMessageDialog(this,
                    "Gagal memuat laporan: " + ex.getMessage(),
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String jenis = (String) cmbJenisLaporan.getSelectedItem();
        Set<String> mobilTersewa = new HashSet<>();
        BigDecimal totalPendapatan = BigDecimal.ZERO;
        int jumlahGratis = 0;

        for (Transaksi transaksi : semua) {
            if (!sesuaiPeriode(transaksi, tanggalAwal, tanggalAkhir)
                    || !sesuaiJenis(transaksi, jenis)) {
                continue;
            }

            tambahBaris(transaksi);
            if (transaksi.getPlatNomor() != null) {
                mobilTersewa.add(transaksi.getPlatNomor());
            }
            if (transaksi.isGratisPromo()) {
                jumlahGratis++;
            }
            if ("Selesai".equals(transaksi.getStatusTransaksi())) {
                totalPendapatan = totalPendapatan
                        .add(nilaiAtauNol(transaksi.getTotalHarga()))
                        .add(nilaiAtauNol(transaksi.getDenda()));
            }
        }

        lblTotalTransaksi.setText(String.valueOf(modelLaporan.getRowCount()));
        lblMobilTersewa.setText(String.valueOf(mobilTersewa.size()));
        lblGratisLoyalty.setText(String.valueOf(jumlahGratis));
        lblTotalPendapatan.setText(formatRupiah(totalPendapatan));
    }

    private void resetRingkasan() {
        lblTotalTransaksi.setText("0");
        lblMobilTersewa.setText("0");
        lblGratisLoyalty.setText("0");
        lblTotalPendapatan.setText(formatRupiah(BigDecimal.ZERO));
    }

    private void tambahBaris(Transaksi transaksi) {
        modelLaporan.addRow(new Object[]{
            transaksi.getIdTransaksi(),
            transaksi.getNamaPelanggan(),
            transaksi.getNamaMobil(),
            transaksi.getTanggalSewa(),
            transaksi.getTanggalKembali(),
            transaksi.getLamaSewa(),
            formatRupiah(transaksi.getTotalHarga()),
            formatRupiah(transaksi.getDenda()),
            transaksi.getStatusTransaksi()
        });
    }

    private BigDecimal nilaiAtauNol(BigDecimal nilai) {
        return nilai == null ? BigDecimal.ZERO : nilai;
    }

    // Filter
    private boolean sesuaiPeriode(Transaksi transaksi, Date awal, Date akhir) {
        if (transaksi.getTanggalSewa() == null) {
            return false;
        }
        Date tanggalSewa = normalisasiHari(transaksi.getTanggalSewa());
        Date awalNormal = normalisasiHari(awal);
        Date akhirNormal = normalisasiHari(akhir);
        return !tanggalSewa.before(awalNormal) && !tanggalSewa.after(akhirNormal);
    }

    private boolean sesuaiJenis(Transaksi transaksi, String jenis) {
        if ("Semua Transaksi".equals(jenis)) {
            return true;
        }
        if ("Gratis Loyalty".equals(jenis)) {
            return transaksi.isGratisPromo();
        }
        return jenis.equals(transaksi.getStatusTransaksi());
    }

    // Bantuan
    private Date parseTanggal(String teks) {
        try {
            return formatTanggal.parse(teks.trim());
        } catch (ParseException | NullPointerException ex) {
            return null;
        }
    }

    private Date normalisasiHari(Date tanggal) {
        Calendar kalender = Calendar.getInstance();
        kalender.setTime(tanggal);
        kalender.set(Calendar.HOUR_OF_DAY, 0);
        kalender.set(Calendar.MINUTE, 0);
        kalender.set(Calendar.SECOND, 0);
        kalender.set(Calendar.MILLISECOND, 0);
        return kalender.getTime();
    }

    private String formatRupiah(BigDecimal nilai) {
        if (nilai == null) {
            nilai = BigDecimal.ZERO;
        }
        return formatMataUang.format(nilai);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnNotifikasi;
    private javax.swing.JButton btnExportExcel;
    private javax.swing.JComboBox<String> cmbJenisLaporan;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblGratisLoyalty;
    private javax.swing.JLabel lblMobilTersewa;
    private javax.swing.JLabel lblTotalPendapatan;
    private javax.swing.JLabel lblTotalTransaksi;
    private javax.swing.JTable tblDetailLaporan;
    private javax.swing.JTextField txtPeriode1;
    private javax.swing.JTextField txtPeriode2;
    // End of variables declaration//GEN-END:variables
}
