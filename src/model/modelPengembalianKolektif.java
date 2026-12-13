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
public class modelPengembalianKolektif {
    private String idPengembalian, tglKembali, status, idPeminjaman, idUser;

    public modelPengembalianKolektif() {

    }

    public modelPengembalianKolektif(String idPengembalian, String tglKembali, String status, String idPeminjaman, String idUser) {
        this.idPengembalian = idPengembalian;
        this.tglKembali = tglKembali;
        this.status = status;
        this.idPeminjaman = idPeminjaman;
        this.idUser = idUser;
    }

    public String getIdPengembalian() {
        return idPengembalian;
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

    // Method tambah
    public boolean tambah() {
        String sql = "INSERT INTO pengembalian_kolektif (id_pengembalian, tgl_kembali, status, id_peminjaman, id_user) VALUES (?,?,?,?,?)";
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
            javax.swing.JOptionPane.showMessageDialog(null, "Gagal simpan pengembalian kolektif: " + e.getMessage());
            return false;
        }
    }

  
    public boolean ubah() {
        String sql = "UPDATE pengembalian_kolektif SET tgl_kembali = ?, status = ? "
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

            new modelDetailPeminjamanKolektif().updateStatusByPeminjaman(idPeminjaman, "Belum");

            PreparedStatement ps1 = conn.prepareStatement(
                    "UPDATE peminjaman_kolektif SET status = 'Dipinjam' WHERE id_peminjaman = ?");
            ps1.setString(1, idPeminjaman);
            ps1.executeUpdate();

            PreparedStatement ps2 = conn.prepareStatement(
                    "DELETE FROM pengembalian_kolektif WHERE id_pengembalian = ?");
            ps2.setString(1, idPengembalian);
            return ps2.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
            return false;
        }
    }

    public boolean updateStatusPeminjaman() {
        String sql = "UPDATE peminjaman_kolektif SET status='Kembali' WHERE id_peminjaman=?";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idPeminjaman);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    
    public int kembalikanSiswa(String idSiswa) {
        int berhasil = 0;
        List<String> daftarId = new ArrayList<>();
        List<String> daftarTempo = new ArrayList<>();

        String sql = "SELECT id_peminjaman, tgl_jatuh_tempo FROM peminjaman_kolektif "
                + "WHERE id_siswa = ? AND status <> 'Kembali'";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idSiswa);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                daftarId.add(rs.getString("id_peminjaman"));
                daftarTempo.add(rs.getString("tgl_jatuh_tempo"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }

        for (int i = 0; i < daftarId.size(); i++) {
            idPengembalian = UUID.randomUUID().toString();   // id baru tiap pengembalian
            idPeminjaman = daftarId.get(i);
            status = hitungStatus(daftarTempo.get(i), tglKembali);

            if (tambah()) {
                new modelDetailPeminjamanKolektif().updateStatusByPeminjaman(idPeminjaman, "Sudah Kembali");
                updateStatusPeminjaman();                    // jadi 'Kembali'
                berhasil++;
            }
        }
        return berhasil;
    }

    
    public String hitungStatus(String tglJatuhTempo, String tglKembali) {
        java.time.LocalDate tempo = java.time.LocalDate.parse(tglJatuhTempo.substring(0, 10));
        java.time.LocalDate kembali = java.time.LocalDate.parse(tglKembali.substring(0, 10));
        long selisih = java.time.temporal.ChronoUnit.DAYS.between(tempo, kembali);

        if (selisih > 0) {
            return "Terlambat";
        }
        return "Tepat Waktu";
    }

    // Tampil Semua
    public List<modelPengembalianKolektif> tampilSemua() {
        List<modelPengembalianKolektif> daftar = new ArrayList<>();
        String sql = "SELECT id_pengembalian, tgl_kembali, status, id_peminjaman, id_user "
                + "FROM pengembalian_kolektif ORDER BY tgl_kembali DESC";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                modelPengembalianKolektif p = new modelPengembalianKolektif(
                        rs.getString("id_pengembalian"),
                        rs.getString("tgl_kembali"),
                        rs.getString("status"),
                        rs.getString("id_peminjaman"),
                        rs.getString("id_user")
                );
                daftar.add(p);
            }
        } catch (SQLException e) {
            System.out.println("Gagal tampil pengembalian kolektif: " + e.getMessage());
        }
        return daftar;
    }

    public modelPeminjamanKolektif ambilAktifPerKelas(String idKelas) {
        String sql = "SELECT p.id_peminjaman, p.tgl_pinjam, p.tgl_jatuh_tempo, "
                + "p.periode, p.semester, p.status, p.id_siswa, p.id_user "
                + "FROM peminjaman_kolektif p "
                + "JOIN siswa s ON p.id_siswa = s.id_siswa "
                + "WHERE s.id_kelas = ? AND p.status <> 'Kembali' "
                + "ORDER BY p.tgl_jatuh_tempo ASC LIMIT 1";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idKelas);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new modelPeminjamanKolektif(
                        rs.getString("id_peminjaman"),
                        rs.getString("tgl_pinjam"),
                        rs.getString("tgl_jatuh_tempo"),
                        rs.getString("periode"),
                        rs.getString("semester"),
                        rs.getString("status"),
                        rs.getString("id_siswa"),
                        rs.getString("id_user")
                );
            }
        } catch (SQLException e) {
            System.out.println("Gagal mengambil peminjaman aktif: " + e.getMessage());
        }
        return null;
    }


    // ambil tanggal jatuh tempo satu peminjaman (yyyy-MM-dd), null kalau tidak ada

    public String ambilJatuhTempo(String idPeminjaman) {
        String sql = "SELECT tgl_jatuh_tempo FROM peminjaman_kolektif WHERE id_peminjaman = ?";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idPeminjaman);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("tgl_jatuh_tempo");
            }
        } catch (SQLException e) {
            System.out.println("Gagal mengambil jatuh tempo: " + e.getMessage());
        }
        return null;
    }
    
    public List<String[]> tampilLengkap() {
        List<String[]> daftar = new ArrayList<>();
        String sql = "SELECT pg.id_pengembalian, pg.tgl_kembali, s.nama_siswa, k.nama_kelas, "
                + "p.periode, pg.status, pg.id_peminjaman "
                + "FROM pengembalian_kolektif pg "
                + "JOIN peminjaman_kolektif p ON pg.id_peminjaman = p.id_peminjaman "
                + "JOIN siswa s ON p.id_siswa = s.id_siswa "
                + "JOIN kelas k ON s.id_kelas = k.id_kelas "
                + "ORDER BY pg.tgl_kembali DESC";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String[] baris = {
                    rs.getString("id_pengembalian"),
                    rs.getString("tgl_kembali"),
                    rs.getString("nama_siswa"),
                    rs.getString("nama_kelas"),
                    rs.getString("periode"),
                    rs.getString("status"),
                    rs.getString("id_peminjaman")
                };
                daftar.add(baris);
            }
        } catch (SQLException e) {
            System.out.println("Gagal menampilkan pengembalian: " + e.getMessage());
        }
        return daftar;
    }
}
