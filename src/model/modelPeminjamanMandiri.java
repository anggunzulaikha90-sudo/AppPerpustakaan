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
public class modelPeminjamanMandiri {
    private String idPeminjaman, tglPinjam,
            tglJatuhTempo, status, idSiswa, idUser;

    public modelPeminjamanMandiri() {
    }

    public modelPeminjamanMandiri(String idPeminjaman, String tglPinjam, String tglJatuhTempo, String status, String idSiswa, String idUser) {
        this.idPeminjaman = idPeminjaman;
        this.tglPinjam = tglPinjam;
        this.tglJatuhTempo = tglJatuhTempo;
        this.status = status;
        this.idSiswa = idSiswa;
        this.idUser = idUser;
    }

    public String getIdPeminjaman() {
        return idPeminjaman;
    }

    public void setIdPeminjaman(String idPeminjaman) {
        this.idPeminjaman = UUID.randomUUID().toString();
    }

    public String getTglPinjam() {
        return tglPinjam;
    }

    public void setTglPinjam(String tglPinjam) {
        this.tglPinjam = tglPinjam;
    }

    public String getTglJatuhTempo() {
        return tglJatuhTempo;
    }

    public void setTglJatuhTempo(String tglJatuhTempo) {
        this.tglJatuhTempo = tglJatuhTempo;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getIdSiswa() {
        return idSiswa;
    }

    public void setIdSiswa(String idSiswa) {
        this.idSiswa = idSiswa;
    }

    public String getIdUser() {
        return idUser;
    }

    public void setIdUser(String idUser) {
        this.idUser = idUser;
    }
    
    // Method tambah()
    public boolean tambah() {
        String sql = "INSERT INTO peminjaman_mandiri "
                + "(id_peminjaman, tgl_pinjam, tgl_jatuh_tempo, status, id_siswa, id_user)"
                + "VALUES (?, ?, ?, ?, ?, ?)";
        
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            
            ps.setString(1, idPeminjaman);
            ps.setString(2, tglPinjam);
            ps.setString(3, tglJatuhTempo);
            ps.setString(4, status);
            ps.setString(5, idSiswa);
            ps.setString(6, idUser);
            
            
            return ps.executeUpdate() > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
             javax.swing.JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
            return false;
        }
        
    }
    
    // Method ubah()
    public boolean ubah() {
        String sql = "UPDATE peminjaman_mandiri SET "
                + "id_peminjaman = ?, tgl_pinjam = ?, tgl_jatuh_tempo = ?, status = ?, id_siswa = ?, id_user = ? "
                + "WHERE id_peminjaman = ?";
        
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            
            ps.setString(1, idPeminjaman);
            ps.setString(2, tglPinjam);
            ps.setString(3, tglJatuhTempo);
            ps.setString(4, status);
            ps.setString(5, idSiswa);
            ps.setString(6, idUser);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
             e.printStackTrace();
             javax.swing.JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
            return false;
        }
    }
    
    // Method hapus()
    public boolean hapus() {
        String sql = "DELETE FROM peminjaman_mandiri WHERE id_peminjaman = ?";
        
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            
            ps.setString(1, idPeminjaman);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
             javax.swing.JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
            return false;
        } 
        
        
    }
       
    // Method tampilSemua()
    public List<modelPeminjamanMandiri> tampilSemua() {
        List<modelPeminjamanMandiri> daftar = new ArrayList<>();
        
        String sql = "SELECT p.id_peminjaman, p.tgl_pinjam, p.tgl_jatuh_tempo, " +
                 "p.status, p.id_siswa, s.nama_siswa, p.id_user " +
                 "FROM peminjaman_mandiri p " +
                 "LEFT JOIN siswa s ON p.id_siswa = s.id_siswa " +
                 "ORDER BY p.tgl_pinjam DESC";
        
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                modelPeminjamanMandiri pinjamMandiri = new modelPeminjamanMandiri(
                        rs.getString("id_peminjaman"),
                        rs.getString("tgl_pinjam"),
                        rs.getString("tgl_jatuh_tempo"),
                        rs.getString("status"),
                        rs.getString("id_siswa"),
                        rs.getString("id_user")
                        
                        
                );
                daftar.add(pinjamMandiri);
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan peminjaman mandiri: " + e.getMessage());
        }
        return daftar;
    }
}
