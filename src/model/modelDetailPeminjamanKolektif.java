package model;

import config.koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class modelDetailPeminjamanKolektif {
    private String idDetail, kodeBuku, idPeminjaman;
    private int jumlah;

    public modelDetailPeminjamanKolektif() {
        this.idDetail = UUID.randomUUID().toString();
    }

    public modelDetailPeminjamanKolektif(String idDetail, int jumlah, String kodeBuku, String idPeminjaman) {
        this.idDetail = idDetail;
        this.jumlah = jumlah;
        this.kodeBuku = kodeBuku;
        this.idPeminjaman = idPeminjaman;
    }

    public String getIdDetail() {
        return idDetail;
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

    
    
    public boolean tambah() {
        String sql = "INSERT INTO detail_peminjaman_kolektif VALUES (?,?,?,?)";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idDetail);
            ps.setInt(2, jumlah);
            ps.setString(3, kodeBuku);
            ps.setString(4, idPeminjaman);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(null, "Gagal tambah detail: " + e.getMessage());
            return false;
        }
    }
    
    // UBAH - Bop benerin, id_detail jangan di-update, cuma jadi WHERE
    public boolean ubah() {
        String sql = "UPDATE detail_peminjaman_kolektif SET jumlah=?, kode_buku=?, id_peminjaman=? WHERE id_detail_pinjam=?";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, jumlah);
            ps.setString(2, kodeBuku);
            ps.setString(3, idPeminjaman);
            ps.setString(4, idDetail); // ini buat WHERE
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
            return false;
        }
    }
    
    // HAPUS - Bop benerin, harusnya pake idDetail bukan idPeminjaman
    public boolean hapus() {
        String sql = "DELETE FROM detail_peminjaman_kolektif WHERE id_detail_pinjam=?";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idDetail);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(null, "Gagal hapus detail: " + e.getMessage());
            return false;
        } 
    }

    // HAPUS SEMUA DETAIL PUNYA 1 PEMINJAMAN
    public boolean hapusByPeminjaman(String idPeminjaman) {
        String sql = "DELETE FROM detail_peminjaman_kolektif WHERE id_peminjaman=?";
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
    
    // TAMPIL SEMUA - udah Bop benerin yang ke-double tadi
    public List<modelDetailPeminjamanKolektif> tampilSemua() {
        List<modelDetailPeminjamanKolektif> daftar = new ArrayList<>();
        String sql = "SELECT id_detail_pinjam, jumlah, kode_buku, id_peminjaman "
                + "FROM detail_peminjaman_kolektif "
                + "ORDER BY kode_buku ASC";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                modelDetailPeminjamanKolektif detail = new modelDetailPeminjamanKolektif(
                        rs.getString("id_detail_pinjam"),
                        rs.getInt("jumlah"),
                        rs.getString("kode_buku"),
                        rs.getString("id_peminjaman")
                );
                daftar.add(detail);
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan detail peminjaman: " + e.getMessage());
        }
        return daftar;
    }

    // TAMPIL PER 1 PEMINJAMAN
    public List<modelDetailPeminjamanKolektif> tampilByPeminjaman(String idPeminjaman) {
        List<modelDetailPeminjamanKolektif> daftar = new ArrayList<>();
        String sql = "SELECT id_detail_pinjam, jumlah, kode_buku, id_peminjaman "
                + "FROM detail_peminjaman_kolektif "
                + "WHERE id_peminjaman = ? "
                + "ORDER BY kode_buku ASC";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idPeminjaman);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                modelDetailPeminjamanKolektif detail = new modelDetailPeminjamanKolektif(
                        rs.getString("id_detail_pinjam"),
                        rs.getInt("jumlah"),
                        rs.getString("kode_buku"),
                        rs.getString("id_peminjaman")
                );
                daftar.add(detail);
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan detail: " + e.getMessage());
        }
        return daftar;
    }
}