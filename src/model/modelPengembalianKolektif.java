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
import model.modelDetailPeminjamanKolektif;
/**
 *
 * @author ANGGUN Z
 */
public class modelPengembalianKolektif {
    private String idPengembalian, tglKembali, status, idPeminjaman, idUser;

    public modelPengembalianKolektif() {
        
    }

    public modelPengembalianKolektif(String idPengembalian, String tglKembali, String status, String idPeminjaman, String idUser) {
        this.idPengembalian = idPengembalian;
        this.tglKembali = tglKembali;
        this.status = status;
        this.idPeminjaman = idPeminjaman;
        this.idUser = idUser;
    }

    public String getIdPengembalian() {
        return idPengembalian;
    }

    public void setIdPengembalian(String idPengembalian) {
        this.idPengembalian = idPengembalian;
    }

    public String getTglKembali() {
        return tglKembali;
    }

    public void setTglKembali(String tglKembali) {
        this.tglKembali = tglKembali;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getIdPeminjaman() {
        return idPeminjaman;
    }

    public void setIdPeminjaman(String idPeminjaman) {
        this.idPeminjaman = idPeminjaman;
    }

    public String getIdUser() {
        return idUser;
    }

    public void setIdUser(String idUser) {
        this.idUser = idUser;
    }
    
    // Method tambah
    public boolean tambah() {
        String sql = "INSERT INTO pengembalian_kolektif (id_pengembalian, tgl_kembali, status, id_peminjaman, id_user) VALUES (?,?,?,?,?)";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idPengembalian);
            ps.setString(2, tglKembali);
            ps.setString(3, status);
            ps.setString(4, idPeminjaman);
            ps.setString(5, idUser);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(null, "Gagal simpan pengembalian kolektif: " + e.getMessage());
            return false;
        }
    }
    
    public boolean updateStatusPeminjaman() {
        String sql = "UPDATE peminjaman_kolektif SET status='Kembali' WHERE id_peminjaman=?";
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
    
    public boolean kembalikan(String idDetailPinjam) {
        try {
            // 1. Simpan history pengembalian
            if (!tambah()) return false;

            // 2. Update detail-nya
            modelDetailPeminjamanKolektif detail = new modelDetailPeminjamanKolektif();
            detail.setIdDetail(idDetailPinjam);
            detail.setStatusKembali("Sudah Kembali");
            detail.updateStatusKembali();

            // 3. Update status peminjaman-nya
            updateStatusPeminjaman();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Tampil Semua
    public List<modelPengembalianKolektif> tampilSemua() {
        List<modelPengembalianKolektif> daftar = new ArrayList<>();
        String sql = "SELECT id_pengembalian, tgl_kembali, status, id_peminjaman, id_user "
                + "FROM pengembalian_kolektif ORDER BY tgl_kembali DESC";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                modelPengembalianKolektif p = new modelPengembalianKolektif(
                        rs.getString("id_pengembalian"),
                        rs.getString("tgl_kembali"),
                        rs.getString("status"),
                        rs.getString("id_peminjaman"),
                        rs.getString("id_user")
                );
                daftar.add(p);
            }
        } catch (SQLException e) {
            System.out.println("Gagal tampil pengembalian kolektif: " + e.getMessage());
        }
        return daftar;
    }
}
