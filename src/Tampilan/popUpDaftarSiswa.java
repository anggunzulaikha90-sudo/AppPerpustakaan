/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package Tampilan;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.table.DefaultTableModel;
import model.modelSiswa;
import model.modelSiswaPeminjamanKolektif;
/**
 *
 * @author ANGGUN Z
 */
public class popUpDaftarSiswa extends javax.swing.JPanel {
    private java.util.function.Consumer<String[]> aksiPilih;
    private panelPmjKolektif induk;
    private DefaultTableModel tabel;
   
    /**
     * Creates new form popUpDaftarSiswa
     */
    public popUpDaftarSiswa() {
        initComponents();
        siapkanTabel();

    }
    
    public void setInduk(panelPmjKolektif induk) {
        this.induk = induk;
    }

    private void siapkanTabel() {
        // kolom pertama bertipe Boolean supaya tampil sebagai checkbox
        tabel = new DefaultTableModel() {
            @Override
            public Class<?> getColumnClass(int kolom) {
                if (kolom == 0) {
                    return Boolean.class;
                }
                return String.class;
            }

            @Override
            public boolean isCellEditable(int baris, int kolom) {
                return kolom == 0;   // hanya checkbox yang bisa diklik
            }
        };
        tabel.addColumn("Pilih");
        tabel.addColumn("ID Siswa");
        tabel.addColumn("Nama Siswa");
        tSiswa.setModel(tabel);

        // sembunyikan kolom ID Siswa
        tSiswa.getColumnModel().getColumn(1).setMinWidth(0);
        tSiswa.getColumnModel().getColumn(1).setMaxWidth(0);
        tSiswa.getColumnModel().getColumn(1).setWidth(0);

        // setiap checkbox berubah, hitung ulang "terpilih/total"
        tabel.addTableModelListener(new javax.swing.event.TableModelListener() {
            @Override
            public void tableChanged(javax.swing.event.TableModelEvent e) {
                hitungTerpilih();
            }
        });
    }
    // dipanggil panel induk saat ikon cari kelas diklik
    // idKelas dipakai untuk query, namaKelas hanya untuk label
    public void muatSiswa(String idKelas, String namaKelas) {
        lKelas.setText(namaKelas);
        cPilihSemua.setSelected(false);
        tabel.setRowCount(0);

        modelSiswa siswa = new modelSiswa();
        List<modelSiswa> daftar = siswa.tampilPerKelas(idKelas);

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
    
    public void muatSiswaByPeminjaman(
        String idPeminjaman,
        String idKelas,
        String namaKelas) {

        lKelas.setText(namaKelas);
        cPilihSemua.setSelected(false);
        tabel.setRowCount(0);

        // Ambil semua siswa dari kelas yang dipilih
        modelSiswa model = new modelSiswa();
        List<modelSiswa> daftar = model.tampilPerKelas(idKelas);
        
        // Ambil siswa yang sudah terdaftar pada peminjaman
        modelSiswaPeminjamanKolektif relasi =
                new modelSiswaPeminjamanKolektif();

        List<modelSiswaPeminjamanKolektif> siswaLama =
                relasi.tampilByPeminjaman(idPeminjaman);

        for (modelSiswa siswa : daftar) {

            boolean terpilih = false;

            for (modelSiswaPeminjamanKolektif lama : siswaLama) {
                if (siswa.getIdSiswa().equals(lama.getIdSiswa())) {
                    terpilih = true;
                    break;
                }
            }

            Object[] baris = {
                terpilih,
                siswa.getIdSiswa(),
                siswa.getNamaSiswa()
            };

            tabel.addRow(baris);
        }

        hitungTerpilih();
    }

    private void hitungTerpilih() {
        int terpilih = 0;
        for (int i = 0; i < tabel.getRowCount(); i++) {
            if (Boolean.TRUE.equals(tabel.getValueAt(i, 0))) {
                terpilih++;
            }
        }
        lDipinjam.setText(terpilih + "/" + tabel.getRowCount());
    }

    // dipakai panel induk saat Tambah
    public ArrayList<String> getIdSiswaTerpilih() {
        ArrayList<String> daftarId = new ArrayList<>();
        for (int i = 0; i < tabel.getRowCount(); i++) {
            if (Boolean.TRUE.equals(tabel.getValueAt(i, 0))) {
                daftarId.add(tabel.getValueAt(i, 1).toString());
            }
        }
        return daftarId;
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
        lDipinjam = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        panelCustom2 = new custom.PanelCustom();
        panelCustom13 = new custom.PanelCustom();
        panelCustom17 = new custom.PanelCustom();
        jScrollPane2 = new javax.swing.JScrollPane();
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

        jLabel3.setText("Dipinjam:");

        lDipinjam.setText("32/34");

        jLabel5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/Arrow Pointing Left (1).png"))); // NOI18N
        jLabel5.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel5MouseClicked(evt);
            }
        });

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
                        .addComponent(lDipinjam))
                    .addGroup(panelCustom1Layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addGap(18, 18, 18)
                        .addComponent(lKelas)))
                .addContainerGap(336, Short.MAX_VALUE))
        );
        panelCustom1Layout.setVerticalGroup(
            panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom1Layout.createSequentialGroup()
                .addContainerGap(18, Short.MAX_VALUE)
                .addGroup(panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel1)
                        .addComponent(lKelas))
                    .addComponent(jLabel5, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel3)
                        .addComponent(lDipinjam))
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

        jScrollPane2.setPreferredSize(new java.awt.Dimension(100, 490));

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
        tSiswa.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tSiswaMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(tSiswa);

        panelCustom17.add(jScrollPane2, "card2");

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
        for (int i = 0; i < tabel.getRowCount(); i++) {
            tabel.setValueAt(cPilihSemua.isSelected(), i, 0);
        }
    }//GEN-LAST:event_cPilihSemuaActionPerformed

    private void jLabel5MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel5MouseClicked
        // TODO add your handling code here:
        java.awt.Container parent = this.getParent();
        if (parent != null && parent.getLayout() instanceof java.awt.CardLayout)
        {java.awt.CardLayout card = (java.awt.CardLayout) parent.getLayout();
            card.show(parent, "daftarPinjam1");
        }
    }//GEN-LAST:event_jLabel5MouseClicked

    private void tSiswaMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tSiswaMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_tSiswaMouseClicked


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JCheckBox cPilihSemua;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lDipinjam;
    private javax.swing.JLabel lKelas;
    private custom.PanelCustom panelCustom1;
    private custom.PanelCustom panelCustom13;
    private custom.PanelCustom panelCustom17;
    private custom.PanelCustom panelCustom2;
    private javax.swing.JTable tSiswa;
    // End of variables declaration//GEN-END:variables
}
