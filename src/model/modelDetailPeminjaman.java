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
import javax.swing.JOptionPane;
/**
 *
 * @author ANGGUN Z
 */
public class modelDetailPeminjaman {
    private String idDetailPinjam, kodeBuku, judul, idPeminjaman;
    private int jumlah;

    public modelDetailPeminjaman() {
    }

    public modelDetailPeminjaman(String idDetailPinjam, Integer jumlah, String kodeBuku, String idPeminjaman) {
        this.idDetailPinjam = idDetailPinjam;
        this.jumlah = jumlah;
        this.kodeBuku = kodeBuku;
        this.idPeminjaman = idPeminjaman;
    }

    public String getIdDetailPinjam() {
        return idDetailPinjam;
    }

    public void setIdDetailPinjam(String idDetailPinjam) {
        this.idDetailPinjam = UUID.randomUUID().toString();;
    }

    public String getKodeBuku() {
        return kodeBuku;
    }

    public void setKodeBuku(String kodeBuku) {
        this.kodeBuku = kodeBuku;
    }

    public String getJudul() {
        return judul;
    }

    public void setJudul(String judul) {
        this.judul = judul;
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
        // penggunaan trigger
        String sql = "INSERT INTO detail_peminjaman (id_detail_pinjam, jumlah, kode_buku, id_peminjaman) VALUES (?, ?, ?, ?)";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idDetailPinjam);
            ps.setInt(2, jumlah);
            ps.setString(3, kodeBuku);
            ps.setString(4, idPeminjaman);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(null, "Gagal: " + e.getMessage());
            return false;
        }
    }
    
    public boolean hapus() {
        String sql = "DELETE FROM detail_peminjaman WHERE id_detail_pinjam = ?";
        try {Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql); 
            ps.setString(1, getIdDetailPinjam());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal hapus detail: " + e.getMessage());
            return false;
        }
    }
    
    
    public List<modelDetailPeminjaman> tampilSemua(String idPeminjaman) {
        List<modelDetailPeminjaman> daftar = new ArrayList<>();
        String sql = "SELECT dp.id_detail_pinjam, dp.jumlah, dp.kode_buku, dp.id_peminjaman, b.judul "
                   + "FROM detail_peminjaman dp JOIN buku b ON dp.kode_buku = b.kode_buku "
                   + "WHERE dp.id_peminjaman = ? ORDER BY b.judul";
        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idPeminjaman);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                modelDetailPeminjaman d = new modelDetailPeminjaman(
                       rs.getString("id_detail_pinjam"), rs.getInt("jumlah"),
                       rs.getString("kode_buku"), rs.getString("id_peminjaman"));
                       d.judul = rs.getString("judul");
                        
                        
                d.judul = rs.getString("judul");
                daftar.add(d);
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan detail peminjaman: " + e.getMessage());
        }
        return daftar;
    }
}
