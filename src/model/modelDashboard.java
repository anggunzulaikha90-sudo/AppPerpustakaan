/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;
import config.koneksi;
import java.sql.Connection;
import java.sql.CallableStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author ANGGUN Z
 */
public class modelDashboard {
    
// Menyimpan data statistik
    private int totalBuku;
    private int sedangDipinjam;
    private int terlambat;
    private int siswaTerdaftar;

    // Menyimpan data tabel
    private final List<Object[]> belumDikembalikan = new ArrayList<>();
    private final List<Object[]> koleksiBuku = new ArrayList<>();
    private final List<Object[]> peminjamanTerbaru = new ArrayList<>();
    
    // Getter statistik
    public int getTotalBuku() {
        return totalBuku;
    }

    public int getSedangDipinjam() {
        return sedangDipinjam;
    }

    public int getTerlambat() {
        return terlambat;
    }

    public int getSiswaTerdaftar() {
        return siswaTerdaftar;
    }

    // Getter tabel
    public List<Object[]> getBelumDikembalikan() {
        return belumDikembalikan;
    }

    public List<Object[]> getKoleksiBuku() {
        return koleksiBuku;
    }

    public List<Object[]> getPeminjamanTerbaru() {
        return peminjamanTerbaru;
    }
    
    
    private void bacaBaris(ResultSet rs, List<Object[]> tujuan) throws SQLException {
    int jumlahKolom = rs.getMetaData().getColumnCount();
    while (rs.next()) {
        Object[] baris = new Object[jumlahKolom];
        for (int i = 0; i < jumlahKolom; i++) {
            baris[i] = rs.getString(i + 1);
        }
        tujuan.add(baris);
    }
}

    // Mengambil seluruh data dashboard
    public void getDataDashboard() throws SQLException {

        // Kosongkan data sebelumnya
        belumDikembalikan.clear();
        koleksiBuku.clear();
        peminjamanTerbaru.clear();

        Connection conn = koneksi.getConnection();

        if (conn == null) {
            throw new SQLException("Koneksi database gagal!");
        }

        try (CallableStatement cs =
                conn.prepareCall("{CALL sp_dashboard_perpustakaan()}")) {

            boolean hasResult = cs.execute();

            // RESULT SET 1: Statistik
            if (hasResult) {
                try (ResultSet rs = cs.getResultSet()) {
                    if (rs.next()) {
                        totalBuku = rs.getInt("total_buku");
                        sedangDipinjam = rs.getInt("sedang_dipinjam");
                        terlambat = rs.getInt("terlambat");
                        siswaTerdaftar = rs.getInt("siswa_terdaftar");
                    }
                }
            }

            // RESULT SET 2: Buku belum dikembalikan
            if (cs.getMoreResults()) {
                try (ResultSet rs = cs.getResultSet()) {
                    bacaBaris(rs, belumDikembalikan);
                }
            }

            // RESULT SET 3: Koleksi buku
            if (cs.getMoreResults()) {
                try (ResultSet rs = cs.getResultSet()) {
                    bacaBaris(rs, koleksiBuku);
                }
            }

            // RESULT SET 4: Peminjaman terbaru
            if (cs.getMoreResults()) {
                try (ResultSet rs = cs.getResultSet()) {
                    bacaBaris(rs, peminjamanTerbaru);
                }
            }
        }
    }

    

}
