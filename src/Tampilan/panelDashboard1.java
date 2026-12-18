package Tampilan;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.CallableStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import config.koneksi;
import model.Session;
import java.time.format.DateTimeFormatter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Locale;
import model.Session;
import javax.swing.Timer;


/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
/**
 *
 * @author ANGGUN Z
 */
public class panelDashboard1 extends javax.swing.JPanel
        implements panelRefreshable {

    /**
     * Creates new form dashboard
     */
    public panelDashboard1() {
        initComponents();
        
        String nama = (Session.username == null) ? "Pengguna" : Session.username;
        jNama.setText(nama);
        jamOtomatis();
        loadTable();
        tampilDashboard();

    }

    @Override
    public void refreshData() {
        loadTable();
        tampilDashboard();
    }

    private void refreshMain() {
        java.awt.Window window
                = javax.swing.SwingUtilities.getWindowAncestor(this);

        if (window instanceof FrameMain1) {
            ((FrameMain1) window).refreshSemuaPanel();
        }
    }

    public void jamOtomatis() {
        Locale lokal = new Locale("id", "ID");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEEE. hh.mm a", lokal);

        Runnable perbaruTeks = () -> {
            String hasil = LocalDateTime.now().format(formatter);
            
            jJam.setText(hasil);
        };  
        perbaruTeks.run();    
                new Timer(1000, e -> perbaruTeks.run()).start();
    }

    private void loadTable() {

        // Tabel buku belum dikembalikan
        tBelumDikembalikan.setModel(new DefaultTableModel(
                null,
                new String[]{
                    "ID Peminjaman",
                    "Nama Siswa",
                    "Jenis Peminjaman",
                    "Judul Buku",
                    "Jumlah",
                    "Tanggal Pinjam",
                    "Jatuh Tempo"
                }
        ));

        // Tabel koleksi buku
        tKoleksiBuku.setModel(new DefaultTableModel(
                null,
                new String[]{
                    "Kode Buku",
                    "Judul Buku",
                    "Tahun Terbit",
                    "Stok",
                    "Kategori"
                }
        ));

        // Tabel peminjaman terbaru
        tPeminjamanTerbaru.setModel(new DefaultTableModel(
                null,
                new String[]{
                    "ID Peminjaman",
                    "Nama Siswa",
                    "Jenis Peminjaman",
                    "Tanggal Pinjam",
                    "Jatuh Tempo",
                    "Status"
                }
        ));

    }

    private void tampilDashboard() {
        String sql = "{CALL sp_dashboard_perpustakaan()}";

        Connection conn = koneksi.getConnection();

        if (conn == null) {
            JOptionPane.showMessageDialog(this, "Koneksi database gagal!");
            return;
        }

        try (CallableStatement cs = conn.prepareCall(sql)) {

            boolean hasil = cs.execute();

            // 1. Mengisi 4 kartu statistik
            if (hasil) {
                try (ResultSet rs = cs.getResultSet()) {
                    if (rs.next()) {
                        lTotalBuku.setText(rs.getString("total_buku"));
                        lSedangDipinjam.setText(rs.getString("sedang_dipinjam"));
                        lTerlambat.setText(rs.getString("terlambat"));
                        lSiswaTerdaftar.setText(rs.getString("siswa_terdaftar"));
                    }
                }
            }

            // 2. Tabel buku yang belum dikembalikan
            if (cs.getMoreResults()) {
                try (ResultSet rs = cs.getResultSet()) {
                    DefaultTableModel model
                            = (DefaultTableModel) tBelumDikembalikan.getModel();

                    model.setRowCount(0);

                    while (rs.next()) {
                        model.addRow(new Object[]{
                            rs.getInt("id_peminjaman"),
                            rs.getString("nama_siswa"),
                            rs.getString("jenis_peminjaman"),
                            rs.getString("judul"),
                            rs.getInt("jumlah"),
                            rs.getDate("tgl_pinjam"),
                            rs.getDate("tgl_jatuh_tempo")
                        });
                    }
                }
            }

            // 3. Tabel koleksi buku
            if (cs.getMoreResults()) {
                try (ResultSet rs = cs.getResultSet()) {
                    DefaultTableModel model
                            = (DefaultTableModel) tKoleksiBuku.getModel();

                    model.setRowCount(0);

                    while (rs.next()) {
                        model.addRow(new Object[]{
                            rs.getString("kode_buku"),
                            rs.getString("judul"),
                            rs.getInt("tahun_terbit"),
                            rs.getInt("stok"),
                            rs.getString("nama_kategori")
                        });
                    }
                }
            }

            // 4. Tabel peminjaman terbaru
            if (cs.getMoreResults()) {
                try (ResultSet rs = cs.getResultSet()) {
                    DefaultTableModel model
                            = (DefaultTableModel) tPeminjamanTerbaru.getModel();

                    model.setRowCount(0);

                    while (rs.next()) {
                        model.addRow(new Object[]{
                            rs.getString("id_peminjaman"),
                            rs.getString("nama_siswa"),
                            rs.getString("jenis_peminjaman"),
                            rs.getDate("tgl_pinjam"),
                            rs.getDate("tgl_jatuh_tempo"),
                            rs.getString("status")
                        });
                    }
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal memuat dashboard: " + e.getMessage()
            );
        }
    

    try (CallableStatement cs = conn.prepareCall(sql)) {

        boolean hasil = cs.execute();

        // 1. Mengisi 4 kartu statistik
        if (hasil) {
            try (ResultSet rs = cs.getResultSet()) {
                if (rs.next()) {
                    lTotalBuku.setText(rs.getString("total_buku"));
                    lSedangDipinjam.setText(rs.getString("sedang_dipinjam"));
                    lTerlambat.setText(rs.getString("terlambat"));
                    lSiswaTerdaftar.setText(rs.getString("siswa_terdaftar"));
                }
            }
        }

        // 2. Tabel buku yang belum dikembalikan
        if (cs.getMoreResults()) {
            try (ResultSet rs = cs.getResultSet()) {
                DefaultTableModel model =
                    (DefaultTableModel) tBelumDikembalikan.getModel();

                model.setRowCount(0);

                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getString("id_peminjaman"),
                        rs.getString("nama_siswa"),
                        rs.getString("jenis_peminjaman"),
                        rs.getString("judul"),
                        rs.getInt("jumlah"),
                        rs.getDate("tgl_pinjam"),
                        rs.getDate("tgl_jatuh_tempo")
                    });
                }
            }
        }

        // 3. Tabel koleksi buku
        if (cs.getMoreResults()) {
            try (ResultSet rs = cs.getResultSet()) {
                DefaultTableModel model =
                    (DefaultTableModel) tKoleksiBuku.getModel();

                model.setRowCount(0);

                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getString("kode_buku"),
                        rs.getString("judul"),
                        rs.getInt("tahun_terbit"),
                        rs.getInt("stok"),
                        rs.getString("nama_kategori")
                    });
                }
            }
        }

        // 4. Tabel peminjaman terbaru
        if (cs.getMoreResults()) {
            try (ResultSet rs = cs.getResultSet()) {
                DefaultTableModel model =
                    (DefaultTableModel) tPeminjamanTerbaru.getModel();

                model.setRowCount(0);

                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getString("id_peminjaman"),
                        rs.getString("nama_siswa"),
                        rs.getString("jenis_peminjaman"),
                        rs.getDate("tgl_pinjam"),
                        rs.getDate("tgl_jatuh_tempo"),
                        rs.getString("status")
                    });
                }
            }
        }

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(
            this,
            "Gagal memuat dashboard: " + e.getMessage()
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

        jPanel1 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jNama = new javax.swing.JLabel();
        jJam = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        panelCustom31 = new custom.PanelCustom();
        panelCustom32 = new custom.PanelCustom();
        panelCustom2 = new custom.PanelCustom();
        panelCustom25 = new custom.PanelCustom();
        jPanel11 = new javax.swing.JPanel();
        jPanel24 = new javax.swing.JPanel();
        jPanel23 = new javax.swing.JPanel();
        panelCustom14 = new custom.PanelCustom();
        panelCustom5 = new custom.PanelCustom();
        jLabel6 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        panelCustom6 = new custom.PanelCustom();
        lTotalBuku = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jPanel16 = new javax.swing.JPanel();
        panelCustom7 = new custom.PanelCustom();
        panelCustom8 = new custom.PanelCustom();
        lSedangDipinjam = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        panelCustom15 = new custom.PanelCustom();
        jLabel16 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        jPanel18 = new javax.swing.JPanel();
        panelCustom9 = new custom.PanelCustom();
        panelCustom18 = new custom.PanelCustom();
        lTerlambat = new javax.swing.JLabel();
        jLabel21 = new javax.swing.JLabel();
        panelCustom19 = new custom.PanelCustom();
        jLabel22 = new javax.swing.JLabel();
        jLabel23 = new javax.swing.JLabel();
        jPanel20 = new javax.swing.JPanel();
        panelCustom10 = new custom.PanelCustom();
        panelCustom20 = new custom.PanelCustom();
        lSiswaTerdaftar = new javax.swing.JLabel();
        jLabel26 = new javax.swing.JLabel();
        panelCustom21 = new custom.PanelCustom();
        jLabel27 = new javax.swing.JLabel();
        jLabel28 = new javax.swing.JLabel();
        panelCustom33 = new custom.PanelCustom();
        panelCustom1 = new custom.PanelCustom();
        panelCustom26 = new custom.PanelCustom();
        panelCustom11 = new custom.PanelCustom();
        panelCustom16 = new custom.PanelCustom();
        panelCustom12 = new custom.PanelCustom();
        jLabel9 = new javax.swing.JLabel();
        panelCustom13 = new custom.PanelCustom();
        panelCustom17 = new custom.PanelCustom();
        jScrollPane2 = new javax.swing.JScrollPane();
        tPeminjamanTerbaru = new javax.swing.JTable();
        panelCustom27 = new custom.PanelCustom();
        panelCustom3 = new custom.PanelCustom();
        panelCustom34 = new custom.PanelCustom();
        panelCustom35 = new custom.PanelCustom();
        jLabel13 = new javax.swing.JLabel();
        panelCustom36 = new custom.PanelCustom();
        panelCustom37 = new custom.PanelCustom();
        jScrollPane5 = new javax.swing.JScrollPane();
        tBelumDikembalikan = new javax.swing.JTable();
        panelCustom4 = new custom.PanelCustom();
        panelCustom22 = new custom.PanelCustom();
        jLabel10 = new javax.swing.JLabel();
        panelCustom29 = new custom.PanelCustom();
        panelCustom23 = new custom.PanelCustom();
        jScrollPane3 = new javax.swing.JScrollPane();
        tKoleksiBuku = new javax.swing.JTable();
        panelCustom24 = new custom.PanelCustom();

        setBackground(new java.awt.Color(221, 240, 251));
        setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(221, 240, 251), 30));
        setMinimumSize(new java.awt.Dimension(1024, 737));
        setPreferredSize(new java.awt.Dimension(1024, 737));
        setLayout(new java.awt.BorderLayout());

        jPanel1.setBackground(new java.awt.Color(221, 240, 251));
        jPanel1.setMinimumSize(new java.awt.Dimension(1024, 80));
        jPanel1.setPreferredSize(new java.awt.Dimension(1024, 120));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        jLabel2.setText("Hallo,");

        jNama.setFont(new java.awt.Font("Segoe UI", 0, 36)); // NOI18N
        jNama.setText("Pengguna");

        jJam.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jJam.setText("Selasa, 10.00 AM");

        jLabel12.setFont(new java.awt.Font("Segoe UI", 0, 36)); // NOI18N
        jLabel12.setText("!");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jJam)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jNama)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel12)))
                .addContainerGap(732, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel2)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jNama, javax.swing.GroupLayout.Alignment.TRAILING)
                        .addComponent(jLabel12)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jJam)
                .addContainerGap(41, Short.MAX_VALUE))
        );

        add(jPanel1, java.awt.BorderLayout.NORTH);

        panelCustom31.setLayout(new java.awt.BorderLayout());

        panelCustom32.setPreferredSize(new java.awt.Dimension(964, 168));
        panelCustom32.setLayout(new java.awt.BorderLayout());

        panelCustom2.setBackground(new java.awt.Color(221, 240, 251));
        panelCustom2.setLayout(new java.awt.BorderLayout());

        panelCustom25.setPreferredSize(new java.awt.Dimension(964, 180));
        panelCustom25.setLayout(new java.awt.BorderLayout());

        jPanel11.setPreferredSize(new java.awt.Dimension(1024, 187));
        jPanel11.setLayout(new java.awt.CardLayout());

        jPanel24.setBackground(new java.awt.Color(221, 240, 251));
        jPanel24.setMinimumSize(new java.awt.Dimension(1024, 152));
        jPanel24.setPreferredSize(new java.awt.Dimension(1024, 150));
        jPanel24.setLayout(new java.awt.GridLayout(1, 4, 35, 0));

        jPanel23.setBackground(new java.awt.Color(221, 240, 251));
        jPanel23.setMinimumSize(new java.awt.Dimension(200, 152));
        jPanel23.setOpaque(false);
        jPanel23.setPreferredSize(new java.awt.Dimension(200, 152));
        jPanel23.setLayout(new java.awt.BorderLayout());

        panelCustom14.setMinimumSize(new java.awt.Dimension(766, 150));
        panelCustom14.setPreferredSize(new java.awt.Dimension(766, 150));
        panelCustom14.setRoundBottomLeft(75);
        panelCustom14.setRoundBottomRight(75);
        panelCustom14.setRoundTopLeft(75);
        panelCustom14.setRoundTopRight(75);
        panelCustom14.setLayout(new java.awt.BorderLayout());

        panelCustom5.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom5.setPreferredSize(new java.awt.Dimension(222, 60));
        panelCustom5.setRoundTopLeft(30);
        panelCustom5.setRoundTopRight(30);

        jLabel6.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/total_buku.png"))); // NOI18N

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel11.setText("Total buku");

        javax.swing.GroupLayout panelCustom5Layout = new javax.swing.GroupLayout(panelCustom5);
        panelCustom5.setLayout(panelCustom5Layout);
        panelCustom5Layout.setHorizontalGroup(
            panelCustom5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom5Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel11)
                .addContainerGap(69, Short.MAX_VALUE))
        );
        panelCustom5Layout.setVerticalGroup(
            panelCustom5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom5Layout.createSequentialGroup()
                .addGroup(panelCustom5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelCustom5Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel6))
                    .addGroup(panelCustom5Layout.createSequentialGroup()
                        .addGap(22, 22, 22)
                        .addComponent(jLabel11)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        panelCustom14.add(panelCustom5, java.awt.BorderLayout.PAGE_START);

        panelCustom6.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom6.setRoundBottomLeft(30);
        panelCustom6.setRoundBottomRight(30);

        lTotalBuku.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        lTotalBuku.setText("50");

        jLabel7.setForeground(new java.awt.Color(102, 102, 102));
        jLabel7.setText("buku terdaftar");

        javax.swing.GroupLayout panelCustom6Layout = new javax.swing.GroupLayout(panelCustom6);
        panelCustom6.setLayout(panelCustom6Layout);
        panelCustom6Layout.setHorizontalGroup(
            panelCustom6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom6Layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addGroup(panelCustom6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel7)
                    .addComponent(lTotalBuku, javax.swing.GroupLayout.PREFERRED_SIZE, 178, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(13, Short.MAX_VALUE))
        );
        panelCustom6Layout.setVerticalGroup(
            panelCustom6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom6Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lTotalBuku, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel7)
                .addContainerGap(19, Short.MAX_VALUE))
        );

        panelCustom14.add(panelCustom6, java.awt.BorderLayout.CENTER);

        jPanel23.add(panelCustom14, java.awt.BorderLayout.PAGE_START);

        jPanel24.add(jPanel23);

        jPanel16.setBackground(new java.awt.Color(221, 240, 251));
        jPanel16.setMinimumSize(new java.awt.Dimension(200, 152));
        jPanel16.setOpaque(false);
        jPanel16.setPreferredSize(new java.awt.Dimension(200, 152));
        jPanel16.setLayout(new java.awt.BorderLayout());

        panelCustom7.setBackground(new java.awt.Color(221, 240, 251));
        panelCustom7.setMinimumSize(new java.awt.Dimension(766, 150));
        panelCustom7.setPreferredSize(new java.awt.Dimension(766, 150));
        panelCustom7.setLayout(new java.awt.BorderLayout());

        panelCustom8.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom8.setRoundBottomLeft(30);
        panelCustom8.setRoundBottomRight(30);

        lSedangDipinjam.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        lSedangDipinjam.setText("30");

        jLabel8.setForeground(new java.awt.Color(102, 102, 102));
        jLabel8.setText("buku sedang dipinjam");

        javax.swing.GroupLayout panelCustom8Layout = new javax.swing.GroupLayout(panelCustom8);
        panelCustom8.setLayout(panelCustom8Layout);
        panelCustom8Layout.setHorizontalGroup(
            panelCustom8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom8Layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addGroup(panelCustom8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel8)
                    .addComponent(lSedangDipinjam, javax.swing.GroupLayout.PREFERRED_SIZE, 178, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(13, Short.MAX_VALUE))
        );
        panelCustom8Layout.setVerticalGroup(
            panelCustom8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom8Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lSedangDipinjam, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel8)
                .addContainerGap(19, Short.MAX_VALUE))
        );

        panelCustom7.add(panelCustom8, java.awt.BorderLayout.CENTER);

        panelCustom15.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom15.setPreferredSize(new java.awt.Dimension(222, 60));
        panelCustom15.setRoundTopLeft(30);
        panelCustom15.setRoundTopRight(30);

        jLabel16.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/sedang_dipinjam.png"))); // NOI18N

        jLabel17.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel17.setText("Sedang Dipinjam");

        javax.swing.GroupLayout panelCustom15Layout = new javax.swing.GroupLayout(panelCustom15);
        panelCustom15.setLayout(panelCustom15Layout);
        panelCustom15Layout.setHorizontalGroup(
            panelCustom15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom15Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel16)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel17)
                .addContainerGap(26, Short.MAX_VALUE))
        );
        panelCustom15Layout.setVerticalGroup(
            panelCustom15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom15Layout.createSequentialGroup()
                .addGroup(panelCustom15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelCustom15Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel16))
                    .addGroup(panelCustom15Layout.createSequentialGroup()
                        .addGap(22, 22, 22)
                        .addComponent(jLabel17)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        panelCustom7.add(panelCustom15, java.awt.BorderLayout.PAGE_START);

        jPanel16.add(panelCustom7, java.awt.BorderLayout.PAGE_START);

        jPanel24.add(jPanel16);

        jPanel18.setBackground(new java.awt.Color(221, 240, 251));
        jPanel18.setMinimumSize(new java.awt.Dimension(200, 152));
        jPanel18.setOpaque(false);
        jPanel18.setPreferredSize(new java.awt.Dimension(200, 152));
        jPanel18.setLayout(new java.awt.BorderLayout());

        panelCustom9.setBackground(new java.awt.Color(221, 240, 251));
        panelCustom9.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(242, 242, 242), 0));
        panelCustom9.setMinimumSize(new java.awt.Dimension(766, 150));
        panelCustom9.setPreferredSize(new java.awt.Dimension(766, 150));
        panelCustom9.setLayout(new java.awt.BorderLayout());

        panelCustom18.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom18.setRoundBottomLeft(30);
        panelCustom18.setRoundBottomRight(30);

        lTerlambat.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        lTerlambat.setText("2");

        jLabel21.setForeground(new java.awt.Color(102, 102, 102));
        jLabel21.setText("melewati jatuh tempo");

        javax.swing.GroupLayout panelCustom18Layout = new javax.swing.GroupLayout(panelCustom18);
        panelCustom18.setLayout(panelCustom18Layout);
        panelCustom18Layout.setHorizontalGroup(
            panelCustom18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom18Layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addGroup(panelCustom18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel21)
                    .addComponent(lTerlambat, javax.swing.GroupLayout.PREFERRED_SIZE, 178, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(13, Short.MAX_VALUE))
        );
        panelCustom18Layout.setVerticalGroup(
            panelCustom18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom18Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lTerlambat, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel21)
                .addContainerGap(19, Short.MAX_VALUE))
        );

        panelCustom9.add(panelCustom18, java.awt.BorderLayout.CENTER);

        panelCustom19.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom19.setPreferredSize(new java.awt.Dimension(222, 60));
        panelCustom19.setRoundTopLeft(30);
        panelCustom19.setRoundTopRight(30);

        jLabel22.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/terlambat.png"))); // NOI18N

        jLabel23.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel23.setText("Terlambat");

        javax.swing.GroupLayout panelCustom19Layout = new javax.swing.GroupLayout(panelCustom19);
        panelCustom19.setLayout(panelCustom19Layout);
        panelCustom19Layout.setHorizontalGroup(
            panelCustom19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom19Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel22)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel23)
                .addContainerGap(71, Short.MAX_VALUE))
        );
        panelCustom19Layout.setVerticalGroup(
            panelCustom19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom19Layout.createSequentialGroup()
                .addGroup(panelCustom19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelCustom19Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel22))
                    .addGroup(panelCustom19Layout.createSequentialGroup()
                        .addGap(22, 22, 22)
                        .addComponent(jLabel23)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        panelCustom9.add(panelCustom19, java.awt.BorderLayout.PAGE_START);

        jPanel18.add(panelCustom9, java.awt.BorderLayout.PAGE_START);

        jPanel24.add(jPanel18);

        jPanel20.setBackground(new java.awt.Color(221, 240, 251));
        jPanel20.setMinimumSize(new java.awt.Dimension(200, 152));
        jPanel20.setOpaque(false);
        jPanel20.setPreferredSize(new java.awt.Dimension(200, 152));
        jPanel20.setLayout(new java.awt.BorderLayout());

        panelCustom10.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom10.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(242, 242, 242), 0));
        panelCustom10.setMinimumSize(new java.awt.Dimension(766, 150));
        panelCustom10.setPreferredSize(new java.awt.Dimension(766, 150));
        panelCustom10.setRoundBottomLeft(30);
        panelCustom10.setRoundBottomRight(30);
        panelCustom10.setRoundTopLeft(30);
        panelCustom10.setRoundTopRight(30);
        panelCustom10.setLayout(new java.awt.BorderLayout());

        panelCustom20.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom20.setRoundBottomLeft(30);
        panelCustom20.setRoundBottomRight(30);

        lSiswaTerdaftar.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        lSiswaTerdaftar.setText("50");

        jLabel26.setForeground(new java.awt.Color(102, 102, 102));
        jLabel26.setText("siswa aktif");

        javax.swing.GroupLayout panelCustom20Layout = new javax.swing.GroupLayout(panelCustom20);
        panelCustom20.setLayout(panelCustom20Layout);
        panelCustom20Layout.setHorizontalGroup(
            panelCustom20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom20Layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addGroup(panelCustom20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel26)
                    .addComponent(lSiswaTerdaftar, javax.swing.GroupLayout.PREFERRED_SIZE, 178, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(13, Short.MAX_VALUE))
        );
        panelCustom20Layout.setVerticalGroup(
            panelCustom20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom20Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lSiswaTerdaftar, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel26)
                .addContainerGap(19, Short.MAX_VALUE))
        );

        panelCustom10.add(panelCustom20, java.awt.BorderLayout.CENTER);

        panelCustom21.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom21.setPreferredSize(new java.awt.Dimension(222, 60));
        panelCustom21.setRoundTopLeft(30);
        panelCustom21.setRoundTopRight(30);

        jLabel27.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/siswa_terdaftar.png"))); // NOI18N

        jLabel28.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel28.setText("Siswa Terdaftar");

        javax.swing.GroupLayout panelCustom21Layout = new javax.swing.GroupLayout(panelCustom21);
        panelCustom21.setLayout(panelCustom21Layout);
        panelCustom21Layout.setHorizontalGroup(
            panelCustom21Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom21Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel27)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel28)
                .addContainerGap(36, Short.MAX_VALUE))
        );
        panelCustom21Layout.setVerticalGroup(
            panelCustom21Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom21Layout.createSequentialGroup()
                .addGroup(panelCustom21Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelCustom21Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel27))
                    .addGroup(panelCustom21Layout.createSequentialGroup()
                        .addGap(22, 22, 22)
                        .addComponent(jLabel28)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        panelCustom10.add(panelCustom21, java.awt.BorderLayout.PAGE_START);

        jPanel20.add(panelCustom10, java.awt.BorderLayout.PAGE_START);

        jPanel24.add(jPanel20);

        jPanel11.add(jPanel24, "card2");

        panelCustom25.add(jPanel11, java.awt.BorderLayout.CENTER);

        panelCustom2.add(panelCustom25, java.awt.BorderLayout.PAGE_START);

        panelCustom32.add(panelCustom2, java.awt.BorderLayout.CENTER);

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
        panelCustom26.setLayout(new java.awt.BorderLayout());

        panelCustom11.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom11.setPreferredSize(new java.awt.Dimension(472, 370));
        panelCustom11.setRoundBottomLeft(30);
        panelCustom11.setRoundBottomRight(30);
        panelCustom11.setRoundTopLeft(30);
        panelCustom11.setRoundTopRight(30);
        panelCustom11.setLayout(new java.awt.BorderLayout());

        panelCustom16.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom16.setPreferredSize(new java.awt.Dimension(472, 450));
        panelCustom16.setRoundTopLeft(30);
        panelCustom16.setRoundTopRight(30);
        panelCustom16.setLayout(new java.awt.BorderLayout());

        panelCustom12.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom12.setMinimumSize(new java.awt.Dimension(100, 40));
        panelCustom12.setPreferredSize(new java.awt.Dimension(964, 40));
        panelCustom12.setRoundTopLeft(30);
        panelCustom12.setRoundTopRight(30);

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel9.setText("Peminjaman Terbaru");

        javax.swing.GroupLayout panelCustom12Layout = new javax.swing.GroupLayout(panelCustom12);
        panelCustom12.setLayout(panelCustom12Layout);
        panelCustom12Layout.setHorizontalGroup(
            panelCustom12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom12Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(jLabel9)
                .addContainerGap(293, Short.MAX_VALUE))
        );
        panelCustom12Layout.setVerticalGroup(
            panelCustom12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelCustom12Layout.createSequentialGroup()
                .addGap(0, 20, Short.MAX_VALUE)
                .addComponent(jLabel9))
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

        tPeminjamanTerbaru.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane2.setViewportView(tPeminjamanTerbaru);

        panelCustom17.add(jScrollPane2, "card2");

        panelCustom13.add(panelCustom17, java.awt.BorderLayout.CENTER);

        panelCustom16.add(panelCustom13, java.awt.BorderLayout.CENTER);

        panelCustom11.add(panelCustom16, java.awt.BorderLayout.CENTER);

        panelCustom26.add(panelCustom11, java.awt.BorderLayout.CENTER);

        panelCustom1.add(panelCustom26);

        panelCustom27.setBackground(new java.awt.Color(221, 240, 251));
        panelCustom27.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(221, 240, 251), 0));
        panelCustom27.setPreferredSize(new java.awt.Dimension(492, 388));
        panelCustom27.setRoundBottomLeft(30);
        panelCustom27.setRoundBottomRight(30);
        panelCustom27.setRoundTopLeft(30);
        panelCustom27.setRoundTopRight(30);
        panelCustom27.setLayout(new java.awt.BorderLayout(0, 25));

        panelCustom3.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom3.setPreferredSize(new java.awt.Dimension(492, 194));
        panelCustom3.setRoundBottomLeft(30);
        panelCustom3.setRoundBottomRight(30);
        panelCustom3.setRoundTopLeft(30);
        panelCustom3.setRoundTopRight(30);
        panelCustom3.setLayout(new java.awt.BorderLayout());

        panelCustom34.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom34.setPreferredSize(new java.awt.Dimension(492, 178));
        panelCustom34.setRoundBottomLeft(30);
        panelCustom34.setRoundBottomRight(30);
        panelCustom34.setRoundTopLeft(30);
        panelCustom34.setRoundTopRight(30);
        panelCustom34.setLayout(new java.awt.BorderLayout());

        panelCustom35.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom35.setMinimumSize(new java.awt.Dimension(100, 40));
        panelCustom35.setPreferredSize(new java.awt.Dimension(964, 40));
        panelCustom35.setRoundTopLeft(30);
        panelCustom35.setRoundTopRight(30);

        jLabel13.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel13.setText("Belum Dikembalikan");

        javax.swing.GroupLayout panelCustom35Layout = new javax.swing.GroupLayout(panelCustom35);
        panelCustom35.setLayout(panelCustom35Layout);
        panelCustom35Layout.setHorizontalGroup(
            panelCustom35Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom35Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jLabel13)
                .addContainerGap(301, Short.MAX_VALUE))
        );
        panelCustom35Layout.setVerticalGroup(
            panelCustom35Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelCustom35Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel13, javax.swing.GroupLayout.DEFAULT_SIZE, 28, Short.MAX_VALUE)
                .addContainerGap())
        );

        panelCustom34.add(panelCustom35, java.awt.BorderLayout.PAGE_START);

        panelCustom36.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom36.setRoundBottomLeft(30);
        panelCustom36.setRoundBottomRight(30);
        panelCustom36.setLayout(new java.awt.BorderLayout());

        panelCustom37.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255), 7));
        panelCustom37.setPreferredSize(new java.awt.Dimension(472, 300));
        panelCustom37.setLayout(new java.awt.CardLayout());

        jScrollPane5.setPreferredSize(new java.awt.Dimension(100, 490));

        tBelumDikembalikan.setModel(new javax.swing.table.DefaultTableModel(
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
        tBelumDikembalikan.setMinimumSize(new java.awt.Dimension(300, 100));
        tBelumDikembalikan.setPreferredSize(new java.awt.Dimension(300, 100));
        jScrollPane5.setViewportView(tBelumDikembalikan);

        panelCustom37.add(jScrollPane5, "card2");

        panelCustom36.add(panelCustom37, java.awt.BorderLayout.PAGE_START);

        panelCustom34.add(panelCustom36, java.awt.BorderLayout.CENTER);

        panelCustom3.add(panelCustom34, java.awt.BorderLayout.CENTER);

        panelCustom27.add(panelCustom3, java.awt.BorderLayout.CENTER);

        panelCustom4.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom4.setMinimumSize(new java.awt.Dimension(492, 178));
        panelCustom4.setPreferredSize(new java.awt.Dimension(492, 194));
        panelCustom4.setRoundBottomLeft(30);
        panelCustom4.setRoundBottomRight(30);
        panelCustom4.setRoundTopLeft(30);
        panelCustom4.setRoundTopRight(30);
        panelCustom4.setLayout(new java.awt.BorderLayout());

        panelCustom22.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom22.setMinimumSize(new java.awt.Dimension(100, 40));
        panelCustom22.setPreferredSize(new java.awt.Dimension(964, 40));
        panelCustom22.setRoundTopLeft(30);
        panelCustom22.setRoundTopRight(30);

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel10.setText("Koleksi Buku");

        javax.swing.GroupLayout panelCustom22Layout = new javax.swing.GroupLayout(panelCustom22);
        panelCustom22.setLayout(panelCustom22Layout);
        panelCustom22Layout.setHorizontalGroup(
            panelCustom22Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom22Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jLabel10)
                .addContainerGap(354, Short.MAX_VALUE))
        );
        panelCustom22Layout.setVerticalGroup(
            panelCustom22Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelCustom22Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel10, javax.swing.GroupLayout.DEFAULT_SIZE, 28, Short.MAX_VALUE)
                .addContainerGap())
        );

        panelCustom4.add(panelCustom22, java.awt.BorderLayout.PAGE_START);

        panelCustom29.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom29.setRoundBottomLeft(30);
        panelCustom29.setRoundBottomRight(30);
        panelCustom29.setLayout(new java.awt.BorderLayout());

        panelCustom23.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255), 7));
        panelCustom23.setMinimumSize(new java.awt.Dimension(472, 120));
        panelCustom23.setPreferredSize(new java.awt.Dimension(472, 120));
        panelCustom23.setLayout(new java.awt.CardLayout());

        jScrollPane3.setMinimumSize(new java.awt.Dimension(100, 490));
        jScrollPane3.setPreferredSize(new java.awt.Dimension(100, 490));

        tKoleksiBuku.setModel(new javax.swing.table.DefaultTableModel(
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
        tKoleksiBuku.setPreferredSize(new java.awt.Dimension(300, 100));
        jScrollPane3.setViewportView(tKoleksiBuku);

        panelCustom23.add(jScrollPane3, "card2");

        panelCustom29.add(panelCustom23, java.awt.BorderLayout.PAGE_START);

        panelCustom4.add(panelCustom29, java.awt.BorderLayout.CENTER);

        panelCustom27.add(panelCustom4, java.awt.BorderLayout.PAGE_START);

        panelCustom1.add(panelCustom27);

        panelCustom33.add(panelCustom1, "card2");

        javax.swing.GroupLayout panelCustom24Layout = new javax.swing.GroupLayout(panelCustom24);
        panelCustom24.setLayout(panelCustom24Layout);
        panelCustom24Layout.setHorizontalGroup(
            panelCustom24Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 950, Short.MAX_VALUE)
        );
        panelCustom24Layout.setVerticalGroup(
            panelCustom24Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 572, Short.MAX_VALUE)
        );

        panelCustom33.add(panelCustom24, "card3");

        panelCustom31.add(panelCustom33, java.awt.BorderLayout.CENTER);

        add(panelCustom31, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel jJam;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JLabel jNama;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel16;
    private javax.swing.JPanel jPanel18;
    private javax.swing.JPanel jPanel20;
    private javax.swing.JPanel jPanel23;
    private javax.swing.JPanel jPanel24;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JLabel lSedangDipinjam;
    private javax.swing.JLabel lSiswaTerdaftar;
    private javax.swing.JLabel lTerlambat;
    private javax.swing.JLabel lTotalBuku;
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
    private custom.PanelCustom panelCustom19;
    private custom.PanelCustom panelCustom2;
    private custom.PanelCustom panelCustom20;
    private custom.PanelCustom panelCustom21;
    private custom.PanelCustom panelCustom22;
    private custom.PanelCustom panelCustom23;
    private custom.PanelCustom panelCustom24;
    private custom.PanelCustom panelCustom25;
    private custom.PanelCustom panelCustom26;
    private custom.PanelCustom panelCustom27;
    private custom.PanelCustom panelCustom29;
    private custom.PanelCustom panelCustom3;
    private custom.PanelCustom panelCustom31;
    private custom.PanelCustom panelCustom32;
    private custom.PanelCustom panelCustom33;
    private custom.PanelCustom panelCustom34;
    private custom.PanelCustom panelCustom35;
    private custom.PanelCustom panelCustom36;
    private custom.PanelCustom panelCustom37;
    private custom.PanelCustom panelCustom4;
    private custom.PanelCustom panelCustom5;
    private custom.PanelCustom panelCustom6;
    private custom.PanelCustom panelCustom7;
    private custom.PanelCustom panelCustom8;
    private custom.PanelCustom panelCustom9;
    private javax.swing.JTable tBelumDikembalikan;
    private javax.swing.JTable tKoleksiBuku;
    private javax.swing.JTable tPeminjamanTerbaru;
    // End of variables declaration//GEN-END:variables
}
