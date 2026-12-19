package Tampilan;

import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.modelBuku;
import model.modelKategori;
import model.modelGuru;
import model.modelKelas;
import model.modelSiswa;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
/**
 *
 * @author ANGGUN Z
 */
public class panelLaporanDataMaster extends javax.swing.JPanel implements panelRefreshable{

    /**
     * Creates new form dashboard
     */
public panelLaporanDataMaster() {
        initComponents();
        jDateChooser2.setBorder(null);
        ((JTextField) jDateChooser2.getDateEditor().getUiComponent()).setBorder(null);
        jDateChooser3.setBorder(null);
        ((JTextField) jDateChooser3.getDateEditor().getUiComponent()).setBorder(null);
        tampilJumlahData();
        ubahJudulKolom();
    }

    @Override
    public void refreshData() {
        tampilJumlahData();
    }

void tampilJumlahData() {

        modelBuku buku = new modelBuku();
        modelKategori kategori = new modelKategori();
        modelGuru guru = new modelGuru();
        modelKelas kelas = new modelKelas();
        modelSiswa siswa = new modelSiswa();

        jTotal.setText(String.valueOf(buku.hitungJumlah()));
        jKategori.setText(String.valueOf(kategori.hitungJumlah()));
        jGuru.setText(String.valueOf(guru.hitungJumlah()));
        jKelas.setText(String.valueOf(kelas.hitungJumlah()));
        jSiswa.setText(String.valueOf(siswa.hitungJumlah()));

        
    }
    
private void ubahJudulKolom() {
    String[] kolom;

    switch (cJenis.getSelectedItem().toString()) {
        case "Total buku":
            kolom = new String[]{"Kode Buku", "Judul Buku", "Tahun Terbit", "Stok"};
            break;
        case "Kategori":
            kolom = new String[]{"ID Kategori", "Nama Kategori", "Jumlah Buku", "Keterangan"};
            break;
        case "Guru":
            kolom = new String[]{"ID Guru", "Nama Guru", "Jenis Kelamin", "No. Telepon"};
            break;
        case "Kelas":
            kolom = new String[]{"ID Kelas", "Nama Kelas", "Tingkat", "Wali Kelas"};
            break;
        default:
            kolom = new String[]{"NIS", "Nama Siswa", "Jenis Kelamin", "Kelas"};
            break;
    }

    DefaultTableModel model = (DefaultTableModel) tblLaporan.getModel();
    model.setColumnIdentifiers(kolom);
    model.setRowCount(0);   // tabel kosong sampai tombol cari diklik
}

   void cariData() {
    String sql;
    switch (cJenis.getSelectedItem().toString()) {
        case "Total buku":
            sql = "SELECT kode_buku, judul, tahun_terbit, stok FROM buku ORDER BY judul";
            break;
        case "Kategori":
            sql = "SELECT * FROM kategori";
            break;
        case "Guru":
            sql = "SELECT * FROM guru";
            break;
        case "Kelas":
            sql = "SELECT * FROM kelas";
            break;
        case "Siswa":
            sql = "SELECT * FROM siswa";
            break;
        default:
            return;
    }

    DefaultTableModel model = (DefaultTableModel) tblLaporan.getModel();

    try (java.sql.Connection conn = config.koneksi.getConnection();
         java.sql.PreparedStatement ps = conn.prepareStatement(sql);
         java.sql.ResultSet rs = ps.executeQuery()) {

        int jumlah = rs.getMetaData().getColumnCount();

        // judul kolom buku sudah diatur, tabel lain ikut nama kolom database
        if (!cJenis.getSelectedItem().toString().equals("Total buku")) {
            String[] judulKolom = new String[jumlah];
            for (int i = 0; i < jumlah; i++) {
                judulKolom[i] = rs.getMetaData().getColumnLabel(i + 1);
            }
            model.setColumnIdentifiers(judulKolom);
        }

        model.setRowCount(0);
        while (rs.next()) {
            Object[] baris = new Object[jumlah];
            for (int i = 0; i < jumlah; i++) {
                baris[i] = rs.getObject(i + 1);
            }
            model.addRow(baris);
        }

        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Data tidak ditemukan");
        }
    } catch (java.sql.SQLException e) {
        JOptionPane.showMessageDialog(this, "Gagal mencari data: " + e.getMessage());
    }
}
    
   private java.io.File pilihFile(String ekstensi) {
    javax.swing.JFileChooser pilih = new javax.swing.JFileChooser();
    pilih.setSelectedFile(new java.io.File("Laporan " + cJenis.getSelectedItem() + ekstensi));
    if (pilih.showSaveDialog(this) != javax.swing.JFileChooser.APPROVE_OPTION) {
        return null;
    }
    java.io.File file = pilih.getSelectedFile();
    if (!file.getName().toLowerCase().endsWith(ekstensi)) {
        file = new java.io.File(file.getAbsolutePath() + ekstensi);
    }
    if (file.exists() && JOptionPane.showConfirmDialog(this, "File sudah ada, timpa?",
            "Konfirmasi", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
        return null;
    }
    return file;
}

private String isiSel(int baris, int kolom) {
    Object nilai = tblLaporan.getValueAt(baris, kolom);
    return nilai == null ? "" : nilai.toString();
}

void exportExcel() {
    if (tblLaporan.getRowCount() == 0) {
        JOptionPane.showMessageDialog(this, "Cari data dulu sebelum export");
        return;
    }
    java.io.File file = pilihFile(".xlsx");
    if (file == null) {
        return;
    }

    try (org.apache.poi.xssf.usermodel.XSSFWorkbook wb = new org.apache.poi.xssf.usermodel.XSSFWorkbook();
         java.io.FileOutputStream out = new java.io.FileOutputStream(file)) {

        org.apache.poi.ss.usermodel.Sheet sheet = wb.createSheet("Laporan");

        org.apache.poi.ss.usermodel.Row judul = sheet.createRow(0);
        for (int k = 0; k < tblLaporan.getColumnCount(); k++) {
            judul.createCell(k).setCellValue(tblLaporan.getColumnName(k));
        }
        for (int b = 0; b < tblLaporan.getRowCount(); b++) {
            org.apache.poi.ss.usermodel.Row row = sheet.createRow(b + 1);
            for (int k = 0; k < tblLaporan.getColumnCount(); k++) {
                row.createCell(k).setCellValue(isiSel(b, k));
            }
        }
        for (int k = 0; k < tblLaporan.getColumnCount(); k++) {
            sheet.autoSizeColumn(k);
        }

        wb.write(out);
        JOptionPane.showMessageDialog(this, "Excel berhasil disimpan");
    } catch (java.io.IOException e) {
        JOptionPane.showMessageDialog(this, "Gagal export: " + e.getMessage());
    }
}

void exportPDF() {
    if (tblLaporan.getRowCount() == 0) {
        JOptionPane.showMessageDialog(this, "Cari data dulu sebelum export");
        return;
    }
    java.io.File file = pilihFile(".pdf");
    if (file == null) {
        return;
    }

    try (java.io.FileOutputStream out = new java.io.FileOutputStream(file)) {
        com.lowagie.text.Document doc =
                new com.lowagie.text.Document(com.lowagie.text.PageSize.A4.rotate());
        com.lowagie.text.pdf.PdfWriter.getInstance(doc, out);
        doc.open();
        doc.add(new com.lowagie.text.Paragraph("Laporan " + cJenis.getSelectedItem()));
        doc.add(new com.lowagie.text.Paragraph(" "));

        com.lowagie.text.pdf.PdfPTable tabel =
                new com.lowagie.text.pdf.PdfPTable(tblLaporan.getColumnCount());
        tabel.setWidthPercentage(100);
        for (int k = 0; k < tblLaporan.getColumnCount(); k++) {
            tabel.addCell(tblLaporan.getColumnName(k));
        }
        tabel.setHeaderRows(1);
        for (int b = 0; b < tblLaporan.getRowCount(); b++) {
            for (int k = 0; k < tblLaporan.getColumnCount(); k++) {
                tabel.addCell(isiSel(b, k));
            }
        }

        doc.add(tabel);
        doc.close();
        JOptionPane.showMessageDialog(this, "PDF berhasil disimpan");
    } catch (java.io.IOException | com.lowagie.text.DocumentException e) {
        JOptionPane.showMessageDialog(this, "Gagal export: " + e.getMessage());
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
        panelCustom42 = new custom.PanelCustom();
        jTotal = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jPanel17 = new javax.swing.JPanel();
        panelCustom43 = new custom.PanelCustom();
        panelCustom44 = new custom.PanelCustom();
        jKategori = new javax.swing.JLabel();
        panelCustom45 = new custom.PanelCustom();
        jLabel19 = new javax.swing.JLabel();
        jPanel19 = new javax.swing.JPanel();
        panelCustom46 = new custom.PanelCustom();
        panelCustom47 = new custom.PanelCustom();
        jGuru = new javax.swing.JLabel();
        panelCustom48 = new custom.PanelCustom();
        jLabel29 = new javax.swing.JLabel();
        jPanel20 = new javax.swing.JPanel();
        panelCustom50 = new custom.PanelCustom();
        panelCustom51 = new custom.PanelCustom();
        jKelas = new javax.swing.JLabel();
        panelCustom53 = new custom.PanelCustom();
        jLabel30 = new javax.swing.JLabel();
        jPanel21 = new javax.swing.JPanel();
        panelCustom54 = new custom.PanelCustom();
        panelCustom55 = new custom.PanelCustom();
        jSiswa = new javax.swing.JLabel();
        panelCustom56 = new custom.PanelCustom();
        jLabel31 = new javax.swing.JLabel();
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
        cJenis = new javax.swing.JComboBox<>();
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
        tblLaporan = new javax.swing.JTable();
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
        jLabel2.setText("Laporan Data Master");

        javax.swing.GroupLayout panelCustom24Layout = new javax.swing.GroupLayout(panelCustom24);
        panelCustom24.setLayout(panelCustom24Layout);
        panelCustom24Layout.setHorizontalGroup(
            panelCustom24Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom24Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2)
                .addContainerGap(719, Short.MAX_VALUE))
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
        jLabel12.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/ikon-kartu-buku-tile-48.png"))); // NOI18N
        jLabel12.setText("Total buku");
        jLabel12.setIconTextGap(15);

        javax.swing.GroupLayout panelCustom41Layout = new javax.swing.GroupLayout(panelCustom41);
        panelCustom41.setLayout(panelCustom41Layout);
        panelCustom41Layout.setHorizontalGroup(
            panelCustom41Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom41Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jLabel12)
                .addContainerGap(20, Short.MAX_VALUE))
        );
        panelCustom41Layout.setVerticalGroup(
            panelCustom41Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelCustom41Layout.createSequentialGroup()
                .addGap(0, 12, Short.MAX_VALUE)
                .addComponent(jLabel12))
        );

        panelCustom40.add(panelCustom41, java.awt.BorderLayout.PAGE_START);

        panelCustom42.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom42.setRoundBottomLeft(30);
        panelCustom42.setRoundBottomRight(30);

        jTotal.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        jTotal.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jTotal.setText("3");

        jLabel15.setForeground(new java.awt.Color(102, 102, 102));

        javax.swing.GroupLayout panelCustom42Layout = new javax.swing.GroupLayout(panelCustom42);
        panelCustom42.setLayout(panelCustom42Layout);
        panelCustom42Layout.setHorizontalGroup(
            panelCustom42Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom42Layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addComponent(jLabel15)
                .addContainerGap(141, Short.MAX_VALUE))
            .addComponent(jTotal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        panelCustom42Layout.setVerticalGroup(
            panelCustom42Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom42Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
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

        jKategori.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        jKategori.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jKategori.setText("9");

        javax.swing.GroupLayout panelCustom44Layout = new javax.swing.GroupLayout(panelCustom44);
        panelCustom44.setLayout(panelCustom44Layout);
        panelCustom44Layout.setHorizontalGroup(
            panelCustom44Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jKategori, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 164, Short.MAX_VALUE)
        );
        panelCustom44Layout.setVerticalGroup(
            panelCustom44Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom44Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jKategori, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(47, Short.MAX_VALUE))
        );

        panelCustom43.add(panelCustom44, java.awt.BorderLayout.CENTER);

        panelCustom45.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom45.setPreferredSize(new java.awt.Dimension(222, 60));
        panelCustom45.setRoundTopLeft(30);
        panelCustom45.setRoundTopRight(30);

        jLabel19.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel19.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel19.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/ikon-kartu-kategori-tile-48.png"))); // NOI18N
        jLabel19.setText("Kategori");
        jLabel19.setIconTextGap(15);

        javax.swing.GroupLayout panelCustom45Layout = new javax.swing.GroupLayout(panelCustom45);
        panelCustom45.setLayout(panelCustom45Layout);
        panelCustom45Layout.setHorizontalGroup(
            panelCustom45Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom45Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel19, javax.swing.GroupLayout.PREFERRED_SIZE, 133, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(25, Short.MAX_VALUE))
        );
        panelCustom45Layout.setVerticalGroup(
            panelCustom45Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelCustom45Layout.createSequentialGroup()
                .addGap(0, 12, Short.MAX_VALUE)
                .addComponent(jLabel19))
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

        jGuru.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        jGuru.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jGuru.setText("25");

        javax.swing.GroupLayout panelCustom47Layout = new javax.swing.GroupLayout(panelCustom47);
        panelCustom47.setLayout(panelCustom47Layout);
        panelCustom47Layout.setHorizontalGroup(
            panelCustom47Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jGuru, javax.swing.GroupLayout.DEFAULT_SIZE, 164, Short.MAX_VALUE)
        );
        panelCustom47Layout.setVerticalGroup(
            panelCustom47Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom47Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jGuru, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(47, Short.MAX_VALUE))
        );

        panelCustom46.add(panelCustom47, java.awt.BorderLayout.CENTER);

        panelCustom48.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom48.setPreferredSize(new java.awt.Dimension(222, 60));
        panelCustom48.setRoundTopLeft(30);
        panelCustom48.setRoundTopRight(30);

        jLabel29.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel29.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel29.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/ikon-kartu-guru-tile-48.png"))); // NOI18N
        jLabel29.setText("Guru");
        jLabel29.setIconTextGap(15);

        javax.swing.GroupLayout panelCustom48Layout = new javax.swing.GroupLayout(panelCustom48);
        panelCustom48.setLayout(panelCustom48Layout);
        panelCustom48Layout.setHorizontalGroup(
            panelCustom48Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom48Layout.createSequentialGroup()
                .addComponent(jLabel29, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 42, Short.MAX_VALUE))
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

        jKelas.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        jKelas.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jKelas.setText("6");

        javax.swing.GroupLayout panelCustom51Layout = new javax.swing.GroupLayout(panelCustom51);
        panelCustom51.setLayout(panelCustom51Layout);
        panelCustom51Layout.setHorizontalGroup(
            panelCustom51Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jKelas, javax.swing.GroupLayout.DEFAULT_SIZE, 164, Short.MAX_VALUE)
        );
        panelCustom51Layout.setVerticalGroup(
            panelCustom51Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom51Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jKelas, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(47, Short.MAX_VALUE))
        );

        panelCustom50.add(panelCustom51, java.awt.BorderLayout.CENTER);

        panelCustom53.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom53.setPreferredSize(new java.awt.Dimension(222, 60));
        panelCustom53.setRoundTopLeft(30);
        panelCustom53.setRoundTopRight(30);

        jLabel30.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel30.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel30.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/ikon-kartu-kelas-tile-48.png"))); // NOI18N
        jLabel30.setText("Kelas");
        jLabel30.setIconTextGap(15);

        javax.swing.GroupLayout panelCustom53Layout = new javax.swing.GroupLayout(panelCustom53);
        panelCustom53.setLayout(panelCustom53Layout);
        panelCustom53Layout.setHorizontalGroup(
            panelCustom53Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom53Layout.createSequentialGroup()
                .addComponent(jLabel30, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 45, Short.MAX_VALUE))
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

        jPanel21.setBackground(new java.awt.Color(221, 240, 251));
        jPanel21.setMinimumSize(new java.awt.Dimension(200, 152));
        jPanel21.setOpaque(false);
        jPanel21.setPreferredSize(new java.awt.Dimension(200, 152));
        jPanel21.setLayout(new java.awt.BorderLayout());

        panelCustom54.setBackground(new java.awt.Color(221, 240, 251));
        panelCustom54.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(242, 242, 242), 0));
        panelCustom54.setMinimumSize(new java.awt.Dimension(766, 150));
        panelCustom54.setPreferredSize(new java.awt.Dimension(766, 150));
        panelCustom54.setLayout(new java.awt.BorderLayout());

        panelCustom55.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom55.setRoundBottomLeft(30);
        panelCustom55.setRoundBottomRight(30);

        jSiswa.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        jSiswa.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jSiswa.setText("200");

        javax.swing.GroupLayout panelCustom55Layout = new javax.swing.GroupLayout(panelCustom55);
        panelCustom55.setLayout(panelCustom55Layout);
        panelCustom55Layout.setHorizontalGroup(
            panelCustom55Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jSiswa, javax.swing.GroupLayout.DEFAULT_SIZE, 164, Short.MAX_VALUE)
        );
        panelCustom55Layout.setVerticalGroup(
            panelCustom55Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom55Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jSiswa, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(47, Short.MAX_VALUE))
        );

        panelCustom54.add(panelCustom55, java.awt.BorderLayout.CENTER);

        panelCustom56.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom56.setPreferredSize(new java.awt.Dimension(222, 60));
        panelCustom56.setRoundTopLeft(30);
        panelCustom56.setRoundTopRight(30);

        jLabel31.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel31.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel31.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/ikon-kartu-siswa-tile-48.png"))); // NOI18N
        jLabel31.setText("Siswa");
        jLabel31.setIconTextGap(15);

        javax.swing.GroupLayout panelCustom56Layout = new javax.swing.GroupLayout(panelCustom56);
        panelCustom56.setLayout(panelCustom56Layout);
        panelCustom56Layout.setHorizontalGroup(
            panelCustom56Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom56Layout.createSequentialGroup()
                .addComponent(jLabel31, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 44, Short.MAX_VALUE))
        );
        panelCustom56Layout.setVerticalGroup(
            panelCustom56Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelCustom56Layout.createSequentialGroup()
                .addGap(0, 12, Short.MAX_VALUE)
                .addComponent(jLabel31))
        );

        panelCustom54.add(panelCustom56, java.awt.BorderLayout.PAGE_START);

        jPanel21.add(panelCustom54, java.awt.BorderLayout.PAGE_START);

        jPanel25.add(jPanel21);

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

        cJenis.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Total buku", "Kategori", "Guru", "Kelas", "Siswa" }));
        cJenis.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 0));
        cJenis.addActionListener(this::cJenisActionPerformed);

        javax.swing.GroupLayout panelCustom15Layout = new javax.swing.GroupLayout(panelCustom15);
        panelCustom15.setLayout(panelCustom15Layout);
        panelCustom15Layout.setHorizontalGroup(
            panelCustom15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom15Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(cJenis, 0, 210, Short.MAX_VALUE)
                .addContainerGap())
        );
        panelCustom15Layout.setVerticalGroup(
            panelCustom15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom15Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(cJenis, javax.swing.GroupLayout.DEFAULT_SIZE, 39, Short.MAX_VALUE)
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

        tblLaporan.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane2.setViewportView(tblLaporan);

        panelCustom17.add(jScrollPane2, "card2");

        panelCustom13.add(panelCustom17, java.awt.BorderLayout.CENTER);

        panelCustom16.add(panelCustom13, java.awt.BorderLayout.CENTER);

        buttonCustom1.setBackground(new java.awt.Color(27, 120, 160));
        buttonCustom1.setText("Export Excel");
        buttonCustom1.setFontGaya(custom.ButtonCustom.GayaFont.BOLD);
        buttonCustom1.addActionListener(this::buttonCustom1ActionPerformed);

        buttonCustom2.setBackground(new java.awt.Color(27, 120, 160));
        buttonCustom2.setText("Export PDF");
        buttonCustom2.setFontGaya(custom.ButtonCustom.GayaFont.BOLD);
        buttonCustom2.addActionListener(this::buttonCustom2ActionPerformed);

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
                .addContainerGap(345, Short.MAX_VALUE)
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
            .addGap(0, 407, Short.MAX_VALUE)
            .addGroup(panelCustom26Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(panelCustom11, javax.swing.GroupLayout.DEFAULT_SIZE, 407, Short.MAX_VALUE))
        );

        panelCustom1.add(panelCustom26);

        panelCustom33.add(panelCustom1, "card2");

        panelCustom31.add(panelCustom33, java.awt.BorderLayout.CENTER);

        add(panelCustom31, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void cJenisActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cJenisActionPerformed
    ubahJudulKolom();
    }//GEN-LAST:event_cJenisActionPerformed

    private void jLabel6MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel6MouseClicked
    cariData();
    }//GEN-LAST:event_jLabel6MouseClicked

    private void buttonCustom1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonCustom1ActionPerformed
    exportExcel();
    }//GEN-LAST:event_buttonCustom1ActionPerformed

    private void buttonCustom2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonCustom2ActionPerformed
    exportPDF();
    }//GEN-LAST:event_buttonCustom2ActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private custom.ButtonCustom buttonCustom1;
    private custom.ButtonCustom buttonCustom2;
    private javax.swing.JComboBox<String> cJenis;
    private com.toedter.calendar.JDateChooser jDateChooser2;
    private com.toedter.calendar.JDateChooser jDateChooser3;
    private javax.swing.JLabel jGuru;
    private javax.swing.JLabel jKategori;
    private javax.swing.JLabel jKelas;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel31;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel17;
    private javax.swing.JPanel jPanel19;
    private javax.swing.JPanel jPanel20;
    private javax.swing.JPanel jPanel21;
    private javax.swing.JPanel jPanel25;
    private javax.swing.JPanel jPanel26;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel jSiswa;
    private javax.swing.JLabel jTotal;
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
    private custom.PanelCustom panelCustom54;
    private custom.PanelCustom panelCustom55;
    private custom.PanelCustom panelCustom56;
    private custom.PanelCustom panelCustom6;
    private javax.swing.JTable tblLaporan;
    // End of variables declaration//GEN-END:variables
}
