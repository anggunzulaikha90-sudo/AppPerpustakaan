/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author ANGGUN Z
 */
public class modelPeminjamanKolektif extends modelPeminjaman {

    public modelPeminjamanKolektif() { super(); this.jenis = "Kolektif"; }
    @Override public String getJenisPeminjaman() { return "Kolektif"; }
    @Override public int getMaksHariPinjam() { return 14; }
    
}
