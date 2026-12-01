/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package UJIRENTAL.view;

import UJIRENTAL.controller.PelangganController;
import UJIRENTAL.controller.TransaksiController;
import UJIRENTAL.model.Transaksi;
import UJIRENTAL.util.Koneksi;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author IMANUEL VALEN LINGGI
 */
public class Pelanggan extends javax.swing.JPanel {

    private static final String PLACEHOLDER_CARI = "ID / Nama Pelanggan";
    private static final String PLACEHOLDER_ID_UPDATE = "Masukan ID Pelanggan yang akan diedit";
    private static final String PLACEHOLDER_NAMA = "Masukan nama";
    private static final String PLACEHOLDER_ALAMAT = "Masukan alamat";
    private static final String PLACEHOLDER_NOMOR = "Masuskan nomor telepon";
    private static final String PLACEHOLDER_EMAIL = "Masukan email";
    private static final String PLACEHOLDER_ID_DELETE = "Masukan ID Pelanggan yang akan di delete";
    private static final String KODE_PASSWORD_CREDENTIALS = "UPDATE_CREDENTIALS";

    private final PelangganController pelangganCtrl;
    private final TransaksiController transaksiController = new TransaksiController();
    private DefaultTableModel modelTabelPelanggan;
    private Integer idPelangganTerpilih = null;
    private UJIRENTAL.model.Pelanggan pelangganTerpilih = null;

    public Pelanggan() {
        initComponents();
        pelangganCtrl = new PelangganController();
        siapkanModelTabel();
        pasangListenerTambahan();
        muatUlangDataPelanggan();
    }

    private void siapkanModelTabel() {
        modelTabelPelanggan = new DefaultTableModel(
                new Object[]{"ID Pelanggan", "NIK", "Nama", "Alamat", "Nomor Telepon", "Email"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablePelanggan.setModel(modelTabelPelanggan);
    }

    private void pasangListenerTambahan() {
        btnCariPelanggan.addActionListener(evt -> prosesCariPelanggan());
        btnDeleteDelete.addActionListener(evt -> prosesHapusPelanggan());
        btnUpdateCred.addActionListener(evt -> bukaDialogUpdateCredentials());

        tablePelanggan.getSelectionModel().addListSelectionListener(evt -> {
            if (!evt.getValueIsAdjusting()) {
                pilihBarisPelangganDariTabel();
            }
        });

        tablePelanggan.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evt) {
                if (evt.getClickCount() >= 1) {
                    pilihBarisPelangganDariTabel();
                }
            }
        });
    }

    private void pilihBarisPelangganDariTabel() {
        int selectedRow = tablePelanggan.getSelectedRow();
        if (selectedRow < 0 || modelTabelPelanggan == null) {
            return;
        }

        int modelRow = tablePelanggan.convertRowIndexToModel(selectedRow);
        Object nilaiId = modelTabelPelanggan.getValueAt(modelRow, 0);
        if (nilaiId == null) {
            return;
        }

        try {
            int id = Integer.parseInt(nilaiId.toString().trim());
            idPelangganTerpilih = id;

            txtfieldIDPelangganUpdate.setText(String.valueOf(id));
            txtfieldIDDelete.setText(String.valueOf(id));

            try {
                UJIRENTAL.model.Pelanggan dataDipilih = pelangganCtrl.getPelangganById(id);
                pelangganTerpilih = dataDipilih;
                if (dataDipilih != null) {
                    txtfieldNamaUpdate.setText(dataDipilih.getNamaPelanggan() != null ? dataDipilih.getNamaPelanggan() : "");
                    txtfieldAlamatUpdate.setText(dataDipilih.getAlamat() != null ? dataDipilih.getAlamat() : "");
                    txtfieldnomorUpdate.setText(dataDipilih.getNoTelepon() != null ? dataDipilih.getNoTelepon() : "");
                    txtfieldemailUpdate.setText(dataDipilih.getEmail() != null ? dataDipilih.getEmail() : "");
                    return;
                }
            } catch (SQLException ex) {
                // Jika gagal ambil detail terbaru, tetap isi dari baris tabel
            }

            txtfieldNamaUpdate.setText(amanKeString(modelTabelPelanggan.getValueAt(modelRow, 2)));
            txtfieldAlamatUpdate.setText(amanKeString(modelTabelPelanggan.getValueAt(modelRow, 3)));
            txtfieldnomorUpdate.setText(amanKeString(modelTabelPelanggan.getValueAt(modelRow, 4)));
            txtfieldemailUpdate.setText(amanKeString(modelTabelPelanggan.getValueAt(modelRow, 5)));
        } catch (NumberFormatException ex) {
            idPelangganTerpilih = null;
            pelangganTerpilih = null;
        }
    }

    private boolean punyaTransaksiSedangBerjalan(int idPelanggan, String namaPelanggan) {
        try {
            List<Transaksi> daftar = transaksiController.getAllTransaksi();
            for (Transaksi t : daftar) {
                boolean cocokId = idPelanggan > 0 && t.getIdPelanggan() == idPelanggan;
                boolean cocokNama = namaPelanggan != null
                        && !namaPelanggan.trim().isEmpty()
                        && t.getNamaPelanggan() != null
                        && namaPelanggan.trim().equalsIgnoreCase(t.getNamaPelanggan().trim());

                if ((cocokId || cocokNama)
                        && "Sedang Berjalan".equalsIgnoreCase(t.getStatusTransaksi())) {
                    return true;
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal memeriksa status transaksi pelanggan: " + ex.getMessage(),
                    "Kesalahan Database",
                    JOptionPane.ERROR_MESSAGE
            );
        }
        return false;
    }

    private void tampilkanFotoKTP() {
        UJIRENTAL.model.Pelanggan data = ambilDataPelangganAktif();
        if (data == null) {
            return;
        }
        tampilkanGambarDialog("Foto KTP", data, data.getFotoKtp());
    }

    private void tampilkanFotoSIM() {
        UJIRENTAL.model.Pelanggan data = ambilDataPelangganAktif();
        if (data == null) {
            return;
        }
        tampilkanGambarDialog("Foto SIM", data, ambilPathFotoDariModel(data, "fotoSIM"));
    }

    private void tampilkanFotoPelanggan() {
        UJIRENTAL.model.Pelanggan data = ambilDataPelangganAktif();
        if (data == null) {
            return;
        }
        tampilkanGambarDialog("Foto Pelanggan", data, ambilPathFotoDariModel(data, "fotoPelanggan"));
    }

    private UJIRENTAL.model.Pelanggan ambilDataPelangganAktif() {
        if (idPelangganTerpilih == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Klik salah satu baris pelanggan pada tabel terlebih dahulu.",
                    "Pilih Pelanggan",
                    JOptionPane.WARNING_MESSAGE
            );
            return null;
        }

        UJIRENTAL.model.Pelanggan data;
        try {
            data = pelangganCtrl.getPelangganById(idPelangganTerpilih);
            if (data == null) {
                data = pelangganTerpilih;
            } else {
                pelangganTerpilih = data;
            }
        } catch (SQLException ex) {
            tampilkanKesalahanDatabase("memuat data foto pelanggan", ex);
            data = pelangganTerpilih;
        }

        if (data == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Data pelanggan tidak ditemukan.",
                    "Data Kosong",
                    JOptionPane.WARNING_MESSAGE
            );
            return null;
        }

        if (!punyaTransaksiSedangBerjalan(data.getIdPelanggan(), data.getNamaPelanggan())) {
            JOptionPane.showMessageDialog(
                    this,
                    "Foto hanya dapat ditampilkan saat pelanggan memiliki transaksi berstatus 'Sedang Berjalan'.",
                    "Akses Foto Ditolak",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return null;
        }

        return data;
    }

    private UJIRENTAL.model.Pelanggan ambilTargetPelangganUntukUpdate() {
        Integer idTarget = idPelangganTerpilih;
        if (idTarget == null) {
            String idTeks = ambilTeksBersih(txtfieldIDPelangganUpdate.getText(), PLACEHOLDER_ID_UPDATE);
            idTarget = parsingIdPositif(idTeks, "ID Pelanggan");
        }
        if (idTarget == null) {
            return null;
        }

        try {
            UJIRENTAL.model.Pelanggan data = pelangganCtrl.getPelangganById(idTarget);
            if (data == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Pelanggan dengan ID " + idTarget + " tidak ditemukan.",
                        "Tidak Ditemukan",
                        JOptionPane.WARNING_MESSAGE
                );
            }
            return data;
        } catch (SQLException ex) {
            tampilkanKesalahanDatabase("memuat data pelanggan", ex);
            return null;
        }
    }

    private boolean mintaDanVerifikasiPasswordAdmin() {
        JPasswordField pf = new JPasswordField();
        int pilihan = JOptionPane.showConfirmDialog(
                this,
                pf,
                "Masukkan Password Admin",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (pilihan != JOptionPane.OK_OPTION) {
            return false;
        }

        char[] chars = pf.getPassword();
        String inputPassword = new String(chars);
        Arrays.fill(chars, '\0');

        if (inputPassword.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Password admin tidak boleh kosong.",
                    "Validasi",
                    JOptionPane.WARNING_MESSAGE
            );
            return false;
        }

        String sql = "SELECT password_hash FROM pengaturan_admin WHERE kode = ? LIMIT 1";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, KODE_PASSWORD_CREDENTIALS);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Password admin belum terdaftar di tabel pengaturan_admin.",
                            "Konfigurasi Tidak Ditemukan",
                            JOptionPane.ERROR_MESSAGE
                    );
                    return false;
                }

                String hashDb = rs.getString("password_hash");
                String hashInput = sha256Hex(inputPassword);

                if (hashDb != null && hashDb.equalsIgnoreCase(hashInput)) {
                    return true;
                }

                JOptionPane.showMessageDialog(
                        this,
                        "Password admin salah.",
                        "Akses Ditolak",
                        JOptionPane.ERROR_MESSAGE
                );
                return false;
            }
        } catch (SQLException ex) {
            tampilkanKesalahanDatabase("memverifikasi password admin", ex);
            return false;
        }
    }

    private String sha256Hex(String teks) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(teks.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception ex) {
            throw new IllegalStateException("Gagal membuat hash SHA-256", ex);
        }
    }

    private void bukaDialogUpdateCredentials() {
        UJIRENTAL.model.Pelanggan target = ambilTargetPelangganUntukUpdate();
        if (target == null) {
            return;
        }

        if (!mintaDanVerifikasiPasswordAdmin()) {
            return;
        }

        Window ownerWindow = SwingUtilities.getWindowAncestor(this);
        Frame parentFrame = (ownerWindow instanceof Frame) ? (Frame) ownerWindow : null;

        JDialog dialog = new JDialog(
                parentFrame,
                "Update Credentials - " + target.getNamaPelanggan(),
                true
        );
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridLayout(3, 4, 8, 8));
        formPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 6, 12));

        JTextField tfKtp = new JTextField(target.getFotoKtp() != null ? target.getFotoKtp() : "");
        JTextField tfSim = new JTextField(target.getFotoSim() != null ? target.getFotoSim() : "");
        JTextField tfFoto = new JTextField(target.getFotoPelanggan() != null ? target.getFotoPelanggan() : "");

        JButton btnPilihKtp = new JButton("Pilih");
        JButton btnClearKtp = new JButton("Clear");
        JButton btnPilihSim = new JButton("Pilih");
        JButton btnClearSim = new JButton("Clear");
        JButton btnPilihFoto = new JButton("Pilih");
        JButton btnClearFoto = new JButton("Clear");

        btnPilihKtp.addActionListener(e -> pilihGambarUntukField(dialog, tfKtp, "Pilih Foto KTP"));
        btnClearKtp.addActionListener(e -> tfKtp.setText(""));
        btnPilihSim.addActionListener(e -> pilihGambarUntukField(dialog, tfSim, "Pilih Foto SIM"));
        btnClearSim.addActionListener(e -> tfSim.setText(""));
        btnPilihFoto.addActionListener(e -> pilihGambarUntukField(dialog, tfFoto, "Pilih Foto Pelanggan"));
        btnClearFoto.addActionListener(e -> tfFoto.setText(""));

        formPanel.add(new JLabel("Foto KTP:"));
        formPanel.add(tfKtp);
        formPanel.add(btnPilihKtp);
        formPanel.add(btnClearKtp);

        formPanel.add(new JLabel("Foto SIM:"));
        formPanel.add(tfSim);
        formPanel.add(btnPilihSim);
        formPanel.add(btnClearSim);

        formPanel.add(new JLabel("Foto Pelanggan:"));
        formPanel.add(tfFoto);
        formPanel.add(btnPilihFoto);
        formPanel.add(btnClearFoto);

        JPanel tombolPanel = new JPanel();
        JButton btnSimpan = new JButton("Simpan Credentials");
        JButton btnBatal = new JButton("Batal");

        btnSimpan.addActionListener(e -> {
            String pathKtp = salinFotoKeUploads(tfKtp.getText().trim(), "fotoKTP", "ktp");
            String pathSim = salinFotoKeUploads(tfSim.getText().trim(), "fotoSIM", "sim");
            String pathFoto = salinFotoKeUploads(tfFoto.getText().trim(), "fotoPelanggan", "pelanggan");

            target.setFotoKtp(pathKtp == null || pathKtp.isBlank() ? null : pathKtp);
            target.setFotoSim(pathSim == null || pathSim.isBlank() ? null : pathSim);
            target.setFotoPelanggan(pathFoto == null || pathFoto.isBlank() ? null : pathFoto);

            try {
                if (pelangganCtrl.updatePelanggan(target)) {
                    JOptionPane.showMessageDialog(dialog, "Foto KTP, SIM, dan Pelanggan berhasil diperbarui.");
                    dialog.dispose();
                    muatUlangDataPelanggan();
                } else {
                    JOptionPane.showMessageDialog(
                            dialog,
                            "Gagal mengupdate foto pelanggan.",
                            "Gagal Update",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            } catch (SQLException ex) {
                tampilkanKesalahanDatabase("mengupdate foto credentials", ex);
            }
        });

        btnBatal.addActionListener(e -> dialog.dispose());

        tombolPanel.add(btnSimpan);
        tombolPanel.add(btnBatal);

        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(tombolPanel, BorderLayout.SOUTH);
        dialog.setSize(620, 210);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void pilihGambarUntukField(Component parent, JTextField targetField, String judul) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(judul);
        chooser.setFileFilter(new FileNameExtensionFilter(
                "File Gambar (JPG, JPEG, PNG)", "jpg", "jpeg", "png"
        ));
        if (chooser.showOpenDialog(parent) == JFileChooser.APPROVE_OPTION && chooser.getSelectedFile() != null) {
            targetField.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }

    private String salinFotoKeUploads(String sourcePath, String subFolder, String prefix) {
        if (sourcePath == null || sourcePath.isBlank()) {
            return null;
        }
        File sourceFile = new File(sourcePath);
        if (!sourceFile.exists() || !sourceFile.isFile()) {
            return sourcePath;
        }
        try {
            Path targetDir = Paths.get("uploads", subFolder);
            Files.createDirectories(targetDir);

            String fileName = sourceFile.getName();
            int dotIndex = fileName.lastIndexOf('.');
            String extension = (dotIndex >= 0) ? fileName.substring(dotIndex).toLowerCase() : ".jpg";

            String uniqueName = prefix + "_" + System.currentTimeMillis() + "_" + (int) (Math.random() * 1000) + extension;
            Path targetFile = targetDir.resolve(uniqueName);

            Files.copy(sourceFile.toPath(), targetFile, StandardCopyOption.REPLACE_EXISTING);
            return targetFile.toString().replace('\\', '/');
        } catch (IOException ex) {
            return sourcePath;
        }
    }

    private void tampilkanGambarDialog(String judulFoto, UJIRENTAL.model.Pelanggan data, String pathFoto) {
        if (pathFoto == null || pathFoto.isBlank()) {
            JOptionPane.showMessageDialog(
                    this,
                    judulFoto + " belum tersedia untuk pelanggan terpilih.",
                    "Foto Tidak Ditemukan",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        File fileGambar = resolveFileGambar(pathFoto);
        if (fileGambar == null || !fileGambar.exists() || !fileGambar.isFile()) {
            JOptionPane.showMessageDialog(
                    this,
                    "File gambar tidak ditemukan di path: " + pathFoto,
                    "File Hilang",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        ImageIcon rawIcon = new ImageIcon(fileGambar.getAbsolutePath());
        if (rawIcon.getIconWidth() <= 0 || rawIcon.getIconHeight() <= 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Format file tidak dapat dimuat sebagai gambar: " + fileGambar.getName(),
                    "Gagal Memuat Gambar",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        int maxWidth = 640;
        int maxHeight = 460;
        int origWidth = rawIcon.getIconWidth();
        int origHeight = rawIcon.getIconHeight();

        double scale = Math.min((double) maxWidth / origWidth, (double) maxHeight / origHeight);
        if (scale > 1.0) {
            scale = 1.0;
        }
        int scaledWidth = Math.max(1, (int) Math.round(origWidth * scale));
        int scaledHeight = Math.max(1, (int) Math.round(origHeight * scale));

        Image scaledImage = rawIcon.getImage().getScaledInstance(scaledWidth, scaledHeight, Image.SCALE_SMOOTH);

        Window ownerWindow = SwingUtilities.getWindowAncestor(this);
        Frame parentFrame = (ownerWindow instanceof Frame) ? (Frame) ownerWindow : null;

        String namaPelanggan = (data != null && data.getNamaPelanggan() != null)
                ? data.getNamaPelanggan()
                : ("ID " + idPelangganTerpilih);

        JDialog dialogFoto = new JDialog(parentFrame, judulFoto + " - " + namaPelanggan, true);
        dialogFoto.setLayout(new BorderLayout(8, 8));

        JLabel lblGambar = new JLabel(new ImageIcon(scaledImage));
        lblGambar.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel lblInfoPath = new JLabel("Path: " + fileGambar.getPath());
        lblInfoPath.setHorizontalAlignment(SwingConstants.CENTER);

        JScrollPane scrollPane = new JScrollPane(lblGambar);
        scrollPane.setPreferredSize(new Dimension(
                Math.min(maxWidth + 40, scaledWidth + 40),
                Math.min(maxHeight + 40, scaledHeight + 40)
        ));

        dialogFoto.add(scrollPane, BorderLayout.CENTER);
        dialogFoto.add(lblInfoPath, BorderLayout.SOUTH);
        dialogFoto.pack();
        dialogFoto.setLocationRelativeTo(this);
        dialogFoto.setVisible(true);
    }

    private String ambilPathFotoDariModel(UJIRENTAL.model.Pelanggan data, String subFolderUpload) {
        if (data == null) {
            return null;
        }
        if ("fotoKTP".equals(subFolderUpload)) {
            return data.getFotoKtp();
        }
        if ("fotoSIM".equals(subFolderUpload)) {
            return data.getFotoSim();
        }
        if ("fotoPelanggan".equals(subFolderUpload)) {
            return data.getFotoPelanggan();
        }
        return null;
    }

    private void salinFieldFotoLama(UJIRENTAL.model.Pelanggan sumber, UJIRENTAL.model.Pelanggan tujuan) {
        if (sumber == null || tujuan == null) {
            return;
        }
        tujuan.setFotoKtp(sumber.getFotoKtp());
        tujuan.setFotoSim(sumber.getFotoSim());
        tujuan.setFotoPelanggan(sumber.getFotoPelanggan());
    }

    private File resolveFileGambar(String pathFoto) {
        Path p = Paths.get(pathFoto);
        if (Files.exists(p)) {
            return p.toFile();
        }
        Path alt = Paths.get("UJIRENTAL", pathFoto);
        if (Files.exists(alt)) {
            return alt.toFile();
        }
        return p.toFile();
    }

    private String amanKeString(Object nilai) {
        return nilai != null ? nilai.toString() : "";
    }

    private void tampilkanKeTablePelanggan(List<UJIRENTAL.model.Pelanggan> daftarData) {
        modelTabelPelanggan.setRowCount(0);
        idPelangganTerpilih = null;
        pelangganTerpilih = null;
        if (daftarData == null) {
            return;
        }
        for (UJIRENTAL.model.Pelanggan pelanggan : daftarData) {
            modelTabelPelanggan.addRow(new Object[]{
                pelanggan.getIdPelanggan(),
                pelanggan.getNik(),
                pelanggan.getNamaPelanggan(),
                pelanggan.getAlamat(),
                pelanggan.getNoTelepon(),
                pelanggan.getEmail()
            });
        }
    }

    private String ambilTeksBersih(String nilai, String placeholder) {
        if (nilai == null) {
            return "";
        }
        String hasil = nilai.trim();
        return hasil.isEmpty() || hasil.equalsIgnoreCase(placeholder) ? "" : hasil;
    }

    public void muatUlangDataPelanggan() {
        try {
            List<UJIRENTAL.model.Pelanggan> semuaPelanggan = pelangganCtrl.getAllPelanggan();
            tampilkanKeTablePelanggan(semuaPelanggan);
            lblTotalPelanggan.setText(String.valueOf(semuaPelanggan.size()));
        } catch (SQLException ex) {
            tampilkanKesalahanDatabase("memuat data pelanggan", ex);
        }
    }

    private Integer parsingIdPositif(String teksId, String namaField) {
        if (teksId.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this, namaField + " harus diisi.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        try {
            int id = Integer.parseInt(teksId);
            if (id > 0) {
                return id;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this, namaField + " harus berupa angka.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        JOptionPane.showMessageDialog(
                this, namaField + " harus berupa angka lebih besar dari 0.",
                "Validasi", JOptionPane.WARNING_MESSAGE);
        return null;
    }

    private void prosesCariPelanggan() {
        String kataKunci = ambilTeksBersih(txtCariPelanggan.getText(), PLACEHOLDER_CARI);
        if (kataKunci.isEmpty()) {
            muatUlangDataPelanggan();
            return;
        }

        try {
            List<UJIRENTAL.model.Pelanggan> hasilGabungan = new ArrayList<>();
            try {
                UJIRENTAL.model.Pelanggan ditemukan
                        = pelangganCtrl.getPelangganById(Integer.parseInt(kataKunci));
                if (ditemukan != null) {
                    hasilGabungan.add(ditemukan);
                }
            } catch (NumberFormatException ex) {
                // Kata kunci bukan ID; pencarian nama tetap dijalankan.
            }

            List<UJIRENTAL.model.Pelanggan> hasilNama = pelangganCtrl.cariPelanggan(kataKunci);
            for (UJIRENTAL.model.Pelanggan pelanggan : hasilNama) {
                boolean sudahAda = false;
                for (UJIRENTAL.model.Pelanggan data : hasilGabungan) {
                    if (data.getIdPelanggan() == pelanggan.getIdPelanggan()) {
                        sudahAda = true;
                        break;
                    }
                }
                if (!sudahAda) {
                    hasilGabungan.add(pelanggan);
                }
            }
            tampilkanKeTablePelanggan(hasilGabungan);
        } catch (SQLException ex) {
            tampilkanKesalahanDatabase("mencari pelanggan", ex);
        }
    }

    private void prosesUpdatePelanggan() {
        Integer idTarget = idPelangganTerpilih;
        if (idTarget == null) {
            String idTeks = ambilTeksBersih(txtfieldIDPelangganUpdate.getText(), PLACEHOLDER_ID_UPDATE);
            idTarget = parsingIdPositif(idTeks, "ID Pelanggan");
        }
        if (idTarget == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Klik salah satu baris pelanggan pada tabel terlebih dahulu.",
                    "Pilih Pelanggan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            UJIRENTAL.model.Pelanggan dataLama = pelangganCtrl.getPelangganById(idTarget);
            if (dataLama == null) {
                JOptionPane.showMessageDialog(
                        this, "Pelanggan dengan ID " + idTarget + " tidak ditemukan.",
                        "Tidak Ditemukan", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String namaBaru = ambilTeksBersih(txtfieldNamaUpdate.getText(), PLACEHOLDER_NAMA);
            String alamatBaru = ambilTeksBersih(txtfieldAlamatUpdate.getText(), PLACEHOLDER_ALAMAT);
            String nomorBaru = ambilTeksBersih(txtfieldnomorUpdate.getText(), PLACEHOLDER_NOMOR);
            String emailBaru = ambilTeksBersih(txtfieldemailUpdate.getText(), PLACEHOLDER_EMAIL);

            UJIRENTAL.model.Pelanggan dataUpdate = new UJIRENTAL.model.Pelanggan();
            dataUpdate.setIdPelanggan(dataLama.getIdPelanggan());
            dataUpdate.setNik(dataLama.getNik());
            dataUpdate.setNamaPelanggan(!namaBaru.isEmpty() ? namaBaru : dataLama.getNamaPelanggan());
            dataUpdate.setAlamat(!alamatBaru.isEmpty() ? alamatBaru : dataLama.getAlamat());
            dataUpdate.setNoTelepon(!nomorBaru.isEmpty() ? nomorBaru : dataLama.getNoTelepon());
            dataUpdate.setEmail(!emailBaru.isEmpty() ? emailBaru : dataLama.getEmail());
            salinFieldFotoLama(dataLama, dataUpdate);

            boolean berhasil = pelangganCtrl.updatePelanggan(dataUpdate);
            if (berhasil) {
                JOptionPane.showMessageDialog(this, "Data pelanggan ID " + idTarget + " berhasil diupdate.");
                idPelangganTerpilih = null;
                pelangganTerpilih = null;
                txtfieldIDPelangganUpdate.setText(PLACEHOLDER_ID_UPDATE);
                txtfieldNamaUpdate.setText(PLACEHOLDER_NAMA);
                txtfieldAlamatUpdate.setText(PLACEHOLDER_ALAMAT);
                txtfieldnomorUpdate.setText(PLACEHOLDER_NOMOR);
                txtfieldemailUpdate.setText(PLACEHOLDER_EMAIL);
                txtfieldIDDelete.setText(PLACEHOLDER_ID_DELETE);
                muatUlangDataPelanggan();
                tablePelanggan.clearSelection();
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Gagal mengupdate data pelanggan ID " + idTarget + ".",
                        "Gagal Update",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        } catch (SQLException ex) {
            tampilkanKesalahanDatabase("mengupdate data pelanggan", ex);
        }
    }

    private String cekKelayakanHapusPelanggan(int idPelanggan, String namaPelanggan) {
        try {
            List<Transaksi> daftar = transaksiController.getAllTransaksi();
            for (Transaksi t : daftar) {
                boolean cocokId = idPelanggan > 0 && t.getIdPelanggan() == idPelanggan;
                boolean cocokNama = namaPelanggan != null
                        && !namaPelanggan.trim().isEmpty()
                        && t.getNamaPelanggan() != null
                        && namaPelanggan.trim().equalsIgnoreCase(t.getNamaPelanggan().trim());

                if (cocokId || cocokNama) {
                    String status = t.getStatusTransaksi() != null ? t.getStatusTransaksi().trim() : "";
                    if ("Sedang Berjalan".equalsIgnoreCase(status)) {
                        return "Pelanggan memiliki transaksi berstatus 'Sedang Berjalan' sehingga tidak dapat dihapus.";
                    }
                    if (!"Selesai".equalsIgnoreCase(status)) {
                        return "Pelanggan memiliki transaksi berstatus '" + status + "' (belum 'Selesai') sehingga tidak dapat dihapus.";
                    }
                }
            }
            return null; // Lolos: belum ada transaksi atau seluruh transaksinya berstatus 'Selesai'
        } catch (SQLException ex) {
            tampilkanKesalahanDatabase("memeriksa riwayat transaksi pelanggan", ex);
            return "Gagal memverifikasi status transaksi pelanggan.";
        }
    }
    
    private void prosesHapusPelanggan() {
        Integer idHapus = idPelangganTerpilih;
        if (idHapus == null) {
            String idTeks = ambilTeksBersih(txtfieldIDDelete.getText(), PLACEHOLDER_ID_DELETE);
            idHapus = parsingIdPositif(idTeks, "ID Pelanggan");
        }
        if (idHapus == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Klik salah satu baris pelanggan pada tabel yang ingin dihapus.",
                    "Pilih Pelanggan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            UJIRENTAL.model.Pelanggan dataTarget = pelangganCtrl.getPelangganById(idHapus);
            if (dataTarget == null) {
                JOptionPane.showMessageDialog(
                        this, "Pelanggan dengan ID " + idHapus + " tidak ditemukan.",
                        "Tidak Ditemukan", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String alasanDitolak = cekKelayakanHapusPelanggan(
                    dataTarget.getIdPelanggan(),
                    dataTarget.getNamaPelanggan()
            );
            if (alasanDitolak != null) {
                JOptionPane.showMessageDialog(
                        this,
                        alasanDitolak,
                        "Tidak Dapat Menghapus Pelanggan",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            int konfirmasi = JOptionPane.showConfirmDialog(
                    this,
                    "Hapus pelanggan \"" + dataTarget.getNamaPelanggan() + "\" (ID: " + idHapus + ")?",
                    "Konfirmasi Delete",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if (konfirmasi == JOptionPane.YES_OPTION) {
                boolean terhapus = pelangganCtrl.hapusPelanggan(idHapus);
                if (terhapus) {
                    JOptionPane.showMessageDialog(this, "Pelanggan ID " + idHapus + " berhasil dihapus.");
                    idPelangganTerpilih = null;
                    pelangganTerpilih = null;
                    txtfieldIDDelete.setText(PLACEHOLDER_ID_DELETE);
                    txtfieldIDPelangganUpdate.setText(PLACEHOLDER_ID_UPDATE);
                    txtfieldNamaUpdate.setText(PLACEHOLDER_NAMA);
                    txtfieldAlamatUpdate.setText(PLACEHOLDER_ALAMAT);
                    txtfieldnomorUpdate.setText(PLACEHOLDER_NOMOR);
                    txtfieldemailUpdate.setText(PLACEHOLDER_EMAIL);
                    muatUlangDataPelanggan();
                    tablePelanggan.clearSelection();
                } else {
                    JOptionPane.showMessageDialog(
                            this,
                            "Gagal menghapus pelanggan ID " + idHapus + ". Periksa constraint foreign key pada tabel transaksi di database.",
                            "Gagal Delete",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        } catch (SQLException ex) {
            tampilkanKesalahanDatabase("menghapus data pelanggan", ex);
        }
    }

    private void tampilkanKesalahanDatabase(String aksi, SQLException ex) {
        JOptionPane.showMessageDialog(
                this,
                "Gagal " + aksi + ": " + ex.getMessage(),
                "Kesalahan Database",
                JOptionPane.ERROR_MESSAGE
        );
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        txtCariPelanggan = new javax.swing.JTextField();
        pnlTotalMobil = new javax.swing.JPanel();
        lblTotalPelanggan = new javax.swing.JLabel();
        txtTotalPelanggan = new javax.swing.JLabel();
        btnCariPelanggan = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        txtdeletepelanggan = new javax.swing.JLabel();
        txtIDDelete = new javax.swing.JLabel();
        txtfieldIDDelete = new javax.swing.JTextField();
        btnDeleteDelete = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tablePelanggan = new javax.swing.JTable();
        jPanel5 = new javax.swing.JPanel();
        txtUpdatePelanggan = new javax.swing.JLabel();
        txtIDUpdate = new javax.swing.JLabel();
        txtnamaUpdate = new javax.swing.JLabel();
        txtalamatUpdate = new javax.swing.JLabel();
        txtnomorUpdate = new javax.swing.JLabel();
        txtemailUpdate = new javax.swing.JLabel();
        txtfieldIDPelangganUpdate = new javax.swing.JTextField();
        txtfieldNamaUpdate = new javax.swing.JTextField();
        txtfieldAlamatUpdate = new javax.swing.JTextField();
        txtfieldnomorUpdate = new javax.swing.JTextField();
        txtfieldemailUpdate = new javax.swing.JTextField();
        btnUpdate = new javax.swing.JButton();
        btnUpdateCred = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        btnTambahPelanggan = new javax.swing.JButton();
        btnTampilkanKTP = new javax.swing.JButton();
        btnTampilkanSIM = new javax.swing.JButton();
        btnTampilkanFotoPelanggan = new javax.swing.JButton();

        jPanel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        txtCariPelanggan.addActionListener(this::txtCariPelangganActionPerformed);
        txtCariPelanggan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtCariPelangganKeyReleased(evt);
            }
        });

        pnlTotalMobil.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        lblTotalPelanggan.setFont(new java.awt.Font("Arial Black", 1, 18)); // NOI18N
        lblTotalPelanggan.setText("4");

        txtTotalPelanggan.setText("Total Pelanggan");

        javax.swing.GroupLayout pnlTotalMobilLayout = new javax.swing.GroupLayout(pnlTotalMobil);
        pnlTotalMobil.setLayout(pnlTotalMobilLayout);
        pnlTotalMobilLayout.setHorizontalGroup(
            pnlTotalMobilLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTotalMobilLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlTotalMobilLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTotalPelanggan, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTotalPelanggan))
                .addContainerGap(18, Short.MAX_VALUE))
        );
        pnlTotalMobilLayout.setVerticalGroup(
            pnlTotalMobilLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTotalMobilLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(txtTotalPelanggan)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblTotalPelanggan, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        btnCariPelanggan.setText("Cari");

        jLabel1.setText("Nama Pelanggan");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pnlTotalMobil, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(txtCariPelanggan, javax.swing.GroupLayout.PREFERRED_SIZE, 355, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnCariPelanggan))
                    .addComponent(jLabel1))
                .addGap(50, 50, 50))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pnlTotalMobil, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtCariPelanggan, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCariPelanggan))
                .addGap(16, 16, 16))
        );

        jPanel4.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        txtdeletepelanggan.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtdeletepelanggan.setText("Delete Pelanggan");

        txtIDDelete.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtIDDelete.setText("ID Pelanggan");

        txtfieldIDDelete.addActionListener(this::txtfieldIDDeleteActionPerformed);

        btnDeleteDelete.setText("Delete");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGap(127, 127, 127)
                        .addComponent(txtdeletepelanggan))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGap(21, 21, 21)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(btnDeleteDelete)
                            .addGroup(jPanel4Layout.createSequentialGroup()
                                .addComponent(txtIDDelete)
                                .addGap(18, 18, 18)
                                .addComponent(txtfieldIDDelete, javax.swing.GroupLayout.PREFERRED_SIZE, 219, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addContainerGap(22, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(txtdeletepelanggan)
                .addGap(18, 18, 18)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtfieldIDDelete, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtIDDelete))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnDeleteDelete)
                .addContainerGap(21, Short.MAX_VALUE))
        );

        tablePelanggan.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(tablePelanggan);

        jPanel5.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        txtUpdatePelanggan.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        txtUpdatePelanggan.setText("Update Pelanggan");

        txtIDUpdate.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtIDUpdate.setText("ID Pelanggan");

        txtnamaUpdate.setText("Nama");

        txtalamatUpdate.setText("Alamat");

        txtnomorUpdate.setText("Nomor Telepon");

        txtemailUpdate.setText("Email");

        txtfieldIDPelangganUpdate.addActionListener(this::txtfieldIDPelangganUpdateActionPerformed);

        btnUpdate.setText("Update");
        btnUpdate.addActionListener(this::btnUpdateActionPerformed);

        btnUpdateCred.setText("Update Credentials");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(34, 34, 34)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtIDUpdate)
                    .addComponent(txtnamaUpdate)
                    .addComponent(txtalamatUpdate)
                    .addComponent(txtnomorUpdate)
                    .addComponent(txtemailUpdate))
                .addGap(57, 57, 57)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(txtfieldnomorUpdate, javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtfieldAlamatUpdate, javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtfieldNamaUpdate, javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtfieldIDPelangganUpdate, javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(txtfieldemailUpdate, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btnUpdateCred, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnUpdate, javax.swing.GroupLayout.PREFERRED_SIZE, 134, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(txtUpdatePelanggan)
                .addGap(181, 181, 181))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(txtUpdatePelanggan)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtIDUpdate)
                    .addComponent(txtfieldIDPelangganUpdate, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnUpdateCred))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 8, Short.MAX_VALUE)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel5Layout.createSequentialGroup()
                                .addGap(10, 10, 10)
                                .addComponent(txtnamaUpdate))
                            .addComponent(txtfieldNamaUpdate, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel5Layout.createSequentialGroup()
                                .addGap(10, 10, 10)
                                .addComponent(txtalamatUpdate))
                            .addComponent(txtfieldAlamatUpdate, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel5Layout.createSequentialGroup()
                                .addGap(10, 10, 10)
                                .addComponent(txtnomorUpdate))
                            .addComponent(txtfieldnomorUpdate, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel5Layout.createSequentialGroup()
                                .addGap(10, 10, 10)
                                .addComponent(txtemailUpdate))
                            .addComponent(txtfieldemailUpdate, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(btnUpdate, javax.swing.GroupLayout.PREFERRED_SIZE, 141, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(22, 22, 22))
        );

        jPanel2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel2.setText("Tambah Pelanggan");

        btnTambahPelanggan.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnTambahPelanggan.setText("Tambah Pelanggan");
        btnTambahPelanggan.addActionListener(this::btnTambahPelangganActionPerformed);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(80, 80, 80)
                .addComponent(btnTambahPelanggan, javax.swing.GroupLayout.PREFERRED_SIZE, 235, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel2)
                .addGap(103, 103, 103))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnTambahPelanggan, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        btnTampilkanKTP.setText("Tampilkan Foto KTP");
        btnTampilkanKTP.addActionListener(this::btnTampilkanKTPActionPerformed);

        btnTampilkanSIM.setText("Tampilkan Foto SIM");
        btnTampilkanSIM.addActionListener(this::btnTampilkanSIMActionPerformed);

        btnTampilkanFotoPelanggan.setText("Tampilkan Foto Pelanggan");
        btnTampilkanFotoPelanggan.addActionListener(this::btnTampilkanFotoPelangganActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(7, 7, 7))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(btnTampilkanKTP)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnTampilkanSIM)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnTampilkanFotoPelanggan)
                                .addGap(0, 0, Short.MAX_VALUE))
                            .addComponent(jScrollPane1)
                            .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addContainerGap())))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 230, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnTampilkanKTP)
                    .addComponent(btnTampilkanSIM)
                    .addComponent(btnTampilkanFotoPelanggan))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap())
        );
    }// </editor-fold>//GEN-END:initComponents

    private void txtCariPelangganActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCariPelangganActionPerformed
        // TODO: Cari pelanggan saat Enter ditekan pada txtCariPelanggan
        prosesCariPelanggan();
    }//GEN-LAST:event_txtCariPelangganActionPerformed

    private void txtCariPelangganKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtCariPelangganKeyReleased
        // TODO: Saring baris tablePelanggan secara langsung berdasarkan ID atau Nama
        prosesCariPelanggan();
    }//GEN-LAST:event_txtCariPelangganKeyReleased

    private void txtfieldIDPelangganUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtfieldIDPelangganUpdateActionPerformed
        // TODO: Muat data pelanggan berdasarkan ID yang dimasukkan di txtfieldIDPelangganUpdate
            Integer id = parsingIdPositif(
                ambilTeksBersih(txtfieldIDPelangganUpdate.getText(), PLACEHOLDER_ID_UPDATE),
                "ID Pelanggan");
        if (id == null) {
            return;
        }
        try {
            UJIRENTAL.model.Pelanggan ditemukan = pelangganCtrl.getPelangganById(id);
            idPelangganTerpilih = id;
            pelangganTerpilih = ditemukan;
            if (ditemukan != null) {
                txtfieldNamaUpdate.setText(ditemukan.getNamaPelanggan() != null ? ditemukan.getNamaPelanggan() : "");
                txtfieldAlamatUpdate.setText(ditemukan.getAlamat() != null ? ditemukan.getAlamat() : "");
                txtfieldnomorUpdate.setText(ditemukan.getNoTelepon() != null ? ditemukan.getNoTelepon() : "");
                txtfieldemailUpdate.setText(ditemukan.getEmail() != null ? ditemukan.getEmail() : "");
            } else {
                JOptionPane.showMessageDialog(
                        this, "Pelanggan dengan ID " + id + " tidak ditemukan.",
                        "Tidak Ditemukan", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException ex) {
            tampilkanKesalahanDatabase("memuat data pelanggan", ex);
        }
    }//GEN-LAST:event_txtfieldIDPelangganUpdateActionPerformed

    private void btnUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateActionPerformed
        // TODO: Update data pelanggan berdasarkan ID dengan mempertahankan field yang tidak diisi
        prosesUpdatePelanggan();
    }//GEN-LAST:event_btnUpdateActionPerformed

    private void btnTambahPelangganActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahPelangganActionPerformed
        // TODO: Buka dialog FormTambahPelanggan dan segarkan tabel/total pelanggan jika tersimpan
        java.awt.Window ownerWindow = javax.swing.SwingUtilities.getWindowAncestor(this);
        java.awt.Frame parentFrame = (ownerWindow instanceof java.awt.Frame)
                ? (java.awt.Frame) ownerWindow
                : null;

        FormTambahPelanggan formTambah = new FormTambahPelanggan(parentFrame, true);
        formTambah.setVisible(true);

        if (formTambah.isDataSaved()) {
            muatUlangDataPelanggan();
        }
    }//GEN-LAST:event_btnTambahPelangganActionPerformed

    private void btnTampilkanKTPActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTampilkanKTPActionPerformed
        // TODO: Tampilkan foto KTP pelanggan yang dipilih pada tabel
        tampilkanFotoKTP();
    }//GEN-LAST:event_btnTampilkanKTPActionPerformed

    private void btnTampilkanSIMActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTampilkanSIMActionPerformed
        // TODO: Tampilkan foto SIM pelanggan yang dipilih pada tabel
        tampilkanFotoSIM();
    }//GEN-LAST:event_btnTampilkanSIMActionPerformed

    private void btnTampilkanFotoPelangganActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTampilkanFotoPelangganActionPerformed
        // TODO: Tampilkan foto pelanggan yang dipilih pada tabel
        tampilkanFotoPelanggan();
    }//GEN-LAST:event_btnTampilkanFotoPelangganActionPerformed

    private void txtfieldIDDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtfieldIDDeleteActionPerformed
        // TODO: Jalankan proses delete pelanggan saat Enter ditekan di txtfieldIDDelete
        prosesHapusPelanggan();
    }//GEN-LAST:event_txtfieldIDDeleteActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCariPelanggan;
    private javax.swing.JButton btnDeleteDelete;
    private javax.swing.JButton btnTambahPelanggan;
    private javax.swing.JButton btnTampilkanFotoPelanggan;
    private javax.swing.JButton btnTampilkanKTP;
    private javax.swing.JButton btnTampilkanSIM;
    private javax.swing.JButton btnUpdate;
    private javax.swing.JButton btnUpdateCred;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblTotalPelanggan;
    private javax.swing.JPanel pnlTotalMobil;
    private javax.swing.JTable tablePelanggan;
    private javax.swing.JTextField txtCariPelanggan;
    private javax.swing.JLabel txtIDDelete;
    private javax.swing.JLabel txtIDUpdate;
    private javax.swing.JLabel txtTotalPelanggan;
    private javax.swing.JLabel txtUpdatePelanggan;
    private javax.swing.JLabel txtalamatUpdate;
    private javax.swing.JLabel txtdeletepelanggan;
    private javax.swing.JLabel txtemailUpdate;
    private javax.swing.JTextField txtfieldAlamatUpdate;
    private javax.swing.JTextField txtfieldIDDelete;
    private javax.swing.JTextField txtfieldIDPelangganUpdate;
    private javax.swing.JTextField txtfieldNamaUpdate;
    private javax.swing.JTextField txtfieldemailUpdate;
    private javax.swing.JTextField txtfieldnomorUpdate;
    private javax.swing.JLabel txtnamaUpdate;
    private javax.swing.JLabel txtnomorUpdate;
    // End of variables declaration//GEN-END:variables
}
