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
    private String idDetail, kodeBuku, idPeminjaman, statusKembali;
    private int jumlah;

    public modelDetailPeminjamanKolektif() {
        
    }

    public modelDetailPeminjamanKolektif(String idDetail, int jumlah, String 
            kodeBuku, String idPeminjaman, String statusKembali) {
        this.idDetail = idDetail;
        this.jumlah = jumlah;
        this.kodeBuku = kodeBuku;
        this.idPeminjaman = idPeminjaman;
        this.statusKembali = statusKembali;
    }
    
    // Untuk isi keranjang
    public modelDetailPeminjamanKolektif(String kodeBuku, int jumlah) {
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

    
    
    public boolean tambah() {
        String sql = "INSERT INTO detail_peminjaman_kolektif (id_detail_pinjam, jumlah, kode_buku, id_peminjaman, status_kembali) VALUES (?,?,?,?,?)";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idDetail);
            ps.setInt(2, jumlah);
            ps.setString(3, kodeBuku);
            ps.setString(4, idPeminjaman);
            ps.setString(5, statusKembali);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(null, "Gagal tambah detail: " + e.getMessage());
            return false;
        }
    }
    
    
    public boolean ubah() {
        String sql = "UPDATE detail_peminjaman_kolektif "
                + "SET jumlah=?, kode_buku=?, status_kembali=? "
                + "WHERE id_detail_pinjam=?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setInt(1, jumlah);
            ps.setString(2, kodeBuku);
            ps.setString(3, statusKembali);
            ps.setString(4, idDetail);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(
                    null, "Error mengubah detail: " + e.getMessage());
            return false;
        }
    }

    // Untuk checkBox
    public boolean updateStatusKembali() {
        String sql = "UPDATE detail_peminjaman_kolektif SET status_kembali=? WHERE id_detail_pinjam=?";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, statusKembali);
            ps.setString(2, idDetail);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
   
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
    
    public List<String> ringkasanBelumKembali(String idKelas) {
    List<String> daftar = new ArrayList<>();
        String sql = "SELECT d.kode_buku, SUM(d.jumlah) AS total "
                + "FROM detail_peminjaman_kolektif d "
                + "JOIN peminjaman_kolektif p ON d.id_peminjaman = p.id_peminjaman "
                + "JOIN siswa s ON p.id_siswa = s.id_siswa "
                + "WHERE s.id_kelas = ? AND p.status <> 'Kembali' "
                + "AND d.status_kembali <> 'Sudah Kembali' "
                + "GROUP BY d.kode_buku ORDER BY d.kode_buku";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idKelas);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                daftar.add(rs.getString("kode_buku") + " x" + rs.getInt("total"));
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan ringkasan buku: " + e.getMessage());
        }
        return daftar;
    }
    
    public List<String> ringkasanByPeminjaman(String idPeminjaman) {
        List<String> daftar = new ArrayList<>();

        String sql = "SELECT kode_buku, SUM(jumlah) AS total "
                + "FROM detail_peminjaman_kolektif "
                + "WHERE id_peminjaman = ? "
                + "AND (status_kembali IS NULL "
                + "OR status_kembali NOT IN ('Sudah Kembali', 'Sudah')) "
                + "GROUP BY kode_buku "
                + "ORDER BY kode_buku";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idPeminjaman);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                daftar.add(
                        rs.getString("kode_buku")
                        + " x"
                        + rs.getInt("total")
                );
            }

            rs.close();
            ps.close();

        } catch (SQLException e) {
            System.out.println(
                    "Gagal menampilkan buku peminjaman: " + e.getMessage()
            );
        }

        return daftar;
    }

    // ubah status_kembali semua buku milik satu peminjaman
    public boolean updateStatusByPeminjaman(String idPeminjaman, String statusBaru) {
        String sql = "UPDATE detail_peminjaman_kolektif SET status_kembali = ? "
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
    
    
    public List<modelDetailPeminjamanKolektif> tampilSemua() {
        List<modelDetailPeminjamanKolektif> daftar = new ArrayList<>();
        String sql = "SELECT id_detail_pinjam, jumlah, kode_buku, id_peminjaman, status_kembali "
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

    
    public List<modelDetailPeminjamanKolektif> tampilByPeminjaman(String idPeminjaman) {
        List<modelDetailPeminjamanKolektif> daftar = new ArrayList<>();
        String sql = "SELECT id_detail_pinjam, jumlah, kode_buku, id_peminjaman, status_kembali "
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
                        rs.getString("id_peminjaman"),
                        rs.getString("status_kembali")
                );
                daftar.add(detail);
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan detail: " + e.getMessage());
        }
        return daftar;
    }
}