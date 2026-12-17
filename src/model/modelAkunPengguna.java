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
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import javax.swing.table.DefaultTableModel;

public class modelAkunPengguna {

    private String idUser;
    private String username;
    private String password;
    private String role;
    private String idGuru;
    private String namaGuru;

    public modelAkunPengguna() {
    }

    public modelAkunPengguna(String idUser, String username, String password, String role, String idGuru) {
        this.idUser = idUser;
        this.username = username;
        this.password = password;
        this.role = role;
        this.idGuru = idGuru;
    }

    public String getIdUser() {
        return idUser;
    }

    public void setIdUser(String idUser) {
        this.idUser = UUID.randomUUID().toString();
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

    public String getNamaGuru() {
        return namaGuru;
    }

    public void setNamaGuru(String namaGuru) {
        this.namaGuru = namaGuru;
    }

    public Map<String, String> ambilMapGuru() throws SQLException {
        Map<String, String> hasil = new LinkedHashMap<>();
        Connection conn = koneksi.getConnection();
        if (conn == null) {
            throw new SQLException("Koneksi ke database db_perpus gagal.");
        }

        String sql = "SELECT id_guru, nama_guru FROM guru ORDER BY nama_guru ASC";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.put(rs.getString("nama_guru"), rs.getString("id_guru"));
            }
        }
        return hasil;
    }

    public DefaultTableModel getTableModel(String keyword) throws SQLException {
        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"ID User", "Username", "Role", "Guru Terkait"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        Connection conn = koneksi.getConnection();
        if (conn == null) {
            throw new SQLException("Koneksi ke database db_perpus gagal.");
        }

        String sql = "SELECT u.id_user, u.username, u.role, COALESCE(g.nama_guru, '-') AS nama_guru "
                   + "FROM user u "
                   + "LEFT JOIN guru g ON u.id_guru = g.id_guru "
                   + "WHERE u.id_user LIKE ? OR u.username LIKE ? OR u.role LIKE ? OR COALESCE(g.nama_guru, '') LIKE ? "
                   + "ORDER BY u.id_user ASC";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            String cari = "%" + (keyword == null ? "" : keyword.trim()) + "%";
            ps.setString(1, cari);
            ps.setString(2, cari);
            ps.setString(3, cari);
            ps.setString(4, cari);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getString("id_user"),
                        rs.getString("username"),
                        rs.getString("role"),
                        rs.getString("nama_guru")
                    });
                }
            }
        }
        return model;
    }

    public String generateIdUser() {
        return "USR-" + System.currentTimeMillis();
    }

    public boolean simpanUser(modelAkunPengguna user) throws SQLException {
        Connection conn = koneksi.getConnection();
        if (conn == null) {
            throw new SQLException("Koneksi ke database db_perpus gagal.");
        }

        String sql = "INSERT INTO user (id_user, username, password, role, id_guru) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getIdUser());
            ps.setString(2, user.getUsername());
            ps.setString(3, user.getPassword());
            ps.setString(4, user.getRole());
            ps.setString(5, user.getIdGuru());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean ubahUser(modelAkunPengguna user, boolean updatePassword) throws SQLException {
        Connection conn = koneksi.getConnection();
        if (conn == null) {
            throw new SQLException("Koneksi ke database db_perpus gagal.");
        }

        String sql = updatePassword
                ? "UPDATE user SET username = ?, password = ?, role = ?, id_guru = ? WHERE id_user = ?"
                : "UPDATE user SET username = ?, role = ?, id_guru = ? WHERE id_user = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            int idx = 1;
            ps.setString(idx++, user.getUsername());
            if (updatePassword) {
                ps.setString(idx++, user.getPassword());
            }
            ps.setString(idx++, user.getRole());
            ps.setString(idx++, user.getIdGuru());
            ps.setString(idx, user.getIdUser());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean hapusUser(String idUser) throws SQLException {
        Connection conn = koneksi.getConnection();
        if (conn == null) {
            throw new SQLException("Koneksi ke database db_perpus gagal.");
        }

        String sql = "DELETE FROM user WHERE id_user = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idUser);
            return ps.executeUpdate() > 0;
        }
    }

    public DefaultTableModel cariUser(String keyword) throws SQLException {
        return getTableModel(keyword);
    }
    
        // Method login
    public boolean login() {
        // Sesuaikan nama tabel (misal: akun_pengguna atau user) dan nama kolom sesuai database Anda
        String sql = "SELECT * FROM user WHERE username = ? AND password = MD5(?)";

        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                // Menyimpan data hasil query ke variabel Session
                Session.idUser = rs.getString("id_user");
                Session.username = rs.getString("username");
                Session.password = rs.getString("password");
                Session.role = rs.getString("role");
                                
                return true;
            } else {
                return false;
            }
        } catch (SQLException e) {
            System.out.println("Gagal login pengguna: " + e.getMessage());
            return false;
        }
    }

    // Method logout
    public void logout() {
        Session.idUser = null;
        Session.username = null;
        Session.password = null;
        Session.role = null;
    }
}