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
public class modelPeminjamanMandiri {
    private String idPeminjaman, tglPinjam,
            tglJatuhTempo, status, idSiswa, idUser;

    public modelPeminjamanMandiri() {
    }

    public modelPeminjamanMandiri(String idPeminjaman, String tglPinjam, String tglJatuhTempo, String status, String idSiswa, String idUser) {
        this.idPeminjaman = idPeminjaman;
        this.tglPinjam = tglPinjam;
        this.tglJatuhTempo = tglJatuhTempo;
        this.status = status;
        this.idSiswa = idSiswa;
        this.idUser = idUser;
    }

    public String getIdPeminjaman() {
        return idPeminjaman;
    }

    public void setIdPeminjaman() {
        this.idPeminjaman = UUID.randomUUID().toString();
    }
    
    public void setIdPeminjaman(String idPeminjaman) {
    this.idPeminjaman = idPeminjaman;
    }

    public String getTglPinjam() {
        return tglPinjam;
    }

    public void setTglPinjam(String tglPinjam) {
        this.tglPinjam = tglPinjam;
    }

    public String getTglJatuhTempo() {
        return tglJatuhTempo;
    }

    public void setTglJatuhTempo(String tglJatuhTempo) {
        this.tglJatuhTempo = tglJatuhTempo;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getIdSiswa() {
        return idSiswa;
    }

    public void setIdSiswa(String idSiswa) {
        this.idSiswa = idSiswa;
    }

    public String getIdUser() {
        return idUser;
    }

    public void setIdUser(String idUser) {
        this.idUser = idUser;
    }
    
    // Method tambah()
    public boolean tambah() {
        String sql = "INSERT INTO peminjaman_mandiri "
                + "(id_peminjaman, tgl_pinjam, tgl_jatuh_tempo, status, id_siswa, id_user) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try {
            Connection conn = koneksi.getConnection();

            if (conn == null) {
                javax.swing.JOptionPane.showMessageDialog(null,
                        "Koneksi database gagal!");
                return false;
            }

            // Periksa status siswa sebelum peminjaman disimpan
            if (!modelPeminjamanKolektif.cekSiswaAktif(conn, idSiswa)) {
                javax.swing.JOptionPane.showMessageDialog(null,
                        "Siswa tidak aktif tidak diperbolehkan melakukan peminjaman!");
                return false;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, idPeminjaman);
                ps.setString(2, tglPinjam);
                ps.setString(3, tglJatuhTempo);
                ps.setString(4, status);
                ps.setString(5, idSiswa);
                ps.setString(6, idUser);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(null,
                    "Error: " + e.getMessage());
            return false;
        }
    }
    
    // Method ubah()
    public boolean ubah() {
        String sql = "UPDATE peminjaman_mandiri SET "
                + "tgl_pinjam = ?, tgl_jatuh_tempo = ?, status = ?, "
                + "id_siswa = ?, id_user = ? "
                + "WHERE id_peminjaman = ?";

        try {
            Connection conn = koneksi.getConnection();

            if (conn == null) {
                return false;
            }

            if (!modelPeminjamanKolektif.cekSiswaAktif(conn, idSiswa)) {
                javax.swing.JOptionPane.showMessageDialog(null,
                        "Siswa tidak aktif tidak diperbolehkan melakukan peminjaman!");
                return false;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, tglPinjam);
                ps.setString(2, tglJatuhTempo);
                ps.setString(3, status);
                ps.setString(4, idSiswa);
                ps.setString(5, idUser);
                ps.setString(6, idPeminjaman);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(null,
                    "Error: " + e.getMessage());
            return false;
        }
    }
    // Method hapus()
    public boolean hapus() {
        String sql = "DELETE FROM peminjaman_mandiri WHERE id_peminjaman = ?";
        
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            
            ps.setString(1, idPeminjaman);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
             javax.swing.JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
            return false;
        } 
        
        
    }
       
    // Method tampilSemua()
    public List<String[]> tampilLengkap(String kata) {
        List<String[]> daftar = new ArrayList<>();

        String sql = "SELECT p.id_peminjaman, p.tgl_pinjam, "
                + "p.tgl_jatuh_tempo, p.status, "
                + "p.id_siswa, s.nama_siswa, CONCAT(k.tingkat, k.nama_kelas) AS kelas, "
                + "COALESCE(SUM(d.jumlah), 0) AS jumlah_buku "
                + "FROM peminjaman_mandiri p "
                + "JOIN siswa s ON p.id_siswa = s.id_siswa "
                + "JOIN kelas k ON s.id_kelas = k.id_kelas "
                + "LEFT JOIN detail_peminjaman_mandiri d "
                + "ON p.id_peminjaman = d.id_peminjaman "
                + "WHERE s.nama_siswa LIKE ? "
                + "OR k.nama_kelas LIKE ? "
                + "OR p.status LIKE ? "
                + "GROUP BY p.id_peminjaman, p.tgl_pinjam, "
                + "p.tgl_jatuh_tempo, p.status, p.id_siswa, "
                + "s.nama_siswa, k.nama_kelas "
                + "ORDER BY p.tgl_pinjam DESC";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, "%" + kata + "%");
            ps.setString(2, "%" + kata + "%");
            ps.setString(3, "%" + kata + "%");

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String[] baris = {
                    rs.getString("id_peminjaman"),
                    rs.getString("tgl_pinjam"),
                    rs.getString("tgl_jatuh_tempo"),
                    rs.getString("status"),
                    rs.getString("id_siswa"),
                    rs.getString("nama_siswa"),
                    rs.getString("kelas"),
                    rs.getString("jumlah_buku")
                };

                daftar.add(baris);
            }

        } catch (SQLException e) {
            System.out.println("Gagal menampilkan peminjaman mandiri: "
                    + e.getMessage());
        }

        return daftar;
    }
    
    
    public String ambilJatuhTempo(String idPeminjaman) {
        String sql = "SELECT tgl_jatuh_tempo "
                   + "FROM peminjaman_mandiri "
                   + "WHERE id_peminjaman = ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idPeminjaman);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getString("tgl_jatuh_tempo");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    
    
    
    public List<String[]> tampilAktif(String kata) {
        List<String[]> daftar = new ArrayList<>();

        String sql = "SELECT "
                + "p.id_peminjaman AS id, "
                + "p.tgl_pinjam AS tanggal_pinjam, "
                + "s.nama_siswa AS nama, "
                + "CONCAT(k.tingkat, ' ', k.nama_kelas) AS kelas, "
                + "'' AS periode, "
                + "p.tgl_jatuh_tempo AS jatuh_tempo, "
                + "CASE "
                + "WHEN CURDATE() > DATE(p.tgl_jatuh_tempo) "
                + "THEN 'Terlambat' "
                + "ELSE 'Tepat Waktu' "
                + "END AS status "
                + "FROM peminjaman_mandiri p "
                + "JOIN siswa s ON p.id_siswa = s.id_siswa "
                + "JOIN kelas k ON s.id_kelas = k.id_kelas "
                + "WHERE p.status = ? "
                + "AND (s.nama_siswa LIKE ? OR k.nama_kelas LIKE ?) "
                + "ORDER BY p.tgl_jatuh_tempo ASC";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, modelPengembalianMandiri.STATUS_DIPINJAM);
            ps.setString(2, "%" + kata + "%");
            ps.setString(3, "%" + kata + "%");

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String[] baris = {
                    rs.getString("id"),
                    rs.getString("tanggal_pinjam"),
                    rs.getString("nama"),
                    rs.getString("kelas"),
                    rs.getString("periode"),
                    rs.getString("jatuh_tempo"),
                    rs.getString("status")
                };

                daftar.add(baris);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Gagal menampilkan peminjaman aktif: " + e.getMessage());
        }

        return daftar;
    }

    public List<String[]> tampilDaftarPengembalian(String kata) {
    List<String[]> daftar = new ArrayList<>();

        String sql = "SELECT "
                + "p.id_peminjaman AS id, "
                + "p.tgl_pinjam AS tanggal_pinjam, "
                + "s.nama_siswa AS nama, "
                + "CONCAT(k.tingkat, ' ', k.nama_kelas) AS kelas, "
                + "'' AS periode, "
                + "p.tgl_jatuh_tempo AS jatuh_tempo, "
                + "CASE "
                + "WHEN p.status = 'Dikembalikan' THEN 'Dikembalikan' "
                + "WHEN CURDATE() > DATE(p.tgl_jatuh_tempo) "
                + "THEN 'Terlambat' "
                + "ELSE 'Tepat Waktu' "
                + "END AS status "
                + "FROM peminjaman_mandiri p "
                + "JOIN siswa s ON p.id_siswa = s.id_siswa "
                + "JOIN kelas k ON s.id_kelas = k.id_kelas "
                + "WHERE (s.nama_siswa LIKE ? "
                + "OR k.nama_kelas LIKE ?) "
                + "ORDER BY p.tgl_jatuh_tempo ASC";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, "%" + kata + "%");
            ps.setString(2, "%" + kata + "%");

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String[] baris = {
                    rs.getString("id"),
                    rs.getString("tanggal_pinjam"),
                    rs.getString("nama"),
                    rs.getString("kelas"),
                    rs.getString("periode"),
                    rs.getString("jatuh_tempo"),
                    rs.getString("status")
                };

                daftar.add(baris);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Gagal menampilkan daftar pengembalian: "
                    + e.getMessage());
        }

        return daftar;
    }
    public List<String[]> tampilBelumKembali() {
        List<String[]> daftar = new ArrayList<>();

        String sql = "SELECT "
                + "p.id_peminjaman, "
                + "p.tgl_pinjam, "
                + "s.nama_siswa, "
                + "CONCAT(k.tingkat, k.nama_kelas) AS kelas, "
                + "'' AS periode, "
                + "p.tgl_jatuh_tempo, "
                + "p.status "
                + "FROM peminjaman_mandiri p "
                + "JOIN siswa s ON p.id_siswa = s.id_siswa "
                + "JOIN kelas k ON s.id_kelas = k.id_kelas "
                + "WHERE COALESCE(p.status, '') <> ? "
                + "ORDER BY p.tgl_jatuh_tempo ASC";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, modelPengembalianMandiri.STATUS_KEMBALI);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String[] baris = {
                    rs.getString("id_peminjaman"),
                    rs.getString("tgl_pinjam"),
                    rs.getString("nama_siswa"),
                    rs.getString("kelas"),
                    rs.getString("periode"),
                    rs.getString("tgl_jatuh_tempo"),
                    rs.getString("status")
                };

                daftar.add(baris);
            }

        } catch (SQLException e) {
            System.out.println("Gagal menampilkan peminjaman yang belum kembali: "
                    + e.getMessage());
        }

        return daftar;
    }
    
    private boolean siswaAktif(Connection conn) throws SQLException {
        String sql = "SELECT status FROM siswa WHERE id_siswa = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idSiswa);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        && "Aktif".equalsIgnoreCase(rs.getString("status"));
            }
        }
    }

}
