/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package Tampilan;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.CardLayout;
import javax.swing.JButton;
import java.awt.Color;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import model.Session;
import java.util.Map;
import javax.swing.JPanel;
import java.util.Locale;
import javax.swing.JOptionPane;
import java.awt.Color;
import java.awt.Font;
import javax.swing.UIManager;

/**
 *
 * @author ANGGUN Z
 */
public class FrameMain1 extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrameMain1.class.getName());

    private CardLayout cardLayout;
    private panelDashboard1 dashboard;
    private panelDataGuru dataGuru;
    private panelDataKelas dataKelas;
    private panelDataMasterSiswa dataSiswa;
    private panelTambahSiswa tambahSiswa;
    private panelDataKategori dataKategori;
    private panelDataBuku dataBuku;
    private panelPmjKolektif pmjKolektif;
    private panelPmjMandiri pmjMandiri;
    private panelPgbMandiri pgbMandiri;
    private panelPgbKolektif pgbKolektif;
    private panelLaporanDataMaster laporanDataMaster;
    private panelLaporanPeminjaman laporanPeminjaman;
    private panelLaporanPengembalian laporanPengembalian;
    private panelAkunPengguna akunPengguna;
    private PanelRiwayat riwayat;
    private panelKelolaPinjam kelolaPinjam;

    private List<JPanel> daftarPanel = new ArrayList<>();

    /**
     * Creates new form FrameMain1
     */
    public FrameMain1() {
        initComponents();
        tampilTanggal();

        cardLayout = (CardLayout) panelUtama.getLayout();

        inisiasiPanel();
        setActiveMenu(bDashboard1);
        cardLayout.show(panelUtama, "dashboard");
        subDataMaster.setVisible(false);
        subTransaksi.setVisible(false);
        subLaporan.setVisible(false);
        
        aturHakAkses();
        String nama = Session.namaPengguna;

        if (nama == null || nama.trim().isEmpty()) {
            nama = Session.username;
        }

        if (nama == null || nama.trim().isEmpty()) {
            nama = "Pengguna";
        }

        jLabel8.setText(nama);
        jLabel5.setText(nama.substring(0, 1).toUpperCase());
    
    }

    private void aturHakAkses() {

    if ("Kepala Sekolah".equalsIgnoreCase(Session.role)) {

        // Menu yang boleh dibuka
        bDashboard1.setVisible(true);
        bLaporan5.setVisible(true);

        // Sembunyikan menu Data Master
        bDataMaster2.setVisible(false);
        subDataMaster.setVisible(false);

        // Sembunyikan menu Transaksi
        bTransaksi4.setVisible(false);
        subTransaksi.setVisible(false);

        // Sembunyikan submenu Data Master
        bGuru.setVisible(false);
        bKelas.setVisible(false);
        bSiswa.setVisible(false);
        bKategori.setVisible(false);
        bBuku.setVisible(false);

        // Sembunyikan submenu Transaksi
        bPmjKolektif.setVisible(false);
        bPmjMandiri.setVisible(false);
        bPgbKolektif.setVisible(false);
        bPgbMandiri.setVisible(false);

        // Sembunyikan pengaturan lainnya
        bKelolaPinjam.setVisible(false);
        bAkunPengguna1.setVisible(false);
        bRiwayat.setVisible(false);
        }
    }
    
    private void tambahPanel(JPanel panel, String nama) {
        daftarPanel.add(panel);
        panelUtama.add(panel, nama);
    }

    public void refreshSemuaPanel() {
        for (JPanel panel : daftarPanel) {
            if (panel instanceof panelRefreshable) {
                ((panelRefreshable) panel).refreshData();
            }
        }
        
        
    }
    
    private void tampilTanggal(){
        Locale lokal =new Locale("id", "ID");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", lokal);
        String tanggalSekarang = LocalDate.now().format(formatter);
        
        jTgl.setText(tanggalSekarang);
    
    }
    
    

    void setActiveMenu(JButton active) {
        JButton[] menu = {bDashboard1, bDataMaster2, bGuru, bKelas, bSiswa,
            bKategori, bBuku, bTransaksi4, bPmjKolektif, bPmjMandiri, bPgbKolektif, bPgbMandiri,
            bLaporan5, bLaporanMaster, bLaporanPmj, bLaporanPmg, bAkunPengguna1, bRiwayat, bKelolaPinjam};

        java.awt.Color kuning = new java.awt.Color(255, 233, 168);
        java.awt.Color krem = new java.awt.Color(255, 246, 214);

        for (JButton b : menu) {
            boolean aktif = (b == active);

            b.setBackground(aktif ? krem : kuning);
            b.repaint();
        }

    }

    private void inisiasiPanel() {
        dashboard = new panelDashboard1();
        tambahPanel(dashboard, "dashboard");

        dataGuru = new panelDataGuru();
        tambahPanel(dataGuru, "dataGuru");

        dataKelas = new panelDataKelas();
        tambahPanel(dataKelas, "dataKelas");

        dataSiswa = new panelDataMasterSiswa();
        tambahPanel(dataSiswa, "dataSiswa");

        tambahSiswa = new panelTambahSiswa();
        tambahPanel(tambahSiswa, "tambahSiswa");

        dataKategori = new panelDataKategori();
        tambahPanel(dataKategori, "dataKategori");

        dataBuku = new panelDataBuku();
        tambahPanel(dataBuku, "dataBuku");

        pmjKolektif = new panelPmjKolektif();
        tambahPanel(pmjKolektif, "pmjKolektif");

        pmjMandiri = new panelPmjMandiri();
        tambahPanel(pmjMandiri, "pmjMandiri");

        pgbMandiri = new panelPgbMandiri();
        tambahPanel(pgbMandiri, "pgbMandiri");

        pgbKolektif = new panelPgbKolektif();
        tambahPanel(pgbKolektif, "pgbKolektif");

        laporanDataMaster = new panelLaporanDataMaster();
        tambahPanel(laporanDataMaster, "laporanDataMaster");

        laporanPeminjaman = new panelLaporanPeminjaman();
        tambahPanel(laporanPeminjaman, "laporanPeminjaman");

        laporanPengembalian = new panelLaporanPengembalian();
        tambahPanel(laporanPengembalian, "laporanPengembalian");

        akunPengguna = new panelAkunPengguna();
        tambahPanel(akunPengguna, "akunPengguna");

        riwayat = new PanelRiwayat();
        tambahPanel(riwayat, "riwayat");

        kelolaPinjam = new panelKelolaPinjam();
        tambahPanel(kelolaPinjam, "kelolaPinjam");
    }

    private void toggleSub(javax.swing.JComponent target) {
        javax.swing.JComponent[] semua = {subDataMaster, subTransaksi, subLaporan};
        for (javax.swing.JComponent p : semua) {
            if (p == target) {
                p.setVisible(!p.isVisible());   // yang diklik: buka kalau tertutup, tutup kalau terbuka
            } else {
                p.setVisible(false);            // yang lain: tutup
            }
        }
        sideBar1.revalidate();
        sideBar1.repaint();
    }

    // Tutup semua submenu
    private void tutupSemuaSub() {
        subDataMaster.setVisible(false);
        subTransaksi.setVisible(false);
        subLaporan.setVisible(false);
        sideBar1.revalidate();
        sideBar1.repaint();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        topBar = new custom.PanelCustom();
        panelCustom2 = new custom.PanelCustom();
        panelCustom7 = new custom.PanelCustom();
        jLabel5 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        panelCustom3 = new custom.PanelCustom();
        panelCustom1 = new custom.PanelCustom();
        jTgl = new javax.swing.JLabel();
        buttonCustom1 = new custom.ButtonCustom();
        panelCustom4 = new custom.PanelCustom();
        jLabel2 = new javax.swing.JLabel();
        sideBar = new custom.PanelCustom();
        panelCustom6 = new custom.PanelCustom();
        jSeparator2 = new javax.swing.JSeparator();
        bLogout2 = new custom.ButtonCustom();
        sideBar1 = new custom.PanelCustom();
        panelCustom5 = new custom.PanelCustom();
        jSeparator1 = new javax.swing.JSeparator();
        jLabel6 = new javax.swing.JLabel();
        bDashboard1 = new custom.ButtonCustom();
        bDataMaster2 = new custom.ButtonCustom();
        subDataMaster = new custom.PanelCustom();
        bGuru = new custom.ButtonCustom();
        bKelas = new custom.ButtonCustom();
        bSiswa = new custom.ButtonCustom();
        bKategori = new custom.ButtonCustom();
        bBuku = new custom.ButtonCustom();
        bTransaksi4 = new custom.ButtonCustom();
        subTransaksi = new custom.PanelCustom();
        bPmjKolektif = new custom.ButtonCustom();
        bPmjMandiri = new custom.ButtonCustom();
        bPgbKolektif = new custom.ButtonCustom();
        bPgbMandiri = new custom.ButtonCustom();
        bLaporan5 = new custom.ButtonCustom();
        subLaporan = new custom.PanelCustom();
        bLaporanMaster = new custom.ButtonCustom();
        bLaporanPmj = new custom.ButtonCustom();
        bLaporanPmg = new custom.ButtonCustom();
        jLabel7 = new javax.swing.JLabel();
        bKelolaPinjam = new custom.ButtonCustom();
        bAkunPengguna1 = new custom.ButtonCustom();
        bRiwayat = new custom.ButtonCustom();
        panelUtama = new custom.PanelCustom();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new java.awt.Dimension(1024, 737));

        topBar.setMinimumSize(new java.awt.Dimension(300, 70));
        topBar.setPreferredSize(new java.awt.Dimension(1024, 70));
        topBar.setLayout(new java.awt.BorderLayout());

        panelCustom2.setBackground(new java.awt.Color(255, 233, 168));
        panelCustom2.setPreferredSize(new java.awt.Dimension(240, 90));
        panelCustom2.setRoundTopLeft(30);
        panelCustom2.setRoundTopRight(30);

        panelCustom7.setBackground(new java.awt.Color(27, 120, 160));
        panelCustom7.setRoundBottomLeft(90);
        panelCustom7.setRoundBottomRight(90);
        panelCustom7.setRoundTopLeft(90);
        panelCustom7.setRoundTopRight(90);

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel5.setText("K");

        javax.swing.GroupLayout panelCustom7Layout = new javax.swing.GroupLayout(panelCustom7);
        panelCustom7.setLayout(panelCustom7Layout);
        panelCustom7Layout.setHorizontalGroup(
            panelCustom7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom7Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, 33, Short.MAX_VALUE)
                .addContainerGap())
        );
        panelCustom7Layout.setVerticalGroup(
            panelCustom7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom7Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, 33, Short.MAX_VALUE)
                .addContainerGap())
        );

        jLabel8.setText("Pengguna");

        javax.swing.GroupLayout panelCustom2Layout = new javax.swing.GroupLayout(panelCustom2);
        panelCustom2.setLayout(panelCustom2Layout);
        panelCustom2Layout.setHorizontalGroup(
            panelCustom2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom2Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addComponent(panelCustom7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel8)
                .addContainerGap(106, Short.MAX_VALUE))
        );
        panelCustom2Layout.setVerticalGroup(
            panelCustom2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelCustom2Layout.createSequentialGroup()
                .addContainerGap(19, Short.MAX_VALUE)
                .addGroup(panelCustom2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelCustom2Layout.createSequentialGroup()
                        .addGap(16, 16, 16)
                        .addComponent(jLabel8))
                    .addComponent(panelCustom7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        topBar.add(panelCustom2, java.awt.BorderLayout.LINE_START);

        panelCustom3.setBackground(new java.awt.Color(221, 240, 251));
        panelCustom3.setPreferredSize(new java.awt.Dimension(804, 70));
        panelCustom3.setRoundBottomLeft(30);
        panelCustom3.setRoundTopLeft(30);
        panelCustom3.setLayout(new java.awt.BorderLayout());

        panelCustom1.setBackground(new java.awt.Color(221, 240, 251));
        panelCustom1.setMinimumSize(new java.awt.Dimension(300, 100));
        panelCustom1.setRoundBottomRight(30);
        panelCustom1.setRoundTopRight(30);

        jTgl.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jTgl.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/kalender-realistis-48.png"))); // NOI18N
        jTgl.setText("Minggu, 29 November 2026");

        buttonCustom1.setBackground(new java.awt.Color(116, 167, 245));
        buttonCustom1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/Refresh.png"))); // NOI18N
        buttonCustom1.setText("Refresh");
        buttonCustom1.setStrokeColor(new java.awt.Color(27, 120, 160));
        buttonCustom1.addActionListener(this::buttonCustom1ActionPerformed);

        javax.swing.GroupLayout panelCustom1Layout = new javax.swing.GroupLayout(panelCustom1);
        panelCustom1.setLayout(panelCustom1Layout);
        panelCustom1Layout.setHorizontalGroup(
            panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelCustom1Layout.createSequentialGroup()
                .addContainerGap(248, Short.MAX_VALUE)
                .addComponent(jTgl)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(buttonCustom1, javax.swing.GroupLayout.PREFERRED_SIZE, 93, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(9, 9, 9))
        );
        panelCustom1Layout.setVerticalGroup(
            panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom1Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTgl)
                    .addComponent(buttonCustom1, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(38, Short.MAX_VALUE))
        );

        panelCustom3.add(panelCustom1, java.awt.BorderLayout.LINE_END);

        panelCustom4.setBackground(new java.awt.Color(221, 240, 251));
        panelCustom4.setRoundTopLeft(30);
        panelCustom4.setRoundTopRight(30);

        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/literaku 200.png"))); // NOI18N

        javax.swing.GroupLayout panelCustom4Layout = new javax.swing.GroupLayout(panelCustom4);
        panelCustom4.setLayout(panelCustom4Layout);
        panelCustom4Layout.setHorizontalGroup(
            panelCustom4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom4Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jLabel2)
                .addContainerGap(553, Short.MAX_VALUE))
        );
        panelCustom4Layout.setVerticalGroup(
            panelCustom4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom4Layout.createSequentialGroup()
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 64, Short.MAX_VALUE)
                .addContainerGap())
        );

        panelCustom3.add(panelCustom4, java.awt.BorderLayout.CENTER);

        topBar.add(panelCustom3, java.awt.BorderLayout.CENTER);

        getContentPane().add(topBar, java.awt.BorderLayout.PAGE_START);

        sideBar.setBackground(new java.awt.Color(221, 240, 251));
        sideBar.setPreferredSize(new java.awt.Dimension(240, 637));
        sideBar.setRoundBottomLeft(30);
        sideBar.setRoundBottomRight(30);
        sideBar.setRoundTopLeft(30);
        sideBar.setRoundTopRight(30);
        sideBar.setLayout(new java.awt.BorderLayout());

        panelCustom6.setBackground(new java.awt.Color(255, 233, 168));
        panelCustom6.setRoundBottomLeft(30);
        panelCustom6.setRoundBottomRight(30);

        jSeparator2.setForeground(new java.awt.Color(35, 127, 72));

        bLogout2.setBackground(new java.awt.Color(255, 233, 168));
        bLogout2.setForeground(new java.awt.Color(35, 127, 72));
        bLogout2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/icon-logout-24.png"))); // NOI18N
        bLogout2.setText("Logout");
        bLogout2.setFontGaya(custom.ButtonCustom.GayaFont.BOLD);
        bLogout2.setStrokeWidth(0);
        bLogout2.addActionListener(this::bLogout2ActionPerformed);

        javax.swing.GroupLayout panelCustom6Layout = new javax.swing.GroupLayout(panelCustom6);
        panelCustom6.setLayout(panelCustom6Layout);
        panelCustom6Layout.setHorizontalGroup(
            panelCustom6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom6Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jSeparator2, javax.swing.GroupLayout.DEFAULT_SIZE, 220, Short.MAX_VALUE)
                .addGap(14, 14, 14))
            .addGroup(panelCustom6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(panelCustom6Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(bLogout2, javax.swing.GroupLayout.PREFERRED_SIZE, 217, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap(17, Short.MAX_VALUE)))
        );
        panelCustom6Layout.setVerticalGroup(
            panelCustom6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom6Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(69, Short.MAX_VALUE))
            .addGroup(panelCustom6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(panelCustom6Layout.createSequentialGroup()
                    .addGap(31, 31, 31)
                    .addComponent(bLogout2, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap(32, Short.MAX_VALUE)))
        );

        sideBar.add(panelCustom6, java.awt.BorderLayout.PAGE_END);

        sideBar1.setBackground(new java.awt.Color(255, 233, 168));
        sideBar1.setPreferredSize(new java.awt.Dimension(240, 637));

        panelCustom5.setBackground(new java.awt.Color(255, 233, 168));
        panelCustom5.setPreferredSize(new java.awt.Dimension(220, 50));

        jSeparator1.setForeground(new java.awt.Color(35, 127, 72));

        javax.swing.GroupLayout panelCustom5Layout = new javax.swing.GroupLayout(panelCustom5);
        panelCustom5.setLayout(panelCustom5Layout);
        panelCustom5Layout.setHorizontalGroup(
            panelCustom5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jSeparator1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 220, Short.MAX_VALUE)
        );
        panelCustom5Layout.setVerticalGroup(
            panelCustom5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(34, Short.MAX_VALUE))
        );

        sideBar1.add(panelCustom5);

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(35, 127, 72));
        jLabel6.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel6.setText("MENU UTAMA");
        jLabel6.setPreferredSize(new java.awt.Dimension(190, 30));
        sideBar1.add(jLabel6);

        bDashboard1.setBackground(new java.awt.Color(255, 233, 168));
        bDashboard1.setForeground(new java.awt.Color(35, 127, 72));
        bDashboard1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/dashboard-24.png"))); // NOI18N
        bDashboard1.setText("Dashboard");
        bDashboard1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        bDashboard1.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        bDashboard1.setMargin(new java.awt.Insets(2, 20, 3, 20));
        bDashboard1.setPreferredSize(new java.awt.Dimension(190, 44));
        bDashboard1.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/img/dashboard-aktif-24.png"))); // NOI18N
        bDashboard1.setStrokeWidth(0);
        bDashboard1.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        bDashboard1.addActionListener(this::bDashboard1ActionPerformed);
        sideBar1.add(bDashboard1);

        bDataMaster2.setBackground(new java.awt.Color(255, 233, 168));
        bDataMaster2.setForeground(new java.awt.Color(35, 127, 72));
        bDataMaster2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/data-master-24.png"))); // NOI18N
        bDataMaster2.setText("Data Master");
        bDataMaster2.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        bDataMaster2.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        bDataMaster2.setMargin(new java.awt.Insets(2, 20, 3, 20));
        bDataMaster2.setPreferredSize(new java.awt.Dimension(190, 44));
        bDataMaster2.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/img/data-master-aktif-24.png"))); // NOI18N
        bDataMaster2.setStrokeColor(new java.awt.Color(255, 153, 0));
        bDataMaster2.setStrokeWidth(0);
        bDataMaster2.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        bDataMaster2.addActionListener(this::bDataMaster2ActionPerformed);
        sideBar1.add(bDataMaster2);

        subDataMaster.setBackground(new java.awt.Color(255, 233, 168));
        subDataMaster.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createEmptyBorder(0, 10, 0, 0), javax.swing.BorderFactory.createMatteBorder(0, 1, 0, 0, new java.awt.Color(31, 111, 107))));
        subDataMaster.setPreferredSize(new java.awt.Dimension(210, 200));
        subDataMaster.setRoundBottomLeft(30);
        subDataMaster.setRoundBottomRight(30);
        subDataMaster.setRoundTopLeft(30);
        subDataMaster.setRoundTopRight(30);

        bGuru.setBackground(new java.awt.Color(255, 233, 168));
        bGuru.setForeground(new java.awt.Color(35, 127, 72));
        bGuru.setText("    Data Guru");
        bGuru.setFontGaya(custom.ButtonCustom.GayaFont.BOLD);
        bGuru.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        bGuru.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        bGuru.setIconTextGap(0);
        bGuru.setPreferredSize(new java.awt.Dimension(150, 35));
        bGuru.setStrokeColor(new java.awt.Color(255, 153, 0));
        bGuru.setStrokeWidth(0);
        bGuru.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        bGuru.addActionListener(this::bGuruActionPerformed);

        bKelas.setBackground(new java.awt.Color(255, 233, 168));
        bKelas.setForeground(new java.awt.Color(35, 127, 72));
        bKelas.setText("    Data Kelas");
        bKelas.setFontGaya(custom.ButtonCustom.GayaFont.BOLD);
        bKelas.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        bKelas.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        bKelas.setIconTextGap(0);
        bKelas.setPreferredSize(new java.awt.Dimension(150, 35));
        bKelas.setStrokeColor(new java.awt.Color(255, 153, 0));
        bKelas.setStrokeWidth(0);
        bKelas.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        bKelas.addActionListener(this::bKelasActionPerformed);

        bSiswa.setBackground(new java.awt.Color(255, 233, 168));
        bSiswa.setForeground(new java.awt.Color(35, 127, 72));
        bSiswa.setText("    Data Siswa");
        bSiswa.setFontGaya(custom.ButtonCustom.GayaFont.BOLD);
        bSiswa.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        bSiswa.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        bSiswa.setIconTextGap(0);
        bSiswa.setPreferredSize(new java.awt.Dimension(150, 35));
        bSiswa.setStrokeColor(new java.awt.Color(255, 153, 0));
        bSiswa.setStrokeWidth(0);
        bSiswa.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        bSiswa.addActionListener(this::bSiswaActionPerformed);

        bKategori.setBackground(new java.awt.Color(255, 233, 168));
        bKategori.setForeground(new java.awt.Color(35, 127, 72));
        bKategori.setText("    Data Kategori");
        bKategori.setFontGaya(custom.ButtonCustom.GayaFont.BOLD);
        bKategori.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        bKategori.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        bKategori.setIconTextGap(0);
        bKategori.setMinimumSize(new java.awt.Dimension(150, 35));
        bKategori.setPreferredSize(new java.awt.Dimension(150, 35));
        bKategori.setStrokeColor(new java.awt.Color(255, 153, 0));
        bKategori.setStrokeWidth(0);
        bKategori.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        bKategori.addActionListener(this::bKategoriActionPerformed);

        bBuku.setBackground(new java.awt.Color(255, 233, 168));
        bBuku.setForeground(new java.awt.Color(35, 127, 72));
        bBuku.setText("    Data Buku");
        bBuku.setFontGaya(custom.ButtonCustom.GayaFont.BOLD);
        bBuku.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        bBuku.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        bBuku.setIconTextGap(0);
        bBuku.setPreferredSize(new java.awt.Dimension(150, 35));
        bBuku.setStrokeColor(new java.awt.Color(255, 153, 0));
        bBuku.setStrokeWidth(0);
        bBuku.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        bBuku.addActionListener(this::bBukuActionPerformed);

        javax.swing.GroupLayout subDataMasterLayout = new javax.swing.GroupLayout(subDataMaster);
        subDataMaster.setLayout(subDataMasterLayout);
        subDataMasterLayout.setHorizontalGroup(
            subDataMasterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(subDataMasterLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(subDataMasterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(bKategori, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 165, Short.MAX_VALUE)
                    .addComponent(bSiswa, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(bKelas, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(bGuru, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(bBuku, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(28, Short.MAX_VALUE))
        );
        subDataMasterLayout.setVerticalGroup(
            subDataMasterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(subDataMasterLayout.createSequentialGroup()
                .addComponent(bGuru, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(bKelas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(7, 7, 7)
                .addComponent(bSiswa, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(bKategori, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(3, 3, 3)
                .addComponent(bBuku, javax.swing.GroupLayout.DEFAULT_SIZE, 32, Short.MAX_VALUE)
                .addContainerGap())
        );

        sideBar1.add(subDataMaster);

        bTransaksi4.setBackground(new java.awt.Color(255, 233, 168));
        bTransaksi4.setForeground(new java.awt.Color(35, 127, 72));
        bTransaksi4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/transaksi-24.png"))); // NOI18N
        bTransaksi4.setText("Transaksi");
        bTransaksi4.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        bTransaksi4.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        bTransaksi4.setIconTextGap(5);
        bTransaksi4.setMargin(new java.awt.Insets(2, 20, 3, 20));
        bTransaksi4.setPreferredSize(new java.awt.Dimension(190, 44));
        bTransaksi4.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/img/transaksi-aktif-24.png"))); // NOI18N
        bTransaksi4.setStrokeColor(new java.awt.Color(255, 153, 0));
        bTransaksi4.setStrokeWidth(0);
        bTransaksi4.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        bTransaksi4.addActionListener(this::bTransaksi4ActionPerformed);
        sideBar1.add(bTransaksi4);

        subTransaksi.setBackground(new java.awt.Color(255, 233, 168));
        subTransaksi.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createEmptyBorder(0, 10, 0, 0), javax.swing.BorderFactory.createMatteBorder(0, 1, 0, 0, new java.awt.Color(31, 111, 107))));
        subTransaksi.setPreferredSize(new java.awt.Dimension(210, 170));
        subTransaksi.setRoundBottomLeft(30);
        subTransaksi.setRoundBottomRight(30);
        subTransaksi.setRoundTopLeft(30);
        subTransaksi.setRoundTopRight(30);

        bPmjKolektif.setBackground(new java.awt.Color(255, 233, 168));
        bPmjKolektif.setForeground(new java.awt.Color(35, 127, 72));
        bPmjKolektif.setText("    Peminjaman kolektif");
        bPmjKolektif.setFontGaya(custom.ButtonCustom.GayaFont.BOLD);
        bPmjKolektif.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        bPmjKolektif.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        bPmjKolektif.setIconTextGap(0);
        bPmjKolektif.setPreferredSize(new java.awt.Dimension(150, 44));
        bPmjKolektif.setStrokeColor(new java.awt.Color(255, 153, 0));
        bPmjKolektif.setStrokeWidth(0);
        bPmjKolektif.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        bPmjKolektif.addActionListener(this::bPmjKolektifActionPerformed);

        bPmjMandiri.setBackground(new java.awt.Color(255, 233, 168));
        bPmjMandiri.setForeground(new java.awt.Color(35, 127, 72));
        bPmjMandiri.setText("    Peminjaman Mandiri");
        bPmjMandiri.setFontGaya(custom.ButtonCustom.GayaFont.BOLD);
        bPmjMandiri.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        bPmjMandiri.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        bPmjMandiri.setIconTextGap(0);
        bPmjMandiri.setPreferredSize(new java.awt.Dimension(150, 44));
        bPmjMandiri.setStrokeColor(new java.awt.Color(255, 153, 0));
        bPmjMandiri.setStrokeWidth(0);
        bPmjMandiri.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        bPmjMandiri.addActionListener(this::bPmjMandiriActionPerformed);

        bPgbKolektif.setBackground(new java.awt.Color(255, 233, 168));
        bPgbKolektif.setForeground(new java.awt.Color(35, 127, 72));
        bPgbKolektif.setText("    Pengembalian kolektif");
        bPgbKolektif.setFontGaya(custom.ButtonCustom.GayaFont.BOLD);
        bPgbKolektif.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        bPgbKolektif.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        bPgbKolektif.setIconTextGap(0);
        bPgbKolektif.setPreferredSize(new java.awt.Dimension(150, 44));
        bPgbKolektif.setStrokeColor(new java.awt.Color(255, 153, 0));
        bPgbKolektif.setStrokeWidth(0);
        bPgbKolektif.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        bPgbKolektif.addActionListener(this::bPgbKolektifActionPerformed);

        bPgbMandiri.setBackground(new java.awt.Color(255, 233, 168));
        bPgbMandiri.setForeground(new java.awt.Color(35, 127, 72));
        bPgbMandiri.setText("    Pengembalian mandiri");
        bPgbMandiri.setFontGaya(custom.ButtonCustom.GayaFont.BOLD);
        bPgbMandiri.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        bPgbMandiri.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        bPgbMandiri.setIconTextGap(0);
        bPgbMandiri.setPreferredSize(new java.awt.Dimension(150, 44));
        bPgbMandiri.setStrokeColor(new java.awt.Color(255, 153, 0));
        bPgbMandiri.setStrokeWidth(0);
        bPgbMandiri.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        bPgbMandiri.addActionListener(this::bPgbMandiriActionPerformed);

        javax.swing.GroupLayout subTransaksiLayout = new javax.swing.GroupLayout(subTransaksi);
        subTransaksi.setLayout(subTransaksiLayout);
        subTransaksiLayout.setHorizontalGroup(
            subTransaksiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(subTransaksiLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(subTransaksiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(bPgbMandiri, javax.swing.GroupLayout.DEFAULT_SIZE, 187, Short.MAX_VALUE)
                    .addComponent(bPgbKolektif, javax.swing.GroupLayout.DEFAULT_SIZE, 187, Short.MAX_VALUE)
                    .addComponent(bPmjMandiri, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(bPmjKolektif, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(0, 6, Short.MAX_VALUE))
        );
        subTransaksiLayout.setVerticalGroup(
            subTransaksiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(subTransaksiLayout.createSequentialGroup()
                .addComponent(bPmjKolektif, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(bPmjMandiri, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(bPgbKolektif, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(bPgbMandiri, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 8, Short.MAX_VALUE))
        );

        sideBar1.add(subTransaksi);

        bLaporan5.setBackground(new java.awt.Color(255, 233, 168));
        bLaporan5.setForeground(new java.awt.Color(35, 127, 72));
        bLaporan5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/laporan-24.png"))); // NOI18N
        bLaporan5.setText("Laporan");
        bLaporan5.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        bLaporan5.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        bLaporan5.setIconTextGap(5);
        bLaporan5.setMargin(new java.awt.Insets(2, 20, 3, 20));
        bLaporan5.setPreferredSize(new java.awt.Dimension(190, 44));
        bLaporan5.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/img/laporan-aktif-24.png"))); // NOI18N
        bLaporan5.setStrokeColor(new java.awt.Color(255, 153, 0));
        bLaporan5.setStrokeWidth(0);
        bLaporan5.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        bLaporan5.addActionListener(this::bLaporan5ActionPerformed);
        sideBar1.add(bLaporan5);

        subLaporan.setBackground(new java.awt.Color(255, 233, 168));
        subLaporan.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createEmptyBorder(0, 10, 0, 0), javax.swing.BorderFactory.createMatteBorder(0, 1, 0, 0, new java.awt.Color(31, 111, 107))));
        subLaporan.setPreferredSize(new java.awt.Dimension(210, 120));
        subLaporan.setRoundBottomLeft(30);
        subLaporan.setRoundBottomRight(30);
        subLaporan.setRoundTopLeft(30);
        subLaporan.setRoundTopRight(30);

        bLaporanMaster.setBackground(new java.awt.Color(255, 233, 168));
        bLaporanMaster.setForeground(new java.awt.Color(35, 127, 72));
        bLaporanMaster.setText("    Data Master");
        bLaporanMaster.setFontGaya(custom.ButtonCustom.GayaFont.BOLD);
        bLaporanMaster.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        bLaporanMaster.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        bLaporanMaster.setIconTextGap(0);
        bLaporanMaster.setPreferredSize(new java.awt.Dimension(150, 44));
        bLaporanMaster.setStrokeColor(new java.awt.Color(255, 153, 0));
        bLaporanMaster.setStrokeWidth(0);
        bLaporanMaster.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        bLaporanMaster.addActionListener(this::bLaporanMasterActionPerformed);

        bLaporanPmj.setBackground(new java.awt.Color(255, 233, 168));
        bLaporanPmj.setForeground(new java.awt.Color(35, 127, 72));
        bLaporanPmj.setText("    Peminjaman");
        bLaporanPmj.setFontGaya(custom.ButtonCustom.GayaFont.BOLD);
        bLaporanPmj.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        bLaporanPmj.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        bLaporanPmj.setIconTextGap(0);
        bLaporanPmj.setPreferredSize(new java.awt.Dimension(150, 44));
        bLaporanPmj.setStrokeColor(new java.awt.Color(255, 153, 0));
        bLaporanPmj.setStrokeWidth(0);
        bLaporanPmj.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        bLaporanPmj.addActionListener(this::bLaporanPmjActionPerformed);

        bLaporanPmg.setBackground(new java.awt.Color(255, 233, 168));
        bLaporanPmg.setForeground(new java.awt.Color(35, 127, 72));
        bLaporanPmg.setText("    Pengembalian");
        bLaporanPmg.setFontGaya(custom.ButtonCustom.GayaFont.BOLD);
        bLaporanPmg.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        bLaporanPmg.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        bLaporanPmg.setIconTextGap(0);
        bLaporanPmg.setPreferredSize(new java.awt.Dimension(150, 44));
        bLaporanPmg.setStrokeColor(new java.awt.Color(255, 153, 0));
        bLaporanPmg.setStrokeWidth(0);
        bLaporanPmg.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        bLaporanPmg.addActionListener(this::bLaporanPmgActionPerformed);

        javax.swing.GroupLayout subLaporanLayout = new javax.swing.GroupLayout(subLaporan);
        subLaporan.setLayout(subLaporanLayout);
        subLaporanLayout.setHorizontalGroup(
            subLaporanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(subLaporanLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(subLaporanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(bLaporanMaster, javax.swing.GroupLayout.DEFAULT_SIZE, 172, Short.MAX_VALUE)
                    .addComponent(bLaporanPmj, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(bLaporanPmg, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(21, Short.MAX_VALUE))
        );
        subLaporanLayout.setVerticalGroup(
            subLaporanLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(subLaporanLayout.createSequentialGroup()
                .addComponent(bLaporanMaster, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(bLaporanPmj, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(bLaporanPmg, javax.swing.GroupLayout.DEFAULT_SIZE, 37, Short.MAX_VALUE))
        );

        sideBar1.add(subLaporan);

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(35, 127, 72));
        jLabel7.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        jLabel7.setText("PENGATURAN");
        jLabel7.setPreferredSize(new java.awt.Dimension(190, 38));
        sideBar1.add(jLabel7);

        bKelolaPinjam.setBackground(new java.awt.Color(255, 233, 168));
        bKelolaPinjam.setForeground(new java.awt.Color(35, 127, 72));
        bKelolaPinjam.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/icon-kelola-batas-pinjam-24.png"))); // NOI18N
        bKelolaPinjam.setText("Kelola Batas Pinjam");
        bKelolaPinjam.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        bKelolaPinjam.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        bKelolaPinjam.setIconTextGap(5);
        bKelolaPinjam.setMargin(new java.awt.Insets(2, 20, 3, 20));
        bKelolaPinjam.setPreferredSize(new java.awt.Dimension(190, 44));
        bKelolaPinjam.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/img/akun-pengguna-aktif-24.png"))); // NOI18N
        bKelolaPinjam.setStrokeColor(new java.awt.Color(255, 153, 0));
        bKelolaPinjam.setStrokeWidth(0);
        bKelolaPinjam.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        bKelolaPinjam.addActionListener(this::bKelolaPinjamActionPerformed);
        sideBar1.add(bKelolaPinjam);

        bAkunPengguna1.setBackground(new java.awt.Color(255, 233, 168));
        bAkunPengguna1.setForeground(new java.awt.Color(35, 127, 72));
        bAkunPengguna1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/akun-pengguna-24.png"))); // NOI18N
        bAkunPengguna1.setText("Akun Pengguna");
        bAkunPengguna1.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        bAkunPengguna1.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        bAkunPengguna1.setIconTextGap(5);
        bAkunPengguna1.setMargin(new java.awt.Insets(2, 20, 3, 20));
        bAkunPengguna1.setPreferredSize(new java.awt.Dimension(190, 44));
        bAkunPengguna1.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/img/akun-pengguna-aktif-24.png"))); // NOI18N
        bAkunPengguna1.setStrokeColor(new java.awt.Color(255, 153, 0));
        bAkunPengguna1.setStrokeWidth(0);
        bAkunPengguna1.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        bAkunPengguna1.addActionListener(this::bAkunPengguna1ActionPerformed);
        sideBar1.add(bAkunPengguna1);

        bRiwayat.setBackground(new java.awt.Color(255, 233, 168));
        bRiwayat.setForeground(new java.awt.Color(35, 127, 72));
        bRiwayat.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/icon-riwayat-transaksi-24.png"))); // NOI18N
        bRiwayat.setText("Riwayat Transaksi");
        bRiwayat.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        bRiwayat.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        bRiwayat.setIconTextGap(5);
        bRiwayat.setMargin(new java.awt.Insets(2, 20, 3, 20));
        bRiwayat.setPreferredSize(new java.awt.Dimension(190, 44));
        bRiwayat.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/img/akun-pengguna-aktif-24.png"))); // NOI18N
        bRiwayat.setStrokeColor(new java.awt.Color(255, 153, 0));
        bRiwayat.setStrokeWidth(0);
        bRiwayat.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        bRiwayat.addActionListener(this::bRiwayatActionPerformed);
        sideBar1.add(bRiwayat);

        sideBar.add(sideBar1, java.awt.BorderLayout.LINE_START);

        getContentPane().add(sideBar, java.awt.BorderLayout.LINE_START);

        panelUtama.setBackground(new java.awt.Color(221, 240, 251));
        panelUtama.setLayout(new java.awt.CardLayout());
        getContentPane().add(panelUtama, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void bLaporan5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bLaporan5ActionPerformed
        // TODO add your handling code here:
        setActiveMenu(bLaporan5);
        toggleSub(subLaporan);

    }//GEN-LAST:event_bLaporan5ActionPerformed

    private void bSiswaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bSiswaActionPerformed
        // TODO add your handling code here:
        setActiveMenu(bSiswa);
        refreshSemuaPanel();
        cardLayout.show(panelUtama, "dataSiswa");

    }//GEN-LAST:event_bSiswaActionPerformed

    private void bKategoriActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bKategoriActionPerformed
        // TODO add your handling code here:
        setActiveMenu(bKategori);
        cardLayout.show(panelUtama, "dataKategori");
    }//GEN-LAST:event_bKategoriActionPerformed

    private void bBukuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bBukuActionPerformed
        // TODO add your handling code here:
        setActiveMenu(bBuku);
        cardLayout.show(panelUtama, "dataBuku");
    }//GEN-LAST:event_bBukuActionPerformed

    private void bDataMaster2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bDataMaster2ActionPerformed
        // TODO add your handling code here:
        setActiveMenu(bDashboard1);
        toggleSub(subDataMaster);

    }//GEN-LAST:event_bDataMaster2ActionPerformed

    private void bAkunPengguna1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bAkunPengguna1ActionPerformed
        // TODO add your handling code here:
        setActiveMenu(bAkunPengguna1);
        tutupSemuaSub();
        cardLayout.show(panelUtama, "akunPengguna");
    }//GEN-LAST:event_bAkunPengguna1ActionPerformed

    private void bGuruActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bGuruActionPerformed
        // TODO add your handling code here:
        setActiveMenu(bGuru);
        cardLayout.show(panelUtama, "dataGuru");


    }//GEN-LAST:event_bGuruActionPerformed

    private void bPmjKolektifActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bPmjKolektifActionPerformed
        // TODO add your handling code here:
        setActiveMenu(bPmjKolektif);
        cardLayout.show(panelUtama, "pmjKolektif");
    }//GEN-LAST:event_bPmjKolektifActionPerformed

    private void bPgbKolektifActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bPgbKolektifActionPerformed
        // TODO add your handling code here:
        setActiveMenu(bPgbKolektif);
        cardLayout.show(panelUtama, "pgbKolektif");
    }//GEN-LAST:event_bPgbKolektifActionPerformed

    private void bLaporanMasterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bLaporanMasterActionPerformed
        // TODO add your handling code here:
        setActiveMenu(bLaporanMaster);
         laporanDataMaster.tampilJumlahData();
        cardLayout.show(panelUtama, "laporanDataMaster");
    }//GEN-LAST:event_bLaporanMasterActionPerformed

    private void bLaporanPmgActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bLaporanPmgActionPerformed
        // TODO add your handling code here:
        setActiveMenu(bLaporanPmg);
        cardLayout.show(panelUtama, "laporanPengembalian");
    }//GEN-LAST:event_bLaporanPmgActionPerformed

    private void bTransaksi4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bTransaksi4ActionPerformed
        // TODO add your handling code here:
        setActiveMenu(bTransaksi4);
        toggleSub(subTransaksi);

    }//GEN-LAST:event_bTransaksi4ActionPerformed

    private void bDashboard1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bDashboard1ActionPerformed
        // TODO add your handling code here:
        setActiveMenu(bDashboard1);
        cardLayout.show(panelUtama, "dashboard");
        tutupSemuaSub();
    }//GEN-LAST:event_bDashboard1ActionPerformed

    private void bKelasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bKelasActionPerformed
        // TODO add your handling code here:
        setActiveMenu(bKelas);
        dataKelas.refreshWaliKelas();
        cardLayout.show(panelUtama, "dataKelas");
    }//GEN-LAST:event_bKelasActionPerformed

    private void bPmjMandiriActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bPmjMandiriActionPerformed
        // TODO add your handling code here:
        setActiveMenu(bPmjMandiri);
        cardLayout.show(panelUtama, "pmjMandiri");
    }//GEN-LAST:event_bPmjMandiriActionPerformed

    private void bPgbMandiriActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bPgbMandiriActionPerformed
        // TODO add your handling code here:
        setActiveMenu(bPgbMandiri);
        cardLayout.show(panelUtama, "pgbMandiri");
    }//GEN-LAST:event_bPgbMandiriActionPerformed

    private void bLaporanPmjActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bLaporanPmjActionPerformed
        // TODO add your handling code here:
        setActiveMenu(bLaporanPmj);
        cardLayout.show(panelUtama, "laporanPeminjaman");
    }//GEN-LAST:event_bLaporanPmjActionPerformed

    private void bLogout2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bLogout2ActionPerformed
        // TODO add your handling code here:
        int konfir = javax.swing.JOptionPane.showConfirmDialog(this, 
                "Yakin ingin keluar?", 
                "Konfirmasi LogOut",
                javax.swing.JOptionPane.YES_NO_OPTION,
                javax.swing.JOptionPane.QUESTION_MESSAGE);
        
        if (konfir == javax.swing.JOptionPane.YES_OPTION){
            Session.clear();
            
            FrameLogin loginframe = new FrameLogin();
            loginframe.setLocationRelativeTo(null);
            loginframe.setVisible(true);
            
            this.dispose();
        }
    }//GEN-LAST:event_bLogout2ActionPerformed

    private void bKelolaPinjamActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bKelolaPinjamActionPerformed
        // TODO add your handling code here:
        setActiveMenu(bKelolaPinjam);
        cardLayout.show(panelUtama, "kelolaPinjam");
    }//GEN-LAST:event_bKelolaPinjamActionPerformed

    private void bRiwayatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bRiwayatActionPerformed
        // TODO add your handling code here:
        setActiveMenu(bRiwayat);
        cardLayout.show(panelUtama, "riwayat");
    }//GEN-LAST:event_bRiwayatActionPerformed

    private void buttonCustom1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_buttonCustom1ActionPerformed
        // TODO add your handling code here:
        refreshSemuaPanel();

    JOptionPane.showMessageDialog(this,
        "Data seluruh aplikasi berhasil diperbarui!");

    }//GEN-LAST:event_buttonCustom1ActionPerformed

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
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (UnsupportedLookAndFeelException unsupportedLookAndFeelException) {
        }
        // Style JOptionPane
        Color biru = new Color(27, 120, 160);

        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("Panel.background", Color.WHITE);
        UIManager.put("OptionPane.messageForeground", Color.BLACK);
        UIManager.put("OptionPane.messageFont", new Font("Segoe UI", Font.PLAIN, 13));

        UIManager.put("Button.background", biru);
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("Button.default.background", biru);
        UIManager.put("Button.default.foreground", Color.WHITE);
        UIManager.put("Button.hoverBackground", new Color(20, 100, 135));
        UIManager.put("Button.pressedBackground", new Color(15, 85, 115));
        UIManager.put("Button.arc", 10);
    
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new FrameMain1().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private custom.ButtonCustom bAkunPengguna1;
    private custom.ButtonCustom bBuku;
    private custom.ButtonCustom bDashboard1;
    private custom.ButtonCustom bDataMaster2;
    private custom.ButtonCustom bGuru;
    private custom.ButtonCustom bKategori;
    private custom.ButtonCustom bKelas;
    private custom.ButtonCustom bKelolaPinjam;
    private custom.ButtonCustom bLaporan5;
    private custom.ButtonCustom bLaporanMaster;
    private custom.ButtonCustom bLaporanPmg;
    private custom.ButtonCustom bLaporanPmj;
    private custom.ButtonCustom bLogout2;
    private custom.ButtonCustom bPgbKolektif;
    private custom.ButtonCustom bPgbMandiri;
    private custom.ButtonCustom bPmjKolektif;
    private custom.ButtonCustom bPmjMandiri;
    private custom.ButtonCustom bRiwayat;
    private custom.ButtonCustom bSiswa;
    private custom.ButtonCustom bTransaksi4;
    private custom.ButtonCustom buttonCustom1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JLabel jTgl;
    private custom.PanelCustom panelCustom1;
    private custom.PanelCustom panelCustom2;
    private custom.PanelCustom panelCustom3;
    private custom.PanelCustom panelCustom4;
    private custom.PanelCustom panelCustom5;
    private custom.PanelCustom panelCustom6;
    private custom.PanelCustom panelCustom7;
    private custom.PanelCustom panelUtama;
    private custom.PanelCustom sideBar;
    private custom.PanelCustom sideBar1;
    private custom.PanelCustom subDataMaster;
    private custom.PanelCustom subLaporan;
    private custom.PanelCustom subTransaksi;
    private custom.PanelCustom topBar;
    // End of variables declaration//GEN-END:variables
}
