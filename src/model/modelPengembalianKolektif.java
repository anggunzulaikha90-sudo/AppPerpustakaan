
package model;

import config.koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class modelPengembalianKolektif {

    private String idPengembalian;
    private String tglKembali;
    private String status;
    private String idPeminjaman;
    private String idUser;

    public modelPengembalianKolektif() {
    }

    public modelPengembalianKolektif(
            String idPengembalian,
            String tglKembali,
            String status,
            String idPeminjaman,
            String idUser) {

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

    //  TAMBAH PENGEMBALIAN 

    public boolean tambah() {

        String sql = "INSERT INTO pengembalian_kolektif "
                + "(id_pengembalian, tgl_kembali, status, id_peminjaman, id_user) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, idPengembalian);
            ps.setString(2, tglKembali);
            ps.setString(3, status);
            ps.setString(4, idPeminjaman);
            ps.setString(5, idUser);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(
                    null,
                    "Gagal menyimpan pengembalian: " + e.getMessage()
            );
            return false;
        }
    }

    //  UBAH PENGEMBALIAN 

    public boolean ubah() {

        String sql = "UPDATE pengembalian_kolektif "
                + "SET tgl_kembali = ?, status = ? "
                + "WHERE id_pengembalian = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tglKembali);
            ps.setString(2, status);
            ps.setString(3, idPengembalian);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(
                    null,
                    "Gagal mengubah pengembalian: " + e.getMessage()
            );
            return false;
        }
    }

    //  HAPUS PENGEMBALIAN 

    public boolean hapus() {

        String sqlHapus = "DELETE FROM pengembalian_kolektif "
                + "WHERE id_pengembalian = ?";

        try (Connection conn = koneksi.getConnection()) {

            conn.setAutoCommit(false);

            try {
                // Hapus data pengembalian terlebih dahulu.
                try (PreparedStatement ps = conn.prepareStatement(sqlHapus)) {
                    ps.setString(1, idPengembalian);
                    ps.executeUpdate();
                }

                // Hitung ulang status peminjaman induk.
                perbaruiStatusPeminjaman(conn, idPeminjaman);

                conn.commit();
                return true;

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(
                    null,
                    "Gagal menghapus pengembalian: " + e.getMessage()
            );
            return false;
        }
    }

    //  UBAH STATUS DETAIL SISWA 

    public boolean updateStatusByPeminjamanDanSiswa(
        String idPeminjaman,
        String idSiswa,
        String status) {

        String sql = "UPDATE siswa_peminjaman_kolektif "
                + "SET status_kembali = ? "
                + "WHERE id_peminjaman = ? AND id_siswa = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setString(2, idPeminjaman);
            ps.setString(3, idSiswa);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    //  PROSES PENGEMBALIAN SISWA 

    public int kembalikanSiswa(String idSiswa) {

        int berhasil = 0;

        String sql = "SELECT p.id_peminjaman, p.tgl_jatuh_tempo "
                + "FROM peminjaman_kolektif p "
                + "JOIN siswa_peminjaman_kolektif sp "
                + "ON p.id_peminjaman = sp.id_peminjaman "
                + "WHERE sp.id_siswa = ? "
                + "AND sp.status_kembali <> 'Sudah Kembali' "
                + "AND p.status <> 'Kembali'";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, idSiswa);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    String idPinjam = rs.getString("id_peminjaman");
                    String jatuhTempo = rs.getString("tgl_jatuh_tempo");

                    String statusKembali = hitungStatus(
                            jatuhTempo,
                            tglKembali
                    );

                    this.idPengembalian = UUID.randomUUID().toString();
                    this.idPeminjaman = idPinjam;
                    this.status = statusKembali;

                    if (tambah()) {

                        boolean updateDetail =
                                updateStatusByPeminjamanDanSiswa(
                                        idPinjam,
                                        idSiswa,
                                        "Sudah Kembali"
                                );

                        if (updateDetail) {
                            perbaruiStatusPeminjaman(idPinjam);
                            berhasil++;
                        }
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(
                    null,
                    "Gagal memproses pengembalian: " + e.getMessage()
            );
        }

        return berhasil;
    }

    //  HITUNG TEPAT WAKTU / TERLAMBAT 

    public String hitungStatus(
            String tglJatuhTempo,
            String tglKembali) {

        if (tglJatuhTempo == null || tglKembali == null) {
            throw new IllegalArgumentException(
                    "Tanggal jatuh tempo dan tanggal kembali tidak boleh kosong."
            );
        }

        java.time.LocalDate tempo =
                java.time.LocalDate.parse(tglJatuhTempo.substring(0, 10));

        java.time.LocalDate kembali =
                java.time.LocalDate.parse(tglKembali.substring(0, 10));

        if (kembali.isAfter(tempo)) {
            return "Terlambat";
        }

        return "Tepat Waktu";
    }

    //  TAMPIL SEMUA 

    public List<modelPengembalianKolektif> tampilSemua() {

        List<modelPengembalianKolektif> daftar = new ArrayList<>();

        String sql = "SELECT id_pengembalian, tgl_kembali, status, "
                + "id_peminjaman, id_user "
                + "FROM pengembalian_kolektif "
                + "ORDER BY tgl_kembali DESC";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                modelPengembalianKolektif p =
                        new modelPengembalianKolektif(
                                rs.getString("id_pengembalian"),
                                rs.getString("tgl_kembali"),
                                rs.getString("status"),
                                rs.getString("id_peminjaman"),
                                rs.getString("id_user")
                        );

                daftar.add(p);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return daftar;
    }

    //  AMBIL PEMINJAMAN AKTIF PER KELAS 

    public modelPeminjamanKolektif ambilAktifPerKelas(String idKelas) {

        String sql = "SELECT p.id_peminjaman, p.tgl_pinjam, "
                + "p.tgl_jatuh_tempo, p.periode, p.semester, "
                + "p.status, p.id_siswa, p.id_user "
                + "FROM peminjaman_kolektif p "
                + "JOIN siswa s ON p.id_siswa = s.id_siswa "
                + "WHERE s.id_kelas = ? "
                + "AND p.status <> 'Sudah Kembali' " // tidak sama dengan
                + "ORDER BY p.tgl_jatuh_tempo ASC LIMIT 1";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, idKelas);

            try (ResultSet rs = ps.executeQuery()) {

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
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    //  AMBIL TANGGAL JATUH TEMPO 

    public String ambilJatuhTempo(String idPeminjaman) {

        String sql = "SELECT tgl_jatuh_tempo "
                + "FROM peminjaman_kolektif "
                + "WHERE id_peminjaman = ?";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, idPeminjaman);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getString("tgl_jatuh_tempo");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    //  TAMPIL RIWAYAT LENGKAP 

    public List<String[]> tampilLengkap() {

    List<String[]> daftar = new ArrayList<>();

        String sql = "SELECT "
                + "pg.id_pengembalian, "
                + "pg.tgl_kembali, "

                + "(SELECT GROUP_CONCAT(DISTINCT s.nama_siswa "
                + "ORDER BY s.nama_siswa SEPARATOR ', ') "
                + "FROM siswa_peminjaman_kolektif sp "
                + "JOIN siswa s ON sp.id_siswa = s.id_siswa "
                + "WHERE sp.id_peminjaman = p.id_peminjaman) "
                + "AS nama_siswa, "

                + "(SELECT GROUP_CONCAT(DISTINCT "
                + "CONCAT_WS(' ', "
                + "NULLIF(TRIM(k.tingkat), ''), "
                + "NULLIF(TRIM(k.nama_kelas), '')) "
                + "ORDER BY k.nama_kelas SEPARATOR ', ') "
                + "FROM siswa_peminjaman_kolektif sp "
                + "JOIN siswa s ON sp.id_siswa = s.id_siswa "
                + "JOIN kelas k ON s.id_kelas = k.id_kelas "
                + "WHERE sp.id_peminjaman = p.id_peminjaman) "
                + "AS nama_kelas, "

                + "p.periode, "
                + "pg.status, "
                + "pg.id_peminjaman "

                + "FROM pengembalian_kolektif pg "
                + "JOIN peminjaman_kolektif p "
                + "ON pg.id_peminjaman = p.id_peminjaman "
                + "ORDER BY pg.tgl_kembali DESC";

        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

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
            e.printStackTrace();
        }

        return daftar;
    }

    //  PERBARUI STATUS PEMINJAMAN INDUK 

    public void perbaruiStatusPeminjaman(String idPeminjaman) {

        try (Connection conn = koneksi.getConnection()) {
            perbaruiStatusPeminjaman(conn, idPeminjaman);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void perbaruiStatusPeminjaman(
        Connection conn,
        String idPeminjaman) throws SQLException {

       String sqlHitung = "SELECT COUNT(*) AS total, "
        + "SUM(CASE WHEN status_kembali = 'Sudah Kembali' "
        + "THEN 1 ELSE 0 END) AS sudah_kembali "
        + "FROM siswa_peminjaman_kolektif "
        + "WHERE id_peminjaman = ?";

        String sqlUpdate = "UPDATE peminjaman_kolektif "
                + "SET status = ? WHERE id_peminjaman = ?";

        int total = 0;
        int sudahKembali = 0;

        try (PreparedStatement ps = conn.prepareStatement(sqlHitung)) {

            ps.setString(1, idPeminjaman);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    total = rs.getInt("total");
                    sudahKembali = rs.getInt("sudah_kembali");
                }
            }
        }

        String statusBaru;

        if (total == 0 || sudahKembali == 0) {
            statusBaru = "Dipinjam";
        } else if (sudahKembali == total) {
            statusBaru = "Kembali";
        } else {
            statusBaru = "Sebagian Kembali";
        }

        try (PreparedStatement ps = conn.prepareStatement(sqlUpdate)) {
            ps.setString(1, statusBaru);
            ps.setString(2, idPeminjaman);
            ps.executeUpdate();
        }
    }
}
