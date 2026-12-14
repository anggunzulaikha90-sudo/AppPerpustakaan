package Tampilan;



import config.koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import model.modelAkunPengguna;
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */

/**
 *
 * @author ANGGUN Z
 */
public class panelAkunPengguna extends javax.swing.JPanel {
    



    private final modelAkunPengguna akunModel = new modelAkunPengguna();
    private final Map<String, String> mapGuru = new LinkedHashMap<>();
    private String selectedIdUser = null;

    public panelAkunPengguna() {
        initComponents();
        initComboRole();
        loadComboGuru();
        loadTableAkun("");
        resetForm();
        initListeners();
    }

    private void initComboRole() {
        cmbRole.removeAllItems();
        cmbRole.addItem("-- Pilih Role --");
        cmbRole.addItem("Kepala Sekolah");
        cmbRole.addItem("Petugas Perpustakaan");
    }

    private void loadComboGuru() {
        cmbGuru.removeAllItems();
        mapGuru.clear();

        cmbGuru.addItem("-- Pilih Guru --");
        mapGuru.put("-- Pilih Guru --", "");

        String sql = "SELECT id_guru, nama_guru FROM guru ORDER BY nama_guru ASC";
        try {
            Connection conn = koneksi.getConnection();
            if (conn == null) {
                return;
            }
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String idGuru = rs.getString("id_guru");
                    String namaGuru = rs.getString("nama_guru");
                    String label = namaGuru + " (" + idGuru + ")";
                    cmbGuru.addItem(label);
                    mapGuru.put(label, idGuru);
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal memuat data guru: " + e.getMessage());
        }
    }

    private String getSelectedIdGuru() {
        Object selected = cmbGuru.getSelectedItem();
        if (selected == null) {
            return "";
        }
        return mapGuru.getOrDefault(selected.toString(), "");
    }

    private void pilihComboGuruById(String idGuru) {
        if (idGuru == null || idGuru.isBlank()) {
            cmbGuru.setSelectedIndex(0);
            return;
        }
        for (Map.Entry<String, String> entry : mapGuru.entrySet()) {
            if (idGuru.equals(entry.getValue())) {
                cmbGuru.setSelectedItem(entry.getKey());
                return;
            }
        }
        cmbGuru.setSelectedIndex(0);
    }

    private void loadTableAkun(String keyword) {
        DefaultTableModel dtm = new DefaultTableModel(
                new Object[]{"ID User", "Username", "Role", "ID Guru", "Nama Guru"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        List<modelAkunPengguna> list = akunModel.tampilSemua(keyword);
        for (modelAkunPengguna item : list) {
            dtm.addRow(new Object[]{
                item.getIdUser(),
                item.getUsername(),
                item.getRole(),
                item.getIdGuru(),
                item.getNamaGuru() != null ? item.getNamaGuru() : "-"
            });
        }

        jTable2.setModel(dtm);
    }

    private void resetForm() {
        selectedIdUser = null;
        txtUsername.setText("");
        txtPassword.setText("");
        if (cmbRole.getItemCount() > 0) {
            cmbRole.setSelectedIndex(0);
        }
        if (cmbGuru.getItemCount() > 0) {
            cmbGuru.setSelectedIndex(0);
        }
       jTable2.clearSelection();
        btnSimpan.setEnabled(true);
        btnUbah.setEnabled(false);
        btnHapus.setEnabled(false);
        txtUsername.requestFocusInWindow();
    }

    private void initListeners() {
        btnSimpan.addActionListener(e -> aksiSimpan());
        btnUbah.addActionListener(e -> aksiUbah());
        btnHapus.addActionListener(e -> aksiHapus());
        btnBatal.addActionListener(e -> resetForm());

        txtCari.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent evt) {
                loadTableAkun(txtCari.getText());
            }
        });

       jTable2.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = jTable2.getSelectedRow();
                if (row < 0) {
                    return;
                }
                selectedIdUser = String.valueOf(jTable2.getValueAt(row, 0));
                txtUsername.setText(String.valueOf(jTable2.getValueAt(row, 1)));
                txtPassword.setText(""); // kosongkan agar tidak menimpa jika tidak diubah
                cmbRole.setSelectedItem(String.valueOf(jTable2.getValueAt(row, 2)));
                pilihComboGuruById(String.valueOf(jTable2.getValueAt(row, 3)));

                btnSimpan.setEnabled(false);
                btnUbah.setEnabled(true);
                btnHapus.setEnabled(true);
            }
        });
    }

    private void aksiSimpan() {
        String pesan = akunModel.prosesTambah(
                txtUsername.getText(),
                new String(txtPassword.getText()),
                String.valueOf(cmbRole.getSelectedItem()),
                getSelectedIdGuru()
        );
        JOptionPane.showMessageDialog(this, pesan);
        if (pesan.toLowerCase().contains("berhasil")) {
            loadTableAkun(txtCari.getText());
            resetForm();
        }
    }

    private void aksiUbah() {
        String pesan = akunModel.prosesUbah(
                selectedIdUser,
                txtUsername.getText(),
                new String(txtPassword.getText()),
                String.valueOf(cmbRole.getSelectedItem()),
                getSelectedIdGuru()
        );
        JOptionPane.showMessageDialog(this, pesan);
        if (pesan.toLowerCase().contains("berhasil")) {
            loadTableAkun(txtCari.getText());
            resetForm();
        }
    }

    private void aksiHapus() {
        if (selectedIdUser == null || selectedIdUser.isBlank()) {
            JOptionPane.showMessageDialog(this, "Pilih data pengguna pada tabel terlebih dahulu.");
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin menghapus akun pengguna ini?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
        );
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        String pesan = akunModel.prosesHapus(selectedIdUser);
        JOptionPane.showMessageDialog(this, pesan);
        if (pesan.toLowerCase().contains("berhasil")) {
            loadTableAkun(txtCari.getText());
            resetForm();
        }
    }

    private String getKeywordCari() {
        String teks = btnCari.getText();
        if (teks == null || teks.trim().equalsIgnoreCase("Cari akun")) {
            return "";
        }
        return teks.trim();
    }

    
    /**
     * 
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        jPanel6 = new javax.swing.JPanel();
        jLabel15 = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        jPanel8 = new javax.swing.JPanel();
        JPanel = new custom.PanelCustom();
        jPanel2 = new javax.swing.JPanel();
        panelCustom12 = new custom.PanelCustom();
        panelCustom6 = new custom.PanelCustom();
        panelCustom2 = new custom.PanelCustom();
        jLabel1 = new javax.swing.JLabel();
        panelCustom5 = new custom.PanelCustom();
        btnSimpan = new custom.ButtonCustom();
        btnHapus = new custom.ButtonCustom();
        btnBatal = new custom.ButtonCustom();
        btnUbah = new custom.ButtonCustom();
        panelCustom7 = new custom.PanelCustom();
        jLabel2 = new javax.swing.JLabel();
        panelCustom9 = new custom.PanelCustom();
        txtUsername = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        panelCustom10 = new custom.PanelCustom();
        txtPassword = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        panelCustom15 = new custom.PanelCustom();
        cmbRole = new javax.swing.JComboBox<>();
        jLabel6 = new javax.swing.JLabel();
        panelCustom16 = new custom.PanelCustom();
        cmbGuru = new javax.swing.JComboBox<>();
        panelCustom1 = new custom.PanelCustom();
        panelCustom3 = new custom.PanelCustom();
        jLabel3 = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        panelCustom11 = new custom.PanelCustom();
        txtCariAkun = new custom.PanelCustom();
        txtCari = new javax.swing.JTextField();
        panelCustom18 = new custom.PanelCustom();
        btnCari = new javax.swing.JLabel();
        panelCustom13 = new custom.PanelCustom();
        panelCustom4 = new custom.PanelCustom();
        panelCustom14 = new custom.PanelCustom();
        panelCustom17 = new custom.PanelCustom();
        tblAkun = new javax.swing.JScrollPane();
        jTable2 = new javax.swing.JTable();

        setBackground(new java.awt.Color(221, 240, 251));
        setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(221, 240, 251), 30));
        setMinimumSize(new java.awt.Dimension(1024, 737));
        setPreferredSize(new java.awt.Dimension(1024, 737));
        setLayout(new java.awt.BorderLayout());

        jPanel1.setBackground(new java.awt.Color(243, 246, 250));
        jPanel1.setMinimumSize(new java.awt.Dimension(1024, 200));
        jPanel1.setPreferredSize(new java.awt.Dimension(1024, 80));
        jPanel1.setLayout(new java.awt.BorderLayout());

        jPanel4.setPreferredSize(new java.awt.Dimension(964, 80));
        jPanel4.setLayout(new java.awt.BorderLayout());

        jPanel6.setBackground(new java.awt.Color(221, 240, 251));
        jPanel6.setPreferredSize(new java.awt.Dimension(500, 80));
        jPanel6.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel15.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel15.setText("Akun Pengguna");
        jPanel6.add(jLabel15, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, 40));

        jPanel4.add(jPanel6, java.awt.BorderLayout.LINE_START);

        jPanel7.setBackground(new java.awt.Color(221, 240, 251));
        jPanel7.setLayout(new java.awt.BorderLayout());

        jPanel8.setBackground(new java.awt.Color(221, 240, 251));
        jPanel8.setMinimumSize(new java.awt.Dimension(400, 80));
        jPanel8.setPreferredSize(new java.awt.Dimension(400, 80));

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 80, Short.MAX_VALUE)
        );

        jPanel7.add(jPanel8, java.awt.BorderLayout.LINE_END);

        jPanel4.add(jPanel7, java.awt.BorderLayout.CENTER);

        jPanel1.add(jPanel4, java.awt.BorderLayout.PAGE_START);

        add(jPanel1, java.awt.BorderLayout.NORTH);

        JPanel.setBackground(new java.awt.Color(221, 240, 251));
        JPanel.setMinimumSize(new java.awt.Dimension(964, 400));
        JPanel.setPreferredSize(new java.awt.Dimension(964, 400));
        JPanel.setRoundBottomLeft(30);
        JPanel.setRoundBottomRight(30);
        JPanel.setRoundTopLeft(30);
        JPanel.setRoundTopRight(30);
        JPanel.setLayout(new java.awt.BorderLayout());

        jPanel2.setBackground(new java.awt.Color(221, 240, 251));
        jPanel2.setMinimumSize(new java.awt.Dimension(964, 500));
        jPanel2.setPreferredSize(new java.awt.Dimension(964, 500));
        jPanel2.setLayout(new java.awt.BorderLayout(20, 0));

        panelCustom12.setBackground(new java.awt.Color(221, 240, 251));
        panelCustom12.setPreferredSize(new java.awt.Dimension(964, 520));
        panelCustom12.setLayout(new java.awt.BorderLayout(20, 0));

        panelCustom6.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom6.setPreferredSize(new java.awt.Dimension(300, 520));
        panelCustom6.setRoundBottomLeft(30);
        panelCustom6.setRoundBottomRight(30);
        panelCustom6.setRoundTopLeft(30);
        panelCustom6.setRoundTopRight(30);
        panelCustom6.setStrokeColor(new java.awt.Color(204, 204, 204));
        panelCustom6.setStrokeWidth(2);
        panelCustom6.setLayout(new java.awt.BorderLayout());

        panelCustom2.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom2.setPreferredSize(new java.awt.Dimension(300, 40));
        panelCustom2.setRoundTopLeft(30);
        panelCustom2.setRoundTopRight(30);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 17)); // NOI18N
        jLabel1.setText("Form Akun");

        javax.swing.GroupLayout panelCustom2Layout = new javax.swing.GroupLayout(panelCustom2);
        panelCustom2.setLayout(panelCustom2Layout);
        panelCustom2Layout.setHorizontalGroup(
            panelCustom2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom2Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel1)
                .addContainerGap(198, Short.MAX_VALUE))
        );
        panelCustom2Layout.setVerticalGroup(
            panelCustom2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelCustom2Layout.createSequentialGroup()
                .addContainerGap(10, Short.MAX_VALUE)
                .addComponent(jLabel1)
                .addContainerGap())
        );

        panelCustom6.add(panelCustom2, java.awt.BorderLayout.PAGE_START);

        panelCustom5.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom5.setRoundBottomLeft(30);
        panelCustom5.setRoundBottomRight(30);

        btnSimpan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/Plus Math (1).png"))); // NOI18N
        btnSimpan.setText("Tambah");
        btnSimpan.setFontGaya(custom.ButtonCustom.GayaFont.BOLD);
        btnSimpan.setStrokeColor(new java.awt.Color(35, 127, 72));
        btnSimpan.addActionListener(this::btnSimpanActionPerformed);

        btnHapus.setBackground(new java.awt.Color(218, 40, 40));
        btnHapus.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/Empty Trash.png"))); // NOI18N
        btnHapus.setText("Hapus");
        btnHapus.setFontGaya(custom.ButtonCustom.GayaFont.BOLD);
        btnHapus.setMinimumSize(new java.awt.Dimension(152, 42));
        btnHapus.setPreferredSize(new java.awt.Dimension(152, 42));
        btnHapus.setStrokeColor(new java.awt.Color(218, 40, 40));

        btnBatal.setBackground(new java.awt.Color(226, 226, 226));
        btnBatal.setForeground(new java.awt.Color(0, 0, 0));
        btnBatal.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/icons8-close-25.png"))); // NOI18N
        btnBatal.setText("Batal");
        btnBatal.setFontGaya(custom.ButtonCustom.GayaFont.BOLD);
        btnBatal.setStrokeColor(new java.awt.Color(226, 226, 226));

        btnUbah.setBackground(new java.awt.Color(255, 255, 255));
        btnUbah.setForeground(new java.awt.Color(0, 0, 0));
        btnUbah.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/Crayon (1).png"))); // NOI18N
        btnUbah.setText("Ubah");
        btnUbah.setFontGaya(custom.ButtonCustom.GayaFont.BOLD);
        btnUbah.setStrokeColor(new java.awt.Color(35, 127, 72));
        btnUbah.addActionListener(this::btnUbahActionPerformed);

        javax.swing.GroupLayout panelCustom5Layout = new javax.swing.GroupLayout(panelCustom5);
        panelCustom5.setLayout(panelCustom5Layout);
        panelCustom5Layout.setHorizontalGroup(
            panelCustom5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom5Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(panelCustom5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btnUbah, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 129, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(panelCustom5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btnHapus, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBatal, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(21, Short.MAX_VALUE))
        );
        panelCustom5Layout.setVerticalGroup(
            panelCustom5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelCustom5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addComponent(btnHapus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelCustom5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnUbah, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBatal, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(34, Short.MAX_VALUE))
        );

        panelCustom6.add(panelCustom5, java.awt.BorderLayout.PAGE_END);

        panelCustom7.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom7.setPreferredSize(new java.awt.Dimension(300, 230));

        jLabel2.setText("Username");

        panelCustom9.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom9.setPreferredSize(new java.awt.Dimension(268, 42));
        panelCustom9.setRoundBottomLeft(20);
        panelCustom9.setRoundBottomRight(20);
        panelCustom9.setRoundTopLeft(20);
        panelCustom9.setRoundTopRight(20);
        panelCustom9.setStrokeColor(new java.awt.Color(204, 204, 204));
        panelCustom9.setStrokeWidth(1);

        txtUsername.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 0));

        javax.swing.GroupLayout panelCustom9Layout = new javax.swing.GroupLayout(panelCustom9);
        panelCustom9.setLayout(panelCustom9Layout);
        panelCustom9Layout.setHorizontalGroup(
            panelCustom9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelCustom9Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(txtUsername)
                .addContainerGap())
        );
        panelCustom9Layout.setVerticalGroup(
            panelCustom9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom9Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(txtUsername, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
                .addContainerGap())
        );

        jLabel4.setText("Password");

        panelCustom10.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom10.setPreferredSize(new java.awt.Dimension(268, 42));
        panelCustom10.setRoundBottomLeft(20);
        panelCustom10.setRoundBottomRight(20);
        panelCustom10.setRoundTopLeft(20);
        panelCustom10.setRoundTopRight(20);
        panelCustom10.setStrokeColor(new java.awt.Color(204, 204, 204));
        panelCustom10.setStrokeWidth(1);

        txtPassword.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 0));
        txtPassword.addActionListener(this::txtPasswordActionPerformed);

        javax.swing.GroupLayout panelCustom10Layout = new javax.swing.GroupLayout(panelCustom10);
        panelCustom10.setLayout(panelCustom10Layout);
        panelCustom10Layout.setHorizontalGroup(
            panelCustom10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom10Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(txtPassword, javax.swing.GroupLayout.DEFAULT_SIZE, 256, Short.MAX_VALUE)
                .addContainerGap())
        );
        panelCustom10Layout.setVerticalGroup(
            panelCustom10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom10Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(txtPassword, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
                .addContainerGap())
        );

        jLabel5.setText("Peran");

        panelCustom15.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom15.setPreferredSize(new java.awt.Dimension(268, 42));
        panelCustom15.setRoundBottomLeft(20);
        panelCustom15.setRoundBottomRight(20);
        panelCustom15.setRoundTopLeft(20);
        panelCustom15.setRoundTopRight(20);
        panelCustom15.setStrokeColor(new java.awt.Color(204, 204, 204));
        panelCustom15.setStrokeWidth(1);

        cmbRole.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "kepala sekolah", "petugas perpustakaan" }));
        cmbRole.setBorder(null);

        javax.swing.GroupLayout panelCustom15Layout = new javax.swing.GroupLayout(panelCustom15);
        panelCustom15.setLayout(panelCustom15Layout);
        panelCustom15Layout.setHorizontalGroup(
            panelCustom15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom15Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(cmbRole, 0, 256, Short.MAX_VALUE)
                .addContainerGap())
        );
        panelCustom15Layout.setVerticalGroup(
            panelCustom15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom15Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(cmbRole, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
                .addContainerGap())
        );

        jLabel6.setText("Guru Terkait");

        panelCustom16.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom16.setRoundBottomLeft(20);
        panelCustom16.setRoundBottomRight(20);
        panelCustom16.setRoundTopLeft(20);
        panelCustom16.setRoundTopRight(20);
        panelCustom16.setStrokeColor(new java.awt.Color(204, 204, 204));
        panelCustom16.setStrokeWidth(1);

        cmbGuru.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "pilih guru" }));
        cmbGuru.setBorder(null);

        javax.swing.GroupLayout panelCustom16Layout = new javax.swing.GroupLayout(panelCustom16);
        panelCustom16.setLayout(panelCustom16Layout);
        panelCustom16Layout.setHorizontalGroup(
            panelCustom16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom16Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(cmbGuru, 0, 256, Short.MAX_VALUE)
                .addContainerGap())
        );
        panelCustom16Layout.setVerticalGroup(
            panelCustom16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom16Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(cmbGuru, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout panelCustom7Layout = new javax.swing.GroupLayout(panelCustom7);
        panelCustom7.setLayout(panelCustom7Layout);
        panelCustom7Layout.setHorizontalGroup(
            panelCustom7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom7Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(panelCustom7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel6)
                    .addComponent(panelCustom16, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel5)
                    .addComponent(panelCustom15, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel4)
                    .addComponent(panelCustom10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel2)
                    .addComponent(panelCustom9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(18, Short.MAX_VALUE))
        );
        panelCustom7Layout.setVerticalGroup(
            panelCustom7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom7Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(panelCustom9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(panelCustom10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(panelCustom15, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(panelCustom16, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(26, Short.MAX_VALUE))
        );

        panelCustom6.add(panelCustom7, java.awt.BorderLayout.CENTER);

        panelCustom12.add(panelCustom6, java.awt.BorderLayout.LINE_START);

        panelCustom1.setRoundBottomLeft(30);
        panelCustom1.setRoundBottomRight(30);
        panelCustom1.setRoundTopLeft(30);
        panelCustom1.setRoundTopRight(30);
        panelCustom1.setLayout(new java.awt.BorderLayout());

        panelCustom3.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom3.setRoundBottomLeft(30);
        panelCustom3.setRoundBottomRight(30);
        panelCustom3.setRoundTopLeft(30);
        panelCustom3.setRoundTopRight(30);
        panelCustom3.setLayout(new java.awt.BorderLayout());

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel3.setText("    Cari Akun");
        jLabel3.setPreferredSize(new java.awt.Dimension(83, 40));
        panelCustom3.add(jLabel3, java.awt.BorderLayout.PAGE_START);

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));
        jPanel5.setLayout(new java.awt.BorderLayout());

        panelCustom11.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom11.setPreferredSize(new java.awt.Dimension(580, 70));

        txtCariAkun.setBackground(new java.awt.Color(255, 255, 255));
        txtCariAkun.setRoundBottomLeft(20);
        txtCariAkun.setRoundBottomRight(20);
        txtCariAkun.setRoundTopLeft(20);
        txtCariAkun.setRoundTopRight(20);
        txtCariAkun.setStrokeColor(new java.awt.Color(204, 204, 204));
        txtCariAkun.setStrokeWidth(1);

        txtCari.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        txtCari.setForeground(new java.awt.Color(153, 153, 153));
        txtCari.setText("Cari akun");
        txtCari.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 0));
        txtCari.addActionListener(this::txtCariActionPerformed);

        javax.swing.GroupLayout txtCariAkunLayout = new javax.swing.GroupLayout(txtCariAkun);
        txtCariAkun.setLayout(txtCariAkunLayout);
        txtCariAkunLayout.setHorizontalGroup(
            txtCariAkunLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, txtCariAkunLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(txtCari, javax.swing.GroupLayout.PREFERRED_SIZE, 530, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(66, 66, 66))
        );
        txtCariAkunLayout.setVerticalGroup(
            txtCariAkunLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(txtCariAkunLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(txtCari, javax.swing.GroupLayout.DEFAULT_SIZE, 34, Short.MAX_VALUE)
                .addContainerGap())
        );

        panelCustom18.setBackground(new java.awt.Color(255, 143, 34));
        panelCustom18.setRoundBottomLeft(15);
        panelCustom18.setRoundBottomRight(15);
        panelCustom18.setRoundTopLeft(15);
        panelCustom18.setRoundTopRight(15);

        btnCari.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        btnCari.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/Search.png"))); // NOI18N

        javax.swing.GroupLayout panelCustom18Layout = new javax.swing.GroupLayout(panelCustom18);
        panelCustom18.setLayout(panelCustom18Layout);
        panelCustom18Layout.setHorizontalGroup(
            panelCustom18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom18Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btnCari, javax.swing.GroupLayout.DEFAULT_SIZE, 34, Short.MAX_VALUE)
                .addContainerGap())
        );
        panelCustom18Layout.setVerticalGroup(
            panelCustom18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelCustom18Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btnCari, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout panelCustom11Layout = new javax.swing.GroupLayout(panelCustom11);
        panelCustom11.setLayout(panelCustom11Layout);
        panelCustom11Layout.setHorizontalGroup(
            panelCustom11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom11Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(txtCariAkun, javax.swing.GroupLayout.PREFERRED_SIZE, 550, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(panelCustom18, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
        );
        panelCustom11Layout.setVerticalGroup(
            panelCustom11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom11Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(panelCustom11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(panelCustom18, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtCariAkun, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(9, Short.MAX_VALUE))
        );

        jPanel5.add(panelCustom11, java.awt.BorderLayout.PAGE_START);

        panelCustom3.add(jPanel5, java.awt.BorderLayout.CENTER);

        panelCustom1.add(panelCustom3, java.awt.BorderLayout.PAGE_START);

        panelCustom13.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom13.setRoundBottomLeft(30);
        panelCustom13.setRoundBottomRight(30);
        panelCustom13.setLayout(new java.awt.BorderLayout());

        panelCustom4.setPreferredSize(new java.awt.Dimension(644, 370));
        panelCustom4.setLayout(new java.awt.BorderLayout());

        panelCustom14.setLayout(new java.awt.BorderLayout());

        panelCustom17.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom17.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255), 20));
        panelCustom17.setMinimumSize(new java.awt.Dimension(140, 400));
        panelCustom17.setPreferredSize(new java.awt.Dimension(140, 400));
        panelCustom17.setRoundBottomLeft(30);
        panelCustom17.setRoundBottomRight(30);
        panelCustom17.setRoundTopLeft(30);
        panelCustom17.setRoundTopRight(30);
        panelCustom17.setLayout(new java.awt.CardLayout());

        tblAkun.setMinimumSize(new java.awt.Dimension(100, 490));
        tblAkun.setPreferredSize(new java.awt.Dimension(100, 490));

        jTable2.setModel(new javax.swing.table.DefaultTableModel(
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
        tblAkun.setViewportView(jTable2);

        panelCustom17.add(tblAkun, "card2");

        panelCustom14.add(panelCustom17, java.awt.BorderLayout.CENTER);

        panelCustom4.add(panelCustom14, java.awt.BorderLayout.CENTER);

        panelCustom13.add(panelCustom4, java.awt.BorderLayout.PAGE_START);

        panelCustom1.add(panelCustom13, java.awt.BorderLayout.CENTER);

        panelCustom12.add(panelCustom1, java.awt.BorderLayout.CENTER);

        jPanel2.add(panelCustom12, java.awt.BorderLayout.PAGE_START);

        JPanel.add(jPanel2, java.awt.BorderLayout.CENTER);

        add(JPanel, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void txtPasswordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtPasswordActionPerformed
        // TODO add your handling code here:
        if (btnSimpan.isEnabled()) {
            aksiSimpan();
        } else if (btnUbah.isEnabled()) {
            aksiUbah();
        }
    
    }//GEN-LAST:event_txtPasswordActionPerformed

    private void btnUbahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUbahActionPerformed
        // TODO add your handling code here:
        aksiUbah();
    }//GEN-LAST:event_btnUbahActionPerformed

    private void txtCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCariActionPerformed
        // TODO add your handling code here:
       loadTableAkun(getKeywordCari());
    }//GEN-LAST:event_txtCariActionPerformed

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanActionPerformed
        // TODO add your handling code here:
        aksiSimpan();
    }//GEN-LAST:event_btnSimpanActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private custom.PanelCustom JPanel;
    private custom.ButtonCustom btnBatal;
    private javax.swing.JLabel btnCari;
    private custom.ButtonCustom btnHapus;
    private custom.ButtonCustom btnSimpan;
    private custom.ButtonCustom btnUbah;
    private javax.swing.JComboBox<String> cmbGuru;
    private javax.swing.JComboBox<String> cmbRole;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JTable jTable2;
    private custom.PanelCustom panelCustom1;
    private custom.PanelCustom panelCustom10;
    private custom.PanelCustom panelCustom11;
    private custom.PanelCustom panelCustom12;
    private custom.PanelCustom panelCustom13;
    private custom.PanelCustom panelCustom14;
    private custom.PanelCustom panelCustom15;
    private custom.PanelCustom panelCustom16;
    private custom.PanelCustom panelCustom17;
    private custom.PanelCustom panelCustom18;
    private custom.PanelCustom panelCustom2;
    private custom.PanelCustom panelCustom3;
    private custom.PanelCustom panelCustom4;
    private custom.PanelCustom panelCustom5;
    private custom.PanelCustom panelCustom6;
    private custom.PanelCustom panelCustom7;
    private custom.PanelCustom panelCustom9;
    private javax.swing.JScrollPane tblAkun;
    private javax.swing.JTextField txtCari;
    private custom.PanelCustom txtCariAkun;
    private javax.swing.JTextField txtPassword;
    private javax.swing.JTextField txtUsername;
    // End of variables declaration//GEN-END:variables
}
