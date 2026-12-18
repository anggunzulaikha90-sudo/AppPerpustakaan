// FILE: model/modelKelas.java  (punyamu, dengan 3 perbaikan bug)
// Getter tetap pakai nama kamu: getId_kelas(), getNama_kelas(), dst.
package model;

import config.koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JComboBox;

    public class modelKelas {
    private String id_kelas, tingkat, nama_kelas, id_guru;

    public String getId_kelas() {
        return id_kelas;
    }
    
    public void setId_kelas(String id_kelas) {
        this.id_kelas = id_kelas;
    }

    public void setId_kelas() {
        this.id_kelas = UUID.randomUUID().toString();
    }

    public modelKelas(String id_kelas, String tingkat, String nama_kelas, String id_guru) {
        this.id_kelas = id_kelas;
        this.tingkat = tingkat;
        this.nama_kelas = nama_kelas;
        this.id_guru = id_guru;
    }

    public modelKelas() {
    }

    public String getTingkat() {
        return tingkat;
    }

    public void setTingkat(String tingkat) {
        this.tingkat = tingkat;
    }

    public String getNama_kelas() {
        return nama_kelas;
    }

    public void setNama_kelas(String nama_kelas) {
        this.nama_kelas = nama_kelas;
    }

    public String getId_guru() {
        return id_guru;
    }

    public void setId_guru(String id_guru) {
        this.id_guru = id_guru;
    }

    // PERBAIKAN 1: private -> public (supaya bisa dipanggil dari panel)
    public boolean tambah() {
        String sql = "INSERT INTO kelas "
            + "(id_kelas, tingkat, nama_kelas, id_guru) "
            + "VALUES (?, ?, ?, ?)";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, id_kelas);
            ps.setString(2, tingkat);
            ps.setString(3, nama_kelas);
            ps.setString(4, id_guru);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Gagal menambahkan data: " + e.getMessage());
            return false;
        }
    }

    
    public boolean ubah() {
         String sql = "UPDATE kelas SET "
            + "tingkat = ?, nama_kelas = ?, id_guru = ? "
            + "WHERE id_kelas = ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, tingkat);
            ps.setString(2, nama_kelas);
            ps.setString(3, id_guru);
            ps.setString(4, id_kelas);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Gagal mengubah data: " + e.getMessage());
            return false;
        }
    }

    
    public boolean hapus() {
        String sql = "DELETE FROM kelas WHERE id_kelas = ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, id_kelas);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Gagal menghapus data: " + e.getMessage());
            return false;
        }
    }
    
    public List<modelKelas> tampilMasihDipinjam() {
        List<modelKelas> daftar = new ArrayList<>();
        String sql = "SELECT DISTINCT k.id_kelas, k.tingkat, k.nama_kelas, k.id_guru "
                + "FROM peminjaman_kolektif p "
                + "JOIN siswa s ON p.id_siswa = s.id_siswa "
                + "JOIN kelas k ON s.id_kelas = k.id_kelas "
                + "WHERE p.status <> 'Kembali' "
                + "ORDER BY k.nama_kelas ASC";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement st = conn.prepareStatement(sql);
            ResultSet rs = st.executeQuery();
            while (rs.next()) {
                modelKelas k = new modelKelas(
                        rs.getString("id_kelas"),
                        rs.getString("tingkat"),
                        rs.getString("nama_kelas"),
                        rs.getString("id_guru")
                );
                daftar.add(k);
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan kelas yang dipinjam: " + e.getMessage());
        }
        return daftar;
    }

        public List<modelKelas> tampilSemua() {
        List<modelKelas> daftar = new ArrayList<>();

        String sql = "SELECT * FROM kelas ORDER BY nama_kelas ASC";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement st = conn.prepareStatement(sql);
            ResultSet rs = st.executeQuery();

            while (rs.next()) {
                modelKelas k = new modelKelas(
                        rs.getString("id_kelas"),
                        rs.getString("tingkat"),
                        rs.getString("nama_kelas"),
                        rs.getString("id_guru")
                );
                daftar.add(k);
            }

        } catch (SQLException e) {
            System.out.println("Gagal menampilkan data: " + e.getMessage());
        }

        return daftar;
    }
        
    public void loadComboKelas(
        JComboBox<String> combo,
        Map<String, String> mapKelas) {

        combo.removeAllItems();
        mapKelas.clear();

        String sql = "SELECT id_kelas, tingkat, nama_kelas "
                + "FROM kelas "
                + "ORDER BY tingkat ASC, nama_kelas ASC";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String id = rs.getString("id_kelas");
                String tingkat = rs.getString("tingkat");
                String namaKelas = rs.getString("nama_kelas");

                // Urutan tampilan: TINGKAT lalu NAMA KELAS
                String label = (tingkat == null ? "" : tingkat.trim())
                        + " "
                        + (namaKelas == null ? "" : namaKelas.trim());

                label = label.trim();

                if (label.isEmpty()) {
                    label = "(Tanpa nama kelas)";
                }

                combo.addItem(label);
                mapKelas.put(label, id);
            }

            rs.close();
            ps.close();
            conn.close();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public int naikKelas(String kelasAsal, String kelasTujuan)
        throws SQLException {

        String sql = "UPDATE siswa SET id_kelas = ? WHERE id_kelas = ?";

        try (Connection conn = koneksi.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, kelasTujuan);
                ps.setString(2, kelasAsal);

                int jumlah = ps.executeUpdate();

                conn.commit();
                return jumlah;

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }
    
    
    public int hitungJumlah() {
        String sql = "SELECT COUNT(*) FROM kelas";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            System.out.println("Gagal menghitung jumlah kelas: " + e.getMessage());
        }

        return 0;
    }
    
    public modelKelas ambilBerdasarkanId(String idKelas) {
        String sql = "SELECT * FROM kelas WHERE id_kelas = ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idKelas);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new modelKelas(
                        rs.getString("id_kelas"),
                        rs.getString("tingkat"),
                        rs.getString("nama_kelas"),
                        rs.getString("id_guru")
                );
            }

            rs.close();
            ps.close();

        } catch (SQLException e) {
            System.out.println("Gagal mengambil kelas: " + e.getMessage());
        }

        return null;
    }

}
