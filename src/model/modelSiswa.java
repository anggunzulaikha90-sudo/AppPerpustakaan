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
public class modelSiswa {
    private String idSiswa, namaSiswa, idKelas;

    public modelSiswa() {
    }

    public modelSiswa(String idSiswa, String namaSiswa, String idKelas) {
        this.idSiswa = idSiswa;
        this.namaSiswa = namaSiswa;
        this.idKelas = idKelas;
    }

    public String getIdSiswa() {
        return idSiswa;
    }

    public void setIdSiswa(String idSiswa) {
        this.idSiswa = idSiswa;
    }

    public String getNamaSiswa() {
        return namaSiswa;
    }

    public void setNamaSiswa(String namaSiswa) {
        this.namaSiswa = namaSiswa;
    }

    public String getIdKelas() {
        return idKelas;
    }

    public void setIdKelas(String idKelas) {
        this.idKelas = idKelas;
    }
    
     // Method tambah()
    public boolean tambah() {
        String sql = "INSERT INTO siswa "
                + "(id_siswa, nama_siswa, id_kelas)"
                + "VALUES (?, ?, ?)";
        
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            
            ps.setString(1, idSiswa);
            ps.setString(2, namaSiswa);
            ps.setString(3, idKelas);
            
            
            return ps.executeUpdate() > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
             javax.swing.JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
            return false;
        }
        
    }
    
    // Method ubah()
    public boolean ubah() {
        String sql = "UPDATE siswa SET "
                + "id_siswa = ?, nama_siswa = ?, id_kelas = ? "
                + "WHERE id_siswa = ?";
        
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            
            ps.setString(1, idSiswa);
            ps.setString(2, namaSiswa);
            ps.setString(3, idKelas);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
             e.printStackTrace();
             javax.swing.JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
            return false;
        }
    }
    
    // Method hapus()
    public boolean hapus() {
        String sql = "DELETE FROM siswa WHERE id_siswa = ?";
        
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            
            ps.setString(1, idSiswa);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
             javax.swing.JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
            return false;
        } 
    }
    
    // Method tampilSemua()
    public List<modelSiswa> tampilSemua() {
        List<modelSiswa> daftar = new ArrayList<>();
        
        String sql = "SELECT * FROM siswa ORDER BY nama_siswa ASC";
        
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                modelSiswa siswa = new modelSiswa(
                        rs.getString("id_siswa"),
                        rs.getString("nama_siswa"),
                        rs.getString("id_kelas")
                        
                        
                );
                daftar.add(siswa);
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan siswa: " + e.getMessage());
        }
        return daftar;
        
               
    }
    
}
