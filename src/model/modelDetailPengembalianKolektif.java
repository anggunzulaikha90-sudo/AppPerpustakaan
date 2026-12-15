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
public class modelDetailPengembalianKolektif {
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
        String sql = "INSERT INTO detail_pengembalian_kolektif "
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
            System.out.println("Gagal menambah detail pengembalian kolektif: "
                    + e.getMessage());
            return false;
        }
    }

    public boolean hapusByPengembalian(String idPengembalian) {
        String sql = "DELETE FROM detail_pengembalian_kolektif "
                + "WHERE id_pengembalian=?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idPengembalian);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Gagal menghapus detail pengembalian kolektif: "
                    + e.getMessage());
            return false;
        }
    }

    public List<modelDetailPengembalianKolektif> tampilByPengembalian(
            String idPengembalian) {

        List<modelDetailPengembalianKolektif> daftar = new ArrayList<>();

        String sql = "SELECT * FROM detail_pengembalian_kolektif "
                + "WHERE id_pengembalian=?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idPengembalian);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                modelDetailPengembalianKolektif data =
                        new modelDetailPengembalianKolektif();

                data.setIdDetailKembali(rs.getString("id_detail_kembali"));
                data.setJumlah(rs.getInt("jumlah"));
                data.setKodeBuku(rs.getString("kode_buku"));
                data.setIdPengembalian(rs.getString("id_pengembalian"));

                daftar.add(data);
            }

        } catch (SQLException e) {
            System.out.println("Gagal menampilkan detail pengembalian kolektif: "
                    + e.getMessage());
        }

        return daftar;
    }
}
