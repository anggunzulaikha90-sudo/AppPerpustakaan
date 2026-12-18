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
public class modelPeminjamanKolektif {
    private String idPeminjaman, tglPinjam, tglJatuhTempo,
            periode, semester, status, idSiswa, idUser;

    public modelPeminjamanKolektif() {
    }

    public modelPeminjamanKolektif(String idPeminjaman, String tglPinjam, 
        String tglJatuhTempo, String periode, String semester, String status, 
        String idSiswa, String idUser) {
        this.idPeminjaman = idPeminjaman;
        this.tglPinjam = tglPinjam;
        this.tglJatuhTempo = tglJatuhTempo;
        this.periode = periode;
        this.semester = semester;
        this.status = status;
        this.idSiswa = idSiswa;
        this.idUser = idUser;
    }

    public String getIdPeminjaman() {
        return idPeminjaman;
    }

    
    public void setIdSiswa(String idSiswa) {
        this.idSiswa = idSiswa;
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

    public String getPeriode() {
        return periode;
    }

    public void setPeriode(String periode) {
        this.periode = periode;
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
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
    
    public String getIdUser() {
        return idUser;
    }

    public void setIdUser(String idUser) {
        this.idUser = idUser;
    }
    
    
    // Method tambah()
    public boolean tambah() {
        String sql = "INSERT INTO peminjaman_kolektif "
                + "(id_peminjaman, tgl_pinjam, tgl_jatuh_tempo, "
                + "periode, semester, status, id_siswa, id_user) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try {
            Connection conn = koneksi.getConnection();

            if (conn == null) {
                javax.swing.JOptionPane.showMessageDialog(null,
                        "Koneksi database gagal!");
                return false;
            }

            // Periksa status siswa sebelum peminjaman disimpan
            if (!cekSiswaAktif(conn, idSiswa)) {
                javax.swing.JOptionPane.showMessageDialog(null,
                        "Siswa tidak aktif tidak diperbolehkan melakukan peminjaman!");
                return false;
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, idPeminjaman);
                ps.setString(2, tglPinjam);
                ps.setString(3, tglJatuhTempo);
                ps.setString(4, periode);
                ps.setString(5, semester);
                ps.setString(6, status);
                ps.setString(7, idSiswa);
                ps.setString(8, idUser);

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
        String sql = "UPDATE peminjaman_kolektif SET "
                + "tgl_pinjam = ?, tgl_jatuh_tempo = ?, "
                + "periode = ?, semester = ?, status = ?, "
                + "id_siswa = ?, id_user = ? "
                + "WHERE id_peminjaman = ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, tglPinjam);
            ps.setString(2, tglJatuhTempo);
            ps.setString(3, periode);
            ps.setString(4, semester);
            ps.setString(5, status);
            ps.setString(6, idSiswa);
            ps.setString(7, idUser);
            ps.setString(8, idPeminjaman);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(null,
                    "Error: " + e.getMessage());
            return false;
        }
    }
    
    // Method hapus()
    public boolean hapus() {
        String sql = "DELETE FROM peminjaman_kolektif WHERE id_peminjaman = ?";
        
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
    public List<modelPeminjamanKolektif> tampilSemua() {
        List<modelPeminjamanKolektif> daftar = new ArrayList<>();
        
        String sql = "SELECT p.id_peminjaman, p.tgl_pinjam, p.tgl_jatuh_tempo, "
                + "p.periode, p.semester, p.status, p.id_siswa, p.id_user "
                + "FROM peminjaman_kolektif p " +
                 "ORDER BY p.tgl_pinjam DESC";
        
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                modelPeminjamanKolektif pinjamKolektif = new modelPeminjamanKolektif(
                        rs.getString("id_peminjaman"),
                        rs.getString("tgl_pinjam"),
                        rs.getString("tgl_jatuh_tempo"),
                        rs.getString("periode"),
                        rs.getString("semester"),
                        rs.getString("status"),
                        rs.getString("id_siswa"),
                        rs.getString("id_user")
                        
                        
                );
                daftar.add(pinjamKolektif);
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan peminjaman kolektif: " + e.getMessage());
        }
        return daftar;
    }
        
    public modelPeminjamanKolektif ambilAktifPerKelas(String idKelas) {
        String sql = "SELECT p.id_peminjaman, p.tgl_pinjam, "
                + "p.tgl_jatuh_tempo, p.periode, p.semester, "
                + "p.status, p.id_siswa, p.id_user "
                + "FROM peminjaman_kolektif p "
                + "WHERE EXISTS ( "
                + "    SELECT 1 "
                + "    FROM siswa_peminjaman_kolektif sp "
                + "    JOIN siswa s ON sp.id_siswa = s.id_siswa "
                + "    WHERE sp.id_peminjaman = p.id_peminjaman "
                + "    AND s.id_kelas = ? "
                + ") "
                + "AND p.status <> 'Kembali' "
                + "ORDER BY p.tgl_jatuh_tempo ASC "
                + "LIMIT 1";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idKelas);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new modelPeminjamanKolektif(
                        rs.getString("id_peminjaman"),
                        rs.getString("tgl_pinjam"),
                        rs.getString("tgl_jatuh_tempo"),
                        rs.getString("periode"),
                        rs.getString("semester"),
                        rs.getString("status"),
                        rs.getString("id_siswa"),
                        rs.getString("id_user")
                );
            }

        } catch (SQLException e) {
            System.out.println("Gagal mengambil peminjaman aktif: "
                    + e.getMessage());
        }

        return null;
    }

    public modelPeminjamanKolektif ambilBerdasarkanId(String idPeminjaman) {
        String sql = "SELECT id_peminjaman, tgl_pinjam, tgl_jatuh_tempo, "
                + "periode, semester, status, id_siswa, id_user "
                + "FROM peminjaman_kolektif "
                + "WHERE id_peminjaman = ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idPeminjaman);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new modelPeminjamanKolektif(
                        rs.getString("id_peminjaman"),
                        rs.getString("tgl_pinjam"),
                        rs.getString("tgl_jatuh_tempo"),
                        rs.getString("periode"),
                        rs.getString("semester"),
                        rs.getString("status"),
                        rs.getString("id_siswa"),
                        rs.getString("id_user")
                );
            }

            rs.close();
            ps.close();

        } catch (SQLException e) {
            System.out.println("Gagal mengambil peminjaman: " + e.getMessage());
        }

        return null;
    }
    
    public String ambilJatuhTempo(String idPeminjaman) {
        String sql = "SELECT tgl_jatuh_tempo FROM peminjaman_kolektif WHERE id_peminjaman = ?";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idPeminjaman);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("tgl_jatuh_tempo");
            }
        } catch (SQLException e) {
            System.out.println("Gagal mengambil jatuh tempo: " + e.getMessage());
        }
        return null;
    }
    
    public List<String> ringkasanBelumKembali(String idKelas) {
        List<String> daftar = new ArrayList<>();
        String sql = "SELECT d.kode_buku, SUM(d.jumlah) AS total "
                + "FROM detail_peminjaman_kolektif d "
                + "JOIN peminjaman_kolektif p ON d.id_peminjaman = p.id_peminjaman "
                + "JOIN siswa s ON p.id_siswa = s.id_siswa "
                + "WHERE s.id_kelas = ? AND p.status <> 'Kembali' "
                + "AND d.status_kembali <> 'Sudah kembali' "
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
    
    public List<String[]> tampilLengkap(String kata) {
    List<String[]> daftar = new ArrayList<>();

        String sql = "SELECT "
                + "p.id_peminjaman, "
                + "p.tgl_pinjam, "
                + "p.tgl_jatuh_tempo, "
                + "p.periode, "
                + "p.semester, "
                + "p.status, "
                + "p.id_siswa, "
                + "p.id_user, "

                + "(SELECT GROUP_CONCAT(DISTINCT s.nama_siswa "
                + "ORDER BY s.nama_siswa SEPARATOR ', ') "
                + "FROM siswa_peminjaman_kolektif sp "
                + "JOIN siswa s ON sp.id_siswa = s.id_siswa "
                + "WHERE sp.id_peminjaman = p.id_peminjaman) "
                + "AS nama_siswa, "

                + "(SELECT GROUP_CONCAT(DISTINCT "
                + "CONCAT_WS(' ', "
                + "NULLIF(TRIM(k.tingkat), ''), "
                + "NULLIF(TRIM(k.nama_kelas), '')) "
                + "ORDER BY k.nama_kelas SEPARATOR ', ') "
                + "FROM siswa_peminjaman_kolektif sp "
                + "JOIN siswa s ON sp.id_siswa = s.id_siswa "
                + "JOIN kelas k ON s.id_kelas = k.id_kelas "
                + "WHERE sp.id_peminjaman = p.id_peminjaman) "
                + "AS nama_kelas, "

                + "(SELECT COALESCE(SUM(d.jumlah), 0) "
                + "FROM detail_peminjaman_kolektif d "
                + "WHERE d.id_peminjaman = p.id_peminjaman) "
                + "AS jumlah_buku "

                + "FROM peminjaman_kolektif p "

                + "WHERE "
                + "EXISTS ("
                + "SELECT 1 "
                + "FROM siswa_peminjaman_kolektif sp "
                + "WHERE sp.id_peminjaman = p.id_peminjaman "
                + "AND (sp.status_kembali IS NULL "
                + "OR sp.status_kembali <> 'Sudah Kembali')"
                + ") "
                + "AND ("
                + "EXISTS ("
                + "SELECT 1 "
                + "FROM siswa_peminjaman_kolektif sp "
                + "JOIN siswa s ON sp.id_siswa = s.id_siswa "
                + "JOIN kelas k ON s.id_kelas = k.id_kelas "
                + "WHERE sp.id_peminjaman = p.id_peminjaman "
                + "AND (s.nama_siswa LIKE ? OR k.nama_kelas LIKE ? "
                + "OR k.tingkat LIKE ?)"
                + ") "
                + "OR p.periode LIKE ? "
                + "OR p.semester LIKE ? "
                + "OR p.status LIKE ? "
                + ") "
                + "ORDER BY p.tgl_pinjam DESC";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            for (int i = 1; i <= 6; i++) {
                ps.setString(i, "%" + kata + "%");
            }

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String[] baris = {
                    rs.getString("id_peminjaman"),
                    rs.getString("tgl_pinjam"),
                    rs.getString("tgl_jatuh_tempo"),
                    rs.getString("periode"),
                    rs.getString("semester"),
                    rs.getString("status"),
                    rs.getString("id_siswa"),
                    rs.getString("id_user"),
                    rs.getString("nama_siswa"),
                    rs.getString("nama_kelas"),
                    rs.getString("jumlah_buku")
                };

                daftar.add(baris);
            }

            rs.close();
            ps.close();

        } catch (SQLException e) {
            System.out.println(
                    "Gagal menampilkan peminjaman kolektif: "
                    + e.getMessage()
            );
        }

        return daftar;
    }
    
    public static boolean cekSiswaAktif(Connection conn, String idSiswa)
        throws SQLException {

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
