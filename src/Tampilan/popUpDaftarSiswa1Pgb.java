/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package Tampilan;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import model.modelSiswa;
import model.modelSiswaPeminjamanKolektif;
import javax.swing.event.TableModelEvent;
/**
 *
 * @author ANGGUN Z
 */
public class popUpDaftarSiswa1Pgb extends javax.swing.JPanel {
    private java.util.function.Consumer<String[]> aksiPilih;
    
    private panelPgbKolektif induk;
    private DefaultTableModel tabel;
    private String idPeminjamanTerakhir;
    
    /**
     * Creates new form popUpDaftarSiswa
     */
    public popUpDaftarSiswa1Pgb() {
        initComponents();
        siapkanTabel();
    }
    
     public void setInduk(panelPgbKolektif induk) {
        this.induk = induk;
    }

    
    private void siapkanTabel() {

        tabel = new DefaultTableModel() {

            @Override
            public Class<?> getColumnClass(int kolom) {
                return kolom == 0 ? Boolean.class : String.class;
            }

            @Override
            public boolean isCellEditable(int baris, int kolom) {
                if (kolom != 0) {
                    return false;
                }

                return bolehDipilih(getValueAt(baris, 3));
            }
        };

        tabel.addColumn("Pilih");
        tabel.addColumn("ID Siswa");
        tabel.addColumn("Nama Siswa");
        tabel.addColumn("Status");

        tSiswa.setModel(tabel);

        tSiswa.getColumnModel().getColumn(1).setMinWidth(0);
        tSiswa.getColumnModel().getColumn(1).setMaxWidth(0);
        tSiswa.getColumnModel().getColumn(1).setWidth(0);

        tabel.addTableModelListener(e -> {
            if (e.getType() == TableModelEvent.UPDATE) {
                hitungTerpilih();
            }
        });
    }

    
    
    
    public void muatSiswaByPeminjaman(
        String idPeminjaman,
        String namaKelas) {

        if (idPeminjaman == null || idPeminjaman.trim().isEmpty()) {
            return;
        }

        if (idPeminjaman.equals(idPeminjamanTerakhir)) {
            return;
        }

        idPeminjamanTerakhir = idPeminjaman;

        System.out.println("Memuat ID Peminjaman: " + idPeminjaman);

        lKelas.setText(namaKelas);
        cPilihSemua.setSelected(false);
        tabel.setRowCount(0);

        modelSiswaPeminjamanKolektif relasi =
                new modelSiswaPeminjamanKolektif();

        List<modelSiswaPeminjamanKolektif> daftar =
                relasi.tampilByPeminjaman(idPeminjaman);

        if (daftar == null || daftar.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Tidak ada daftar siswa untuk peminjaman ini!");
            hitungTerpilih();
            return;
        }

        for (modelSiswaPeminjamanKolektif data : daftar) {
            tabel.addRow(new Object[]{
                false,
                data.getIdSiswa(),
                data.getNamaSiswa(),
                data.getStatusKembali()
            });
        }

        hitungTerpilih();
    }
    
    public void tampilkanDaftarSiswa(
        List<modelSiswaPeminjamanKolektif> daftar,
        String namaKelas) {

        lKelas.setText(namaKelas);
        cPilihSemua.setSelected(false);
        tabel.setRowCount(0);

        for (modelSiswaPeminjamanKolektif data : daftar) {
            tabel.addRow(new Object[]{
                false,
                data.getIdSiswa(),
                data.getNamaSiswa(),
                data.getStatusKembali()
            });
        }

        hitungTerpilih();
    }


    // dipanggil panel induk saat ikon cari kelas diklik
    // idKelas dipakai untuk query, namaKelas hanya untuk label
    public void muatSiswa(String idKelas, String namaKelas) {
        lKelas.setText(namaKelas);
        cPilihSemua.setSelected(false);
        tabel.setRowCount(0);

        modelSiswa siswa = new modelSiswa();
        List<modelSiswa> daftar = siswa.tampilMasihDipinjam(idKelas);

        for (int i = 0; i < daftar.size(); i++) {
            Object[] baris = {
                false,
                daftar.get(i).getIdSiswa(),
                daftar.get(i).getNamaSiswa()
            };
            tabel.addRow(baris);
        }
        hitungTerpilih();
    }

    private void hitungTerpilih() {

        int terpilih = 0;

        for (int i = 0; i < tabel.getRowCount(); i++) {

            if (Boolean.TRUE.equals(tabel.getValueAt(i, 0))
                    && bolehDipilih(tabel.getValueAt(i, 3))) {

                terpilih++;
            }
        }

        lDikembalikan.setText(
                terpilih + "/" + tabel.getRowCount()
        );
    }

    // dipakai panel induk saat Tambah
    public ArrayList<String> getIdSiswaTerpilih() {

        ArrayList<String> daftarId = new ArrayList<>();

        if (tSiswa.isEditing()) {
            tSiswa.getCellEditor().stopCellEditing();
        }

        for (int i = 0; i < tabel.getRowCount(); i++) {

            if (Boolean.TRUE.equals(tabel.getValueAt(i, 0))
                    && bolehDipilih(tabel.getValueAt(i, 3))) {

                daftarId.add(
                        tabel.getValueAt(i, 1).toString()
                );
            }
        }

        return daftarId;
    }
    
    private boolean bolehDipilih(Object status) {
        if (status == null) {
            return false;
        }

        String nilai = status.toString().trim();

        return nilai.equalsIgnoreCase("Belum")
                || nilai.equalsIgnoreCase("Belum Kembali");
    }
    
    public void kosongkan() {
        cPilihSemua.setSelected(false);
        tabel.setRowCount(0);
        hitungTerpilih();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panelCustom1 = new custom.PanelCustom();
        jLabel1 = new javax.swing.JLabel();
        lKelas = new javax.swing.JLabel();
        cPilihSemua = new javax.swing.JCheckBox();
        jLabel3 = new javax.swing.JLabel();
        lDikembalikan = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        panelCustom2 = new custom.PanelCustom();
        panelCustom13 = new custom.PanelCustom();
        panelCustom17 = new custom.PanelCustom();
        tblSiswa = new javax.swing.JScrollPane();
        tSiswa = new javax.swing.JTable();

        setBackground(new java.awt.Color(255, 255, 255));
        setMinimumSize(new java.awt.Dimension(590, 597));
        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(480, 500));
        setLayout(new java.awt.BorderLayout());

        panelCustom1.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom1.setPreferredSize(new java.awt.Dimension(590, 80));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 17)); // NOI18N
        jLabel1.setText("Daftar Siswa ");

        lKelas.setText("Nama Kelas");

        cPilihSemua.setText("Pilih semua");
        cPilihSemua.addActionListener(this::cPilihSemuaActionPerformed);

        jLabel3.setText("Dikembalikan:");

        lDikembalikan.setText("32/34");

        jLabel5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/Arrow Pointing Left (1).png"))); // NOI18N
        jLabel5.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel5MouseClicked(evt);
            }
        });

        jLabel2.setText("Kelas");

        javax.swing.GroupLayout panelCustom1Layout = new javax.swing.GroupLayout(panelCustom1);
        panelCustom1.setLayout(panelCustom1Layout);
        panelCustom1Layout.setHorizontalGroup(
            panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom1Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelCustom1Layout.createSequentialGroup()
                        .addComponent(cPilihSemua)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lDikembalikan))
                    .addGroup(panelCustom1Layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addGap(11, 11, 11)
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lKelas)))
                .addContainerGap(311, Short.MAX_VALUE))
        );
        panelCustom1Layout.setVerticalGroup(
            panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom1Layout.createSequentialGroup()
                .addContainerGap(18, Short.MAX_VALUE)
                .addGroup(panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel1)
                        .addComponent(lKelas)
                        .addComponent(jLabel2))
                    .addComponent(jLabel5, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel3)
                        .addComponent(lDikembalikan))
                    .addComponent(cPilihSemua))
                .addContainerGap())
        );

        add(panelCustom1, java.awt.BorderLayout.PAGE_START);

        panelCustom2.setBackground(new java.awt.Color(255, 255, 255));

        panelCustom13.setLayout(new java.awt.BorderLayout());

        panelCustom17.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom17.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255), 20));
        panelCustom17.setMinimumSize(new java.awt.Dimension(140, 400));
        panelCustom17.setPreferredSize(new java.awt.Dimension(140, 400));
        panelCustom17.setRoundBottomLeft(30);
        panelCustom17.setRoundBottomRight(30);
        panelCustom17.setRoundTopLeft(30);
        panelCustom17.setRoundTopRight(30);
        panelCustom17.setLayout(new java.awt.CardLayout());

        tblSiswa.setPreferredSize(new java.awt.Dimension(100, 490));
        tblSiswa.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblSiswaMouseClicked(evt);
            }
        });

        tSiswa.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        tblSiswa.setViewportView(tSiswa);

        panelCustom17.add(tblSiswa, "card2");

        panelCustom13.add(panelCustom17, java.awt.BorderLayout.CENTER);

        javax.swing.GroupLayout panelCustom2Layout = new javax.swing.GroupLayout(panelCustom2);
        panelCustom2.setLayout(panelCustom2Layout);
        panelCustom2Layout.setHorizontalGroup(
            panelCustom2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 590, Short.MAX_VALUE)
            .addGroup(panelCustom2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(panelCustom13, javax.swing.GroupLayout.DEFAULT_SIZE, 590, Short.MAX_VALUE))
        );
        panelCustom2Layout.setVerticalGroup(
            panelCustom2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 517, Short.MAX_VALUE)
            .addGroup(panelCustom2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelCustom2Layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(panelCustom13, javax.swing.GroupLayout.DEFAULT_SIZE, 511, Short.MAX_VALUE)))
        );

        add(panelCustom2, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void cPilihSemuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cPilihSemuaActionPerformed
        // TODO add your handling code here:
        if (tSiswa.isEditing()) {
            tSiswa.getCellEditor().stopCellEditing();
        }

        for (int i = 0; i < tabel.getRowCount(); i++) {

            boolean bisaDipilih =
                    bolehDipilih(tabel.getValueAt(i, 3));

            tabel.setValueAt(
                    cPilihSemua.isSelected() && bisaDipilih,
                    i,
                    0
            );
        }

        hitungTerpilih();
    }//GEN-LAST:event_cPilihSemuaActionPerformed

    private void jLabel5MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel5MouseClicked
        // TODO add your handling code here:
        if (induk != null) {
            induk.kembaliKeTabel();
        }
    }//GEN-LAST:event_jLabel5MouseClicked

    private void tblSiswaMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblSiswaMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_tblSiswaMouseClicked


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JCheckBox cPilihSemua;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel lDikembalikan;
    private javax.swing.JLabel lKelas;
    private custom.PanelCustom panelCustom1;
    private custom.PanelCustom panelCustom13;
    private custom.PanelCustom panelCustom17;
    private custom.PanelCustom panelCustom2;
    private javax.swing.JTable tSiswa;
    private javax.swing.JScrollPane tblSiswa;
    // End of variables declaration//GEN-END:variables
}
