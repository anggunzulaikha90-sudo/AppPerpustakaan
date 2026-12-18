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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class modelAkunPengguna {

    private String idUser;
    private String username;
    private String password;
    private String role;
    private String idGuru;
    private String status;

    public modelAkunPengguna() {
        
    }

    public modelAkunPengguna(String idUser, String username, String password, String role, String idGuru, String status) {
        this.idUser = idUser;
        this.username = username;
        this.password = password;
        this.role = role;
        this.idGuru = idGuru;
        this.status = status;
        
    }

    public String getIdUser() {
        return idUser;
    }

    public void setIdUser() {
        this.idUser = UUID.randomUUID().toString();
    }

    public void setIdUser(String idUser) {
    this.idUser = idUser;
    }
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getIdGuru() {
        return idGuru;
    }

    public void setIdGuru(String idGuru) {
        this.idGuru = idGuru;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    

    
    public boolean tambah() {

        // Pastikan ID menggunakan UUID, bukan format USR-...
        if (idUser == null || idUser.trim().isEmpty()
                || idUser.startsWith("USR-")) {
            setIdUser();
        }

        String sql = "INSERT INTO user "
                + "(id_user, username, password, role, id_guru, status) "
                + "VALUES (?, ?, MD5(?), ?, ?, ?)";

        try {
            Connection conn = koneksi.getConnection();

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, idUser);
                ps.setString(2, username);
                ps.setString(3, password);
                ps.setString(4, role);
                ps.setString(5, idGuru);
                ps.setString(6, status);

                return ps.executeUpdate() > 0;
            }

        } catch (Exception e) {
            System.out.println("Gagal tambah user: " + e.getMessage());
            return false;
        }
    }


    public boolean ubah() {
        // Jika password kosong, password lama tidak diubah
        boolean ubahPassword = password != null && !password.isEmpty();

        // PERBAIKAN 3: "id_user = ?" yang berlebih pada SET sudah dihapus
        String sql = ubahPassword
                ? "UPDATE user SET username = ?, password = MD5(?), role = ?, id_guru = ? WHERE id_user = ?"
                : "UPDATE user SET username = ?, role = ?, id_guru = ? WHERE id_user = ?";
        try {
            Connection conn = koneksi.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                int i = 1;
                ps.setString(i++, username);
                if (ubahPassword) {
                    ps.setString(i++, password);
                }
                ps.setString(i++, role);
                ps.setString(i++, idGuru);
                ps.setString(i, idUser);
                return ps.executeUpdate() > 0;
            }
        } catch (Exception e) {
            System.out.println("Gagal ubah user: " + e.getMessage());
            return false;
        }
    }

    public boolean hapus() {
        String sql = "DELETE FROM user WHERE id_user = ?";
        try {
            Connection conn = koneksi.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, idUser);
                return ps.executeUpdate() > 0;
            }
        } catch (Exception e) {
            System.out.println("Gagal hapus user: " + e.getMessage());
            return false;
        }
    }

    //  cek apakah username sudah dipakai (untuk validasi saat tambah)
    public boolean usernameSudahAda() {
        String sql = "SELECT 1 FROM user WHERE username = ?";
        try {
            Connection conn = koneksi.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, username);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next();
                }
            }
        } catch (Exception e) {
            System.out.println("Gagal cek username: " + e.getMessage());
            return false;
        }
    }

    // keyword kosong = tampilkan semua
    public List<modelAkunPengguna> tampilSemua(String keyword) {
    List<modelAkunPengguna> daftar = new ArrayList<>();

        String sql = "SELECT u.id_user, u.username, u.role, "
                   + "u.id_guru, u.status, g.nama_guru "
                   + "FROM user u "
                   + "LEFT JOIN guru g ON u.id_guru = g.id_guru "
                   + "WHERE u.username LIKE ? "
                   + "OR u.role LIKE ? "
                   + "OR g.nama_guru LIKE ? "
                   + "ORDER BY u.username ASC";

        try {
            Connection conn = koneksi.getConnection();

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                String cari = "%" + (keyword == null ? "" : keyword.trim()) + "%";

                ps.setString(1, cari);
                ps.setString(2, cari);
                ps.setString(3, cari);

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        modelAkunPengguna u = new modelAkunPengguna();

                        u.setIdUser(rs.getString("id_user"));
                        u.setUsername(rs.getString("username"));
                        u.setRole(rs.getString("role"));
                        u.setIdGuru(rs.getString("id_guru"));
                        u.setStatus(rs.getString("status"));

                        daftar.add(u);
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Gagal tampil user: " + e.getMessage());
        }

        return daftar;
    }


    public boolean login() {
        String sql = "SELECT u.id_user, u.username, u.role, "
                + "u.id_guru, g.nama_guru "
                + "FROM user u "
                + "LEFT JOIN guru g ON u.id_guru = g.id_guru "
                + "WHERE u.username = ? AND u.password = MD5(?)";

        try {
            Connection conn = koneksi.getConnection();

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, username);
                ps.setString(2, password);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        Session.idUser = rs.getString("id_user");
                        Session.username = rs.getString("username");
                        Session.role = rs.getString("role");
                        Session.namaPengguna = rs.getString("nama_guru");

                        return true;
                    }
                    Session.namaPengguna = rs.getString("nama_guru");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public void logout() {
        Session.idUser = null;
        Session.username = null;
        Session.password = null;
        Session.role = null;
    }


}