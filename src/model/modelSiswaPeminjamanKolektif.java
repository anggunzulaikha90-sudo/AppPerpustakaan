
package model;

import config.koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class modelSiswaPeminjamanKolektif {

    private String idDetailSiswa;
    private String idPeminjaman;
    private String idSiswa;
    private String statusKembali;
    private String namaSiswa;

    public modelSiswaPeminjamanKolektif() {
    }

    public modelSiswaPeminjamanKolektif(
            String idDetailSiswa,
            String idPeminjaman,
            String idSiswa,
            String statusKembali) {

        this.idDetailSiswa = idDetailSiswa;
        this.idPeminjaman = idPeminjaman;
        this.idSiswa = idSiswa;
        this.statusKembali = statusKembali;
    }

    // GETTER DAN SETTER

    public String getIdDetailSiswa() {
        return idDetailSiswa;
    }

    public void setIdDetailSiswa(String idDetailSiswa) {
        this.idDetailSiswa = idDetailSiswa;
    }

    public String getIdPeminjaman() {
        return idPeminjaman;
    }

    public void setIdPeminjaman(String idPeminjaman) {
        this.idPeminjaman = idPeminjaman;
    }

    public String getIdSiswa() {
        return idSiswa;
    }

    public void setIdSiswa(String idSiswa) {
        this.idSiswa = idSiswa;
    }

    public String getStatusKembali() {
        return statusKembali;
    }

    public void setStatusKembali(String statusKembali) {
        this.statusKembali = statusKembali;
    }

    public String getNamaSiswa() {
        return namaSiswa;
    }

    public void setNamaSiswa(String namaSiswa) {
        this.namaSiswa = namaSiswa;
    }

    

        // TAMBAH DATA
     public boolean tambah() {

         String sql = "INSERT INTO siswa_peminjaman_kolektif "
                 + "(id_detail_siswa, id_peminjaman, id_siswa, status_kembali) "
                 + "VALUES (?, ?, ?, ?)";

         try (Connection conn = koneksi.getConnection()) {

             if (conn == null) {
                 javax.swing.JOptionPane.showMessageDialog(null,
                         "Koneksi database gagal!");
                 return false;
             }

             // Periksa status siswa
             if (!modelPeminjamanKolektif.cekSiswaAktif(conn, idSiswa)) {
                 javax.swing.JOptionPane.showMessageDialog(null,
                         "Siswa tidak aktif tidak diperbolehkan mengikuti peminjaman kolektif!");
                 return false;
             }

             if (idDetailSiswa == null || idDetailSiswa.isEmpty()) {
                 idDetailSiswa = UUID.randomUUID().toString();
             }

             try (PreparedStatement ps = conn.prepareStatement(sql)) {

                 ps.setString(1, idDetailSiswa);
                 ps.setString(2, idPeminjaman);
                 ps.setString(3, idSiswa);
                 ps.setString(4, statusKembali);

                 return ps.executeUpdate() > 0;
             }

         } catch (SQLException e) {
             e.printStackTrace();
             javax.swing.JOptionPane.showMessageDialog(null,
                     "Gagal menambahkan anggota peminjaman: " + e.getMessage());
             return false;
         }
     }

    // HAPUS DATA

    public boolean hapus() {

        String sql = "DELETE FROM siswa_peminjaman_kolektif "
                + "WHERE id_detail_siswa = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, idDetailSiswa);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // UPDATE STATUS KEMBALI

    public boolean updateStatusKembali() {

        String sql = "UPDATE siswa_peminjaman_kolektif "
                + "SET status_kembali = ? "
                + "WHERE id_detail_siswa = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, statusKembali);
            ps.setString(2, idDetailSiswa);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // UPDATE STATUS BERDASARKAN PEMINJAMAN DAN SISWA

    public boolean updateStatusByPeminjamanDanSiswa(
            String idPeminjaman,
            String idSiswa,
            String status) {

        String sql = "UPDATE siswa_peminjaman_kolektif "
                + "SET status_kembali = ? "
                + "WHERE id_peminjaman = ? AND id_siswa = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setString(2, idPeminjaman);
            ps.setString(3, idSiswa);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // TAMPIL SISWA BERDASARKAN PEMINJAMAN

    public List<modelSiswaPeminjamanKolektif> tampilByPeminjaman(
        String idPeminjaman) {

        List<modelSiswaPeminjamanKolektif> daftar = new ArrayList<>();

        String sql = "SELECT d.id_detail_siswa, d.id_peminjaman, "
                + "d.id_siswa, d.status_kembali, s.nama_siswa "
                + "FROM siswa_peminjaman_kolektif d "
                + "JOIN siswa s ON d.id_siswa = s.id_siswa "
                + "WHERE d.id_peminjaman = ? "
                + "ORDER BY s.nama_siswa ASC";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, idPeminjaman);

            System.out.println("ID PEMINJAMAN QUERY: " + idPeminjaman);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    modelSiswaPeminjamanKolektif data =
                            new modelSiswaPeminjamanKolektif(
                                    rs.getString("id_detail_siswa"),
                                    rs.getString("id_peminjaman"),
                                    rs.getString("id_siswa"),
                                    rs.getString("status_kembali")
                            );

                    data.setNamaSiswa(rs.getString("nama_siswa"));

                    daftar.add(data);

                    System.out.println("SISWA: " + data.getNamaSiswa());
                }
            }

            System.out.println("JUMLAH SISWA: " + daftar.size());

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return daftar;
    }
}
