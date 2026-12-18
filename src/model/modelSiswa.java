
package model;

import config.koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class modelSiswa {
    private String idSiswa, namaSiswa, idKelas, status;

    public modelSiswa() {
    }

    public modelSiswa(String idSiswa, String namaSiswa, String idKelas, String status) {
        this.idSiswa = idSiswa;
        this.namaSiswa = namaSiswa;
        this.idKelas = idKelas;
        this.status = status;
    }

    public String getIdSiswa() {
        return idSiswa;
    }

    public void setIdSiswa() {
        this.idSiswa = UUID.randomUUID().toString();
    }

    // setter dengan parameter (untuk id dari baris yang dipilih)
    public void setIdSiswa(String idSiswa) {
        this.idSiswa = idSiswa;
    }

    public String getNamaSiswa() {
        return namaSiswa;
    }

    public void setNamaSiswa(String namaSiswa) {
        this.namaSiswa = namaSiswa;
    }

    public String getIdKelas() {
        return idKelas;
    }

    public void setIdKelas(String idKelas) {
        this.idKelas = idKelas;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
    // Untuk peminjaman kolektif
    // Method tampilPerKelas(): isi tabel daftar siswa di popUpDaftarSiswa
    // (daftarKelas() dihapus, pindah ke modelKelas)
    public List<modelSiswa> tampilPerKelas(String idKelas) {
        List<modelSiswa> daftar = new ArrayList<>();
        String sql = "SELECT id_siswa, nama_siswa, id_kelas, status FROM siswa "
                    + "WHERE id_kelas = ? AND status = 'Aktif' "
                    + "ORDER BY nama_siswa ASC";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idKelas);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                modelSiswa s = new modelSiswa(
                        rs.getString("id_siswa"),
                        rs.getString("nama_siswa"),
                        rs.getString("id_kelas"),
                        rs.getString("status")
                );
                daftar.add(s);
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan siswa per kelas: " + e.getMessage());
        }
        return daftar;
    }

    // Method tambah()
    public boolean tambah() {
        String sql = "INSERT INTO siswa "
                + "(id_siswa, nama_siswa, id_kelas, status) "
                + "VALUES (?, ?, ?, ?)";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idSiswa);
            ps.setString(2, namaSiswa);
            ps.setString(3, idKelas);
            ps.setString(4, status);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
            return false;
        }
    }

    // Method ubah()  -> DIPERBAIKI: 5 tanda ? = 5 parameter, urutan benar
        public boolean ubah() {
        String sql = "UPDATE siswa SET "
                + "nama_siswa = ?, id_kelas = ?, status = ? "
                + "WHERE id_siswa = ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, namaSiswa);
            ps.setString(2, idKelas);
            ps.setString(3, status);
            ps.setString(4, idSiswa);   // untuk WHERE

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
            return false;
        }
    }

    // Method hapus()
    public boolean hapus() {
        String sql = "DELETE FROM siswa WHERE id_siswa = ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idSiswa);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
            return false;
        }
    }
    
    public List<modelSiswa> tampilMasihDipinjam(String idKelas) {
        List<modelSiswa> daftar = new ArrayList<>();
        String sql = "SELECT DISTINCT s.id_siswa, s.nama_siswa, s.id_kelas, s.status "
                + "FROM siswa s "
                + "JOIN peminjaman_kolektif p ON p.id_siswa = s.id_siswa "
                + "WHERE s.id_kelas = ? AND p.status <> 'Kembali' "
                + "ORDER BY s.nama_siswa ASC";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idKelas);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                modelSiswa s = new modelSiswa(
                        rs.getString("id_siswa"),
                        rs.getString("nama_siswa"),
                        rs.getString("id_kelas"),
                        rs.getString("status")
                );
                daftar.add(s);
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan siswa yang meminjam: " + e.getMessage());
        }
        return daftar;
    }
    // untuk pencarian peminjaman mandiri
    public List<String[]> cariDenganKelas(String kata) {
    List<String[]> daftar = new ArrayList<>();

        String sql = "SELECT s.id_siswa, s.nama_siswa, k.tingkat, k.nama_kelas "
                + "FROM siswa s JOIN kelas k ON s.id_kelas = k.id_kelas "
                + "WHERE s.status = 'Aktif' "
                + "AND (s.nama_siswa LIKE ? OR k.nama_kelas LIKE ? "
                + "OR k.tingkat LIKE ?) "
                + "ORDER BY s.nama_siswa ASC";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, "%" + kata + "%");
            ps.setString(2, "%" + kata + "%");
            ps.setString(3, "%" + kata + "%");

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String[] baris = {
                    rs.getString("id_siswa"),
                    rs.getString("nama_siswa"),
                    rs.getString("tingkat"),
                    rs.getString("nama_kelas")
                };

                daftar.add(baris);
            }

        } catch (SQLException e) {
            System.out.println("Gagal mencari siswa: " + e.getMessage());
        }

        return daftar;
    }

    // Method tampilSemua()
    public List<modelSiswa> tampilSemua() {
        List<modelSiswa> daftar = new ArrayList<>();

        String sql = "SELECT * FROM siswa "
                + "WHERE status = 'Aktif' "
                + "ORDER BY nama_siswa ASC";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                modelSiswa siswa = new modelSiswa(
                        rs.getString("id_siswa"),
                        rs.getString("nama_siswa"),
                        rs.getString("id_kelas"),
                        rs.getString("status")
                );
                daftar.add(siswa);
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan siswa: " + e.getMessage());
        }
        return daftar;
    }
    
    public List<String[]> tampilSemuaSiswa() {
    List<String[]> daftar = new ArrayList<>();

        String sql =
            "SELECT s.id_siswa, s.nama_siswa, s.status, " +
            "CONCAT_WS(' ', NULLIF(TRIM(k.tingkat), ''), " +
            "NULLIF(TRIM(k.nama_kelas), '')) AS label_kelas " +
            "FROM siswa s LEFT JOIN kelas k " +
            "ON s.id_kelas = k.id_kelas " +
            "ORDER BY s.nama_siswa";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String[] baris = {
                    rs.getString("id_siswa"),
                    rs.getString("nama_siswa"),
                    rs.getString("label_kelas"),
                    rs.getString("status")
                };

                daftar.add(baris);
            }

            rs.close();
            ps.close();

        } catch (SQLException e) {
            System.out.println("Gagal menampilkan siswa: " + e.getMessage());
        }

        return daftar;
    }
    
    public modelSiswa ambilById(String idSiswa) {
        String sql = "SELECT * FROM siswa WHERE id_siswa = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, idSiswa);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    modelSiswa siswa = new modelSiswa();

                    siswa.setIdSiswa(rs.getString("id_siswa"));
                    siswa.setNamaSiswa(rs.getString("nama_siswa"));
                    siswa.setIdKelas(rs.getString("id_kelas"));
                    siswa.setStatus(rs.getString("status"));

                    return siswa;
                }
            }

        } catch (SQLException e) {
            System.out.println("Gagal mengambil data siswa: " + e.getMessage());
        }

        return null;
    }
    
    
    public int hitungJumlah() {
        String sql = "SELECT COUNT(*) FROM siswa";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            System.out.println("Gagal menghitung jumlah siswa: " + e.getMessage());
        }

        return 0;
    }
    
    public List<modelSiswa> tampilSiswaAktif() {
        List<modelSiswa> daftar = new ArrayList<>();

        String sql = "SELECT * FROM siswa "
                   + "WHERE status = 'Aktif' "
                   + "ORDER BY nama_siswa ASC";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                modelSiswa data = new modelSiswa();

                data.setIdSiswa(rs.getString("id_siswa"));
                data.setNamaSiswa(rs.getString("nama_siswa"));
                data.setIdKelas(rs.getString("id_kelas"));
                data.setStatus(rs.getString("status"));

                daftar.add(data);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return daftar;
    }

}
