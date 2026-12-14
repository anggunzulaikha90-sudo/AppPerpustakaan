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
 * @author Al
 */
public class modelAkunPengguna {

    private String idUser, username, password, role, idGuru, namaGuru;

    public modelAkunPengguna() {
    }

    public modelAkunPengguna(String idUser, String username, String password, String role, String idGuru) {
        this.idUser = idUser;
        this.username = username;
        this.password = password;
        this.role = role;
        this.idGuru = idGuru;
    }

    public modelAkunPengguna(String idUser, String username, String password, String role, String idGuru, String namaGuru) {
        this.idUser = idUser;
        this.username = username;
        this.password = password;
        this.role = role;
        this.idGuru = idGuru;
        this.namaGuru = namaGuru;
    }

    public String getIdUser() {
        return idUser;
    }

    public void setIdUser(String idUser) {
        this.idUser = idUser;
    }

    public void generateIdUser() {
        this.idUser = "USR-" + UUID.randomUUID().toString().substring(0, 8);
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

    public boolean tambah() {
        String sql = "INSERT INTO user (id_user, username, password, role, id_guru) "
                + "VALUES (?, ?, md5(?), ?, ?)";
        try {
            Connection conn = koneksi.getConnection();
            if (conn == null) {
                return false;
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, idUser);
                ps.setString(2, username);
                ps.setString(3, password);
                ps.setString(4, role);
                ps.setString(5, idGuru);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.out.println("Gagal menambah user: " + e.getMessage());
            return false;
        }
    }

    public boolean ubah() {
        boolean gantiPassword = password != null && !password.trim().isEmpty();
        String sql = gantiPassword
                ? "UPDATE user SET username = ?, password = md5(?), role = ?, id_guru = ? WHERE id_user = ?"
                : "UPDATE user SET username = ?, role = ?, id_guru = ? WHERE id_user = ?";

        try {
            Connection conn = koneksi.getConnection();
            if (conn == null) {
                return false;
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, username);
                if (gantiPassword) {
                    ps.setString(2, password);
                    ps.setString(3, role);
                    ps.setString(4, idGuru);
                    ps.setString(5, idUser);
                } else {
                    ps.setString(2, role);
                    ps.setString(3, idGuru);
                    ps.setString(4, idUser);
                }
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.out.println("Gagal mengubah user: " + e.getMessage());
            return false;
        }
    }

    public boolean hapus() {
        String sql = "DELETE FROM user WHERE id_user = ?";
        try {
            Connection conn = koneksi.getConnection();
            if (conn == null) {
                return false;
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, idUser);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.out.println("Gagal menghapus user: " + e.getMessage());
            return false;
        }
    }

   public List<modelAkunPengguna> tampilSemua(String keyword) {
        List<modelAkunPengguna> daftar = new ArrayList<>();
        String cari = (keyword == null) ? "" : keyword.trim();

        String sql = "SELECT u.id_user, u.username, u.password, u.role, u.id_guru, g.nama_guru "
                + "FROM user u "
                + "LEFT JOIN guru g ON u.id_guru = g.id_guru "
                + "WHERE u.username LIKE ? OR u.role LIKE ? OR u.id_guru LIKE ? OR g.nama_guru LIKE ? "
                + "ORDER BY u.username ASC";

        try {
            Connection conn = koneksi.getConnection();
            if (conn == null) {
                return daftar;
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                String pattern = "%" + cari + "%";
                ps.setString(1, pattern);
                ps.setString(2, pattern);
                ps.setString(3, pattern);
                ps.setString(4, pattern);

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        daftar.add(new modelAkunPengguna(
                                rs.getString("id_user"),
                                rs.getString("username"),
                                rs.getString("password"),
                                rs.getString("role"),
                                rs.getString("id_guru"),
                                rs.getString("nama_guru")
                        ));
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal mengambil data user: " + e.getMessage());
        }

        return daftar;
    }

    public String prosesTambah(String usernameInput, String passwordInput, String roleInput, String idGuruInput) {
        if (usernameInput == null || usernameInput.trim().isEmpty()) {
            return "Username wajib diisi.";
        }
        if (passwordInput == null || passwordInput.trim().isEmpty()) {
            return "Password wajib diisi.";
        }
        if (roleInput == null || roleInput.trim().isEmpty() || roleInput.startsWith("--")) {
            return "Pilih role terlebih dahulu.";
        }
        if (idGuruInput == null || idGuruInput.trim().isEmpty() || idGuruInput.startsWith("--")) {
            return "Pilih guru terlebih dahulu.";
        }

        generateIdUser();
        this.username = usernameInput.trim();
        this.password = passwordInput;
        this.role = roleInput.trim();
        this.idGuru = idGuruInput.trim();

        return tambah() ? "Akun pengguna berhasil ditambahkan." : "Gagal menambahkan akun pengguna.";
    }

    public String prosesUbah(String idUserTarget, String usernameInput, String passwordInput, String roleInput, String idGuruInput) {
        if (idUserTarget == null || idUserTarget.trim().isEmpty()) {
            return "Pilih data pengguna pada tabel terlebih dahulu.";
        }
        if (usernameInput == null || usernameInput.trim().isEmpty()) {
            return "Username wajib diisi.";
        }
        if (roleInput == null || roleInput.trim().isEmpty() || roleInput.startsWith("--")) {
            return "Pilih role terlebih dahulu.";
        }
        if (idGuruInput == null || idGuruInput.trim().isEmpty() || idGuruInput.startsWith("--")) {
            return "Pilih guru terlebih dahulu.";
        }

        this.idUser = idUserTarget.trim();
        this.username = usernameInput.trim();
        this.password = passwordInput;
        this.role = roleInput.trim();
        this.idGuru = idGuruInput.trim();

        return ubah() ? "Akun pengguna berhasil diperbarui." : "Gagal memperbarui akun pengguna.";
    }

    public String prosesHapus(String idUserTarget) {
        if (idUserTarget == null || idUserTarget.trim().isEmpty()) {
            return "Pilih data pengguna pada tabel terlebih dahulu.";
        }

        this.idUser = idUserTarget.trim();
        return hapus() ? "Akun pengguna berhasil dihapus." : "Gagal menghapus akun pengguna.";
    }

    public boolean login() {
        String sql = "SELECT id_user, username, password, role, id_guru FROM user "
                + "WHERE username = ? AND password = md5(?) LIMIT 1";

        try {
            Connection conn = koneksi.getConnection();
            if (conn == null) {
                return false;
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, username);
                ps.setString(2, password);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        Session.idPengguna = rs.getString("id_user");
                        Session.userName = rs.getString("username");
                        Session.password = rs.getString("password");
                        Session.role = rs.getString("role");
                        return true;
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal login: " + e.getMessage());
        }

        return false;
    }

    public void logOut() {
        Session.idPengguna = null;
        Session.namaPengguna = null;
        Session.userName = null;
        Session.password = null;
        Session.role = null;
    }
}