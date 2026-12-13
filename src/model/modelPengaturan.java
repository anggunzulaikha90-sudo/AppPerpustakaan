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
/**
 *
 * @author ANGGUN Z
 */
public class modelPengaturan {
    public static final int DEFAULT_HARI_MANDIRI = 7;
    public static final int DEFAULT_BUKU_MANDIRI = 3;
    public static final int DEFAULT_HARI_KOLEKTIF = 2;
    public static final int DEFAULT_BUKU_KOLEKTIF = 5;

    private int maksHariMandiri = DEFAULT_HARI_MANDIRI;
    private int maksBukuMandiri = DEFAULT_BUKU_MANDIRI;
    private int maksHariKolektif = DEFAULT_HARI_KOLEKTIF;
    private int maksBukuKolektif = DEFAULT_BUKU_KOLEKTIF;

    public modelPengaturan() {
    }

    public int getMaksHariMandiri() {
        return maksHariMandiri;
    }

    public void setMaksHariMandiri(int maksHariMandiri) {
        this.maksHariMandiri = maksHariMandiri;
    }

    public int getMaksBukuMandiri() {
        return maksBukuMandiri;
    }

    public void setMaksBukuMandiri(int maksBukuMandiri) {
        this.maksBukuMandiri = maksBukuMandiri;
    }

    public int getMaksHariKolektif() {
        return maksHariKolektif;
    }

    public void setMaksHariKolektif(int maksHariKolektif) {
        this.maksHariKolektif = maksHariKolektif;
    }

    public int getMaksBukuKolektif() {
        return maksBukuKolektif;
    }

    public void setMaksBukuKolektif(int maksBukuKolektif) {
        this.maksBukuKolektif = maksBukuKolektif;
    }

    
    public void muat() {
        String sql = "SELECT maks_hari_mandiri, maks_buku_mandiri, "
                + "maks_hari_kolektif, maks_buku_kolektif FROM pengaturan LIMIT 1";
        try {
            Connection conn = koneksi.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                maksHariMandiri = rs.getInt("maks_hari_mandiri");
                maksBukuMandiri = rs.getInt("maks_buku_mandiri");
                maksHariKolektif = rs.getInt("maks_hari_kolektif");
                maksBukuKolektif = rs.getInt("maks_buku_kolektif");
            }
        } catch (SQLException e) {
            System.out.println("Gagal memuat pengaturan: " + e.getMessage());
        }
    }

    
    public void muatKolektif() {
        muat();
    }

   
    private boolean adaBaris() throws SQLException {
        Connection conn = koneksi.getConnection();
        PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM pengaturan");
        ResultSet rs = ps.executeQuery();
        return rs.next() && rs.getInt(1) > 0;
    }

    
    public boolean simpan() {
        try {
            Connection conn = koneksi.getConnection();

            if (adaBaris()) {
                String sql = "UPDATE pengaturan SET maks_hari_mandiri = ?, maks_buku_mandiri = ?, "
                        + "maks_hari_kolektif = ?, maks_buku_kolektif = ?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setInt(1, maksHariMandiri);
                ps.setInt(2, maksBukuMandiri);
                ps.setInt(3, maksHariKolektif);
                ps.setInt(4, maksBukuKolektif);
                ps.executeUpdate();
                return true;
            }

            String sql = "INSERT INTO pengaturan (maks_hari_mandiri, maks_buku_mandiri, "
                    + "maks_hari_kolektif, maks_buku_kolektif) VALUES (?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, maksHariMandiri);
            ps.setInt(2, maksBukuMandiri);
            ps.setInt(3, maksHariKolektif);
            ps.setInt(4, maksBukuKolektif);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
            return false;
        }
    }


}
