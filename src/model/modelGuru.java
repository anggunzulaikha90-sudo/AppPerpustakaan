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
 * @author USERR
 */
public class modelGuru {
    private String id_guru, nama_guru, nip, status;

    public String getStatus() {
        return status;
    }

    public modelGuru(String id_guru, String nama_guru, String nip, String status) {
        this.id_guru = id_guru;
        this.nama_guru = nama_guru;
        this.nip = nip;
        this.status = status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getId_guru() {
        return id_guru;
    }

    public modelGuru() {
        
    }

    public void setId_guru() {
        this.id_guru = UUID.randomUUID().toString();
    }

    public String getNama_guru() {
        return nama_guru;
    }

    public void setNama_guru(String nama_guru) {
        this.nama_guru = nama_guru;
    }

    public String getNip() {
        return nip;
    }

    public void setNip(String nip) {
        this.nip = nip;
    }
    
    public boolean tambah() {
        String sql = "INSERT INTO guru"
                     + "(id_guru, nama_guru, nip, status)"
                     + "VALUES (?, ?, ?, ?)";
        
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, id_guru);
            ps.setString(2, nama_guru);
            ps.setString(3, nip);
            ps.setString(4, status);

            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.out.println("Gagal menambahkan data: " + e.getMessage());
            return false;
            }
         }
    
   public boolean ubah() {
        String sql = "UPDATE guru SET "
                   + "nama_guru = ?, nip = ?, status = ? "
                   + "WHERE id_guru = ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, nama_guru);
            ps.setString(2, nip);
            ps.setString(3, status);
            ps.setString(4, id_guru);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Gagal mengubah data: " + e.getMessage());
            return false;
        }
    }
    
   public boolean hapus() {
        String sql = "DELETE FROM guru WHERE id_guru = ?";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, id_guru);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Gagal menghapus data: " + e.getMessage());
            return false;
        }
   }
   
   public List<modelGuru> tampilSemua() {
    List<modelGuru> daftar = new ArrayList<>();

    String sql = "SELECT * FROM guru";

    try {
        Connection conn = koneksi.getConnection();
        PreparedStatement st = conn.prepareStatement(sql);
        ResultSet rs = st.executeQuery();

        while (rs.next()) {
            modelGuru k = new modelGuru(
                rs.getString("id_guru"),
                rs.getString("nama_guru"),
                rs.getString("nip"),
                rs.getString("status")
            );

            daftar.add(k);
        }

    } catch (SQLException e) {
        System.out.println("Gagal menampilkan data: " + e.getMessage());
    }

    return daftar;
}
   
   
public int hitungJumlah() {
    String sql = "SELECT COUNT(*) FROM guru";

    try (Connection conn = koneksi.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        if (rs.next()) {
            return rs.getInt(1);
        }

    } catch (SQLException e) {
        System.out.println("Gagal menghitung jumlah guru: " + e.getMessage());
    }

    return 0;
}

}
