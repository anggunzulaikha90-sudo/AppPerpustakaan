package Tampilan;



import java.awt.CardLayout;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListModel;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import model.modelDetailPeminjamanMandiri;
import model.modelPengembalianMandiri;
import model.modelDetailPengembalianMandiri;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */

/**
 *
 * @author ANGGUN Z
 */
public class panelPgbMandiri extends javax.swing.JPanel 
        implements panelRefreshable {

    private  CardLayout cardLayout;
    private popUpDaftarPengembalianMnd panelTabel = new popUpDaftarPengembalianMnd();
    private popUpCariIDPeminjamanMnd  panelPilih = new popUpCariIDPeminjamanMnd();

    private DefaultListModel<String> modelBuku = new DefaultListModel<>();
    private javax.swing.JTable tabelDetailKembali;
    private String idPeminjamanTerpilih = null;   // peminjaman yang akan / sudah dikembalikan
    private String tglJatuhTempo = null;          // yyyy-MM-dd, dasar hitung status otomatis
    private String idUser;
    private javax.swing.table.DefaultTableModel modelDetailKembali;
    /**
     * Creates new form dashboard
     */
    public panelPgbMandiri() {
        initComponents();
        idUser = getIdUserLogin();
        if (idUser == null) {
            return;
        }
        inisiasiPanel();
        cardLayout.show(panelUtama, "daftarKembali");
        siapkanForm();
        
    }
    
    private String getIdUserLogin() {
        String id = model.Session.idUser;

        if (id == null || id.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Sesi login tidak ditemukan. Silakan login kembali.");
            return null;
        }

        return id;
    }
    
    @Override
    public void refreshData() {
        panelTabel.loadTable();
    }

    private void refreshMain() {
        java.awt.Window window =
                javax.swing.SwingUtilities.getWindowAncestor(this);

        if (window instanceof FrameMain1) {
            ((FrameMain1) window).refreshSemuaPanel();
        }
    }
    private void siapkanForm() {
        tTanggalKembali.setBorder(null);
        ((JTextField) tTanggalKembali.getDateEditor().getUiComponent()).setBorder(null);

        tID.setText("");

        // kartu hanya tampilan
        lNamaSiswa.setEditable(false);
        lKelas.setEditable(false);
        lJatuhTempo.setEditable(false);
        modelDetailKembali = new javax.swing.table.DefaultTableModel(
            new Object[]{"Kode Buku", "Jumlah Dipinjam", "Jumlah Kembali"},
            0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 2;
            }
        };
        tabelDetailKembali = new javax.swing.JTable();
        tabelDetailKembali.setModel(modelDetailKembali);
        jScrollPane1.setViewportView(tabelDetailKembali);
        
        // status dihitung otomatis dari tanggal kembali dan jatuh tempo
        cStatus.setModel(new DefaultComboBoxModel<>(new String[]{"Tepat Waktu", "Terlambat"}));
        cStatus.setEnabled(false);

        // setiap tanggal kembali berubah, hitung ulang statusnya
        tTanggalKembali.addPropertyChangeListener("date", new java.beans.PropertyChangeListener() {
            @Override
            public void propertyChange(java.beans.PropertyChangeEvent e) {
                perbaruiStatus();
            }
        });

        

        lCari.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        setTanggalOtomatis();
        kosongkanKartu();
    }
    
    private void setTanggalOtomatis() {
        tTanggalKembali.setDate(java.sql.Date.valueOf(java.time.LocalDate.now()));
    }

    private void kosongkanKartu() {
        lInisial.setText("NS");
        lNamaSiswa.setText("Nama Siswa");
        lKelas.setText("Kelas");
        lJatuhTempo.setText("Jatuh tempo -");
        modelDetailKembali.setRowCount(0);
    }
    
    public void pilihPeminjaman(String idPeminjaman, String namaSiswa, String namaKelas,
            String tglTempo) {
        tID.setText("");                       // kosong = pengembalian baru
        idPeminjamanTerpilih = idPeminjaman;
        tglJatuhTempo = tglTempo;
        tampilkanKartu(namaSiswa, namaKelas, tglTempo);
        isiBuku(idPeminjaman);
        setTanggalOtomatis();
        perbaruiStatus();
        cardLayout.show(panelUtama, "daftarKembali");
    }

    // dipanggil popUpDaftarPgbMandiri saat baris tabel diklik (untuk Ubah / Hapus)
    public void isiForm(String id, String tglKembali, String status, String idPeminjaman,
            String namaSiswa, String namaKelas, String tglTempo) {
        tID.setText(id);
        idPeminjamanTerpilih = idPeminjaman;
        tglJatuhTempo = tglTempo;
        tampilkanKartu(namaSiswa, namaKelas, tglTempo);
        isiBuku(idPeminjaman);
        try {
            tTanggalKembali.setDate(new SimpleDateFormat("yyyy-MM-dd").parse(tglKembali));
        } catch (ParseException e) {
            tTanggalKembali.setDate(null);
        }
        cStatus.setSelectedItem(status);
    }

    private void tampilkanKartu(String namaSiswa, String namaKelas, String tglTempo) {
        lNamaSiswa.setText(namaSiswa);
        lKelas.setText(namaKelas);
        lInisial.setText(inisial(namaSiswa));
        lJatuhTempo.setText("Jatuh tempo " + formatTampil(tglTempo));
    }

    // buku milik peminjaman itu, satu baris per buku
    private void isiBuku(String idPeminjaman) {
        modelDetailKembali.setRowCount(0);

        List<String[]> daftar = new modelDetailPeminjamanMandiri()
                .daftarBukuLengkap(idPeminjaman);

        for (String[] buku : daftar) {
            modelDetailKembali.addRow(new Object[]{
                buku[0], // Kode Buku
                buku[1], // Jumlah Dipinjam
                buku[1]  // Jumlah Kembali (nilai awal)
            });
        }
    }
    private void perbaruiStatus() {
        if (tglJatuhTempo == null || tTanggalKembali.getDate() == null) {
            return;
        }
        String hasil = new modelPengembalianMandiri()
                .hitungStatus(tglJatuhTempo, formatTanggal(tTanggalKembali.getDate()));
        cStatus.setSelectedItem(hasil);
    }

    // dua huruf pertama nama untuk avatar
    private String inisial(String nama) {
        String bersih = nama.trim();
        if (bersih.isEmpty()) {
            return "NS";
        }
        return bersih.substring(0, Math.min(2, bersih.length())).toUpperCase();
    }

    private boolean validasiTanggal() {
        if (tTanggalKembali.getDate() == null) {
            JOptionPane.showMessageDialog(this, "Tanggal kembali wajib diisi!");
            return false;
        }
        return true;
    }

    private void bersihForm() {
        tID.setText("");
        idPeminjamanTerpilih = null;
        tglJatuhTempo = null;
        kosongkanKartu();
        setTanggalOtomatis();
        cStatus.setSelectedIndex(0);
        panelTabel.bersihPilihan();
    }

    private String formatTanggal(java.util.Date tanggal) {
        return new SimpleDateFormat("yyyy-MM-dd").format(tanggal);
    }

    // "2026-12-20" -> "20-12-2026" (kalau gagal, tampilkan apa adanya)
    private String formatTampil(String tanggal) {
        try {
            java.util.Date d = new SimpleDateFormat("yyyy-MM-dd").parse(tanggal);
            return new SimpleDateFormat("dd-MM-yyyy").format(d);
        } catch (Exception e) {
            return tanggal;
        }
    }
    
    
    
    void inisiasiPanel(){
        cardLayout = new CardLayout();
        panelUtama.setLayout(cardLayout);

        panelTabel.setInduk(this);
        panelPilih.setInduk(this);

        panelUtama.add(panelTabel, "daftarKembali");
        panelUtama.add(panelPilih, "daftarPinjam3");

        cardLayout.show(panelUtama, "daftarKembali");

        panelUtama.revalidate();
        panelUtama.repaint();
     }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPopupMenu1 = new javax.swing.JPopupMenu();
        jPanel1 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        jLabel15 = new javax.swing.JLabel();
        tID = new javax.swing.JLabel();
        JPanel = new custom.PanelCustom();
        panelCustom1 = new custom.PanelCustom();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        panelCustom9 = new custom.PanelCustom();
        panelCustom17 = new custom.PanelCustom();
        lInisial = new javax.swing.JLabel();
        lNamaSiswa = new javax.swing.JTextField();
        lKelas = new javax.swing.JTextField();
        lJatuhTempo = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        panelCustom18 = new custom.PanelCustom();
        jScrollPane1 = new javax.swing.JScrollPane();
        listBuku = new javax.swing.JList<>();
        jLabel9 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        panelCustom11 = new custom.PanelCustom();
        tTanggalKembali = new com.toedter.calendar.JDateChooser();
        panelCustom15 = new custom.PanelCustom();
        cStatus = new javax.swing.JComboBox<>();
        bBatal = new custom.ButtonCustom();
        bTambah = new custom.ButtonCustom();
        bUbah = new custom.ButtonCustom();
        bHapus = new custom.ButtonCustom();
        panelCustom19 = new custom.PanelCustom();
        tIDPeminjaman = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        panelCustom20 = new custom.PanelCustom();
        lCari = new javax.swing.JLabel();
        panelCustom21 = new custom.PanelCustom();
        panelCustom2 = new custom.PanelCustom();
        panelCustom10 = new custom.PanelCustom();
        panelUtama = new custom.PanelCustom();

        jPopupMenu1.setPreferredSize(new java.awt.Dimension(500, 500));

        setBackground(new java.awt.Color(221, 240, 251));
        setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(221, 240, 251), 30));
        setMinimumSize(new java.awt.Dimension(1024, 737));
        setPreferredSize(new java.awt.Dimension(1024, 737));
        setLayout(new java.awt.BorderLayout());

        jPanel1.setBackground(new java.awt.Color(221, 240, 251));
        jPanel1.setMinimumSize(new java.awt.Dimension(1024, 80));
        jPanel1.setPreferredSize(new java.awt.Dimension(1024, 80));
        jPanel1.setLayout(new java.awt.BorderLayout());

        jPanel4.setBackground(new java.awt.Color(221, 240, 251));
        jPanel4.setPreferredSize(new java.awt.Dimension(964, 60));
        jPanel4.setLayout(new java.awt.BorderLayout());

        jLabel15.setBackground(new java.awt.Color(221, 240, 251));
        jLabel15.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel15.setText("Pengembalian Mandiri");
        jLabel15.setPreferredSize(new java.awt.Dimension(157, 45));
        jPanel4.add(jLabel15, java.awt.BorderLayout.CENTER);

        jPanel1.add(jPanel4, java.awt.BorderLayout.PAGE_START);

        tID.setFont(new java.awt.Font("Segoe UI", 0, 10)); // NOI18N
        tID.setForeground(new java.awt.Color(221, 240, 251));
        tID.setText("bckqnfkjenf ,");
        jPanel1.add(tID, java.awt.BorderLayout.PAGE_END);

        add(jPanel1, java.awt.BorderLayout.NORTH);

        JPanel.setBackground(new java.awt.Color(221, 240, 251));
        JPanel.setMinimumSize(new java.awt.Dimension(964, 360));
        JPanel.setPreferredSize(new java.awt.Dimension(964, 360));
        JPanel.setRoundBottomLeft(30);
        JPanel.setRoundBottomRight(30);
        JPanel.setRoundTopLeft(30);
        JPanel.setRoundTopRight(30);
        JPanel.setLayout(new java.awt.BorderLayout(20, 0));

        panelCustom1.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom1.setPreferredSize(new java.awt.Dimension(354, 597));
        panelCustom1.setRoundBottomLeft(30);
        panelCustom1.setRoundBottomRight(30);
        panelCustom1.setRoundTopLeft(30);
        panelCustom1.setRoundTopRight(30);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 17)); // NOI18N
        jLabel1.setText("Form Pengembalian");

        jLabel2.setText("Siswa (otomatis)");

        panelCustom9.setBackground(new java.awt.Color(204, 255, 204));
        panelCustom9.setPreferredSize(new java.awt.Dimension(164, 42));
        panelCustom9.setRoundBottomLeft(20);
        panelCustom9.setRoundBottomRight(20);
        panelCustom9.setRoundTopLeft(20);
        panelCustom9.setRoundTopRight(20);
        panelCustom9.setStrokeColor(new java.awt.Color(151, 196, 89));
        panelCustom9.setStrokeWidth(2);

        panelCustom17.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom17.setRoundBottomLeft(50);
        panelCustom17.setRoundBottomRight(50);
        panelCustom17.setRoundTopLeft(50);
        panelCustom17.setRoundTopRight(50);

        lInisial.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lInisial.setForeground(new java.awt.Color(39, 80, 10));
        lInisial.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lInisial.setText("NS");

        javax.swing.GroupLayout panelCustom17Layout = new javax.swing.GroupLayout(panelCustom17);
        panelCustom17.setLayout(panelCustom17Layout);
        panelCustom17Layout.setHorizontalGroup(
            panelCustom17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom17Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lInisial, javax.swing.GroupLayout.DEFAULT_SIZE, 22, Short.MAX_VALUE)
                .addContainerGap())
        );
        panelCustom17Layout.setVerticalGroup(
            panelCustom17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom17Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lInisial, javax.swing.GroupLayout.DEFAULT_SIZE, 25, Short.MAX_VALUE)
                .addContainerGap())
        );

        lNamaSiswa.setBackground(new java.awt.Color(204, 255, 204));
        lNamaSiswa.setText("Nama Siswa");
        lNamaSiswa.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 0));

        lKelas.setBackground(new java.awt.Color(204, 255, 204));
        lKelas.setText("Kelas");
        lKelas.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 0));
        lKelas.addActionListener(this::lKelasActionPerformed);

        lJatuhTempo.setBackground(new java.awt.Color(204, 255, 204));
        lJatuhTempo.setText("Jatuh Tempo");
        lJatuhTempo.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 0));
        lJatuhTempo.addActionListener(this::lJatuhTempoActionPerformed);

        javax.swing.GroupLayout panelCustom9Layout = new javax.swing.GroupLayout(panelCustom9);
        panelCustom9.setLayout(panelCustom9Layout);
        panelCustom9Layout.setHorizontalGroup(
            panelCustom9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom9Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(panelCustom17, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(panelCustom9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lNamaSiswa, javax.swing.GroupLayout.PREFERRED_SIZE, 237, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lKelas, javax.swing.GroupLayout.PREFERRED_SIZE, 237, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lJatuhTempo, javax.swing.GroupLayout.PREFERRED_SIZE, 237, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(15, Short.MAX_VALUE))
        );
        panelCustom9Layout.setVerticalGroup(
            panelCustom9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom9Layout.createSequentialGroup()
                .addGroup(panelCustom9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelCustom9Layout.createSequentialGroup()
                        .addGap(12, 12, 12)
                        .addComponent(lNamaSiswa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lKelas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lJatuhTempo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(panelCustom9Layout.createSequentialGroup()
                        .addGap(24, 24, 24)
                        .addComponent(panelCustom17, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(14, Short.MAX_VALUE))
        );

        jLabel19.setText("Buku Kembali (otomatis)");

        panelCustom18.setBackground(new java.awt.Color(204, 255, 204));
        panelCustom18.setPreferredSize(new java.awt.Dimension(164, 42));
        panelCustom18.setRoundBottomLeft(20);
        panelCustom18.setRoundBottomRight(20);
        panelCustom18.setRoundTopLeft(20);
        panelCustom18.setRoundTopRight(20);
        panelCustom18.setStrokeColor(new java.awt.Color(151, 196, 89));
        panelCustom18.setStrokeWidth(2);

        listBuku.setBackground(new java.awt.Color(204, 255, 204));
        listBuku.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 0));
        listBuku.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = { "Item 1", "Item 2", "Item 3", "Item 4", "Item 5" };
            public int getSize() { return strings.length; }
            public String getElementAt(int i) { return strings[i]; }
        });
        jScrollPane1.setViewportView(listBuku);

        javax.swing.GroupLayout panelCustom18Layout = new javax.swing.GroupLayout(panelCustom18);
        panelCustom18.setLayout(panelCustom18Layout);
        panelCustom18Layout.setHorizontalGroup(
            panelCustom18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom18Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1)
                .addContainerGap())
        );
        panelCustom18Layout.setVerticalGroup(
            panelCustom18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom18Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 70, Short.MAX_VALUE)
                .addContainerGap())
        );

        jLabel9.setText("Status");

        jLabel4.setText("Tanggal Kembali");

        panelCustom11.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom11.setRoundBottomLeft(20);
        panelCustom11.setRoundBottomRight(20);
        panelCustom11.setRoundTopLeft(20);
        panelCustom11.setRoundTopRight(20);
        panelCustom11.setStrokeColor(new java.awt.Color(204, 204, 204));
        panelCustom11.setStrokeWidth(1);

        javax.swing.GroupLayout panelCustom11Layout = new javax.swing.GroupLayout(panelCustom11);
        panelCustom11.setLayout(panelCustom11Layout);
        panelCustom11Layout.setHorizontalGroup(
            panelCustom11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelCustom11Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(tTanggalKembali, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        panelCustom11Layout.setVerticalGroup(
            panelCustom11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom11Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(tTanggalKembali, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
                .addContainerGap())
        );

        panelCustom15.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom15.setRoundBottomLeft(20);
        panelCustom15.setRoundBottomRight(20);
        panelCustom15.setRoundTopLeft(20);
        panelCustom15.setRoundTopRight(20);
        panelCustom15.setStrokeColor(new java.awt.Color(204, 204, 204));
        panelCustom15.setStrokeWidth(1);

        cStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cStatus.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 0));

        javax.swing.GroupLayout panelCustom15Layout = new javax.swing.GroupLayout(panelCustom15);
        panelCustom15.setLayout(panelCustom15Layout);
        panelCustom15Layout.setHorizontalGroup(
            panelCustom15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom15Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(cStatus, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        panelCustom15Layout.setVerticalGroup(
            panelCustom15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom15Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(cStatus, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
                .addContainerGap())
        );

        bBatal.setBackground(new java.awt.Color(226, 226, 226));
        bBatal.setForeground(new java.awt.Color(0, 0, 0));
        bBatal.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/icons8-close-25.png"))); // NOI18N
        bBatal.setText("Batal");
        bBatal.setFontGaya(custom.ButtonCustom.GayaFont.BOLD);
        bBatal.setStrokeColor(new java.awt.Color(226, 226, 226));
        bBatal.addActionListener(this::bBatalActionPerformed);

        bTambah.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/Plus Math (1).png"))); // NOI18N
        bTambah.setText("Tambah");
        bTambah.setFontGaya(custom.ButtonCustom.GayaFont.BOLD);
        bTambah.setStrokeColor(new java.awt.Color(35, 127, 72));
        bTambah.addActionListener(this::bTambahActionPerformed);

        bUbah.setBackground(new java.awt.Color(255, 255, 255));
        bUbah.setForeground(new java.awt.Color(0, 0, 0));
        bUbah.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/Crayon (1).png"))); // NOI18N
        bUbah.setText("Ubah");
        bUbah.setFontGaya(custom.ButtonCustom.GayaFont.BOLD);
        bUbah.setStrokeColor(new java.awt.Color(35, 127, 72));
        bUbah.addActionListener(this::bUbahActionPerformed);

        bHapus.setBackground(new java.awt.Color(218, 40, 40));
        bHapus.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/Empty Trash.png"))); // NOI18N
        bHapus.setText("Hapus");
        bHapus.setFontGaya(custom.ButtonCustom.GayaFont.BOLD);
        bHapus.setStrokeColor(new java.awt.Color(218, 40, 40));
        bHapus.addActionListener(this::bHapusActionPerformed);

        panelCustom19.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom19.setRoundBottomLeft(20);
        panelCustom19.setRoundBottomRight(20);
        panelCustom19.setRoundTopLeft(20);
        panelCustom19.setRoundTopRight(20);
        panelCustom19.setStrokeColor(new java.awt.Color(204, 204, 204));
        panelCustom19.setStrokeWidth(1);

        tIDPeminjaman.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 0));

        javax.swing.GroupLayout panelCustom19Layout = new javax.swing.GroupLayout(panelCustom19);
        panelCustom19.setLayout(panelCustom19Layout);
        panelCustom19Layout.setHorizontalGroup(
            panelCustom19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom19Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(tIDPeminjaman, javax.swing.GroupLayout.PREFERRED_SIZE, 251, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelCustom19Layout.setVerticalGroup(
            panelCustom19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom19Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(tIDPeminjaman, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
                .addContainerGap())
        );

        jLabel10.setText("ID Peminjaman");

        panelCustom20.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom20.setRoundBottomLeft(20);
        panelCustom20.setRoundBottomRight(20);
        panelCustom20.setRoundTopLeft(20);
        panelCustom20.setRoundTopRight(20);
        panelCustom20.setStrokeColor(new java.awt.Color(153, 153, 153));
        panelCustom20.setStrokeWidth(1);

        lCari.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lCari.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lCari.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/Search (1).png"))); // NOI18N
        lCari.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lCariMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout panelCustom20Layout = new javax.swing.GroupLayout(panelCustom20);
        panelCustom20.setLayout(panelCustom20Layout);
        panelCustom20Layout.setHorizontalGroup(
            panelCustom20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom20Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lCari, javax.swing.GroupLayout.DEFAULT_SIZE, 35, Short.MAX_VALUE)
                .addContainerGap())
        );
        panelCustom20Layout.setVerticalGroup(
            panelCustom20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lCari, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout panelCustom1Layout = new javax.swing.GroupLayout(panelCustom1);
        panelCustom1.setLayout(panelCustom1Layout);
        panelCustom1Layout.setHorizontalGroup(
            panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom1Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1)
                    .addGroup(panelCustom1Layout.createSequentialGroup()
                        .addGroup(panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel10)
                            .addGroup(panelCustom1Layout.createSequentialGroup()
                                .addComponent(panelCustom19, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(panelCustom20, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addGroup(panelCustom1Layout.createSequentialGroup()
                                    .addGroup(panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                        .addComponent(bTambah, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(bUbah, javax.swing.GroupLayout.PREFERRED_SIZE, 152, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                    .addGroup(panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(bHapus, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(bBatal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                                .addComponent(jLabel4)
                                .addComponent(panelCustom15, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel9)
                                .addComponent(jLabel2)
                                .addComponent(panelCustom9, javax.swing.GroupLayout.DEFAULT_SIZE, 316, Short.MAX_VALUE)
                                .addComponent(jLabel19)
                                .addComponent(panelCustom18, javax.swing.GroupLayout.DEFAULT_SIZE, 316, Short.MAX_VALUE)
                                .addComponent(panelCustom11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel5)))
                .addContainerGap(14, Short.MAX_VALUE))
        );
        panelCustom1Layout.setVerticalGroup(
            panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom1Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel1)
                .addGroup(panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelCustom1Layout.createSequentialGroup()
                        .addGap(94, 94, 94)
                        .addComponent(jLabel5))
                    .addGroup(panelCustom1Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel10)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(panelCustom20, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(panelCustom19, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(panelCustom9, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel19)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(panelCustom18, javax.swing.GroupLayout.PREFERRED_SIZE, 82, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(panelCustom11, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel9)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(panelCustom15, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(27, 27, 27)
                        .addGroup(panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(bTambah, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(bHapus, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(bBatal, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(bUbah, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        JPanel.add(panelCustom1, java.awt.BorderLayout.LINE_START);

        panelCustom21.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom21.setRoundBottomLeft(30);
        panelCustom21.setRoundBottomRight(30);
        panelCustom21.setRoundTopLeft(30);
        panelCustom21.setRoundTopRight(30);
        panelCustom21.setLayout(new java.awt.BorderLayout());

        panelCustom2.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom2.setPreferredSize(new java.awt.Dimension(590, 20));
        panelCustom2.setRoundTopLeft(30);
        panelCustom2.setRoundTopRight(30);

        javax.swing.GroupLayout panelCustom2Layout = new javax.swing.GroupLayout(panelCustom2);
        panelCustom2.setLayout(panelCustom2Layout);
        panelCustom2Layout.setHorizontalGroup(
            panelCustom2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 590, Short.MAX_VALUE)
        );
        panelCustom2Layout.setVerticalGroup(
            panelCustom2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 20, Short.MAX_VALUE)
        );

        panelCustom21.add(panelCustom2, java.awt.BorderLayout.PAGE_START);

        panelCustom10.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom10.setPreferredSize(new java.awt.Dimension(590, 20));
        panelCustom10.setRoundBottomLeft(30);
        panelCustom10.setRoundBottomRight(30);

        javax.swing.GroupLayout panelCustom10Layout = new javax.swing.GroupLayout(panelCustom10);
        panelCustom10.setLayout(panelCustom10Layout);
        panelCustom10Layout.setHorizontalGroup(
            panelCustom10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 590, Short.MAX_VALUE)
        );
        panelCustom10Layout.setVerticalGroup(
            panelCustom10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 20, Short.MAX_VALUE)
        );

        panelCustom21.add(panelCustom10, java.awt.BorderLayout.PAGE_END);

        panelUtama.setLayout(new java.awt.CardLayout());
        panelCustom21.add(panelUtama, java.awt.BorderLayout.CENTER);

        JPanel.add(panelCustom21, java.awt.BorderLayout.CENTER);

        add(JPanel, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void bUbahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bUbahActionPerformed
        // TODO add your handling code here:
         if (tID.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Pilih data pada tabel terlebih dahulu!");
            return;
        }

        if (idUser == null || idUser.trim().isEmpty()) {
            idUser = getIdUserLogin();
            if (idUser == null) return;
        }

        if (idPeminjamanTerpilih == null) {
            JOptionPane.showMessageDialog(this,
                    "ID peminjaman tidak ditemukan.");
            return;
        }

        if (!validasiTanggal()) return;

        modelPengembalianMandiri kembali =
                new modelPengembalianMandiri(
                        tID.getText(),
                        formatTanggal(tTanggalKembali.getDate()),
                        cStatus.getSelectedItem().toString(),
                        idPeminjamanTerpilih,
                        idUser
                );

        if (kembali.ubah()) {

            JOptionPane.showMessageDialog(this,
                    "Data berhasil diubah.");

            bersihForm();
            refreshMain();

        } else {
            JOptionPane.showMessageDialog(this,
                    "Data gagal diubah.");
        }
        
    }//GEN-LAST:event_bUbahActionPerformed

    private void lCariMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lCariMouseClicked
        // TODO add your handling code here:
         

        cardLayout.show(panelUtama, "daftarPinjam3");

        panelUtama.revalidate();
        panelUtama.repaint();

        panelPilih.muatUlang();
    }//GEN-LAST:event_lCariMouseClicked

    private void lKelasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_lKelasActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_lKelasActionPerformed

    private void lJatuhTempoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_lJatuhTempoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_lJatuhTempoActionPerformed

    private void bTambahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bTambahActionPerformed
        // TODO add your handling code here:
      
        if (!tID.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Form sedang dalam mode ubah.");
            return;
        }

        if (idUser == null || idUser.trim().isEmpty()) {
            idUser = getIdUserLogin();
            if (idUser == null) return;
        }

        if (idPeminjamanTerpilih == null) {
            JOptionPane.showMessageDialog(this,
                    "Pilih peminjaman terlebih dahulu.");
            return;
        }

        if (!validasiTanggal()) return;

        // Validasi jumlah buku yang dikembalikan
        for (int i = 0; i < modelDetailKembali.getRowCount(); i++) {
            try {
                int dipinjam = Integer.parseInt(
                        modelDetailKembali.getValueAt(i, 1).toString());

                int kembali = Integer.parseInt(
                        modelDetailKembali.getValueAt(i, 2).toString());

                if (kembali < 0 || kembali > dipinjam) {
                    JOptionPane.showMessageDialog(this,
                            "Jumlah kembali tidak boleh kurang dari 0 "
                            + "atau melebihi jumlah pinjaman.");
                    return;
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                        "Jumlah buku harus berupa angka.");
                return;
            }
        }

        modelPengembalianMandiri kembali =
                new modelPengembalianMandiri();

        kembali.setIdPeminjaman(idPeminjamanTerpilih);
        kembali.setTglKembali(formatTanggal(tTanggalKembali.getDate()));
        kembali.setIdUser(idUser);

        if (kembali.kembalikan()) {

            boolean detailTersimpan =
                    new modelDetailPengembalianMandiri()
                            .simpanDariTabel(
                                    modelDetailKembali,
                                    idPeminjamanTerpilih
                            );

            if (detailTersimpan) {
                JOptionPane.showMessageDialog(this,
                        "Pengembalian berhasil disimpan.");

                bersihForm();
                panelTabel.loadTable();
                panelPilih.muatUlang();

            } else {
                JOptionPane.showMessageDialog(this,
                        "Detail pengembalian gagal disimpan.");
            }

        } else {
            JOptionPane.showMessageDialog(this,
                    "Pengembalian gagal disimpan.");
        }
    
    }//GEN-LAST:event_bTambahActionPerformed

    private void bHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bHapusActionPerformed
        // TODO add your handling code here:
        if (tID.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Pilih data pada tabel terlebih dahulu!");
            return;
        }

        int pilihan = JOptionPane.showConfirmDialog(
                this,
                "Hapus data pengembalian ini?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
        );

        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }

        if (idPeminjamanTerpilih == null) {
            JOptionPane.showMessageDialog(this,
                    "ID peminjaman tidak ditemukan.");
            return;
        }

        modelPengembalianMandiri kembali =
                new modelPengembalianMandiri();

        kembali.setIdPengembalian(tID.getText());
        kembali.setIdPeminjaman(idPeminjamanTerpilih);

        if (kembali.hapus()) {

            JOptionPane.showMessageDialog(this,
                    "Data berhasil dihapus.");

            bersihForm();
            panelPilih.muatUlang();
            refreshMain();

        } else {
            JOptionPane.showMessageDialog(this,
                    "Data gagal dihapus.");
        }
    }//GEN-LAST:event_bHapusActionPerformed

    private void bBatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bBatalActionPerformed
        // TODO add your handling code here:
        bersihForm();
    }//GEN-LAST:event_bBatalActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private custom.PanelCustom JPanel;
    private custom.ButtonCustom bBatal;
    private custom.ButtonCustom bHapus;
    private custom.ButtonCustom bTambah;
    private custom.ButtonCustom bUbah;
    private javax.swing.JComboBox<String> cStatus;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPopupMenu jPopupMenu1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lCari;
    private javax.swing.JLabel lInisial;
    private javax.swing.JTextField lJatuhTempo;
    private javax.swing.JTextField lKelas;
    private javax.swing.JTextField lNamaSiswa;
    private javax.swing.JList<String> listBuku;
    private custom.PanelCustom panelCustom1;
    private custom.PanelCustom panelCustom10;
    private custom.PanelCustom panelCustom11;
    private custom.PanelCustom panelCustom15;
    private custom.PanelCustom panelCustom17;
    private custom.PanelCustom panelCustom18;
    private custom.PanelCustom panelCustom19;
    private custom.PanelCustom panelCustom2;
    private custom.PanelCustom panelCustom20;
    private custom.PanelCustom panelCustom21;
    private custom.PanelCustom panelCustom9;
    private custom.PanelCustom panelUtama;
    private javax.swing.JLabel tID;
    private javax.swing.JTextField tIDPeminjaman;
    private com.toedter.calendar.JDateChooser tTanggalKembali;
    // End of variables declaration//GEN-END:variables
}
