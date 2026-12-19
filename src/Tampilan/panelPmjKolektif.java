package Tampilan;



import java.awt.CardLayout;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import model.modelDetailPeminjamanKolektif;
import model.modelPeminjamanKolektif;
import model.modelKelas;
import model.modelPengaturan;
import model.modelSiswaPeminjamanKolektif;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */

/**
 *
 * @author ANGGUN Z
 */
public class panelPmjKolektif extends javax.swing.JPanel 
        implements panelRefreshable {

    private  CardLayout cardLayout;
    
    private popUpDaftarPeminjaman1 panelTabel = new popUpDaftarPeminjaman1();
    private popUpDaftarSiswa     panelSiswa = new popUpDaftarSiswa();
    private popUpCariBuku1       panelBuku  = new popUpCariBuku1();
    private List<modelKelas> daftarKelas = new ArrayList<>();   // isi combobox kelas
    private String idSiswaTerpilih = null;   // id_siswa dari baris tabel yang diklik
    private String idPeminjamanSedangDiubah = null;
    private String idUser; // ganti saat login dikerjakan
    private String statusKembaliAwal = "Belum Kembali";
    private modelPengaturan pengaturan = new modelPengaturan();
    
    /**
     * Creates new form dashboard
     */
    public panelPmjKolektif() {
        initComponents();
        pengaturan.muatKolektif();
        inisiasiPanel();
        panelBuku.setAksiPilih(data -> {
            jTextField1.setText(panelBuku.getRingkasanBuku());
        });
        siapkanForm();
        loadKelas();
        setTanggalOtomatis();
        
        cardLayout.show(panelUtama, "daftarPinjam1");
        idUser = getIdUserLogin();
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
        loadKelas();
    }

    private void refreshMain() {
        java.awt.Window window =
                javax.swing.SwingUtilities.getWindowAncestor(this);

        if (window instanceof FrameMain1) {
            ((FrameMain1) window).refreshSemuaPanel();
        }
    }
     
    public int getJumlahSiswaTerpilih() {
        return panelSiswa.getIdSiswaTerpilih().size();
    }
    
    private void setTanggalOtomatis() {
        tTanggalPinjam.setDate(java.sql.Date.valueOf(java.time.LocalDate.now()));
        tTanggalTempo.setDate(java.sql.Date.valueOf(java.time.LocalDate.now().plusDays
            (pengaturan.getMaksHariKolektif())));

     }
   
   private void siapkanForm() {
        tTanggalTempo.setBorder(null);
        ((JTextField) tTanggalTempo.getDateEditor().getUiComponent()).setBorder(null);
        tTanggalPinjam.setBorder(null);
        ((JTextField) tTanggalPinjam.getDateEditor().getUiComponent()).setBorder(null);

        tID.setText("");
        tPeriode.setText("");
        tPeriode.setToolTipText("Contoh: 2026/2027");

        
        cSemester.setModel(new DefaultComboBoxModel<>(new String[]{"Ganjil", "Genap"}));
        cStatus.setModel(new DefaultComboBoxModel<>(new String[]{"Dipinjam", "Dikembalikan"}));

        jTextField1.setEditable(false);   // kolom Buku Terpilih hanya tampilan
        jTextField1.setText("");
    }

    void inisiasiPanel() {
        
        panelTabel.setInduk(this);
        panelSiswa.setInduk(this);
        panelBuku.setInduk(this);

        cardLayout = (CardLayout) panelUtama.getLayout();
        panelUtama.add(panelTabel, "daftarPinjam1");
        panelUtama.add(panelSiswa, "pilihSiswa");
        panelUtama.add(panelBuku, "cariBuku");
        
    }
    
        /**
     * Memeriksa semua siswa yang dipilih. Jika ada yang tidak aktif,
     * tampilkan pesan berisi nama siswa tersebut dan kembalikan false.
     */
    private boolean semuaSiswaAktif(List<String> daftarIdSiswa) {
        try {
            Connection conn = config.koneksi.getConnection();

            if (conn == null) {
                JOptionPane.showMessageDialog(this, "Koneksi database gagal!");
                return false;
            }

            List<String> namaTidakAktif = new ArrayList<>();

            for (String idSiswa : daftarIdSiswa) {
                if (!modelPeminjamanKolektif.cekSiswaAktif(conn, idSiswa)) {

                    String nama = idSiswa;
                    String sql = "SELECT nama_siswa FROM siswa WHERE id_siswa = ?";

                    try (PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setString(1, idSiswa);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (rs.next()) {
                                nama = rs.getString("nama_siswa");
                            }
                        }
                    }

                    namaTidakAktif.add(nama);
                }
            }

            if (!namaTidakAktif.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Siswa tidak aktif tidak diperbolehkan melakukan peminjaman:\n- "
                        + String.join("\n- ", namaTidakAktif));
                return false;
            }

            return true;

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Gagal memeriksa status siswa: " + e.getMessage());
            return false;
        }
    }

    
   private void loadKelas() {
        jComboBox5.removeAllItems();

        modelKelas model = new modelKelas();
        List<modelKelas> semuaKelas = model.tampilSemua();
        

        daftarKelas = new ArrayList<>();

        java.util.Set<String> kelasTampil =
                new java.util.LinkedHashSet<>();

        for (modelKelas data : semuaKelas) {

            String tingkat = data.getTingkat();
            String namaKelas = data.getNama_kelas();

            if (tingkat == null) {
                tingkat = "";
            }

            if (namaKelas == null) {
                namaKelas = "";
            }

            tingkat = tingkat.trim();
            namaKelas = namaKelas.trim();

            // Tingkat di depan nama kelas
            String label;

            if (tingkat.isEmpty()) {
                label = namaKelas;
            } else if (namaKelas.isEmpty()) {
                label = tingkat;
            } else {
                label = tingkat + " " + namaKelas;
            }

            // Abaikan data yang tidak memiliki tingkat maupun nama kelas
            if (label.isEmpty()) {
                continue;
            }

            // Tampilkan label hanya satu kali
            if (kelasTampil.add(label)) {
                jComboBox5.addItem(label);

                // Simpan objek kelas sesuai urutan ComboBox
                daftarKelas.add(data);
            }
        }
        
    }

    
    // dipanggil popUpDaftarPeminjaman1 saat baris tabel diklik
    public void isiForm(String id, String tglPinjam, String tglTempo,
        String periode, String semester, String status, String idSiswa) {

        tID.setText(id);

        try {
            tTanggalPinjam.setDate(
                    new SimpleDateFormat("yyyy-MM-dd").parse(tglPinjam));

            tTanggalTempo.setDate(
                    new SimpleDateFormat("yyyy-MM-dd").parse(tglTempo));

        } catch (ParseException e) {
            tTanggalPinjam.setDate(null);
            tTanggalTempo.setDate(null);
        }

        tPeriode.setText(periode);
        cSemester.setSelectedItem(semester);
        cStatus.setSelectedItem(status);

        idSiswaTerpilih = null;
        idPeminjamanSedangDiubah = id;
        // Muat buku lama
        modelDetailPeminjamanKolektif detail =
                new modelDetailPeminjamanKolektif();

        panelBuku.muatKeranjang(
                detail.tampilByPeminjaman(id));

        jTextField1.setText(panelBuku.getRingkasanBuku());
    }



    // dipanggil popUpCariBuku1 (panah kembali)
    public void kembaliDariBuku() {
        jTextField1.setText(panelBuku.getRingkasanBuku());
        cardLayout.show(panelUtama, "daftarPinjam1");
    }

    

    private boolean validasi() {
        if (tTanggalPinjam.getDate() == null || tTanggalTempo.getDate() == null) {
            JOptionPane.showMessageDialog(this, "Tanggal pinjam dan jatuh tempo wajib diisi!");
            return false;
        }
        if (tTanggalTempo.getDate().before(tTanggalPinjam.getDate())) {
            JOptionPane.showMessageDialog(this, "Jatuh tempo tidak boleh sebelum tanggal pinjam!");
            return false;
        }
        
        long lamaHari = java.time.temporal.ChronoUnit.DAYS.between(
        java.time.LocalDate.parse(formatTanggal(tTanggalPinjam.getDate())),
        java.time.LocalDate.parse(formatTanggal(tTanggalTempo.getDate())));
        if (lamaHari > pengaturan.getMaksHariKolektif()) {
            JOptionPane.showMessageDialog(this, "Maksimal peminjaman kolektif "
                    + pengaturan.getMaksHariKolektif() + " hari!");
            return false;
        }
        
        if (tPeriode.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Periode wajib diisi! Contoh: 2026/2027");
            return false;
        }
        return true;
    }

    
    private void bersihForm() {
        tID.setText("");
        idSiswaTerpilih = null;
        setTanggalOtomatis();
        tPeriode.setText("");
        cSemester.setSelectedIndex(0);
        cStatus.setSelectedIndex(0);
        panelTabel.bersihPilihan();
    }

    private String formatTanggal(java.util.Date tanggal) {
        return new SimpleDateFormat("yyyy-MM-dd").format(tanggal);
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
        jPanel4 = new javax.swing.JPanel();
        jLabel15 = new javax.swing.JLabel();
        tID = new javax.swing.JLabel();
        JPanel = new custom.PanelCustom();
        panelFormPeminjaman = new custom.PanelCustom();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        panelCustom9 = new custom.PanelCustom();
        jComboBox5 = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        panelCustom10 = new custom.PanelCustom();
        tPeriode = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        panelCustom13 = new custom.PanelCustom();
        cSemester = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();
        panelCustom11 = new custom.PanelCustom();
        tTanggalPinjam = new com.toedter.calendar.JDateChooser();
        jLabel7 = new javax.swing.JLabel();
        panelCustom14 = new custom.PanelCustom();
        tTanggalTempo = new com.toedter.calendar.JDateChooser();
        panelCustom15 = new custom.PanelCustom();
        cStatus = new javax.swing.JComboBox<>();
        jLabel9 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        bTambah = new custom.ButtonCustom();
        bUbah = new custom.ButtonCustom();
        bBatal = new custom.ButtonCustom();
        bHapus = new custom.ButtonCustom();
        panelCustom20 = new custom.PanelCustom();
        jTextField1 = new javax.swing.JTextField();
        panelCustom17 = new custom.PanelCustom();
        lCariKelas = new javax.swing.JLabel();
        panelCustom19 = new custom.PanelCustom();
        lBuku = new javax.swing.JLabel();
        panelCustom2 = new custom.PanelCustom();
        panelCustom12 = new custom.PanelCustom();
        panelCustom18 = new custom.PanelCustom();
        panelUtama = new custom.PanelCustom();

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
        jLabel15.setText("Peminjaman Kolektif");
        jLabel15.setPreferredSize(new java.awt.Dimension(157, 45));
        jPanel4.add(jLabel15, java.awt.BorderLayout.CENTER);

        jPanel1.add(jPanel4, java.awt.BorderLayout.PAGE_START);

        tID.setForeground(new java.awt.Color(221, 240, 251));
        tID.setText("jLabel8");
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

        panelFormPeminjaman.setBackground(new java.awt.Color(255, 255, 255));
        panelFormPeminjaman.setPreferredSize(new java.awt.Dimension(354, 597));
        panelFormPeminjaman.setRoundBottomLeft(30);
        panelFormPeminjaman.setRoundBottomRight(30);
        panelFormPeminjaman.setRoundTopLeft(30);
        panelFormPeminjaman.setRoundTopRight(30);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 17)); // NOI18N
        jLabel1.setText("Form Peminjaman");

        jLabel2.setText("Kelas");

        panelCustom9.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom9.setPreferredSize(new java.awt.Dimension(164, 42));
        panelCustom9.setRoundBottomLeft(20);
        panelCustom9.setRoundBottomRight(20);
        panelCustom9.setRoundTopLeft(20);
        panelCustom9.setRoundTopRight(20);
        panelCustom9.setStrokeColor(new java.awt.Color(204, 204, 204));
        panelCustom9.setStrokeWidth(1);

        jComboBox5.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 0));

        javax.swing.GroupLayout panelCustom9Layout = new javax.swing.GroupLayout(panelCustom9);
        panelCustom9.setLayout(panelCustom9Layout);
        panelCustom9Layout.setHorizontalGroup(
            panelCustom9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelCustom9Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jComboBox5, javax.swing.GroupLayout.PREFERRED_SIZE, 256, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        panelCustom9Layout.setVerticalGroup(
            panelCustom9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom9Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jComboBox5, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
                .addContainerGap())
        );

        jLabel3.setText("Periode");

        panelCustom10.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom10.setRoundBottomLeft(20);
        panelCustom10.setRoundBottomRight(20);
        panelCustom10.setRoundTopLeft(20);
        panelCustom10.setRoundTopRight(20);
        panelCustom10.setStrokeColor(new java.awt.Color(204, 204, 204));
        panelCustom10.setStrokeWidth(1);

        tPeriode.setText("  Contoh: 2026/2027");
        tPeriode.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 0));
        tPeriode.addActionListener(this::tPeriodeActionPerformed);

        javax.swing.GroupLayout panelCustom10Layout = new javax.swing.GroupLayout(panelCustom10);
        panelCustom10.setLayout(panelCustom10Layout);
        panelCustom10Layout.setHorizontalGroup(
            panelCustom10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom10Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(tPeriode)
                .addContainerGap())
        );
        panelCustom10Layout.setVerticalGroup(
            panelCustom10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom10Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(tPeriode, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
                .addContainerGap())
        );

        jLabel6.setText("Semester");

        panelCustom13.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom13.setRoundBottomLeft(20);
        panelCustom13.setRoundBottomRight(20);
        panelCustom13.setRoundTopLeft(20);
        panelCustom13.setRoundTopRight(20);
        panelCustom13.setStrokeColor(new java.awt.Color(204, 204, 204));
        panelCustom13.setStrokeWidth(1);

        cSemester.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cSemester.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 0));

        javax.swing.GroupLayout panelCustom13Layout = new javax.swing.GroupLayout(panelCustom13);
        panelCustom13.setLayout(panelCustom13Layout);
        panelCustom13Layout.setHorizontalGroup(
            panelCustom13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom13Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(cSemester, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        panelCustom13Layout.setVerticalGroup(
            panelCustom13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom13Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(cSemester, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
                .addContainerGap())
        );

        jLabel4.setText("Tanggal Pinjam");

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
                .addComponent(tTanggalPinjam, javax.swing.GroupLayout.DEFAULT_SIZE, 140, Short.MAX_VALUE)
                .addContainerGap())
        );
        panelCustom11Layout.setVerticalGroup(
            panelCustom11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom11Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(tTanggalPinjam, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
                .addContainerGap())
        );

        jLabel7.setText("Tanggal Jatuh Tempo");

        panelCustom14.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom14.setRoundBottomLeft(20);
        panelCustom14.setRoundBottomRight(20);
        panelCustom14.setRoundTopLeft(20);
        panelCustom14.setRoundTopRight(20);
        panelCustom14.setStrokeColor(new java.awt.Color(204, 204, 204));
        panelCustom14.setStrokeWidth(1);

        tTanggalTempo.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 0));

        javax.swing.GroupLayout panelCustom14Layout = new javax.swing.GroupLayout(panelCustom14);
        panelCustom14.setLayout(panelCustom14Layout);
        panelCustom14Layout.setHorizontalGroup(
            panelCustom14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelCustom14Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(tTanggalTempo, javax.swing.GroupLayout.DEFAULT_SIZE, 140, Short.MAX_VALUE)
                .addContainerGap())
        );
        panelCustom14Layout.setVerticalGroup(
            panelCustom14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom14Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(tTanggalTempo, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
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

        jLabel9.setText("Status");

        jLabel5.setText("Buku Terpilih");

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

        bBatal.setBackground(new java.awt.Color(226, 226, 226));
        bBatal.setForeground(new java.awt.Color(0, 0, 0));
        bBatal.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/icons8-close-25.png"))); // NOI18N
        bBatal.setText("Batal");
        bBatal.setFontGaya(custom.ButtonCustom.GayaFont.BOLD);
        bBatal.setStrokeColor(new java.awt.Color(226, 226, 226));
        bBatal.addActionListener(this::bBatalActionPerformed);

        bHapus.setBackground(new java.awt.Color(218, 40, 40));
        bHapus.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/Empty Trash.png"))); // NOI18N
        bHapus.setText("Hapus");
        bHapus.setFontGaya(custom.ButtonCustom.GayaFont.BOLD);
        bHapus.setMinimumSize(new java.awt.Dimension(152, 42));
        bHapus.setPreferredSize(new java.awt.Dimension(152, 42));
        bHapus.setStrokeColor(new java.awt.Color(218, 40, 40));
        bHapus.addActionListener(this::bHapusActionPerformed);

        panelCustom20.setBackground(new java.awt.Color(204, 255, 204));
        panelCustom20.setPreferredSize(new java.awt.Dimension(164, 42));
        panelCustom20.setRoundBottomLeft(20);
        panelCustom20.setRoundBottomRight(20);
        panelCustom20.setRoundTopLeft(20);
        panelCustom20.setRoundTopRight(20);
        panelCustom20.setStrokeColor(new java.awt.Color(151, 196, 89));
        panelCustom20.setStrokeWidth(2);

        jTextField1.setBackground(new java.awt.Color(204, 255, 204));
        jTextField1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 0));

        javax.swing.GroupLayout panelCustom20Layout = new javax.swing.GroupLayout(panelCustom20);
        panelCustom20.setLayout(panelCustom20Layout);
        panelCustom20Layout.setHorizontalGroup(
            panelCustom20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom20Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jTextField1)
                .addContainerGap())
        );
        panelCustom20Layout.setVerticalGroup(
            panelCustom20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom20Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jTextField1, javax.swing.GroupLayout.DEFAULT_SIZE, 37, Short.MAX_VALUE)
                .addContainerGap())
        );

        panelCustom17.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom17.setRoundBottomLeft(20);
        panelCustom17.setRoundBottomRight(20);
        panelCustom17.setRoundTopLeft(20);
        panelCustom17.setRoundTopRight(20);
        panelCustom17.setStrokeColor(new java.awt.Color(153, 153, 153));
        panelCustom17.setStrokeWidth(1);

        lCariKelas.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lCariKelas.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lCariKelas.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/Search (1).png"))); // NOI18N
        lCariKelas.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lCariKelasMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout panelCustom17Layout = new javax.swing.GroupLayout(panelCustom17);
        panelCustom17.setLayout(panelCustom17Layout);
        panelCustom17Layout.setHorizontalGroup(
            panelCustom17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom17Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lCariKelas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        panelCustom17Layout.setVerticalGroup(
            panelCustom17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lCariKelas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        panelCustom19.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom19.setRoundBottomLeft(20);
        panelCustom19.setRoundBottomRight(20);
        panelCustom19.setRoundTopLeft(20);
        panelCustom19.setRoundTopRight(20);
        panelCustom19.setStrokeColor(new java.awt.Color(153, 153, 153));
        panelCustom19.setStrokeWidth(1);

        lBuku.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lBuku.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/Shopping Basket.png"))); // NOI18N
        lBuku.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lBukuMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout panelCustom19Layout = new javax.swing.GroupLayout(panelCustom19);
        panelCustom19.setLayout(panelCustom19Layout);
        panelCustom19Layout.setHorizontalGroup(
            panelCustom19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom19Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lBuku)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelCustom19Layout.setVerticalGroup(
            panelCustom19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lBuku, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout panelFormPeminjamanLayout = new javax.swing.GroupLayout(panelFormPeminjaman);
        panelFormPeminjaman.setLayout(panelFormPeminjamanLayout);
        panelFormPeminjamanLayout.setHorizontalGroup(
            panelFormPeminjamanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelFormPeminjamanLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(panelFormPeminjamanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelFormPeminjamanLayout.createSequentialGroup()
                        .addGroup(panelFormPeminjamanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(panelCustom20, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 268, Short.MAX_VALUE)
                            .addComponent(panelCustom9, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 268, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(panelFormPeminjamanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(panelCustom17, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(panelCustom19, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addGroup(panelFormPeminjamanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(jLabel6)
                        .addComponent(jLabel1)
                        .addComponent(jLabel3)
                        .addGroup(panelFormPeminjamanLayout.createSequentialGroup()
                            .addGroup(panelFormPeminjamanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabel4)
                                .addComponent(panelCustom11, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addGroup(panelFormPeminjamanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(jLabel7)
                                .addComponent(panelCustom14, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addComponent(panelCustom13, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(panelCustom15, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel9)
                        .addGroup(panelFormPeminjamanLayout.createSequentialGroup()
                            .addGroup(panelFormPeminjamanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addComponent(bTambah, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(bUbah, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 152, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addGroup(panelFormPeminjamanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(bHapus, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(bBatal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                        .addComponent(panelCustom10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel2)
                        .addComponent(jLabel5)))
                .addGap(6, 14, Short.MAX_VALUE))
        );
        panelFormPeminjamanLayout.setVerticalGroup(
            panelFormPeminjamanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelFormPeminjamanLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelFormPeminjamanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(panelCustom17, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(panelCustom9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelFormPeminjamanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(panelCustom19, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(panelCustom20, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(panelCustom10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(panelCustom13, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelFormPeminjamanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(jLabel7))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelFormPeminjamanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(panelCustom11, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(panelCustom14, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel9)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelFormPeminjamanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(panelFormPeminjamanLayout.createSequentialGroup()
                        .addComponent(panelCustom15, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(bTambah, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(panelFormPeminjamanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(bUbah, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(bBatal, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(panelFormPeminjamanLayout.createSequentialGroup()
                        .addComponent(bHapus, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(48, 48, 48)))
                .addContainerGap(11, Short.MAX_VALUE))
        );

        JPanel.add(panelFormPeminjaman, java.awt.BorderLayout.LINE_START);

        panelCustom2.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom2.setRoundBottomLeft(30);
        panelCustom2.setRoundBottomRight(30);
        panelCustom2.setRoundTopLeft(30);
        panelCustom2.setRoundTopRight(30);
        panelCustom2.setLayout(new java.awt.BorderLayout());

        panelCustom12.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom12.setPreferredSize(new java.awt.Dimension(590, 20));
        panelCustom12.setRoundTopLeft(30);
        panelCustom12.setRoundTopRight(30);

        javax.swing.GroupLayout panelCustom12Layout = new javax.swing.GroupLayout(panelCustom12);
        panelCustom12.setLayout(panelCustom12Layout);
        panelCustom12Layout.setHorizontalGroup(
            panelCustom12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 590, Short.MAX_VALUE)
        );
        panelCustom12Layout.setVerticalGroup(
            panelCustom12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 20, Short.MAX_VALUE)
        );

        panelCustom2.add(panelCustom12, java.awt.BorderLayout.PAGE_START);

        panelCustom18.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom18.setPreferredSize(new java.awt.Dimension(590, 20));
        panelCustom18.setRoundBottomLeft(30);
        panelCustom18.setRoundBottomRight(30);

        javax.swing.GroupLayout panelCustom18Layout = new javax.swing.GroupLayout(panelCustom18);
        panelCustom18.setLayout(panelCustom18Layout);
        panelCustom18Layout.setHorizontalGroup(
            panelCustom18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 590, Short.MAX_VALUE)
        );
        panelCustom18Layout.setVerticalGroup(
            panelCustom18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 20, Short.MAX_VALUE)
        );

        panelCustom2.add(panelCustom18, java.awt.BorderLayout.PAGE_END);

        panelUtama.setLayout(new java.awt.CardLayout());
        panelCustom2.add(panelUtama, java.awt.BorderLayout.CENTER);

        JPanel.add(panelCustom2, java.awt.BorderLayout.CENTER);

        add(JPanel, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void tPeriodeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tPeriodeActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_tPeriodeActionPerformed

    private void bUbahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bUbahActionPerformed
        // TODO add your handling code here:
        if (!validasi()) {
        return;
        }

        String id = tID.getText().trim();

        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Pilih data peminjaman terlebih dahulu!");
            return;
        }

        // Ambil keranjang buku
        ArrayList<modelDetailPeminjamanKolektif> keranjang =
                panelBuku.getKeranjang();

        if (keranjang == null || keranjang.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Daftar buku tidak boleh kosong!");
            return;
        }

        // Ambil siswa yang dipilih
        ArrayList<String> siswaDipilih =
                panelSiswa.getIdSiswaTerpilih();

        if (siswaDipilih == null || siswaDipilih.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Pilih minimal satu siswa!");
            return;
        }

        int jumlahSiswa = siswaDipilih.size();

        // Ambil data siswa lama (dipindah ke atas agar siswa baru
        // bisa dicek statusnya sebelum ada data yang diubah)
        modelSiswaPeminjamanKolektif modelRelasi =
                new modelSiswaPeminjamanKolektif();

        List<modelSiswaPeminjamanKolektif> siswaLama =
                modelRelasi.tampilByPeminjaman(id);

        // Tentukan siswa yang baru ditambahkan
        List<String> siswaBaru = new ArrayList<>();

        for (String idSiswa : siswaDipilih) {
            boolean sudahAda = false;

            for (modelSiswaPeminjamanKolektif lama : siswaLama) {
                if (lama.getIdSiswa().equals(idSiswa)) {
                    sudahAda = true;
                    break;
                }
            }

            if (!sudahAda) {
                siswaBaru.add(idSiswa);
            }
        }

        // Siswa yang baru ditambahkan harus aktif
        if (!siswaBaru.isEmpty() && !semuaSiswaAktif(siswaBaru)) {
            return;
        }

        // Ambil detail buku lama
        modelDetailPeminjamanKolektif modelDetail =
                new modelDetailPeminjamanKolektif();

        List<modelDetailPeminjamanKolektif> detailLama =
                modelDetail.tampilByPeminjaman(id);

        // Validasi buku yang sudah dikembalikan
        for (modelDetailPeminjamanKolektif lama : detailLama) {

            boolean ditemukan = false;

            for (modelDetailPeminjamanKolektif baru : keranjang) {

                if (lama.getIdDetail().equals(baru.getIdDetail())) {

                    ditemukan = true;

                    if ("Sudah Kembali".equalsIgnoreCase(
                            lama.getStatusKembali())
                            && (!lama.getKodeBuku().equals(
                                    baru.getKodeBuku())
                            || lama.getJumlah() != baru.getJumlah())) {

                        JOptionPane.showMessageDialog(this,
                                "Buku yang sudah dikembalikan "
                                + "tidak boleh diubah!");
                        return;
                    }

                    break;
                }
            }

            if (!ditemukan
                    && "Sudah Kembali".equalsIgnoreCase(
                            lama.getStatusKembali())) {

                JOptionPane.showMessageDialog(this,
                        "Buku yang sudah dikembalikan "
                        + "tidak boleh dihapus!");
                return;
            }
        }

        // Validasi siswa yang sudah mengembalikan buku
        for (modelSiswaPeminjamanKolektif lama : siswaLama) {

            boolean masihDipilih =
                    siswaDipilih.contains(lama.getIdSiswa());

            if (!masihDipilih
                    && "Sudah Kembali".equalsIgnoreCase(
                            lama.getStatusKembali())) {

                JOptionPane.showMessageDialog(this,
                        "Siswa yang sudah menyelesaikan "
                        + "pengembalian tidak boleh dihapus!");
                return;
            }
        }

        // Atur jumlah buku mengikuti jumlah siswa
        for (modelDetailPeminjamanKolektif buku : keranjang) {
            buku.setJumlah(jumlahSiswa);
        }

        // Ubah atau hapus detail buku lama
        for (modelDetailPeminjamanKolektif lama : detailLama) {

            modelDetailPeminjamanKolektif ditemukan = null;

            for (modelDetailPeminjamanKolektif baru : keranjang) {

                if (lama.getIdDetail().equals(baru.getIdDetail())) {
                    ditemukan = baru;
                    break;
                }
            }

            if (ditemukan == null) {

                if (!lama.hapus()) {
                    JOptionPane.showMessageDialog(this,
                            "Gagal menghapus detail buku!");
                    return;
                }

            } else if (!"Sudah Kembali".equalsIgnoreCase(
                    lama.getStatusKembali())) {

                ditemukan.setIdPeminjaman(id);
                ditemukan.setStatusKembali(lama.getStatusKembali());

                if (!ditemukan.ubah()) {
                    JOptionPane.showMessageDialog(this,
                            "Gagal mengubah detail buku!");
                    return;
                }
            }
        }

        // Tambahkan buku baru
        for (modelDetailPeminjamanKolektif baru : keranjang) {

            if (baru.getIdDetail() == null
                    || baru.getIdDetail().trim().isEmpty()) {

                baru.setIdDetail();
                baru.setIdPeminjaman(id);
                baru.setJumlah(jumlahSiswa);
                baru.setStatusKembali(statusKembaliAwal);

                if (!baru.tambah()) {
                    JOptionPane.showMessageDialog(this,
                            "Gagal menambahkan buku baru!");
                    return;
                }
            }
        }

        // Hapus siswa yang tidak dipilih lagi
        for (modelSiswaPeminjamanKolektif lama : siswaLama) {

            if (!siswaDipilih.contains(lama.getIdSiswa())) {

                if (!lama.hapus()) {
                    JOptionPane.showMessageDialog(this,
                            "Gagal menghapus siswa dari peminjaman!");
                    return;
                }
            }
        }

        // Tambahkan siswa baru (sudah dicek aktif di atas)
        for (String idSiswa : siswaBaru) {

            modelSiswaPeminjamanKolektif baru =
                    new modelSiswaPeminjamanKolektif(
                            null,
                            id,
                            idSiswa,
                            statusKembaliAwal
                    );

            if (!baru.tambah()) {
                JOptionPane.showMessageDialog(this,
                        "Gagal menambahkan siswa baru!");
                return;
            }
        }

        // Ubah data utama peminjaman
        modelPeminjamanKolektif pinjam =
                new modelPeminjamanKolektif(
                        id,
                        formatTanggal(tTanggalPinjam.getDate()),
                        formatTanggal(tTanggalTempo.getDate()),
                        tPeriode.getText().trim(),
                        cSemester.getSelectedItem().toString(),
                        cStatus.getSelectedItem().toString(),
                        null,
                        idUser
                );

        if (pinjam.ubah()) {

            JOptionPane.showMessageDialog(this,
                    "Data peminjaman berhasil diubah!");

            panelBuku.kosongkan();
            panelSiswa.kosongkan();

            jTextField1.setText("");
            idPeminjamanSedangDiubah = null;

            bersihForm();
            refreshMain();

        } else {

            JOptionPane.showMessageDialog(this,
                    "Gagal mengubah data peminjaman!");
        }
    }//GEN-LAST:event_bUbahActionPerformed

    private void lCariKelasMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lCariKelasMouseClicked
        // TODO add your handling code here:
        int index = jComboBox5.getSelectedIndex();
        
        if (index < 0) {
            JOptionPane.showMessageDialog(this, "Pilih kelas dulu!");
            return;
        }

        modelKelas kelas = daftarKelas.get(index);
        

        String tingkat = kelas.getTingkat() == null
                ? "" : kelas.getTingkat().trim();

        String namaKelas = kelas.getNama_kelas() == null
                ? "" : kelas.getNama_kelas().trim();

        String labelKelas = (tingkat + " " + namaKelas).trim();

        if (idPeminjamanSedangDiubah == null) {
        // Mode tambah: tampilkan siswa dari kelas yang dipilih
        panelSiswa.muatSiswa(kelas.getId_kelas(), labelKelas);
        } else {
            // Mode ubah: tampilkan siswa kelas terpilih dan centang
            // siswa yang sudah terdaftar pada peminjaman tersebut
            panelSiswa.muatSiswaByPeminjaman(
                    idPeminjamanSedangDiubah,
                    kelas.getId_kelas(),
                    labelKelas
            );
        }

        cardLayout.show(panelUtama, "pilihSiswa");
    }//GEN-LAST:event_lCariKelasMouseClicked

    private void lBukuMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lBukuMouseClicked
        // TODO add your handling code here:
        cardLayout.show(panelUtama, "cariBuku");
        
    }//GEN-LAST:event_lBukuMouseClicked

    private void bTambahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bTambahActionPerformed
        // TODO add your handling code here:
        // Validasi form
           if (!validasi()) {
            return;
        }

        // Ambil siswa dan buku yang dipilih
        ArrayList<String> daftarSiswa = panelSiswa.getIdSiswaTerpilih();
        ArrayList<modelDetailPeminjamanKolektif> keranjang = panelBuku.getKeranjang();

        if (daftarSiswa == null || daftarSiswa.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih minimal satu siswa!");
            return;
        }

        if (keranjang == null || keranjang.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih minimal satu buku!");
            return;
        }

        // Periksa status semua siswa SEBELUM menyimpan apa pun
        if (!semuaSiswaAktif(daftarSiswa)) {
            return;
        }

        // Buat ID peminjaman
        String idPinjam = UUID.randomUUID().toString();
        int jumlahSiswa = daftarSiswa.size();

        // Simpan data utama peminjaman
        modelPeminjamanKolektif pinjam = new modelPeminjamanKolektif(
                idPinjam,
                formatTanggal(tTanggalPinjam.getDate()),
                formatTanggal(tTanggalTempo.getDate()),
                tPeriode.getText().trim(),
                cSemester.getSelectedItem().toString(),
                cStatus.getSelectedItem().toString(),
                null,
                idUser
        );

        if (!pinjam.tambah()) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan data peminjaman!");
            return;
        }

        // Simpan data siswa
        for (String idSiswa : daftarSiswa) {
            modelSiswaPeminjamanKolektif siswa = new modelSiswaPeminjamanKolektif(
                    null,
                    idPinjam,
                    idSiswa,
                    statusKembaliAwal
            );

            if (!siswa.tambah()) {
                JOptionPane.showMessageDialog(this,
                        "Gagal menyimpan data siswa: " + idSiswa);
                return;
            }
        }

        // Simpan detail buku
        for (modelDetailPeminjamanKolektif detail : keranjang) {
            detail.setIdDetail();
            detail.setIdPeminjaman(idPinjam);
            detail.setJumlah(jumlahSiswa);
            detail.setStatusKembali(statusKembaliAwal);

            if (!detail.tambah()) {
                JOptionPane.showMessageDialog(this, "Gagal menyimpan detail buku!");
                return;
            }
        }

        JOptionPane.showMessageDialog(this,
                "Peminjaman berhasil disimpan untuk " + jumlahSiswa + " siswa.");

        // Bersihkan form
        panelBuku.kosongkan();
        panelBuku.muatUlang();
        panelSiswa.kosongkan();

        jTextField1.setText("");
        idPeminjamanSedangDiubah = null;

        bersihForm();
        refreshMain();

    }//GEN-LAST:event_bTambahActionPerformed

    private void bHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bHapusActionPerformed
        // TODO add your handling code here:
          String id = tID.getText().trim();

        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Pilih data peminjaman yang akan dihapus!");
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin menghapus peminjaman beserta "
                + "semua siswa dan detail bukunya?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        // Hapus detail buku
        modelDetailPeminjamanKolektif detail =
                new modelDetailPeminjamanKolektif();

        if (!detail.hapusByPeminjaman(id)) {
            JOptionPane.showMessageDialog(this,
                    "Detail peminjaman gagal dihapus!");
            return;
        }

        // Hapus relasi siswa
        modelSiswaPeminjamanKolektif relasi =
                new modelSiswaPeminjamanKolektif();

        List<modelSiswaPeminjamanKolektif> daftarSiswa =
                relasi.tampilByPeminjaman(id);

        for (modelSiswaPeminjamanKolektif siswa : daftarSiswa) {

            if (!siswa.hapus()) {
                JOptionPane.showMessageDialog(this,
                        "Gagal menghapus data siswa dari peminjaman!");
                return;
            }
        }

        // Hapus data utama peminjaman
        modelPeminjamanKolektif pinjam =
                new modelPeminjamanKolektif();

        pinjam.setIdPeminjaman(id);

        if (pinjam.hapus()) {

            JOptionPane.showMessageDialog(this,
                    "Data peminjaman berhasil dihapus!");

            panelBuku.kosongkan();
            panelSiswa.kosongkan();

            jTextField1.setText("");
            idPeminjamanSedangDiubah = null;

            bersihForm();
            refreshMain();

        } else {

            JOptionPane.showMessageDialog(this,
                    "Data peminjaman gagal dihapus!");
        }
    }//GEN-LAST:event_bHapusActionPerformed

    private void bBatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bBatalActionPerformed
        // TODO add your handling code here:
        bersihForm();
        panelBuku.kosongkan();
        panelSiswa.kosongkan();
        jTextField1.setText("");
    }//GEN-LAST:event_bBatalActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private custom.PanelCustom JPanel;
    private custom.ButtonCustom bBatal;
    private custom.ButtonCustom bHapus;
    private custom.ButtonCustom bTambah;
    private custom.ButtonCustom bUbah;
    private javax.swing.JComboBox<String> cSemester;
    private javax.swing.JComboBox<String> cStatus;
    private javax.swing.JComboBox<String> jComboBox5;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JLabel lBuku;
    private javax.swing.JLabel lCariKelas;
    private custom.PanelCustom panelCustom10;
    private custom.PanelCustom panelCustom11;
    private custom.PanelCustom panelCustom12;
    private custom.PanelCustom panelCustom13;
    private custom.PanelCustom panelCustom14;
    private custom.PanelCustom panelCustom15;
    private custom.PanelCustom panelCustom17;
    private custom.PanelCustom panelCustom18;
    private custom.PanelCustom panelCustom19;
    private custom.PanelCustom panelCustom2;
    private custom.PanelCustom panelCustom20;
    private custom.PanelCustom panelCustom9;
    private custom.PanelCustom panelFormPeminjaman;
    private custom.PanelCustom panelUtama;
    private javax.swing.JLabel tID;
    private javax.swing.JTextField tPeriode;
    private com.toedter.calendar.JDateChooser tTanggalPinjam;
    private com.toedter.calendar.JDateChooser tTanggalTempo;
    // End of variables declaration//GEN-END:variables
}
