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
public class modelBuku {
   private String kode_buku, judul, tahun_terbit, stok, id_kategori;

   
    public modelBuku(String kode_buku, String judul, String tahun_terbit, String stok, String id_kategori) {
        this.kode_buku = kode_buku;
        this.judul = judul;
        this.tahun_terbit = tahun_terbit;
        this.stok = stok;
        this.id_kategori = id_kategori;
    }

    public modelBuku() {
    }

     public String getKode_buku() {
        return kode_buku;
    }

    public void setKode_buku(String kode_buku) {
        this.kode_buku = kode_buku;
    }

    public String getJudul() {
        return judul;
    }

    
    public void setJudul(String judul) {
        this.judul = judul;
    }

    public String getTahun_terbit() {
        return tahun_terbit;
    }

    public void setTahun_terbit(String tahun_terbit) {
        this.tahun_terbit = tahun_terbit;
    }

    public String getStok() {
        return stok;
    }

    public void setStok(String stok) {
        this.stok = stok;
    }

    public String getId_kategori() {
        return id_kategori;
    }

    public void setId_kategori(String id_kategori) {
        this.id_kategori = id_kategori;
    }
    
    
   
  // TAMBAH BUKU
    public boolean tambah() {
        String sql = "INSERT INTO buku "
                + "(kode_buku, judul, tahun_terbit, stok, id_kategori) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, kode_buku);
            ps.setString(2, judul);
            ps.setString(3, tahun_terbit);
            ps.setString(4, stok);
            ps.setString(5, id_kategori);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Gagal menambahkan data: " + e.getMessage());
            return false;
        }
    }

    // UBAH BUKU
    public boolean ubah() {
        String sql = "UPDATE buku SET "
                + "judul = ?, tahun_terbit = ?, stok = ?, id_kategori = ? "
                + "WHERE kode_buku = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, judul);
            ps.setString(2, tahun_terbit);
            ps.setString(3, stok);
            ps.setString(4, id_kategori);
            ps.setString(5, kode_buku);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Gagal mengubah data: " + e.getMessage());
            return false;
        }
    }

    // HAPUS BUKU
    public boolean hapus() {
        String sql = "DELETE FROM buku WHERE kode_buku = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, kode_buku);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Gagal menghapus data: " + e.getMessage());
            return false;
        }
    }

    // TAMPIL SEMUA BUKU
    public List<modelBuku> tampilSemua() {
        List<modelBuku> daftar = new ArrayList<>();

        String sql = "SELECT kode_buku, judul, tahun_terbit, stok, id_kategori "
                + "FROM buku ORDER BY judul";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                modelBuku b = new modelBuku(
                        rs.getString("kode_buku"),
                        rs.getString("judul"),
                        rs.getString("tahun_terbit"),
                        rs.getString("stok"),
                        rs.getString("id_kategori")
                );

                daftar.add(b);
            }

        } catch (SQLException e) {
            System.out.println("Gagal menampilkan data: " + e.getMessage());
        }

        return daftar;
    }

    // CARI BUKU
        public List<modelBuku> cari(String kata) {
        if (kata == null || kata.trim().isEmpty()) {
            return tampilSemua();
        }

        List<modelBuku> daftar = new ArrayList<>();
        
        // Format kata kunci menjadi "+kata1* +kata2*" untuk Boolean Mode
        String[] kataArray = kata.trim().split("\\s+");
        StringBuilder booleanQuery = new StringBuilder();
        for (String k : kataArray) {
            booleanQuery.append("+").append(k).append("* ");
        }

        String sql = "SELECT * FROM buku WHERE MATCH(judul, kode_buku) AGAINST(? IN BOOLEAN MODE) ORDER BY judul";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, booleanQuery.toString().trim());
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                modelBuku b = new modelBuku(
                    rs.getString("kode_buku"),
                    rs.getString("judul"),
                    rs.getString("tahun_terbit"),
                    rs.getString("stok"),
                    rs.getString("id_kategori")
                );
                daftar.add(b);
            }
        } catch (SQLException e) {
            System.out.println("Gagal mencari buku: " + e.getMessage());
        }
        return daftar;
    }

    
    
public int hitungJumlah() {
    String sql = "SELECT COUNT(*) FROM buku";

    try (Connection conn = koneksi.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        if (rs.next()) {
            return rs.getInt(1);
        }

    } catch (SQLException e) {
        System.out.println("Gagal menghitung jumlah buku: " + e.getMessage());
    }

    return 0;
}



}

