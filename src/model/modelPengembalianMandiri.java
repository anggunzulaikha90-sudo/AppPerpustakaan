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
public class modelPengembalianMandiri {
    
    public static final String STATUS_DIPINJAM = "Dipinjam";
    public static final String STATUS_KEMBALI = "Dikembalikan";

    
    public static final String BUKU_BELUM = "Belum kembali";
    public static final String BUKU_SUDAH = "Sudah kembali";
    
     private String idPengembalian, tglKembali, 
             status, idPeminjaman, idUser;

    public modelPengembalianMandiri() {
    }
     
     
     public modelPengembalianMandiri(String idPengembalian, String tglKembali, String status, String idPeminjaman, String idUser) {
        this.idPengembalian = idPengembalian;
        this.tglKembali = tglKembali;
        this.status = status;
        this.idPeminjaman = idPeminjaman;
        this.idUser = idUser;
    }

    public String getIdPengembalian() {
        return idPengembalian;
    }
    
    public void setIdPengembalian() {
        this.idPengembalian = UUID.randomUUID().toString();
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
     
     public boolean tambah() {
        String sql = "INSERT INTO pengembalian_mandiri (id_pengembalian, tgl_kembali, status, id_peminjaman, id_user) VALUES (?,?,?,?,?)";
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
            javax.swing.JOptionPane.showMessageDialog(null, "Gagal simpan pengembalian mandiri: " + e.getMessage());
            return false;
        }
    }

    public boolean ubah() {
        String sql = "UPDATE pengembalian_mandiri SET tgl_kembali = ?, status = ? "
                + "WHERE id_pengembalian = ?";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, tglKembali);
            ps.setString(2, status);
            ps.setString(3, idPengembalian);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
            return false;
        }
    }
    
     public boolean hapus() {
        try {
            Connection conn = koneksi.getConnection();

            new modelDetailPeminjamanMandiri().updateStatusByPeminjaman(idPeminjaman, BUKU_BELUM);
            updateStatusPeminjaman(STATUS_DIPINJAM);

            PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM pengembalian_mandiri WHERE id_pengembalian = ?");
            ps.setString(1, idPengembalian);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
            return false;
        }
    }
    
    public boolean updateStatusPeminjaman(String statusBaru) {
        String sql = "UPDATE peminjaman_mandiri SET status = ? WHERE id_peminjaman = ?";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, statusBaru);
            ps.setString(2, idPeminjaman);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    
    }
    
    public String hitungStatus(String tglJatuhTempo, String tglKembali) {
         if (tglJatuhTempo == null || tglJatuhTempo.trim().isEmpty()
            || tglKembali == null || tglKembali.trim().isEmpty()) {
            return "";
        }

        tglJatuhTempo = tglJatuhTempo.trim();
        tglKembali = tglKembali.trim();

        if (tglJatuhTempo.length() < 10 || tglKembali.length() < 10) {
            return "";
        }

        String tempo = tglJatuhTempo.substring(0, 10);
        String kembali = tglKembali.substring(0, 10);

        return kembali.compareTo(tempo) > 0
                ? "Terlambat"
                : "Tepat Waktu";
    }
    
    
    public boolean kembalikan() {
        String tempo = new modelPeminjamanMandiri()
                .ambilJatuhTempo(idPeminjaman);

        if (tempo == null || tempo.trim().isEmpty()) {
            return false;
        }

        setIdPengembalian();

        status = hitungStatus(tempo, tglKembali);

        if (status == null || status.isEmpty()) {
            return false;
        }

        if (!tambah()) {
            return false;
        }

        new modelDetailPeminjamanMandiri()
                .updateStatusByPeminjaman(idPeminjaman, BUKU_SUDAH);

        boolean berhasil = updateStatusPeminjaman(STATUS_KEMBALI);

        return berhasil;
    }

    
    // Method tampil semua
    
    public List<String[]> tampilLengkap(String kata) {
        List<String[]> daftar = new ArrayList<>();
        String sql = "SELECT pg.id_pengembalian, pg.tgl_kembali, "
                    + "s.nama_siswa, CONCAT(k.tingkat, ' ', k.nama_kelas) AS kelas, "
                    + "p.tgl_jatuh_tempo, pg.status, pg.id_peminjaman "
                    + "FROM pengembalian_mandiri pg "
                    + "JOIN peminjaman_mandiri p ON pg.id_peminjaman = p.id_peminjaman "
                    + "JOIN siswa s ON p.id_siswa = s.id_siswa "
                    + "JOIN kelas k ON s.id_kelas = k.id_kelas "
                    + "WHERE s.nama_siswa LIKE ? "
                    + "OR k.nama_kelas LIKE ? "
                    + "OR pg.status LIKE ? "
                    + "OR pg.tgl_kembali LIKE ? "
                    + "ORDER BY pg.tgl_kembali DESC";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, "%" + kata + "%");
            ps.setString(2, "%" + kata + "%");
            ps.setString(3, "%" + kata + "%");
            ps.setString(4, "%" + kata + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String[] baris = {
                    rs.getString("id_pengembalian"),
                    rs.getString("tgl_kembali"),
                    rs.getString("nama_siswa"),
                    rs.getString("kelas"),
                    rs.getString("tgl_jatuh_tempo"),
                    rs.getString("status"),
                    rs.getString("id_peminjaman")
                };
                daftar.add(baris);
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan pengembalian mandiri: " + e.getMessage());
        }
        return daftar;
    }
    
    
    
}
