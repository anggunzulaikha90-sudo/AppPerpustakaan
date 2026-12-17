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
/**
 *
 * @author ANGGUN Z
 */
public class modelDetailPengembalianMandiri {
     private String idDetailKembali;
    private int jumlah;
    private String kodeBuku;
    private String idPengembalian;

    public String getIdDetailKembali() {
        return idDetailKembali;
    }

    public void setIdDetailKembali(String idDetailKembali) {
        this.idDetailKembali = idDetailKembali;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        this.jumlah = jumlah;
    }

    public String getKodeBuku() {
        return kodeBuku;
    }

    public void setKodeBuku(String kodeBuku) {
        this.kodeBuku = kodeBuku;
    }

    public String getIdPengembalian() {
        return idPengembalian;
    }

    public void setIdPengembalian(String idPengembalian) {
        this.idPengembalian = idPengembalian;
    }

    public boolean tambah() {
        String sql = "INSERT INTO detail_pengembalian_mandiri "
                + "(id_detail_kembali, jumlah, kode_buku, id_pengembalian) "
                + "VALUES (?, ?, ?, ?)";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idDetailKembali);
            ps.setInt(2, jumlah);
            ps.setString(3, kodeBuku);
            ps.setString(4, idPengembalian);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Gagal menambah detail pengembalian mandiri: "
                    + e.getMessage());
            return false;
        }
    }

    public boolean hapusByPengembalian(String idPengembalian) {
        String sql = "DELETE FROM detail_pengembalian_mandiri "
                + "WHERE id_pengembalian=?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idPengembalian);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Gagal menghapus detail pengembalian mandiri: "
                    + e.getMessage());
            return false;
        }
    }

    public List<modelDetailPengembalianMandiri> tampilByPengembalian(
            String idPengembalian) {

        List<modelDetailPengembalianMandiri> daftar = new ArrayList<>();

        String sql = "SELECT * FROM detail_pengembalian_mandiri "
                + "WHERE id_pengembalian=?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idPengembalian);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                modelDetailPengembalianMandiri data =
                        new modelDetailPengembalianMandiri();

                data.setIdDetailKembali(rs.getString("id_detail_kembali"));
                data.setJumlah(rs.getInt("jumlah"));
                data.setKodeBuku(rs.getString("kode_buku"));
                data.setIdPengembalian(rs.getString("id_pengembalian"));

                daftar.add(data);
            }

        } catch (SQLException e) {
            System.out.println("Gagal menampilkan detail pengembalian mandiri: "
                    + e.getMessage());
        }

        return daftar;
    }
    
    public boolean simpanDariPeminjaman(String idPeminjaman) {
        String sqlCariId =
            "SELECT id_pengembalian FROM pengembalian_mandiri "
          + "WHERE id_peminjaman = ?";

        String sqlDetail =
            "SELECT jumlah, kode_buku FROM detail_peminjaman_mandiri "
          + "WHERE id_peminjaman = ?";

        String sqlSimpan =
            "INSERT INTO detail_pengembalian_mandiri "
          + "(id_detail_kembali, jumlah, kode_buku, id_pengembalian) "
          + "VALUES (?, ?, ?, ?)";

        try (Connection conn = koneksi.getConnection()) {
            String idPengembalian;

            try (PreparedStatement ps = conn.prepareStatement(sqlCariId)) {
                ps.setString(1, idPeminjaman);

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return false;
                    }
                    idPengembalian = rs.getString("id_pengembalian");
                }
            }

            try (PreparedStatement psDetail = conn.prepareStatement(sqlDetail);
                 PreparedStatement psSimpan = conn.prepareStatement(sqlSimpan)) {

                psDetail.setString(1, idPeminjaman);

                try (ResultSet rs = psDetail.executeQuery()) {
                    while (rs.next()) {
                        psSimpan.setString(
                            1, java.util.UUID.randomUUID().toString()
                        );
                        psSimpan.setInt(2, rs.getInt("jumlah"));
                        psSimpan.setString(3, rs.getString("kode_buku"));
                        psSimpan.setString(4, idPengembalian);
                        psSimpan.executeUpdate();
                    }
                }
            }

            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean simpanDariTabel(
        javax.swing.table.DefaultTableModel model,
        String idPeminjaman) {

        String sqlCari =
            "SELECT id_pengembalian FROM pengembalian_mandiri "
          + "WHERE id_peminjaman = ?";

        String sqlSimpan =
            "INSERT INTO detail_pengembalian_mandiri "
          + "(id_detail_kembali, jumlah, kode_buku, id_pengembalian) "
          + "VALUES (?, ?, ?, ?)";

        try (Connection conn = koneksi.getConnection()) {

            conn.setAutoCommit(false);

            String idPengembalian;

            try (PreparedStatement ps = conn.prepareStatement(sqlCari)) {
                ps.setString(1, idPeminjaman);

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return false;
                    }
                    idPengembalian = rs.getString("id_pengembalian");
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(sqlSimpan)) {
                for (int i = 0; i < model.getRowCount(); i++) {
                    String kodeBuku = model.getValueAt(i, 0).toString();
                    int jumlahKembali = Integer.parseInt(
                        model.getValueAt(i, 2).toString()
                    );

                    if (jumlahKembali == 0) continue;

                    ps.setString(1, java.util.UUID.randomUUID().toString());
                    ps.setInt(2, jumlahKembali);
                    ps.setString(3, kodeBuku);
                    ps.setString(4, idPengembalian);
                    ps.addBatch();
                }

                ps.executeBatch();
            }

            conn.commit();
            conn.setAutoCommit(true);
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

}
