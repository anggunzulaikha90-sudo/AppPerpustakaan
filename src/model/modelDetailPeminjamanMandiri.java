/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import config.koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 *
 * @author ANGGUN Z
 */
public class modelDetailPeminjamanMandiri {
    private String idDetail, kodeBuku, idPeminjaman, statusKembali; 
    private int jumlah;

    public modelDetailPeminjamanMandiri() {
    }

    public modelDetailPeminjamanMandiri(String idDetail, String kodeBuku, int jumlah, String idPeminjaman, String statusKembali) {
        this.idDetail = idDetail;
        this.kodeBuku = kodeBuku;
        this.jumlah = jumlah;
        this.idPeminjaman = idPeminjaman;
        this.statusKembali = statusKembali;
        
    }

    public modelDetailPeminjamanMandiri(String kodeBuku, int jumlah) {
        this.kodeBuku = kodeBuku;
        this.jumlah = jumlah;
    }

    

    public String getStatusKembali() {
        return statusKembali;
    }

    public void setStatusKembali(String statusKembali) {
        this.statusKembali = statusKembali;
    }

    public String getIdDetail() {
        return idDetail;
    }

    public void setIdDetail() {
        this.idDetail = UUID.randomUUID().toString();
    }
    
    public void setIdDetail(String idDetail) {
        this.idDetail = idDetail;
    }
    
    public String getKodeBuku() {
        return kodeBuku;
    }

    public void setKodeBuku(String kodeBuku) {
        this.kodeBuku = kodeBuku;
    }

    public String getIdPeminjaman() {
        return idPeminjaman;
    }

    public void setIdPeminjaman(String idPeminjaman) {
        this.idPeminjaman = idPeminjaman;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        this.jumlah = jumlah;
    }
    
     // Method tambah()
    public boolean tambah() {
        String sql = "INSERT INTO detail_peminjaman_mandiri "
                + "(id_detail_pinjam, kode_buku, jumlah, id_peminjaman, status_kembali) "
                + "VALUES (?, ?, ?, ?, ?)";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idDetail);
            ps.setString(2, kodeBuku);
            ps.setInt(3, jumlah);
            ps.setString(4, idPeminjaman);
            ps.setString(5, statusKembali);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(null, "Gagal tambah detail: " + e.getMessage());
            return false;
        }
        
    }
    
    
    public boolean hapusByIdDetail(String idDetail) {
        String sql = "DELETE FROM detail_peminjaman_mandiri "
                   + "WHERE id_detail_pinjam = ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idDetail);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    // Method hapus()
    public boolean hapusByPeminjaman(String idPeminjaman) {
        String sql = "DELETE FROM detail_peminjaman_mandiri WHERE id_peminjaman = ?";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idPeminjaman);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateStatusByPeminjaman(String idPeminjaman, String statusBaru) {
        String sql = "UPDATE detail_peminjaman_mandiri SET status_kembali = ? "
                + "WHERE id_peminjaman = ?";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, statusBaru);
            ps.setString(2, idPeminjaman);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public String cariNamaBuku(String kodeBuku) {
        String namaBuku = "";

        String sql = "SELECT judul FROM buku WHERE kode_buku = ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, kodeBuku);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                namaBuku = rs.getString("judul");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return namaBuku;
    }
    
    public List<String> daftarBuku(String idPeminjaman) {
        List<String> daftar = new ArrayList<>();
        String sql = "SELECT b.nama_buku, d.jumlah "
        + "FROM detail_peminjaman_mandiri d "
        + "JOIN buku b ON d.kode_buku = b.kode_buku "
        + "WHERE d.id_peminjaman = ? "
        + "ORDER BY b.nama_buku ASC";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idPeminjaman);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                daftar.add(rs.getString("nama_buku") + "  x" + rs.getInt("jumlah")
    );
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan buku: " + e.getMessage());
        }
        return daftar;
    }

    
    // Method tampilSemua()
    public List<modelDetailPeminjamanMandiri> tampilSemua(String idPeminjaman) {
        List<modelDetailPeminjamanMandiri> daftar = new ArrayList<>();

            String sql = "SELECT d.id_detail_pinjam, d.kode_buku, d.jumlah, "
                    + "d.id_peminjaman, d.status_kembali "
                    + "FROM detail_peminjaman_mandiri d "
                    + "WHERE d.id_peminjaman = ? "
                    + "ORDER BY d.kode_buku ASC";

            try {
                Connection conn = koneksi.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, idPeminjaman);

                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    modelDetailPeminjamanMandiri detail = new modelDetailPeminjamanMandiri(
                            rs.getString("id_detail_pinjam"),
                            rs.getString("kode_buku"),
                            rs.getInt("jumlah"),
                            rs.getString("id_peminjaman"),
                            rs.getString("status_kembali")
                    );

                    daftar.add(detail);
                }
            } catch (SQLException e) {
                System.out.println("Gagal menampilkan detail peminjaman: " + e.getMessage());
            }

            return daftar;
    }
    
    public List<String[]> daftarBukuLengkap(String idPeminjaman) {
    List<String[]> daftar = new ArrayList<>();

        String sql = "SELECT kode_buku, jumlah "
                   + "FROM detail_peminjaman_mandiri "
                   + "WHERE id_peminjaman = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, idPeminjaman);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(new String[]{
                        rs.getString("kode_buku"),
                        String.valueOf(rs.getInt("jumlah"))
                    });
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return daftar;
    }
    
    public boolean ubahJumlah(String idDetail, int jumlahBaru) {
        if (jumlahBaru <= 0) {
            return false;
        }

        String sql = "UPDATE detail_peminjaman_mandiri "
                   + "SET jumlah = ? "
                   + "WHERE id_detail_pinjam = ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setInt(1, jumlahBaru);
            ps.setString(2, idDetail);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(
                null, "Gagal mengubah jumlah buku: " + e.getMessage()
            );
            return false;
        }
    }
}
