package model;

public class modelPeminjamanMandiri extends modelPeminjaman {
    public modelPeminjamanMandiri() {
        super();
        this.jenis = "Mandiri";
    }
    @Override public String getJenisPeminjaman() { return "Mandiri"; }
    @Override public int getMaksHariPinjam() { return 7; }
}