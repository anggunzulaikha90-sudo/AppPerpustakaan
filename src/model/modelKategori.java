/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import config.koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 *
 * @author ThinkPad
 */
public class modelKategori {
    private String id_kategori, nama_kategori;

    public String getId_kategori() {
        return id_kategori;
    }

    public modelKategori(String id_kategori, String nama_kategori) {
        this.id_kategori = id_kategori;
        this.nama_kategori = nama_kategori;
    }

    public modelKategori() {
    }

    public void setId_kategori(String id_kategori) {
        this.id_kategori = id_kategori;
    }

    public String getNama_kategori() {
        return nama_kategori;
    }

    public void setNama_kategori(String nama_kategori) {
        this.nama_kategori = nama_kategori;
    }
    
    public boolean tambah() {
        String sql = "INSERT INTO kategori "
                   + "(id_kategori, nama_kategori) "
                   + "VALUES (?, ?)";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, id_kategori);
            ps.setString(2, nama_kategori);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Gagal menambahkan data: " + e.getMessage());
            return false;
        }
    }

    
    public boolean ubah() {
        String sql = "UPDATE kategori SET nama_kategori = ? "
                   + "WHERE id_kategori = ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, nama_kategori);
            ps.setString(2, id_kategori);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Gagal mengubah data: " + e.getMessage());
            return false;
        }
    }
    
    
    public boolean hapus() {
        String sql = "DELETE FROM kategori WHERE id_kategori = ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, id_kategori);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Gagal menghapus data: " + e.getMessage());
            return false;
        }
    }
     
    public List<modelKategori> tampilSemua() {
        List<modelKategori> daftar = new ArrayList<>();

        String sql = "SELECT * FROM kategori";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement st = conn.prepareStatement(sql);
            ResultSet rs = st.executeQuery();

            while (rs.next()) {
                modelKategori k = new modelKategori(
                    rs.getString("id_kategori"),
                    rs.getString("nama_kategori")
                );

                daftar.add(k);
            }

            rs.close();
            st.close();
            conn.close();

        } catch (SQLException e) {
            System.out.println("Gagal menampilkan data: " + e.getMessage());
        }

        return daftar;
    }
     
     
         public List<modelKategori> cari(String keyword) {
        List<modelKategori> list = new ArrayList<>();
        String sql = "SELECT * FROM Kategori WHERE id_kategori LIKE ? OR nama_kategori LIKE ? ORDER BY nama_kategori";
        
        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            String kataKunci = "%" + keyword + "%";
            ps.setString(1, kataKunci);
            ps.setString(2, kataKunci);
            
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                modelKategori kat = new modelKategori();
                kat.setId_kategori(rs.getString("id_kategori"));
                kat.setNama_kategori(rs.getString("nama_kategori"));
                list.add(kat);
            }
        } catch (SQLException e) {
            System.err.println("Gagal mencari kategori: " + e.getMessage());
        }
        return list;
    }
         
         
public int hitungJumlah() {
    String sql = "SELECT COUNT(*) FROM kategori";

    try (Connection conn = koneksi.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        if (rs.next()) {
            return rs.getInt(1);
        }

    } catch (SQLException e) {
        System.out.println("Gagal menghitung jumlah kategori: " + e.getMessage());
    }

    return 0;
}


}
