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
public class modelSiswaPeminjamanKolektif {
    private String idDetailSiswa;
    private String idPeminjaman;
    private String idSiswa;
    private String statusKembali;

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

    public boolean tambah() {
        String sql = "INSERT INTO siswa_peminjaman_kolektif "
                + "(id_detail_siswa, id_peminjaman, id_siswa, status_kembali) "
                + "VALUES (?, ?, ?, ?)";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            if (idDetailSiswa == null || idDetailSiswa.isEmpty()) {
                idDetailSiswa = UUID.randomUUID().toString();
            }

            ps.setString(1, idDetailSiswa);
            ps.setString(2, idPeminjaman);
            ps.setString(3, idSiswa);
            ps.setString(4, statusKembali);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean hapus() {
    String sql = "DELETE FROM siswa_peminjaman_kolektif "
               + "WHERE id_detail_siswa = ?";

    try {
        Connection conn = koneksi.getConnection();
        PreparedStatement ps = conn.prepareStatement(sql);

        ps.setString(1, idDetailSiswa);

        boolean berhasil = ps.executeUpdate() > 0;
        ps.close();

        return berhasil;

    } catch (SQLException e) {
        System.out.println("Gagal menghapus relasi siswa: "
                + e.getMessage());
        return false;
    }
    }
    
    

    public boolean updateStatusKembali() {
        String sql = "UPDATE siswa_peminjaman_kolektif "
                + "SET status_kembali = ? "
                + "WHERE id_detail_siswa = ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, statusKembali);
            ps.setString(2, idDetailSiswa);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<modelSiswaPeminjamanKolektif> tampilByPeminjaman(
            String idPeminjaman) {

        List<modelSiswaPeminjamanKolektif> daftar = new ArrayList<>();

        String sql = "SELECT id_detail_siswa, id_peminjaman, "
                + "id_siswa, status_kembali "
                + "FROM siswa_peminjaman_kolektif "
                + "WHERE id_peminjaman = ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, idPeminjaman);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                daftar.add(new modelSiswaPeminjamanKolektif(
                        rs.getString("id_detail_siswa"),
                        rs.getString("id_peminjaman"),
                        rs.getString("id_siswa"),
                        rs.getString("status_kembali")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return daftar;
    }
}
