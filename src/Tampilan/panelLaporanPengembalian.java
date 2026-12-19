package Tampilan;

import javax.swing.JTextField;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */

/**
 *
 * @author ANGGUN Z
 */
public class panelLaporanPengembalian extends javax.swing.JPanel implements panelRefreshable{

    /**
     * Creates new form dashboard
     */
    public panelLaporanPengembalian() {
    initComponents();

    jDateChooser2.setBorder(null);
    ((JTextField) jDateChooser2.getDateEditor().getUiComponent()).setBorder(null);

    jDateChooser3.setBorder(null);
    ((JTextField) jDateChooser3.getDateEditor().getUiComponent()).setBorder(null);

    aturTabel();
    tampilRingkasan();
    cariData();

    // Tombol Export Excel
    buttonCustom1.addActionListener(new java.awt.event.ActionListener() {
        @Override
        public void actionPerformed(java.awt.event.ActionEvent evt) {
            exportExcel();
        }
    });

    // Tombol Export PDF
    buttonCustom2.addActionListener(new java.awt.event.ActionListener() {
        @Override
        public void actionPerformed(java.awt.event.ActionEvent evt) {
            exportPDF();
        }
    });
}
   private void tampilRingkasan() {
   String sql =
    "SELECT " +
    "COALESCE(SUM(CASE WHEN sumber = 'Kolektif' THEN 1 ELSE 0 END), 0) AS kolektif, " +
    "COALESCE(SUM(CASE WHEN sumber = 'Mandiri' THEN 1 ELSE 0 END), 0) AS mandiri, " +
    "COALESCE(SUM(CASE WHEN status = 'Tepat Waktu' THEN 1 ELSE 0 END), 0) AS tepat, " +
    "COALESCE(SUM(CASE WHEN status = 'Terlambat' THEN 1 ELSE 0 END), 0) AS terlambat " +
    "FROM (" +
    "SELECT status, 'Kolektif' AS sumber FROM pengembalian_kolektif " +
    "UNION ALL " +
    "SELECT status, 'Mandiri' AS sumber FROM pengembalian_mandiri" +
    ") AS data_pengembalian";

    try (Connection conn = config.koneksi.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        if (rs.next()) {
            tPk.setText(rs.getString("kolektif"));
            tPm.setText(rs.getString("mandiri"));
            tTw.setText(rs.getString("tepat"));
            tT.setText(rs.getString("terlambat"));
        }

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this,
            "Gagal menampilkan ringkasan: " + e.getMessage());
    }
}
   @Override
    public void refreshData() {
        tampilRingkasan();
        cariData();   // memakai filter jenis dan tanggal yang sedang dipilih
    }
 private void cariData() {

    String jenis = String.valueOf(jComboBox1.getSelectedItem());

    Date tanggalDari = jDateChooser2.getDate();
    Date tanggalSampai = jDateChooser3.getDate();

    if ((tanggalDari == null && tanggalSampai != null)
            || (tanggalDari != null && tanggalSampai == null)) {
        JOptionPane.showMessageDialog(this,
            "Pilih tanggal Dari dan Sampai secara lengkap.");
        return;
    }

    if (tanggalDari != null && tanggalDari.after(tanggalSampai)) {
        JOptionPane.showMessageDialog(this,
            "Tanggal Dari tidak boleh lebih besar dari Sampai.");
        return;
    }

        String sqlKolektif =
        "SELECT pg.id_pengembalian, pg.tgl_kembali, " +
        "GROUP_CONCAT(DISTINCT s.nama_siswa SEPARATOR ', ') AS nama_siswa, " +
        "GROUP_CONCAT(DISTINCT k.nama_kelas SEPARATOR ', ') AS nama_kelas, " +
        "p.periode AS periode, pg.status, " +
        "'Kolektif' AS jenis " +
        "FROM pengembalian_kolektif pg " +
        "JOIN peminjaman_kolektif p ON pg.id_peminjaman = p.id_peminjaman " +
        "LEFT JOIN siswa_peminjaman_kolektif sp ON p.id_peminjaman = sp.id_peminjaman " +
        "LEFT JOIN siswa s ON sp.id_siswa = s.id_siswa " +
        "LEFT JOIN kelas k ON s.id_kelas = k.id_kelas " +
        "GROUP BY pg.id_pengembalian, pg.tgl_kembali, p.periode, pg.status ";

    String sqlMandiri =
        "SELECT pg.id_pengembalian, pg.tgl_kembali, " +
        "s.nama_siswa, k.nama_kelas, " +
        "p.tgl_jatuh_tempo AS periode, pg.status, " +
        "'Mandiri' AS jenis " +
        "FROM pengembalian_mandiri pg " +
        "JOIN peminjaman_mandiri p ON pg.id_peminjaman = p.id_peminjaman " +
        "JOIN siswa s ON p.id_siswa = s.id_siswa " +
        "JOIN kelas k ON s.id_kelas = k.id_kelas ";

    String sql;

    if (jenis.equalsIgnoreCase("Pengembalian mandiri")) {
        sql = sqlMandiri;

    } else if (jenis.equalsIgnoreCase("Pengembalian Kolektif")) {
        sql = sqlKolektif;

    } else {
        sql = sqlKolektif + " UNION ALL " + sqlMandiri;
    }

    sql = "SELECT * FROM (" + sql + ") AS laporan WHERE 1=1";

    if (tanggalDari != null) {
        sql += " AND DATE(tgl_kembali) >= ?";
    }

    if (tanggalSampai != null) {
        sql += " AND DATE(tgl_kembali) <= ?";
    }

    sql += " ORDER BY tgl_kembali DESC";

    DefaultTableModel model = new DefaultTableModel(
        new String[]{
            "ID Pengembalian",
            "Tanggal Kembali",
            "Nama Siswa",
            "Kelas",
            "Periode / Jatuh Tempo",
            "Status",
            "Jenis"
        }, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    try (Connection conn = config.koneksi.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        int parameter = 1;
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");

        if (tanggalDari != null) {
            ps.setString(parameter++, format.format(tanggalDari));
        }

        if (tanggalSampai != null) {
            ps.setString(parameter++, format.format(tanggalSampai));
        }

        try (ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("id_pengembalian"),
                    rs.getString("tgl_kembali"),
                    rs.getString("nama_siswa"),
                    rs.getString("nama_kelas"),
                    rs.getString("periode"),
                    rs.getString("status"),
                    rs.getString("jenis")
                });
            }
        }

        jTable2.setModel(model);

        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this,
                "Data pengembalian tidak ditemukan.");
        }

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this,
            "Gagal mencari data: " + e.getMessage());
    }
}

private void exportExcel() {
    if (jTable2.getRowCount() == 0) {
        JOptionPane.showMessageDialog(this,
            "Cari data terlebih dahulu.");
        return;
    }

    java.io.File file = pilihFile(".xlsx");
    if (file == null) return;

    try (
        org.apache.poi.xssf.usermodel.XSSFWorkbook wb =
            new org.apache.poi.xssf.usermodel.XSSFWorkbook();
        java.io.FileOutputStream out =
            new java.io.FileOutputStream(file)
    ) {
        org.apache.poi.ss.usermodel.Sheet sheet =
            wb.createSheet("Laporan Pengembalian");

        org.apache.poi.ss.usermodel.Row header =
            sheet.createRow(0);

        for (int i = 0; i < jTable2.getColumnCount(); i++) {
            header.createCell(i).setCellValue(
                jTable2.getColumnName(i)
            );
        }

        for (int i = 0; i < jTable2.getRowCount(); i++) {
            org.apache.poi.ss.usermodel.Row row =
                sheet.createRow(i + 1);

            for (int j = 0; j < jTable2.getColumnCount(); j++) {
                row.createCell(j).setCellValue(isiSel(i, j));
            }
        }

        for (int i = 0; i < jTable2.getColumnCount(); i++) {
            sheet.autoSizeColumn(i);
        }

        wb.write(out);

        JOptionPane.showMessageDialog(this,
            "Laporan Excel berhasil disimpan.");

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this,
            "Gagal export Excel: " + e.getMessage());
    }
}

private void exportPDF() {
    if (jTable2.getRowCount() == 0) {
        JOptionPane.showMessageDialog(this,
            "Cari data terlebih dahulu.");
        return;
    }

    java.io.File file = pilihFile(".pdf");
    if (file == null) return;

    try (java.io.FileOutputStream out =
            new java.io.FileOutputStream(file)) {

        com.lowagie.text.Document doc =
            new com.lowagie.text.Document(
                com.lowagie.text.PageSize.A4.rotate()
            );

        com.lowagie.text.pdf.PdfWriter.getInstance(doc, out);
        doc.open();

        doc.add(new com.lowagie.text.Paragraph(
            "Laporan Pengembalian"
        ));

        doc.add(new com.lowagie.text.Paragraph(" "));

        com.lowagie.text.pdf.PdfPTable tabel =
            new com.lowagie.text.pdf.PdfPTable(
                jTable2.getColumnCount()
            );

        tabel.setWidthPercentage(100);

        for (int i = 0; i < jTable2.getColumnCount(); i++) {
            tabel.addCell(jTable2.getColumnName(i));
        }

        for (int i = 0; i < jTable2.getRowCount(); i++) {
            for (int j = 0; j < jTable2.getColumnCount(); j++) {
                tabel.addCell(isiSel(i, j));
            }
        }

        doc.add(tabel);
        doc.close();

        JOptionPane.showMessageDialog(this,
            "Laporan PDF berhasil disimpan.");

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this,
            "Gagal export PDF: " + e.getMessage());
    }
}
private java.io.File pilihFile(String ekstensi) {
    javax.swing.JFileChooser chooser =
        new javax.swing.JFileChooser();

    chooser.setDialogTitle("Simpan Laporan");
    chooser.setSelectedFile(
        new java.io.File("Laporan_Pengembalian" + ekstensi)
    );

    int hasil = chooser.showSaveDialog(this);

    if (hasil == javax.swing.JFileChooser.APPROVE_OPTION) {
        java.io.File file = chooser.getSelectedFile();

        if (!file.getName().toLowerCase().endsWith(ekstensi)) {
            file = new java.io.File(
                file.getAbsolutePath() + ekstensi
            );
        }

        if (file.exists()) {
            int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "File sudah ada. Apakah ingin menggantinya?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION
            );

            if (konfirmasi != JOptionPane.YES_OPTION) {
                return null;
            }
        }

        return file;
    }

    return null;
}
private String isiSel(int baris, int kolom) {
    Object nilai = jTable2.getValueAt(baris, kolom);

    return nilai == null ? "" : nilai.toString();
}
   private void aturTabel() {

    DefaultTableModel model = new DefaultTableModel(
        new Object[][]{},
        new String[]{
            "ID Pengembalian",
            "Tanggal Kembali",
            "Nama Siswa",
            "Kelas",
            "Periode / Jatuh Tempo",
            "Status",
            "Jenis"
        }
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    jTable2.setModel(model);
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
        panelCustom24 = new custom.PanelCustom();
        jLabel2 = new javax.swing.JLabel();
        panelCustom28 = new custom.PanelCustom();
        panelCustom38 = new custom.PanelCustom();
        panelCustom30 = new custom.PanelCustom();
        panelCustom39 = new custom.PanelCustom();
        jPanel12 = new javax.swing.JPanel();
        jPanel25 = new javax.swing.JPanel();
        jPanel26 = new javax.swing.JPanel();
        panelCustom40 = new custom.PanelCustom();
        panelCustom41 = new custom.PanelCustom();
        jLabel12 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        jLabel21 = new javax.swing.JLabel();
        panelCustom42 = new custom.PanelCustom();
        tPk = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jPanel17 = new javax.swing.JPanel();
        panelCustom43 = new custom.PanelCustom();
        panelCustom44 = new custom.PanelCustom();
        tPm = new javax.swing.JLabel();
        panelCustom45 = new custom.PanelCustom();
        jLabel13 = new javax.swing.JLabel();
        jLabel22 = new javax.swing.JLabel();
        jLabel23 = new javax.swing.JLabel();
        jPanel19 = new javax.swing.JPanel();
        panelCustom46 = new custom.PanelCustom();
        panelCustom47 = new custom.PanelCustom();
        tTw = new javax.swing.JLabel();
        panelCustom48 = new custom.PanelCustom();
        jLabel29 = new javax.swing.JLabel();
        jPanel20 = new javax.swing.JPanel();
        panelCustom50 = new custom.PanelCustom();
        panelCustom51 = new custom.PanelCustom();
        tT = new javax.swing.JLabel();
        panelCustom53 = new custom.PanelCustom();
        jLabel30 = new javax.swing.JLabel();
        panelCustom31 = new custom.PanelCustom();
        panelCustom32 = new custom.PanelCustom();
        panelCustom52 = new custom.PanelCustom();
        panelCustom49 = new custom.PanelCustom();
        panelCustom2 = new custom.PanelCustom();
        jLabel1 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        panelCustom4 = new custom.PanelCustom();
        panelCustom3 = new custom.PanelCustom();
        panelCustom6 = new custom.PanelCustom();
        panelCustom15 = new custom.PanelCustom();
        jComboBox1 = new javax.swing.JComboBox<>();
        panelCustom14 = new custom.PanelCustom();
        jDateChooser2 = new com.toedter.calendar.JDateChooser();
        panelCustom18 = new custom.PanelCustom();
        jDateChooser3 = new com.toedter.calendar.JDateChooser();
        panelCustom5 = new custom.PanelCustom();
        jLabel6 = new javax.swing.JLabel();
        panelCustom33 = new custom.PanelCustom();
        panelCustom1 = new custom.PanelCustom();
        panelCustom26 = new custom.PanelCustom();
        panelCustom11 = new custom.PanelCustom();
        panelCustom16 = new custom.PanelCustom();
        panelCustom12 = new custom.PanelCustom();
        panelCustom13 = new custom.PanelCustom();
        panelCustom17 = new custom.PanelCustom();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable2 = new javax.swing.JTable();
        buttonCustom1 = new custom.ButtonCustom();
        buttonCustom2 = new custom.ButtonCustom();

        setBackground(new java.awt.Color(221, 240, 251));
        setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(221, 240, 251), 30));
        setMinimumSize(new java.awt.Dimension(1024, 737));
        setPreferredSize(new java.awt.Dimension(1024, 737));
        setLayout(new java.awt.BorderLayout());

        jPanel1.setBackground(new java.awt.Color(221, 240, 251));
        jPanel1.setMinimumSize(new java.awt.Dimension(1024, 80));
        jPanel1.setPreferredSize(new java.awt.Dimension(1024, 200));
        jPanel1.setLayout(new java.awt.BorderLayout());

        panelCustom24.setBackground(new java.awt.Color(221, 240, 251));
        panelCustom24.setPreferredSize(new java.awt.Dimension(964, 50));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel2.setText("Laporan Pengembalian");

        javax.swing.GroupLayout panelCustom24Layout = new javax.swing.GroupLayout(panelCustom24);
        panelCustom24.setLayout(panelCustom24Layout);
        panelCustom24Layout.setHorizontalGroup(
            panelCustom24Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom24Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2)
                .addContainerGap(695, Short.MAX_VALUE))
        );
        panelCustom24Layout.setVerticalGroup(
            panelCustom24Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom24Layout.createSequentialGroup()
                .addComponent(jLabel2)
                .addGap(0, 18, Short.MAX_VALUE))
        );

        jPanel1.add(panelCustom24, java.awt.BorderLayout.PAGE_START);

        panelCustom28.setBackground(new java.awt.Color(221, 240, 251));
        panelCustom28.setPreferredSize(new java.awt.Dimension(1024, 200));
        panelCustom28.setLayout(new java.awt.BorderLayout());

        panelCustom38.setPreferredSize(new java.awt.Dimension(964, 168));
        panelCustom38.setLayout(new java.awt.BorderLayout());

        panelCustom30.setBackground(new java.awt.Color(221, 240, 251));
        panelCustom30.setLayout(new java.awt.BorderLayout());

        panelCustom39.setPreferredSize(new java.awt.Dimension(964, 180));
        panelCustom39.setLayout(new java.awt.BorderLayout());

        jPanel12.setPreferredSize(new java.awt.Dimension(1024, 187));
        jPanel12.setLayout(new java.awt.CardLayout());

        jPanel25.setBackground(new java.awt.Color(221, 240, 251));
        jPanel25.setMinimumSize(new java.awt.Dimension(1024, 152));
        jPanel25.setPreferredSize(new java.awt.Dimension(1024, 150));
        jPanel25.setLayout(new java.awt.GridLayout(1, 4, 35, 0));

        jPanel26.setBackground(new java.awt.Color(221, 240, 251));
        jPanel26.setMinimumSize(new java.awt.Dimension(200, 152));
        jPanel26.setOpaque(false);
        jPanel26.setPreferredSize(new java.awt.Dimension(200, 152));
        jPanel26.setLayout(new java.awt.BorderLayout());

        panelCustom40.setMinimumSize(new java.awt.Dimension(766, 150));
        panelCustom40.setPreferredSize(new java.awt.Dimension(766, 150));
        panelCustom40.setRoundBottomLeft(75);
        panelCustom40.setRoundBottomRight(75);
        panelCustom40.setRoundTopLeft(75);
        panelCustom40.setRoundTopRight(75);
        panelCustom40.setLayout(new java.awt.BorderLayout());

        panelCustom41.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom41.setPreferredSize(new java.awt.Dimension(222, 60));
        panelCustom41.setRoundTopLeft(30);
        panelCustom41.setRoundTopRight(30);

        jLabel12.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel12.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel12.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/ikon-pengembalian-kolektif-tile-48.png"))); // NOI18N

        jLabel20.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel20.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel20.setText("Pengembalian kolektif");

        jLabel21.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel21.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel21.setText("Total");

        javax.swing.GroupLayout panelCustom41Layout = new javax.swing.GroupLayout(panelCustom41);
        panelCustom41.setLayout(panelCustom41Layout);
        panelCustom41Layout.setHorizontalGroup(
            panelCustom41Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom41Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelCustom41Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel20)
                    .addComponent(jLabel21))
                .addContainerGap(10, Short.MAX_VALUE))
        );
        panelCustom41Layout.setVerticalGroup(
            panelCustom41Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelCustom41Layout.createSequentialGroup()
                .addGap(0, 12, Short.MAX_VALUE)
                .addGroup(panelCustom41Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelCustom41Layout.createSequentialGroup()
                        .addComponent(jLabel21)
                        .addGap(2, 2, 2)
                        .addComponent(jLabel20)
                        .addContainerGap())
                    .addComponent(jLabel12)))
        );

        panelCustom40.add(panelCustom41, java.awt.BorderLayout.PAGE_START);

        panelCustom42.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom42.setRoundBottomLeft(30);
        panelCustom42.setRoundBottomRight(30);

        tPk.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        tPk.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        tPk.setText("4");

        jLabel15.setForeground(new java.awt.Color(102, 102, 102));

        javax.swing.GroupLayout panelCustom42Layout = new javax.swing.GroupLayout(panelCustom42);
        panelCustom42.setLayout(panelCustom42Layout);
        panelCustom42Layout.setHorizontalGroup(
            panelCustom42Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom42Layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addComponent(jLabel15)
                .addContainerGap(191, Short.MAX_VALUE))
            .addComponent(tPk, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        panelCustom42Layout.setVerticalGroup(
            panelCustom42Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom42Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(tPk, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel15)
                .addContainerGap(35, Short.MAX_VALUE))
        );

        panelCustom40.add(panelCustom42, java.awt.BorderLayout.CENTER);

        jPanel26.add(panelCustom40, java.awt.BorderLayout.PAGE_START);

        jPanel25.add(jPanel26);

        jPanel17.setBackground(new java.awt.Color(221, 240, 251));
        jPanel17.setMinimumSize(new java.awt.Dimension(200, 152));
        jPanel17.setOpaque(false);
        jPanel17.setPreferredSize(new java.awt.Dimension(200, 152));
        jPanel17.setLayout(new java.awt.BorderLayout());

        panelCustom43.setBackground(new java.awt.Color(221, 240, 251));
        panelCustom43.setMinimumSize(new java.awt.Dimension(766, 150));
        panelCustom43.setPreferredSize(new java.awt.Dimension(766, 150));
        panelCustom43.setLayout(new java.awt.BorderLayout());

        panelCustom44.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom44.setRoundBottomLeft(30);
        panelCustom44.setRoundBottomRight(30);

        tPm.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        tPm.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        tPm.setText("1");

        javax.swing.GroupLayout panelCustom44Layout = new javax.swing.GroupLayout(panelCustom44);
        panelCustom44.setLayout(panelCustom44Layout);
        panelCustom44Layout.setHorizontalGroup(
            panelCustom44Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(tPm, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 214, Short.MAX_VALUE)
        );
        panelCustom44Layout.setVerticalGroup(
            panelCustom44Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom44Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(tPm, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(47, Short.MAX_VALUE))
        );

        panelCustom43.add(panelCustom44, java.awt.BorderLayout.CENTER);

        panelCustom45.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom45.setPreferredSize(new java.awt.Dimension(222, 60));
        panelCustom45.setRoundTopLeft(30);
        panelCustom45.setRoundTopRight(30);

        jLabel13.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel13.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel13.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/ikon-pengembalian-mandiri-tile-48.png"))); // NOI18N

        jLabel22.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel22.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel22.setText("Pengembalian mandiri");

        jLabel23.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel23.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel23.setText("Total");

        javax.swing.GroupLayout panelCustom45Layout = new javax.swing.GroupLayout(panelCustom45);
        panelCustom45.setLayout(panelCustom45Layout);
        panelCustom45Layout.setHorizontalGroup(
            panelCustom45Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom45Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelCustom45Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel22)
                    .addComponent(jLabel23))
                .addContainerGap(8, Short.MAX_VALUE))
        );
        panelCustom45Layout.setVerticalGroup(
            panelCustom45Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelCustom45Layout.createSequentialGroup()
                .addGap(0, 12, Short.MAX_VALUE)
                .addGroup(panelCustom45Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelCustom45Layout.createSequentialGroup()
                        .addComponent(jLabel23)
                        .addGap(2, 2, 2)
                        .addComponent(jLabel22)
                        .addContainerGap())
                    .addComponent(jLabel13)))
        );

        panelCustom43.add(panelCustom45, java.awt.BorderLayout.PAGE_START);

        jPanel17.add(panelCustom43, java.awt.BorderLayout.PAGE_START);

        jPanel25.add(jPanel17);

        jPanel19.setBackground(new java.awt.Color(221, 240, 251));
        jPanel19.setMinimumSize(new java.awt.Dimension(200, 152));
        jPanel19.setOpaque(false);
        jPanel19.setPreferredSize(new java.awt.Dimension(200, 152));
        jPanel19.setLayout(new java.awt.BorderLayout());

        panelCustom46.setBackground(new java.awt.Color(221, 240, 251));
        panelCustom46.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(242, 242, 242), 0));
        panelCustom46.setMinimumSize(new java.awt.Dimension(766, 150));
        panelCustom46.setPreferredSize(new java.awt.Dimension(766, 150));
        panelCustom46.setLayout(new java.awt.BorderLayout());

        panelCustom47.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom47.setRoundBottomLeft(30);
        panelCustom47.setRoundBottomRight(30);

        tTw.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        tTw.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        tTw.setText("1");

        javax.swing.GroupLayout panelCustom47Layout = new javax.swing.GroupLayout(panelCustom47);
        panelCustom47.setLayout(panelCustom47Layout);
        panelCustom47Layout.setHorizontalGroup(
            panelCustom47Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(tTw, javax.swing.GroupLayout.DEFAULT_SIZE, 214, Short.MAX_VALUE)
        );
        panelCustom47Layout.setVerticalGroup(
            panelCustom47Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom47Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(tTw, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(47, Short.MAX_VALUE))
        );

        panelCustom46.add(panelCustom47, java.awt.BorderLayout.CENTER);

        panelCustom48.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom48.setPreferredSize(new java.awt.Dimension(222, 60));
        panelCustom48.setRoundTopLeft(30);
        panelCustom48.setRoundTopRight(30);

        jLabel29.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel29.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel29.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/ikon-pengembalian-tepat-waktu-tile-48.png"))); // NOI18N
        jLabel29.setText("Tepat waktu");
        jLabel29.setIconTextGap(10);

        javax.swing.GroupLayout panelCustom48Layout = new javax.swing.GroupLayout(panelCustom48);
        panelCustom48.setLayout(panelCustom48Layout);
        panelCustom48Layout.setHorizontalGroup(
            panelCustom48Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom48Layout.createSequentialGroup()
                .addComponent(jLabel29, javax.swing.GroupLayout.PREFERRED_SIZE, 161, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 53, Short.MAX_VALUE))
        );
        panelCustom48Layout.setVerticalGroup(
            panelCustom48Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelCustom48Layout.createSequentialGroup()
                .addGap(0, 12, Short.MAX_VALUE)
                .addComponent(jLabel29))
        );

        panelCustom46.add(panelCustom48, java.awt.BorderLayout.PAGE_START);

        jPanel19.add(panelCustom46, java.awt.BorderLayout.PAGE_START);

        jPanel25.add(jPanel19);

        jPanel20.setBackground(new java.awt.Color(221, 240, 251));
        jPanel20.setMinimumSize(new java.awt.Dimension(200, 152));
        jPanel20.setOpaque(false);
        jPanel20.setPreferredSize(new java.awt.Dimension(200, 152));
        jPanel20.setLayout(new java.awt.BorderLayout());

        panelCustom50.setBackground(new java.awt.Color(221, 240, 251));
        panelCustom50.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(242, 242, 242), 0));
        panelCustom50.setMinimumSize(new java.awt.Dimension(766, 150));
        panelCustom50.setPreferredSize(new java.awt.Dimension(766, 150));
        panelCustom50.setLayout(new java.awt.BorderLayout());

        panelCustom51.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom51.setRoundBottomLeft(30);
        panelCustom51.setRoundBottomRight(30);

        tT.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        tT.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        tT.setText("8");

        javax.swing.GroupLayout panelCustom51Layout = new javax.swing.GroupLayout(panelCustom51);
        panelCustom51.setLayout(panelCustom51Layout);
        panelCustom51Layout.setHorizontalGroup(
            panelCustom51Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(tT, javax.swing.GroupLayout.DEFAULT_SIZE, 214, Short.MAX_VALUE)
        );
        panelCustom51Layout.setVerticalGroup(
            panelCustom51Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom51Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(tT, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(47, Short.MAX_VALUE))
        );

        panelCustom50.add(panelCustom51, java.awt.BorderLayout.CENTER);

        panelCustom53.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom53.setPreferredSize(new java.awt.Dimension(222, 60));
        panelCustom53.setRoundTopLeft(30);
        panelCustom53.setRoundTopRight(30);

        jLabel30.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel30.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel30.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/ikon-pengembalian-terlambat-tile-48.png"))); // NOI18N
        jLabel30.setText("Terlambat");
        jLabel30.setIconTextGap(10);

        javax.swing.GroupLayout panelCustom53Layout = new javax.swing.GroupLayout(panelCustom53);
        panelCustom53.setLayout(panelCustom53Layout);
        panelCustom53Layout.setHorizontalGroup(
            panelCustom53Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom53Layout.createSequentialGroup()
                .addComponent(jLabel30, javax.swing.GroupLayout.PREFERRED_SIZE, 144, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 70, Short.MAX_VALUE))
        );
        panelCustom53Layout.setVerticalGroup(
            panelCustom53Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelCustom53Layout.createSequentialGroup()
                .addGap(0, 12, Short.MAX_VALUE)
                .addComponent(jLabel30))
        );

        panelCustom50.add(panelCustom53, java.awt.BorderLayout.PAGE_START);

        jPanel20.add(panelCustom50, java.awt.BorderLayout.PAGE_START);

        jPanel25.add(jPanel20);

        jPanel12.add(jPanel25, "card2");

        panelCustom39.add(jPanel12, java.awt.BorderLayout.CENTER);

        panelCustom30.add(panelCustom39, java.awt.BorderLayout.PAGE_START);

        panelCustom38.add(panelCustom30, java.awt.BorderLayout.CENTER);

        panelCustom28.add(panelCustom38, java.awt.BorderLayout.PAGE_START);

        jPanel1.add(panelCustom28, java.awt.BorderLayout.CENTER);

        add(jPanel1, java.awt.BorderLayout.NORTH);

        panelCustom31.setLayout(new java.awt.BorderLayout());

        panelCustom32.setBackground(new java.awt.Color(221, 240, 251));
        panelCustom32.setPreferredSize(new java.awt.Dimension(964, 190));
        panelCustom32.setLayout(new java.awt.BorderLayout());

        panelCustom52.setBackground(new java.awt.Color(221, 240, 251));
        panelCustom52.setPreferredSize(new java.awt.Dimension(964, 170));
        panelCustom52.setLayout(new java.awt.BorderLayout());

        panelCustom49.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom49.setPreferredSize(new java.awt.Dimension(964, 150));
        panelCustom49.setRoundBottomLeft(30);
        panelCustom49.setRoundBottomRight(30);
        panelCustom49.setRoundTopLeft(30);
        panelCustom49.setRoundTopRight(30);
        panelCustom49.setLayout(new java.awt.BorderLayout());

        panelCustom2.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom2.setPreferredSize(new java.awt.Dimension(964, 40));
        panelCustom2.setRoundTopLeft(30);
        panelCustom2.setRoundTopRight(30);
        panelCustom2.setLayout(new java.awt.GridLayout(1, 0));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel1.setText("  Jenis");
        panelCustom2.add(jLabel1);

        jLabel3.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel3.setText("  Dari tanggal ");
        panelCustom2.add(jLabel3);

        jLabel4.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel4.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel4.setText("  Sampai tanggal");
        panelCustom2.add(jLabel4);

        panelCustom4.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom4.setRoundTopRight(30);

        javax.swing.GroupLayout panelCustom4Layout = new javax.swing.GroupLayout(panelCustom4);
        panelCustom4.setLayout(panelCustom4Layout);
        panelCustom4Layout.setHorizontalGroup(
            panelCustom4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 241, Short.MAX_VALUE)
        );
        panelCustom4Layout.setVerticalGroup(
            panelCustom4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 40, Short.MAX_VALUE)
        );

        panelCustom2.add(panelCustom4);

        panelCustom49.add(panelCustom2, java.awt.BorderLayout.PAGE_START);

        panelCustom3.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255), 0));
        panelCustom3.setRoundBottomLeft(30);
        panelCustom3.setRoundBottomRight(30);
        panelCustom3.setLayout(new java.awt.BorderLayout());

        panelCustom6.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom6.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255), 7));
        panelCustom6.setPreferredSize(new java.awt.Dimension(964, 65));
        panelCustom6.setLayout(new java.awt.GridLayout(1, 5, 20, 0));

        panelCustom15.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom15.setRoundBottomLeft(20);
        panelCustom15.setRoundBottomRight(20);
        panelCustom15.setRoundTopLeft(20);
        panelCustom15.setRoundTopRight(20);
        panelCustom15.setStrokeColor(new java.awt.Color(204, 204, 204));
        panelCustom15.setStrokeWidth(1);

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Semua jenis", "Pengembalian mandiri", "Pengembalian Kolektif" }));
        jComboBox1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 0));

        javax.swing.GroupLayout panelCustom15Layout = new javax.swing.GroupLayout(panelCustom15);
        panelCustom15.setLayout(panelCustom15Layout);
        panelCustom15Layout.setHorizontalGroup(
            panelCustom15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom15Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jComboBox1, 0, 210, Short.MAX_VALUE)
                .addContainerGap())
        );
        panelCustom15Layout.setVerticalGroup(
            panelCustom15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom15Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jComboBox1, javax.swing.GroupLayout.DEFAULT_SIZE, 39, Short.MAX_VALUE)
                .addContainerGap())
        );

        panelCustom6.add(panelCustom15);

        panelCustom14.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom14.setRoundBottomLeft(20);
        panelCustom14.setRoundBottomRight(20);
        panelCustom14.setRoundTopLeft(20);
        panelCustom14.setRoundTopRight(20);
        panelCustom14.setStrokeColor(new java.awt.Color(204, 204, 204));
        panelCustom14.setStrokeWidth(1);

        javax.swing.GroupLayout panelCustom14Layout = new javax.swing.GroupLayout(panelCustom14);
        panelCustom14.setLayout(panelCustom14Layout);
        panelCustom14Layout.setHorizontalGroup(
            panelCustom14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelCustom14Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jDateChooser2, javax.swing.GroupLayout.DEFAULT_SIZE, 210, Short.MAX_VALUE)
                .addContainerGap())
        );
        panelCustom14Layout.setVerticalGroup(
            panelCustom14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom14Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jDateChooser2, javax.swing.GroupLayout.DEFAULT_SIZE, 39, Short.MAX_VALUE)
                .addContainerGap())
        );

        panelCustom6.add(panelCustom14);

        panelCustom18.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom18.setRoundBottomLeft(20);
        panelCustom18.setRoundBottomRight(20);
        panelCustom18.setRoundTopLeft(20);
        panelCustom18.setRoundTopRight(20);
        panelCustom18.setStrokeColor(new java.awt.Color(204, 204, 204));
        panelCustom18.setStrokeWidth(1);

        javax.swing.GroupLayout panelCustom18Layout = new javax.swing.GroupLayout(panelCustom18);
        panelCustom18.setLayout(panelCustom18Layout);
        panelCustom18Layout.setHorizontalGroup(
            panelCustom18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelCustom18Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jDateChooser3, javax.swing.GroupLayout.DEFAULT_SIZE, 210, Short.MAX_VALUE)
                .addContainerGap())
        );
        panelCustom18Layout.setVerticalGroup(
            panelCustom18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom18Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jDateChooser3, javax.swing.GroupLayout.DEFAULT_SIZE, 39, Short.MAX_VALUE)
                .addContainerGap())
        );

        panelCustom6.add(panelCustom18);

        panelCustom5.setBackground(new java.awt.Color(255, 143, 34));
        panelCustom5.setPreferredSize(new java.awt.Dimension(156, 51));
        panelCustom5.setRoundBottomLeft(15);
        panelCustom5.setRoundBottomRight(15);
        panelCustom5.setRoundTopLeft(15);
        panelCustom5.setRoundTopRight(15);

        jLabel6.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel6.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/Search.png"))); // NOI18N
        jLabel6.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel6MouseClicked(evt);
            }
        });

        javax.swing.GroupLayout panelCustom5Layout = new javax.swing.GroupLayout(panelCustom5);
        panelCustom5.setLayout(panelCustom5Layout);
        panelCustom5Layout.setHorizontalGroup(
            panelCustom5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, 210, Short.MAX_VALUE)
                .addContainerGap())
        );
        panelCustom5Layout.setVerticalGroup(
            panelCustom5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelCustom5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, 39, Short.MAX_VALUE)
                .addContainerGap())
        );

        panelCustom6.add(panelCustom5);

        panelCustom3.add(panelCustom6, java.awt.BorderLayout.PAGE_START);

        panelCustom49.add(panelCustom3, java.awt.BorderLayout.CENTER);

        panelCustom52.add(panelCustom49, java.awt.BorderLayout.PAGE_START);

        panelCustom32.add(panelCustom52, java.awt.BorderLayout.PAGE_END);

        panelCustom31.add(panelCustom32, java.awt.BorderLayout.PAGE_START);

        panelCustom33.setBackground(new java.awt.Color(221, 240, 251));
        panelCustom33.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(221, 240, 251), 7));
        panelCustom33.setLayout(new java.awt.CardLayout());

        panelCustom1.setBackground(new java.awt.Color(221, 240, 251));
        panelCustom1.setPreferredSize(new java.awt.Dimension(964, 370));
        panelCustom1.setLayout(new java.awt.GridLayout(1, 0, 39, 0));

        panelCustom26.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom26.setPreferredSize(new java.awt.Dimension(472, 370));
        panelCustom26.setRoundBottomLeft(30);
        panelCustom26.setRoundBottomRight(30);
        panelCustom26.setRoundTopLeft(30);
        panelCustom26.setRoundTopRight(30);

        panelCustom11.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom11.setPreferredSize(new java.awt.Dimension(472, 370));
        panelCustom11.setRoundBottomLeft(30);
        panelCustom11.setRoundBottomRight(30);
        panelCustom11.setRoundTopLeft(30);
        panelCustom11.setRoundTopRight(30);

        panelCustom16.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom16.setPreferredSize(new java.awt.Dimension(472, 450));
        panelCustom16.setRoundTopLeft(30);
        panelCustom16.setRoundTopRight(30);
        panelCustom16.setLayout(new java.awt.BorderLayout());

        panelCustom12.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom12.setMinimumSize(new java.awt.Dimension(100, 40));
        panelCustom12.setPreferredSize(new java.awt.Dimension(964, 30));
        panelCustom12.setRoundTopLeft(30);
        panelCustom12.setRoundTopRight(30);

        javax.swing.GroupLayout panelCustom12Layout = new javax.swing.GroupLayout(panelCustom12);
        panelCustom12.setLayout(panelCustom12Layout);
        panelCustom12Layout.setHorizontalGroup(
            panelCustom12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 950, Short.MAX_VALUE)
        );
        panelCustom12Layout.setVerticalGroup(
            panelCustom12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 40, Short.MAX_VALUE)
        );

        panelCustom16.add(panelCustom12, java.awt.BorderLayout.PAGE_START);

        panelCustom13.setLayout(new java.awt.BorderLayout());

        panelCustom17.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom17.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255), 20));
        panelCustom17.setMinimumSize(new java.awt.Dimension(140, 400));
        panelCustom17.setPreferredSize(new java.awt.Dimension(140, 400));
        panelCustom17.setRoundBottomLeft(30);
        panelCustom17.setRoundBottomRight(30);
        panelCustom17.setRoundTopLeft(30);
        panelCustom17.setRoundTopRight(30);
        panelCustom17.setLayout(new java.awt.CardLayout());

        jScrollPane2.setMinimumSize(new java.awt.Dimension(100, 490));
        jScrollPane2.setPreferredSize(new java.awt.Dimension(100, 490));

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
        jScrollPane2.setViewportView(jTable2);

        panelCustom17.add(jScrollPane2, "card2");

        panelCustom13.add(panelCustom17, java.awt.BorderLayout.CENTER);

        panelCustom16.add(panelCustom13, java.awt.BorderLayout.CENTER);

        buttonCustom1.setBackground(new java.awt.Color(27, 120, 160));
        buttonCustom1.setText("Export Excel");
        buttonCustom1.setFontGaya(custom.ButtonCustom.GayaFont.BOLD);

        buttonCustom2.setBackground(new java.awt.Color(27, 120, 160));
        buttonCustom2.setText("Export PDF");
        buttonCustom2.setFontGaya(custom.ButtonCustom.GayaFont.BOLD);

        javax.swing.GroupLayout panelCustom11Layout = new javax.swing.GroupLayout(panelCustom11);
        panelCustom11.setLayout(panelCustom11Layout);
        panelCustom11Layout.setHorizontalGroup(
            panelCustom11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelCustom11Layout.createSequentialGroup()
                .addContainerGap(637, Short.MAX_VALUE)
                .addComponent(buttonCustom1, javax.swing.GroupLayout.PREFERRED_SIZE, 138, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(buttonCustom2, javax.swing.GroupLayout.PREFERRED_SIZE, 138, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(25, 25, 25))
            .addGroup(panelCustom11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(panelCustom16, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelCustom11Layout.setVerticalGroup(
            panelCustom11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelCustom11Layout.createSequentialGroup()
                .addContainerGap(285, Short.MAX_VALUE)
                .addGroup(panelCustom11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(buttonCustom1, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(buttonCustom2, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(22, 22, 22))
            .addGroup(panelCustom11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(panelCustom11Layout.createSequentialGroup()
                    .addComponent(panelCustom16, javax.swing.GroupLayout.PREFERRED_SIZE, 347, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 39, Short.MAX_VALUE)))
        );

        javax.swing.GroupLayout panelCustom26Layout = new javax.swing.GroupLayout(panelCustom26);
        panelCustom26.setLayout(panelCustom26Layout);
        panelCustom26Layout.setHorizontalGroup(
            panelCustom26Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 950, Short.MAX_VALUE)
            .addGroup(panelCustom26Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(panelCustom11, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 950, Short.MAX_VALUE))
        );
        panelCustom26Layout.setVerticalGroup(
            panelCustom26Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 347, Short.MAX_VALUE)
            .addGroup(panelCustom26Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(panelCustom11, javax.swing.GroupLayout.DEFAULT_SIZE, 347, Short.MAX_VALUE))
        );

        panelCustom1.add(panelCustom26);

        panelCustom33.add(panelCustom1, "card2");

        panelCustom31.add(panelCustom33, java.awt.BorderLayout.CENTER);

        add(panelCustom31, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void jLabel6MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel6MouseClicked
    cariData();
    }//GEN-LAST:event_jLabel6MouseClicked


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private custom.ButtonCustom buttonCustom1;
    private custom.ButtonCustom buttonCustom2;
    private javax.swing.JComboBox<String> jComboBox1;
    private com.toedter.calendar.JDateChooser jDateChooser2;
    private com.toedter.calendar.JDateChooser jDateChooser3;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel17;
    private javax.swing.JPanel jPanel19;
    private javax.swing.JPanel jPanel20;
    private javax.swing.JPanel jPanel25;
    private javax.swing.JPanel jPanel26;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable2;
    private custom.PanelCustom panelCustom1;
    private custom.PanelCustom panelCustom11;
    private custom.PanelCustom panelCustom12;
    private custom.PanelCustom panelCustom13;
    private custom.PanelCustom panelCustom14;
    private custom.PanelCustom panelCustom15;
    private custom.PanelCustom panelCustom16;
    private custom.PanelCustom panelCustom17;
    private custom.PanelCustom panelCustom18;
    private custom.PanelCustom panelCustom2;
    private custom.PanelCustom panelCustom24;
    private custom.PanelCustom panelCustom26;
    private custom.PanelCustom panelCustom28;
    private custom.PanelCustom panelCustom3;
    private custom.PanelCustom panelCustom30;
    private custom.PanelCustom panelCustom31;
    private custom.PanelCustom panelCustom32;
    private custom.PanelCustom panelCustom33;
    private custom.PanelCustom panelCustom38;
    private custom.PanelCustom panelCustom39;
    private custom.PanelCustom panelCustom4;
    private custom.PanelCustom panelCustom40;
    private custom.PanelCustom panelCustom41;
    private custom.PanelCustom panelCustom42;
    private custom.PanelCustom panelCustom43;
    private custom.PanelCustom panelCustom44;
    private custom.PanelCustom panelCustom45;
    private custom.PanelCustom panelCustom46;
    private custom.PanelCustom panelCustom47;
    private custom.PanelCustom panelCustom48;
    private custom.PanelCustom panelCustom49;
    private custom.PanelCustom panelCustom5;
    private custom.PanelCustom panelCustom50;
    private custom.PanelCustom panelCustom51;
    private custom.PanelCustom panelCustom52;
    private custom.PanelCustom panelCustom53;
    private custom.PanelCustom panelCustom6;
    private javax.swing.JLabel tPk;
    private javax.swing.JLabel tPm;
    private javax.swing.JLabel tT;
    private javax.swing.JLabel tTw;
    // End of variables declaration//GEN-END:variables
}
   
