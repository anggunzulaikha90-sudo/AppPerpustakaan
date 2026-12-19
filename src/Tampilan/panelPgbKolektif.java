package Tampilan;

import java.awt.CardLayout;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import model.modelDetailPeminjamanKolektif;
import model.modelKelas;
import model.modelPeminjamanKolektif;
import model.modelPengembalianKolektif;
import model.modelSiswa;
import model.modelSiswaPeminjamanKolektif;
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */

/**
 *
 * @author ANGGUN Z
 */
public class panelPgbKolektif extends javax.swing.JPanel 
       implements panelRefreshable {

    private  CardLayout cardLayout;
        
    private popUpDaftarPengembalianKlf panelTabel = new popUpDaftarPengembalianKlf();
    private popUpDaftarSiswa1Pgb panelSiswa = new popUpDaftarSiswa1Pgb();
    private modelKelas kelasTerpilih = null;      // kelas yang dipilih lewat ikon cari
    private String idPeminjamanTerpilih = null;   // dari baris tabel (untuk Ubah / Hapus)
    private String tglJatuhTempo = null;          // yyyy-MM-dd, dasar hitung status otomatis
    private String idUser;
    
    private popUpCariIDPeminjamanKolektif panelCari = new popUpCariIDPeminjamanKolektif();

    /**
     * Creates new form dashboard
     */
    public panelPgbKolektif() {
        initComponents();
        idUser = getIdUserLogin();

        if (idUser == null) {
            return;
        }

        inisiasiPanel();
        cardLayout.show(panelUtama, "daftarKembaliKlf");
        tTanggalKembali.setBorder(null);
        ((JTextField) tTanggalKembali.getDateEditor().getUiComponent()).setBorder(null);
        siapkanForm();
        idUser = getIdUserLogin();
    }
    /**
    * Mengambil ID user dari Session. Jika kosong, tampilkan pesan
    * "Sesi login tidak ditemukan" dan kembalikan null.
    */
    private String getIdUserLogin() {
        String id = model.Session.idUser;

        if (id == null || id.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Sesi login tidak ditemukan. Silakan login kembali.");
            return null;
        }

        return id;
    }
    /**
    * Setter ID peminjaman yang sedang dipilih. Dipanggil dari panel popup
    * (misalnya popUpCariIDPeminjamanKolektif).
    */
    public void setIdPeminjamanTerpilih(String idPeminjaman) {
        this.idPeminjamanTerpilih = idPeminjaman;
    }
    
    
    private String idKelasTerpilih = null;
    
    
    /**
    * Implementasi panelRefreshable. Memuat ulang tabel daftar pengembalian
    * saat tombol Refresh di frame utama ditekan.
    */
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

        // kartu hanya tampilan, tidak diketik
        lNamaKelas.setEditable(false);
        lJumlahSiswa.setEditable(false);
        lPeriode.setEditable(false);
        lJatuhTempo.setEditable(false);
        jTextField3.setEditable(false);

        
        cStatus.setModel(new DefaultComboBoxModel<>(new String[]{"Tepat Waktu", "Terlambat"}));
        cStatus.setEnabled(false);   // status dihitung otomatis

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
     

    

    
    void inisiasiPanel() {

        cardLayout = (CardLayout) panelUtama.getLayout();

        panelTabel.setInduk(this);
        panelSiswa.setInduk(this);
        panelCari.setInduk(this);

        panelUtama.add(panelTabel, "daftarKembaliKlf");
        panelUtama.add(panelCari, "cariIdPeminjaman");
        panelUtama.add(panelSiswa, "daftarSiswaPgb");

        cardLayout.show(panelUtama, "daftarKembaliKlf");
    }
    
    public void pilihPeminjaman(String idPeminjaman) {

        modelPeminjamanKolektif aktif =
                new modelPeminjamanKolektif()
                        .ambilBerdasarkanId(idPeminjaman);

        if (aktif == null) {
            JOptionPane.showMessageDialog(this,
                    "Data peminjaman tidak ditemukan!");
            return;
        }

        List<modelSiswaPeminjamanKolektif> daftarSiswa =
                new modelSiswaPeminjamanKolektif()
                        .tampilByPeminjaman(idPeminjaman);

        if (daftarSiswa.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Data siswa peminjaman tidak ditemukan!");
            return;
        }

        modelSiswa siswa = new modelSiswa()
                .ambilById(daftarSiswa.get(0).getIdSiswa());

        if (siswa == null || siswa.getIdKelas() == null) {
            JOptionPane.showMessageDialog(this,
                    "Data kelas siswa tidak ditemukan!");
            return;
        }

        modelKelas kelas = new modelKelas()
                .ambilBerdasarkanId(siswa.getIdKelas());

        if (kelas == null) {
            JOptionPane.showMessageDialog(this,
                    "Data kelas tidak ditemukan!");
            return;
        }

        // Isi informasi kelas
        pilihKelas(kelas);

        idPeminjamanTerpilih = idPeminjaman;

        // Tampilkan tingkat dan nama kelas, contoh: 2A
        String namaKelas = kelas.getTingkat()
                + kelas.getNama_kelas();

        lNamaKelas.setText(namaKelas);
        jLabel18.setText(inisial(namaKelas));

        // Jumlah siswa berdasarkan peminjaman terpilih
        lJumlahSiswa.setText(String.valueOf(daftarSiswa.size()));

        // Tampilkan periode dan semester secara terpisah
        lPeriode.setText(aktif.getPeriode());
        lPeriode1.setText(aktif.getSemester());

        // Tampilkan jatuh tempo
        tglJatuhTempo = aktif.getTglJatuhTempo();

        lJatuhTempo.setText(
                "Jatuh tempo " + formatTampil(tglJatuhTempo)
        );

        // Ambil buku berdasarkan ID peminjaman terpilih
        List<String> buku =
                new modelDetailPeminjamanKolektif()
                        .ringkasanByPeminjaman(idPeminjaman);

        StringBuilder teksBuku = new StringBuilder();

        for (String data : buku) {
            if (teksBuku.length() > 0) {
                teksBuku.append(", ");
            }
            teksBuku.append(data);
        }

        jTextField3.setText(teksBuku.toString());

        // Perbarui status
        perbaruiStatus();

        // Tampilkan daftar siswa
        panelSiswa.tampilkanDaftarSiswa(
                daftarSiswa,
                namaKelas
        );

        cardLayout.show(panelUtama, "daftarSiswaPgb");
    }
   

    // tanggal kembali = hari ini
    private void setTanggalOtomatis() {
        tTanggalKembali.setDate(java.sql.Date.valueOf(java.time.LocalDate.now()));
    }

    private void kosongkanKartu() {
        lNamaKelas.setText("Nama Kelas");
        jLabel18.setText("NK");
        lJumlahSiswa.setText("0");          
        jTextField3.setText("");
        lPeriode.setText("-");
        lJatuhTempo.setText("Jatuh tempo -");
    }

    

    // dipanggil popUpDaftarPengembalianKlf saat baris tabel diklik
    public void isiForm(String id, String tglKembali, String status, String idPeminjaman) {
        tID.setText(id);
        idPeminjamanTerpilih = idPeminjaman;
        tglJatuhTempo = new modelPeminjamanKolektif().ambilJatuhTempo(idPeminjaman);
        try {
            tTanggalKembali.setDate(new SimpleDateFormat("yyyy-MM-dd").parse(tglKembali));
        } catch (ParseException e) {
            tTanggalKembali.setDate(null);
        }
        cStatus.setSelectedItem(status);
    }

    // dipanggil popUpDaftarSiswa1Pgb (panah kembali)
    public void kembaliKeTabel() {
        cardLayout.show(panelUtama, "daftarKembaliKlf");
    }

   

    // isi kartu Kelas, Buku, dan Periode dari kelas yang dipilih
   
    private void pilihKelas(modelKelas kelas) {
        kelasTerpilih = kelas;
        idKelasTerpilih = kelas.getId_kelas();
        lNamaKelas.setText(kelas.getNama_kelas());
        jLabel18.setText(inisial(kelas.getNama_kelas()));

        List<modelSiswa> siswa =
                new modelSiswa().tampilMasihDipinjam(kelas.getId_kelas());

        lJumlahSiswa.setText(String.valueOf(siswa.size()));

        List<String> buku =
                new modelDetailPeminjamanKolektif()
                        .ringkasanBelumKembali(kelas.getId_kelas());

        String teksBuku = "";
        for (int i = 0; i < buku.size(); i++) {
            if (i > 0) teksBuku += ", ";
            teksBuku += buku.get(i);
        }
        jTextField3.setText(teksBuku);

        // Ambil peminjaman aktif untuk kelas yang dipilih
        modelPeminjamanKolektif aktif =
                new modelPeminjamanKolektif()
                        .ambilAktifPerKelas(kelas.getId_kelas());
        System.out.println("ID KELAS: " + kelas.getId_kelas());
        System.out.println("DATA AKTIF: " + aktif);

        if (aktif != null) {
            System.out.println("ID PEMINJAMAN: " + aktif.getIdPeminjaman());
        } else {
            System.out.println("PEMINJAMAN AKTIF TIDAK DITEMUKAN");
        }

        // Reset ID sebelum mengisi data baru
        idPeminjamanTerpilih = null;
        tglJatuhTempo = null;

        if (aktif != null) {
            // INI BAGIAN PERBAIKAN UTAMA
            idPeminjamanTerpilih = aktif.getIdPeminjaman();

            lPeriode.setText(
                    aktif.getPeriode() + " " + aktif.getSemester()
            );

            lJatuhTempo.setText(
                    "Jatuh tempo " + formatTampil(aktif.getTglJatuhTempo())
            );

            tglJatuhTempo = aktif.getTglJatuhTempo();
        }

        perbaruiStatus();
    }

   
   public void setKelasTerpilih(modelKelas kelas) {
        if (kelas == null) {
            return;
        }

        this.kelasTerpilih = kelas;

        pilihKelas(kelas);

        System.out.println("KELAS DIPILIH: "
                + kelasTerpilih.getNama_kelas());

        System.out.println("ID KELAS: "
                + kelasTerpilih.getId_kelas());
    }
    // dua huruf pertama nama kelas untuk avatar
    private String inisial(String nama) {
        String bersih = nama.trim();
        if (bersih.isEmpty()) {
            return "NK";
        }
        return bersih.substring(0, Math.min(2, bersih.length())).toUpperCase();
    }

    // status otomatis = tanggal kembali (hari ini) dibanding jatuh tempo
    // selisih 0 atau kurang -> Tepat Waktu, lebih dari 0 -> Terlambat
    private void perbaruiStatus() {
        if (tglJatuhTempo == null || tTanggalKembali.getDate() == null) {
            return;
        }
        String hasil = new modelPengembalianKolektif()
                .hitungStatus(tglJatuhTempo, formatTanggal(tTanggalKembali.getDate()));
        cStatus.setSelectedItem(hasil);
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
        kelasTerpilih = null;
        kosongkanKartu();
        setTanggalOtomatis();
        cStatus.setSelectedIndex(0);
        panelTabel.bersihPilihan();
        panelSiswa.kosongkan();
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
        panelCustom1 = new custom.PanelCustom();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        panelCustom9 = new custom.PanelCustom();
        panelCustom17 = new custom.PanelCustom();
        jLabel18 = new javax.swing.JLabel();
        lNamaKelas = new javax.swing.JTextField();
        lJumlahSiswa = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        panelCustom18 = new custom.PanelCustom();
        jTextField3 = new javax.swing.JTextField();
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
        panelCustom20 = new custom.PanelCustom();
        lCari = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        panelCustom12 = new custom.PanelCustom();
        panelCustom22 = new custom.PanelCustom();
        jLabel20 = new javax.swing.JLabel();
        lPeriode = new javax.swing.JTextField();
        lJatuhTempo = new javax.swing.JTextField();
        lPeriode1 = new javax.swing.JTextField();
        panelCustom21 = new custom.PanelCustom();
        panelCustom2 = new custom.PanelCustom();
        panelCustom10 = new custom.PanelCustom();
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
        jLabel15.setText("Pengembalian Kolektif");
        jLabel15.setPreferredSize(new java.awt.Dimension(157, 45));
        jPanel4.add(jLabel15, java.awt.BorderLayout.CENTER);

        jPanel1.add(jPanel4, java.awt.BorderLayout.PAGE_START);

        tID.setForeground(new java.awt.Color(221, 240, 251));
        tID.setText("jLabel7");
        jPanel1.add(tID, java.awt.BorderLayout.LINE_END);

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

        jLabel2.setText("Kelas ");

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

        jLabel18.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel18.setForeground(new java.awt.Color(39, 80, 10));
        jLabel18.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel18.setText("NK");

        javax.swing.GroupLayout panelCustom17Layout = new javax.swing.GroupLayout(panelCustom17);
        panelCustom17.setLayout(panelCustom17Layout);
        panelCustom17Layout.setHorizontalGroup(
            panelCustom17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom17Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel18, javax.swing.GroupLayout.DEFAULT_SIZE, 22, Short.MAX_VALUE)
                .addContainerGap())
        );
        panelCustom17Layout.setVerticalGroup(
            panelCustom17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom17Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel18, javax.swing.GroupLayout.DEFAULT_SIZE, 25, Short.MAX_VALUE)
                .addContainerGap())
        );

        lNamaKelas.setBackground(new java.awt.Color(204, 255, 204));
        lNamaKelas.setText("Nama Kelas");
        lNamaKelas.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 0));
        lNamaKelas.addActionListener(this::lNamaKelasActionPerformed);

        lJumlahSiswa.setBackground(new java.awt.Color(204, 255, 204));
        lJumlahSiswa.setText("34");
        lJumlahSiswa.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 0));
        lJumlahSiswa.addActionListener(this::lJumlahSiswaActionPerformed);

        jLabel6.setText("siswa");

        jLabel7.setText("Kelas");

        javax.swing.GroupLayout panelCustom9Layout = new javax.swing.GroupLayout(panelCustom9);
        panelCustom9.setLayout(panelCustom9Layout);
        panelCustom9Layout.setHorizontalGroup(
            panelCustom9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom9Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(panelCustom17, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(panelCustom9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelCustom9Layout.createSequentialGroup()
                        .addComponent(lJumlahSiswa, javax.swing.GroupLayout.PREFERRED_SIZE, 15, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel6))
                    .addGroup(panelCustom9Layout.createSequentialGroup()
                        .addComponent(jLabel7)
                        .addGap(8, 8, 8)
                        .addComponent(lNamaKelas, javax.swing.GroupLayout.PREFERRED_SIZE, 142, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(24, Short.MAX_VALUE))
        );
        panelCustom9Layout.setVerticalGroup(
            panelCustom9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom9Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelCustom9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(panelCustom9Layout.createSequentialGroup()
                        .addGroup(panelCustom9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lNamaKelas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel7))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(panelCustom9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lJumlahSiswa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel6)))
                    .addComponent(panelCustom17, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(10, Short.MAX_VALUE))
        );

        jLabel19.setText("Buku Kembali ");

        panelCustom18.setBackground(new java.awt.Color(204, 255, 204));
        panelCustom18.setPreferredSize(new java.awt.Dimension(164, 42));
        panelCustom18.setRoundBottomLeft(20);
        panelCustom18.setRoundBottomRight(20);
        panelCustom18.setRoundTopLeft(20);
        panelCustom18.setRoundTopRight(20);
        panelCustom18.setStrokeColor(new java.awt.Color(151, 196, 89));
        panelCustom18.setStrokeWidth(2);

        jTextField3.setBackground(new java.awt.Color(204, 255, 204));
        jTextField3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 0));
        jTextField3.addActionListener(this::jTextField3ActionPerformed);

        javax.swing.GroupLayout panelCustom18Layout = new javax.swing.GroupLayout(panelCustom18);
        panelCustom18.setLayout(panelCustom18Layout);
        panelCustom18Layout.setHorizontalGroup(
            panelCustom18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 316, Short.MAX_VALUE)
            .addGroup(panelCustom18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(panelCustom18Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jTextField3, javax.swing.GroupLayout.DEFAULT_SIZE, 304, Short.MAX_VALUE)
                    .addContainerGap()))
        );
        panelCustom18Layout.setVerticalGroup(
            panelCustom18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 44, Short.MAX_VALUE)
            .addGroup(panelCustom18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(panelCustom18Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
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

        tTanggalKembali.setBackground(new java.awt.Color(255, 255, 255));
        tTanggalKembali.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));

        javax.swing.GroupLayout panelCustom11Layout = new javax.swing.GroupLayout(panelCustom11);
        panelCustom11.setLayout(panelCustom11Layout);
        panelCustom11Layout.setHorizontalGroup(
            panelCustom11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelCustom11Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(tTanggalKembali, javax.swing.GroupLayout.DEFAULT_SIZE, 304, Short.MAX_VALUE)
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
            .addComponent(lCari, javax.swing.GroupLayout.DEFAULT_SIZE, 42, Short.MAX_VALUE)
        );

        jLabel3.setText("Periode & Jatuh Tempo ");

        panelCustom12.setBackground(new java.awt.Color(204, 255, 204));
        panelCustom12.setPreferredSize(new java.awt.Dimension(164, 42));
        panelCustom12.setRoundBottomLeft(20);
        panelCustom12.setRoundBottomRight(20);
        panelCustom12.setRoundTopLeft(20);
        panelCustom12.setRoundTopRight(20);
        panelCustom12.setStrokeColor(new java.awt.Color(151, 196, 89));
        panelCustom12.setStrokeWidth(2);

        panelCustom22.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom22.setRoundBottomLeft(50);
        panelCustom22.setRoundBottomRight(50);
        panelCustom22.setRoundTopLeft(50);
        panelCustom22.setRoundTopRight(50);

        jLabel20.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel20.setForeground(new java.awt.Color(39, 80, 10));
        jLabel20.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel20.setText("P");

        javax.swing.GroupLayout panelCustom22Layout = new javax.swing.GroupLayout(panelCustom22);
        panelCustom22.setLayout(panelCustom22Layout);
        panelCustom22Layout.setHorizontalGroup(
            panelCustom22Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom22Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel20, javax.swing.GroupLayout.DEFAULT_SIZE, 22, Short.MAX_VALUE)
                .addContainerGap())
        );
        panelCustom22Layout.setVerticalGroup(
            panelCustom22Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom22Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel20, javax.swing.GroupLayout.DEFAULT_SIZE, 25, Short.MAX_VALUE)
                .addContainerGap())
        );

        lPeriode.setBackground(new java.awt.Color(204, 255, 204));
        lPeriode.setText("2026/2027 ");
        lPeriode.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 0));
        lPeriode.addActionListener(this::lPeriodeActionPerformed);

        lJatuhTempo.setBackground(new java.awt.Color(204, 255, 204));
        lJatuhTempo.setText("Jatuh tempo 20-12-2026");
        lJatuhTempo.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 0));
        lJatuhTempo.addActionListener(this::lJatuhTempoActionPerformed);

        lPeriode1.setBackground(new java.awt.Color(204, 255, 204));
        lPeriode1.setText("Ganjil");
        lPeriode1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 0));
        lPeriode1.addActionListener(this::lPeriode1ActionPerformed);

        javax.swing.GroupLayout panelCustom12Layout = new javax.swing.GroupLayout(panelCustom12);
        panelCustom12.setLayout(panelCustom12Layout);
        panelCustom12Layout.setHorizontalGroup(
            panelCustom12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom12Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(panelCustom22, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(panelCustom12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelCustom12Layout.createSequentialGroup()
                        .addComponent(lPeriode, javax.swing.GroupLayout.PREFERRED_SIZE, 73, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lPeriode1, javax.swing.GroupLayout.PREFERRED_SIZE, 73, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(lJatuhTempo, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(65, Short.MAX_VALUE))
        );
        panelCustom12Layout.setVerticalGroup(
            panelCustom12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom12Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelCustom12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(panelCustom12Layout.createSequentialGroup()
                        .addGroup(panelCustom12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lPeriode, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lPeriode1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lJatuhTempo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(panelCustom22, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(10, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout panelCustom1Layout = new javax.swing.GroupLayout(panelCustom1);
        panelCustom1.setLayout(panelCustom1Layout);
        panelCustom1Layout.setHorizontalGroup(
            panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom1Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel3)
                    .addComponent(panelCustom12, javax.swing.GroupLayout.PREFERRED_SIZE, 316, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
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
                        .addComponent(panelCustom11, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(jLabel19)
                        .addComponent(panelCustom18, javax.swing.GroupLayout.DEFAULT_SIZE, 316, Short.MAX_VALUE))
                    .addComponent(jLabel1)
                    .addGroup(panelCustom1Layout.createSequentialGroup()
                        .addGroup(panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel2)
                            .addComponent(panelCustom9, javax.swing.GroupLayout.PREFERRED_SIZE, 265, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(panelCustom20, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel5)))
                .addContainerGap(12, Short.MAX_VALUE))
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
                        .addGroup(panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(panelCustom1Layout.createSequentialGroup()
                                .addGap(34, 34, 34)
                                .addComponent(panelCustom20, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(panelCustom1Layout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel2)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(panelCustom9, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel19)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(panelCustom18, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(panelCustom12, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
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
                    .addComponent(bUbah, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(29, Short.MAX_VALUE))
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

        if (idPeminjamanTerpilih == null
                || idPeminjamanTerpilih.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "ID peminjaman tidak ditemukan!");
            return;
        }

        if (!validasiTanggal()) {
            return;
        }

        modelPengembalianKolektif kembali =
                new modelPengembalianKolektif(
                        tID.getText(),
                        formatTanggal(tTanggalKembali.getDate()),
                        cStatus.getSelectedItem().toString(),
                        idPeminjamanTerpilih,
                        idUser
                );

        if (kembali.ubah()) {
            JOptionPane.showMessageDialog(this,
                    "Data berhasil diubah!");

            bersihForm();
            refreshMain();
            panelTabel.loadTable();

        } else {
            JOptionPane.showMessageDialog(this,
                    "Data gagal diubah!");
        }

    }//GEN-LAST:event_bUbahActionPerformed

    private void lJumlahSiswaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_lJumlahSiswaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_lJumlahSiswaActionPerformed

    private void lCariMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lCariMouseClicked
        // TODO add your handling code here:
    // Tampilkan daftar peminjaman untuk memilih kelas
        panelCari.muatUlang();

        cardLayout.show(panelUtama, "cariIdPeminjaman");

    }//GEN-LAST:event_lCariMouseClicked

    private void lJatuhTempoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_lJatuhTempoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_lJatuhTempoActionPerformed

    private void lPeriodeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_lPeriodeActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_lPeriodeActionPerformed

    private void lNamaKelasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_lNamaKelasActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_lNamaKelasActionPerformed

    private void jTextField3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField3ActionPerformed

    private void bTambahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bTambahActionPerformed
        // TODO add your handling code here:
        if (idKelasTerpilih == null || idKelasTerpilih.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Pilih kelas terlebih dahulu!");
            return;
        }

        if (idPeminjamanTerpilih == null
                || idPeminjamanTerpilih.trim().isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Pilih data peminjaman terlebih dahulu!");
            return;
        }
        if (idUser == null || idUser.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Sesi login tidak ditemukan. Silakan login kembali.");
            return;
        }

        if (!validasiTanggal()) {
            return;
        }

        ArrayList<String> daftarSiswa = panelSiswa.getIdSiswaTerpilih();

        if (daftarSiswa.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih siswa yang akan dikembalikan!");
            return;
        }

        modelPengembalianKolektif proses = new modelPengembalianKolektif();
            proses.setTglKembali(formatTanggal(tTanggalKembali.getDate()));
            proses.setIdUser(idUser);

        int berhasil = 0;

        for (String idSiswa : daftarSiswa) {
            berhasil += proses.kembalikanSiswa(idSiswa);
        }

        if (berhasil > 0) {
            JOptionPane.showMessageDialog(this,
                    berhasil + " data pengembalian berhasil ditambahkan.");

            bersihForm();
            panelTabel.loadTable();
            refreshMain();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Data pengembalian gagal ditambahkan.");
        }
    }//GEN-LAST:event_bTambahActionPerformed

    private void bHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bHapusActionPerformed
        // TODO add your handling code here:
        if (tID.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Pilih data pada tabel terlebih dahulu!");
            return;
        }

        if (idPeminjamanTerpilih == null
                || idPeminjamanTerpilih.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "ID peminjaman tidak ditemukan!");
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

        modelPengembalianKolektif kembali =
                new modelPengembalianKolektif();

        kembali.setIdPengembalian(tID.getText());
        kembali.setIdPeminjaman(idPeminjamanTerpilih);

        if (kembali.hapus()) {

            JOptionPane.showMessageDialog(this,
                    "Data berhasil dihapus!");

            bersihForm();
            refreshMain();
            panelTabel.loadTable();

        } else {
            JOptionPane.showMessageDialog(this,
                    "Data gagal dihapus!");
        }
    }//GEN-LAST:event_bHapusActionPerformed

    private void bBatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bBatalActionPerformed
        // TODO add your handling code here:
        bersihForm();
    }//GEN-LAST:event_bBatalActionPerformed

    private void lPeriode1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_lPeriode1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_lPeriode1ActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private custom.PanelCustom JPanel;
    private custom.ButtonCustom bBatal;
    private custom.ButtonCustom bHapus;
    private custom.ButtonCustom bTambah;
    private custom.ButtonCustom bUbah;
    private javax.swing.JComboBox<String> cStatus;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JTextField jTextField3;
    private javax.swing.JLabel lCari;
    private javax.swing.JTextField lJatuhTempo;
    private javax.swing.JTextField lJumlahSiswa;
    private javax.swing.JTextField lNamaKelas;
    private javax.swing.JTextField lPeriode;
    private javax.swing.JTextField lPeriode1;
    private custom.PanelCustom panelCustom1;
    private custom.PanelCustom panelCustom10;
    private custom.PanelCustom panelCustom11;
    private custom.PanelCustom panelCustom12;
    private custom.PanelCustom panelCustom15;
    private custom.PanelCustom panelCustom17;
    private custom.PanelCustom panelCustom18;
    private custom.PanelCustom panelCustom2;
    private custom.PanelCustom panelCustom20;
    private custom.PanelCustom panelCustom21;
    private custom.PanelCustom panelCustom22;
    private custom.PanelCustom panelCustom9;
    private custom.PanelCustom panelUtama;
    private javax.swing.JLabel tID;
    private com.toedter.calendar.JDateChooser tTanggalKembali;
    // End of variables declaration//GEN-END:variables
}
