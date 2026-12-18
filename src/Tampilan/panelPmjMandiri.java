package Tampilan;



import java.awt.CardLayout;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.UUID;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import model.modelDetailPeminjamanMandiri;
import model.modelPengaturan;
import model.modelPeminjamanMandiri;
import javax.swing.DefaultListModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;



/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */

/**
 *
 * @author ANGGUN Z
 */
public class panelPmjMandiri extends javax.swing.JPanel 
        implements panelRefreshable {
    
    private panelPmjMandiri induk;
    private  CardLayout cardLayout;
    private DefaultListModel<String> modelBuku = new DefaultListModel<>();
    private popUpDaftarPeminjaman  panelTabel = new popUpDaftarPeminjaman();
    private popUpPilihSiswa panelSiswa = new popUpPilihSiswa();
    private popUpCariBuku  panelBuku  = new popUpCariBuku();
    private modelPengaturan pengaturan = new modelPengaturan();   // batas hari dan buku
    private String idSiswaTerpilih = null;
    private String idUSer;
    private String statusKembaliAwal = "Belum kembali"; 
    private javax.swing.JPanel panelDetail;
    private javax.swing.JLabel lblNamaDetail;
    private javax.swing.JTable tDetailBuku;
    private DefaultTableModel tabelDetail;
    /**
     * Creates new form dashboard
     */
    public panelPmjMandiri() {
        initComponents();
        inisiasiPanel();
        pengaturan.muat();
        siapkanForm();
        
    }
    
    
        
    @Override
    public void refreshData() {
        panelTabel.muatUlang();
        panelBuku.muatUlang();
        panelSiswa.muatUlang();
        refreshBukuTerpilih();
    }

    public void refreshMain() {
        java.awt.Window window =
                javax.swing.SwingUtilities.getWindowAncestor(this);

        if (window instanceof FrameMain1) {
            ((FrameMain1) window).refreshSemuaPanel();
        }
    }
    
   public void setInduk(panelPmjMandiri induk) {
    this.induk = induk;
    }
   
    void inisiasiPanel() {
        panelTabel.setInduk(this);
        panelSiswa.setInduk(this);
        panelBuku.setInduk(this);

        cardLayout = (CardLayout) panelUtama.getLayout();
        
        panelUtama.add(panelTabel, "daftarpinjam");
        panelUtama.add(panelSiswa, "pilihSiswaMandiri");
        panelUtama.add(panelBuku, "pilihBukuMandiri");
        cardLayout.show(panelUtama, "daftarpinjam");
    }

    private String getIdUserLogin() {
        String id = model.Session.idUser;

        if (id == null || id.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Sesi login tidak ditemukan. Silakan login kembali.");
            return null;
        }

        return id;
    }

    private void siapkanForm() {
        tTanggalPinjam.setBorder(null);
        ((JTextField) tTanggalPinjam.getDateEditor().getUiComponent()).setBorder(null);
        tTanggalTempo.setBorder(null);
        ((JTextField) tTanggalTempo.getDateEditor().getUiComponent()).setBorder(null);

        tID.setText("");

        
        lNamaSiswa.setEditable(false);
        lKelas.setEditable(false);
        listBuku.setModel(modelBuku);

        
        cStatus.setModel(new DefaultComboBoxModel<>(new String[]{"Dipinjam", "Dikembalikan"}));

        

        lCariSiswa.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        lKeranjang.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        setTanggalOtomatis();
        kosongkanKartu();
    }

    public int getMaksBukuMandiri() {
    return pengaturan.getMaksBukuMandiri();
    }

    // tanggal pinjam = hari ini, jatuh tempo = hari ini + maksimal hari (pengaturan mandiri)
    private void setTanggalOtomatis() {
        tTanggalPinjam.setDate(java.sql.Date.valueOf(java.time.LocalDate.now()));
        tTanggalTempo.setDate(java.sql.Date.valueOf(
                java.time.LocalDate.now().plusDays(pengaturan.getMaksHariMandiri())));
    }

    private void kosongkanKartu() {
        lInisial.setText("NS");
        lNamaSiswa.setText("Nama Siswa");
        lKelas.setText("Kelas");
        modelBuku.clear();
    }

    

    // dipanggil popUpPilihSiswaMandiri saat satu siswa dipilih
    public void pilihSiswa(String idSiswa, String namaSiswa, String namaKelas) {
        idSiswaTerpilih = idSiswa;
        lNamaSiswa.setText(namaSiswa);
        lKelas.setText(namaKelas);
        lInisial.setText(inisial(namaSiswa));
        cardLayout.show(panelUtama, "daftarpinjam");
    }
    
    

    // dipanggil popUpDaftarPmjMandiri saat baris tabel diklik
    public void isiForm(String id, String tglPinjam, String tglTempo, String status,
            String idSiswa, String namaSiswa, String namaKelas) {
        tID.setText(id);
        try {
            tTanggalPinjam.setDate(new SimpleDateFormat("yyyy-MM-dd").parse(tglPinjam));
            tTanggalTempo.setDate(new SimpleDateFormat("yyyy-MM-dd").parse(tglTempo));
        } catch (ParseException e) {
            tTanggalPinjam.setDate(null);
            tTanggalTempo.setDate(null);
        }
        cStatus.setSelectedItem(status);
        idSiswaTerpilih = idSiswa;
        lNamaSiswa.setText(namaSiswa);
        lKelas.setText(namaKelas);
        lInisial.setText(inisial(namaSiswa));
        ArrayList<modelDetailPeminjamanMandiri> daftarDetail =
        new ArrayList<>(
            new modelDetailPeminjamanMandiri().tampilSemua(id)
        );

        panelBuku.muatKeranjang(daftarDetail);
        refreshBukuTerpilih();
    }

    // dipanggil popUpPilihSiswaMandiri (panah kembali)
    public void kembaliKeTabel() {
        cardLayout.show(panelUtama, "daftarpinjam");
    }

    // dipanggil popUpPilihBukuMandiri (panah kembali)
    public void kembaliDariBuku() {
        refreshBukuTerpilih();
        cardLayout.show(panelUtama, "daftarpinjam");
    }

    

    // tampilkan isi keranjang di daftar "Buku terpilih": satu baris per buku, contoh "B001  x2"
    public void refreshBukuTerpilih() {
            modelBuku.clear();

        ArrayList<modelDetailPeminjamanMandiri> keranjang =
                panelBuku.getKeranjang();

        modelDetailPeminjamanMandiri model =
                new modelDetailPeminjamanMandiri();

        for (int i = 0; i < keranjang.size(); i++) {
            String namaBuku = model.cariNamaBuku(
                    keranjang.get(i).getKodeBuku()
            );

            modelBuku.addElement(
                    namaBuku + "  x" + keranjang.get(i).getJumlah()
            );
        }
    }
 
    public void hapusBukuTerpilih() {
    int index = listBuku.getAnchorSelectionIndex();

    if (index == -1) {
        JOptionPane.showMessageDialog(this, "Pilih buku yang ingin dihapus!");
        return;
    }

    ArrayList<modelDetailPeminjamanMandiri> keranjang =
            panelBuku.getKeranjang();

    if (index < keranjang.size()) {
        keranjang.remove(index);
        refreshBukuTerpilih();
    }
}
    // dua huruf pertama nama untuk avatar
    private String inisial(String nama) {
        String bersih = nama.trim();
        if (bersih.isEmpty()) {
            return "NS";
        }
        return bersih.substring(0, Math.min(2, bersih.length())).toUpperCase();
    }
    
    

    private boolean validasi() {
        pengaturan.muat();   // ambil batas terbaru dari database

        if (tTanggalPinjam.getDate() == null || tTanggalTempo.getDate() == null) {
            JOptionPane.showMessageDialog(this, "Tanggal pinjam dan jatuh tempo wajib diisi!");
            return false;
        }
        if (tTanggalTempo.getDate().before(tTanggalPinjam.getDate())) {
            JOptionPane.showMessageDialog(this, "Jatuh tempo tidak boleh sebelum tanggal pinjam!");
            return false;
        }

        // lama peminjaman tidak boleh melebihi maksimal hari
        long lamaHari = java.time.temporal.ChronoUnit.DAYS.between(
                java.time.LocalDate.parse(formatTanggal(tTanggalPinjam.getDate())),
                java.time.LocalDate.parse(formatTanggal(tTanggalTempo.getDate())));
        if (lamaHari > pengaturan.getMaksHariMandiri()) {
            JOptionPane.showMessageDialog(this, "Maksimal peminjaman mandiri "
                    + pengaturan.getMaksHariMandiri() + " hari!");
            return false;
        }
        return true;
    }

    private void bersihForm() {
        tID.setText("");
        idSiswaTerpilih = null;
        kosongkanKartu();
        setTanggalOtomatis();
        cStatus.setSelectedIndex(0);
        panelTabel.bersihPilihan();
        panelBuku.kosongkan();
        panelSiswa.muatUlang();
        
    }

    private String formatTanggal(java.util.Date tanggal) {
        return new SimpleDateFormat("yyyy-MM-dd").format(tanggal);
    }



    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        jLabel15 = new javax.swing.JLabel();
        tID = new javax.swing.JLabel();
        JPanel = new custom.PanelCustom();
        panelCustom1 = new custom.PanelCustom();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        panelCustom9 = new custom.PanelCustom();
        panelCustom17 = new custom.PanelCustom();
        lInisial = new javax.swing.JLabel();
        lNamaSiswa = new javax.swing.JTextField();
        lKelas = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        panelCustom18 = new custom.PanelCustom();
        jScrollPane1 = new javax.swing.JScrollPane();
        listBuku = new javax.swing.JList<>();
        jLabel9 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        panelCustom11 = new custom.PanelCustom();
        tTanggalPinjam = new com.toedter.calendar.JDateChooser();
        jLabel7 = new javax.swing.JLabel();
        panelCustom14 = new custom.PanelCustom();
        tTanggalTempo = new com.toedter.calendar.JDateChooser();
        panelCustom15 = new custom.PanelCustom();
        cStatus = new javax.swing.JComboBox<>();
        bBatal = new custom.ButtonCustom();
        bTambah = new custom.ButtonCustom();
        bUbah = new custom.ButtonCustom();
        bHapus = new custom.ButtonCustom();
        panelCustom13 = new custom.PanelCustom();
        lCariSiswa = new javax.swing.JLabel();
        panelCustom12 = new custom.PanelCustom();
        lKeranjang = new javax.swing.JLabel();
        panelCustom21 = new custom.PanelCustom();
        panelCustom2 = new custom.PanelCustom();
        panelCustom10 = new custom.PanelCustom();
        panelUtama = new custom.PanelCustom();

        setBackground(new java.awt.Color(221, 240, 251));
        setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(221, 240, 251), 30));
        setMinimumSize(new java.awt.Dimension(1024, 737));
        setPreferredSize(new java.awt.Dimension(1024, 737));
        setLayout(new java.awt.BorderLayout());

        jPanel1.setBackground(new java.awt.Color(221, 240, 251));
        jPanel1.setMinimumSize(new java.awt.Dimension(1024, 80));
        jPanel1.setPreferredSize(new java.awt.Dimension(1024, 80));
        jPanel1.setLayout(new java.awt.BorderLayout());

        jPanel4.setBackground(new java.awt.Color(221, 240, 251));
        jPanel4.setPreferredSize(new java.awt.Dimension(964, 60));
        jPanel4.setLayout(new java.awt.BorderLayout());

        jLabel15.setBackground(new java.awt.Color(221, 240, 251));
        jLabel15.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel15.setText("Peminjaman Mandiri");
        jLabel15.setPreferredSize(new java.awt.Dimension(157, 45));
        jPanel4.add(jLabel15, java.awt.BorderLayout.CENTER);

        jPanel1.add(jPanel4, java.awt.BorderLayout.PAGE_START);

        tID.setForeground(new java.awt.Color(221, 240, 251));
        tID.setText("jLabel3");
        jPanel1.add(tID, java.awt.BorderLayout.LINE_END);

        add(jPanel1, java.awt.BorderLayout.NORTH);

        JPanel.setBackground(new java.awt.Color(221, 240, 251));
        JPanel.setMinimumSize(new java.awt.Dimension(964, 360));
        JPanel.setPreferredSize(new java.awt.Dimension(964, 360));
        JPanel.setRoundBottomLeft(30);
        JPanel.setRoundBottomRight(30);
        JPanel.setRoundTopLeft(30);
        JPanel.setRoundTopRight(30);
        JPanel.setLayout(new java.awt.BorderLayout(20, 0));

        panelCustom1.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom1.setPreferredSize(new java.awt.Dimension(354, 597));
        panelCustom1.setRoundBottomLeft(30);
        panelCustom1.setRoundBottomRight(30);
        panelCustom1.setRoundTopLeft(30);
        panelCustom1.setRoundTopRight(30);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 17)); // NOI18N
        jLabel1.setText("Form Peminjaman");

        jLabel2.setText("Siswa");

        panelCustom9.setBackground(new java.awt.Color(204, 255, 204));
        panelCustom9.setPreferredSize(new java.awt.Dimension(164, 42));
        panelCustom9.setRoundBottomLeft(20);
        panelCustom9.setRoundBottomRight(20);
        panelCustom9.setRoundTopLeft(20);
        panelCustom9.setRoundTopRight(20);
        panelCustom9.setStrokeColor(new java.awt.Color(151, 196, 89));
        panelCustom9.setStrokeWidth(2);

        panelCustom17.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom17.setRoundBottomLeft(50);
        panelCustom17.setRoundBottomRight(50);
        panelCustom17.setRoundTopLeft(50);
        panelCustom17.setRoundTopRight(50);

        lInisial.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lInisial.setForeground(new java.awt.Color(39, 80, 10));
        lInisial.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lInisial.setText("NS");

        javax.swing.GroupLayout panelCustom17Layout = new javax.swing.GroupLayout(panelCustom17);
        panelCustom17.setLayout(panelCustom17Layout);
        panelCustom17Layout.setHorizontalGroup(
            panelCustom17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom17Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lInisial, javax.swing.GroupLayout.DEFAULT_SIZE, 22, Short.MAX_VALUE)
                .addContainerGap())
        );
        panelCustom17Layout.setVerticalGroup(
            panelCustom17Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom17Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lInisial, javax.swing.GroupLayout.DEFAULT_SIZE, 25, Short.MAX_VALUE)
                .addContainerGap())
        );

        lNamaSiswa.setBackground(new java.awt.Color(204, 255, 204));
        lNamaSiswa.setText("Nama Siswa");
        lNamaSiswa.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 0));

        lKelas.setBackground(new java.awt.Color(204, 255, 204));
        lKelas.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 0));
        lKelas.addActionListener(this::lKelasActionPerformed);

        jLabel3.setText("Kelas");

        javax.swing.GroupLayout panelCustom9Layout = new javax.swing.GroupLayout(panelCustom9);
        panelCustom9.setLayout(panelCustom9Layout);
        panelCustom9Layout.setHorizontalGroup(
            panelCustom9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom9Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(panelCustom17, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(panelCustom9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelCustom9Layout.createSequentialGroup()
                        .addComponent(jLabel3)
                        .addGap(8, 8, 8)
                        .addComponent(lKelas, javax.swing.GroupLayout.PREFERRED_SIZE, 144, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(lNamaSiswa, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(18, Short.MAX_VALUE))
        );
        panelCustom9Layout.setVerticalGroup(
            panelCustom9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom9Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(panelCustom9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelCustom9Layout.createSequentialGroup()
                        .addComponent(lNamaSiswa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(panelCustom9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(panelCustom9Layout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lKelas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelCustom9Layout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel3)
                                .addGap(1, 1, 1))))
                    .addComponent(panelCustom17, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(9, Short.MAX_VALUE))
        );

        jLabel19.setText("Buku terpilih");

        panelCustom18.setBackground(new java.awt.Color(204, 255, 204));
        panelCustom18.setPreferredSize(new java.awt.Dimension(164, 42));
        panelCustom18.setRoundBottomLeft(20);
        panelCustom18.setRoundBottomRight(20);
        panelCustom18.setRoundTopLeft(20);
        panelCustom18.setRoundTopRight(20);
        panelCustom18.setStrokeColor(new java.awt.Color(151, 196, 89));
        panelCustom18.setStrokeWidth(2);

        listBuku.setBackground(new java.awt.Color(204, 255, 204));
        listBuku.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 0));
        listBuku.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = { "Item 1", "Item 2", "Item 3", "Item 4", "Item 5" };
            public int getSize() { return strings.length; }
            public String getElementAt(int i) { return strings[i]; }
        });
        jScrollPane1.setViewportView(listBuku);

        javax.swing.GroupLayout panelCustom18Layout = new javax.swing.GroupLayout(panelCustom18);
        panelCustom18.setLayout(panelCustom18Layout);
        panelCustom18Layout.setHorizontalGroup(
            panelCustom18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom18Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1)
                .addContainerGap())
        );
        panelCustom18Layout.setVerticalGroup(
            panelCustom18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom18Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 51, Short.MAX_VALUE)
                .addContainerGap())
        );

        jLabel9.setText("Status");

        jLabel4.setText("Tanggal Pinjam");

        panelCustom11.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom11.setRoundBottomLeft(20);
        panelCustom11.setRoundBottomRight(20);
        panelCustom11.setRoundTopLeft(20);
        panelCustom11.setRoundTopRight(20);
        panelCustom11.setStrokeColor(new java.awt.Color(204, 204, 204));
        panelCustom11.setStrokeWidth(1);

        javax.swing.GroupLayout panelCustom11Layout = new javax.swing.GroupLayout(panelCustom11);
        panelCustom11.setLayout(panelCustom11Layout);
        panelCustom11Layout.setHorizontalGroup(
            panelCustom11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelCustom11Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(tTanggalPinjam, javax.swing.GroupLayout.DEFAULT_SIZE, 140, Short.MAX_VALUE)
                .addContainerGap())
        );
        panelCustom11Layout.setVerticalGroup(
            panelCustom11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom11Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(tTanggalPinjam, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
                .addContainerGap())
        );

        jLabel7.setText("Tanggal Jatuh Tempo");

        panelCustom14.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom14.setRoundBottomLeft(20);
        panelCustom14.setRoundBottomRight(20);
        panelCustom14.setRoundTopLeft(20);
        panelCustom14.setRoundTopRight(20);
        panelCustom14.setStrokeColor(new java.awt.Color(204, 204, 204));
        panelCustom14.setStrokeWidth(1);

        tTanggalTempo.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 0));

        javax.swing.GroupLayout panelCustom14Layout = new javax.swing.GroupLayout(panelCustom14);
        panelCustom14.setLayout(panelCustom14Layout);
        panelCustom14Layout.setHorizontalGroup(
            panelCustom14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelCustom14Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(tTanggalTempo, javax.swing.GroupLayout.DEFAULT_SIZE, 140, Short.MAX_VALUE)
                .addContainerGap())
        );
        panelCustom14Layout.setVerticalGroup(
            panelCustom14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom14Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(tTanggalTempo, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
                .addContainerGap())
        );

        panelCustom15.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom15.setRoundBottomLeft(20);
        panelCustom15.setRoundBottomRight(20);
        panelCustom15.setRoundTopLeft(20);
        panelCustom15.setRoundTopRight(20);
        panelCustom15.setStrokeColor(new java.awt.Color(204, 204, 204));
        panelCustom15.setStrokeWidth(1);

        cStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cStatus.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 0));

        javax.swing.GroupLayout panelCustom15Layout = new javax.swing.GroupLayout(panelCustom15);
        panelCustom15.setLayout(panelCustom15Layout);
        panelCustom15Layout.setHorizontalGroup(
            panelCustom15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom15Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(cStatus, 0, 304, Short.MAX_VALUE)
                .addContainerGap())
        );
        panelCustom15Layout.setVerticalGroup(
            panelCustom15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom15Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(cStatus, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
                .addContainerGap())
        );

        bBatal.setBackground(new java.awt.Color(226, 226, 226));
        bBatal.setForeground(new java.awt.Color(0, 0, 0));
        bBatal.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/icons8-close-25.png"))); // NOI18N
        bBatal.setText("Batal");
        bBatal.setFontGaya(custom.ButtonCustom.GayaFont.BOLD);
        bBatal.setStrokeColor(new java.awt.Color(226, 226, 226));
        bBatal.addActionListener(this::bBatalActionPerformed);

        bTambah.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/Plus Math (1).png"))); // NOI18N
        bTambah.setText("Tambah");
        bTambah.setFontGaya(custom.ButtonCustom.GayaFont.BOLD);
        bTambah.setStrokeColor(new java.awt.Color(35, 127, 72));
        bTambah.addActionListener(this::bTambahActionPerformed);

        bUbah.setBackground(new java.awt.Color(255, 255, 255));
        bUbah.setForeground(new java.awt.Color(0, 0, 0));
        bUbah.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/Crayon (1).png"))); // NOI18N
        bUbah.setText("Ubah");
        bUbah.setFontGaya(custom.ButtonCustom.GayaFont.BOLD);
        bUbah.setStrokeColor(new java.awt.Color(35, 127, 72));
        bUbah.addActionListener(this::bUbahActionPerformed);

        bHapus.setBackground(new java.awt.Color(218, 40, 40));
        bHapus.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/Empty Trash.png"))); // NOI18N
        bHapus.setText("Hapus");
        bHapus.setFontGaya(custom.ButtonCustom.GayaFont.BOLD);
        bHapus.setStrokeColor(new java.awt.Color(218, 40, 40));
        bHapus.addActionListener(this::bHapusActionPerformed);

        panelCustom13.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom13.setRoundBottomLeft(25);
        panelCustom13.setRoundBottomRight(25);
        panelCustom13.setRoundTopLeft(25);
        panelCustom13.setRoundTopRight(25);
        panelCustom13.setStrokeColor(new java.awt.Color(153, 153, 153));
        panelCustom13.setStrokeWidth(1);

        lCariSiswa.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lCariSiswa.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lCariSiswa.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/Search (1).png"))); // NOI18N
        lCariSiswa.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lCariSiswaMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout panelCustom13Layout = new javax.swing.GroupLayout(panelCustom13);
        panelCustom13.setLayout(panelCustom13Layout);
        panelCustom13Layout.setHorizontalGroup(
            panelCustom13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom13Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lCariSiswa, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        panelCustom13Layout.setVerticalGroup(
            panelCustom13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom13Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lCariSiswa, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        panelCustom12.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom12.setPreferredSize(new java.awt.Dimension(56, 42));
        panelCustom12.setRoundBottomLeft(25);
        panelCustom12.setRoundBottomRight(25);
        panelCustom12.setRoundTopLeft(25);
        panelCustom12.setRoundTopRight(25);
        panelCustom12.setStrokeColor(new java.awt.Color(153, 153, 153));
        panelCustom12.setStrokeWidth(1);

        lKeranjang.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lKeranjang.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lKeranjang.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/Shopping Basket.png"))); // NOI18N
        lKeranjang.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lKeranjangMouseClicked(evt);
            }
        });

        javax.swing.GroupLayout panelCustom12Layout = new javax.swing.GroupLayout(panelCustom12);
        panelCustom12.setLayout(panelCustom12Layout);
        panelCustom12Layout.setHorizontalGroup(
            panelCustom12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panelCustom12Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lKeranjang, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        panelCustom12Layout.setVerticalGroup(
            panelCustom12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom12Layout.createSequentialGroup()
                .addComponent(lKeranjang, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 1, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout panelCustom1Layout = new javax.swing.GroupLayout(panelCustom1);
        panelCustom1.setLayout(panelCustom1Layout);
        panelCustom1Layout.setHorizontalGroup(
            panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom1Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelCustom1Layout.createSequentialGroup()
                        .addGroup(panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(panelCustom18, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 262, Short.MAX_VALUE)
                            .addComponent(jLabel2, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel5, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel19, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(panelCustom9, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 262, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(panelCustom13, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(panelCustom12, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(240, 240, 240))
                    .addGroup(panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addGroup(panelCustom1Layout.createSequentialGroup()
                            .addGroup(panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(bTambah, javax.swing.GroupLayout.DEFAULT_SIZE, 152, Short.MAX_VALUE)
                                .addComponent(bUbah, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addGroup(panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(bHapus, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(bBatal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                        .addGroup(panelCustom1Layout.createSequentialGroup()
                            .addGroup(panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabel4)
                                .addComponent(panelCustom11, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addGroup(panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(jLabel7)
                                .addComponent(panelCustom14, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addComponent(panelCustom15, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel9)
                        .addComponent(jLabel1)))
                .addContainerGap())
        );
        panelCustom1Layout.setVerticalGroup(
            panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelCustom1Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel2)
                .addGroup(panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(panelCustom1Layout.createSequentialGroup()
                        .addGroup(panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(panelCustom1Layout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(panelCustom9, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel5)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel19))
                            .addGroup(panelCustom1Layout.createSequentialGroup()
                                .addGap(16, 16, 16)
                                .addComponent(panelCustom13, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(panelCustom18, javax.swing.GroupLayout.PREFERRED_SIZE, 63, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(panelCustom1Layout.createSequentialGroup()
                        .addGap(110, 110, 110)
                        .addComponent(panelCustom12, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(jLabel7))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(panelCustom11, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(panelCustom14, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel9)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(panelCustom15, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(27, 27, 27)
                .addGroup(panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(bTambah, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(bHapus, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panelCustom1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(bBatal, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(bUbah, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(232, Short.MAX_VALUE))
        );

        JPanel.add(panelCustom1, java.awt.BorderLayout.LINE_START);

        panelCustom21.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom21.setRoundBottomLeft(30);
        panelCustom21.setRoundBottomRight(30);
        panelCustom21.setRoundTopLeft(30);
        panelCustom21.setRoundTopRight(30);
        panelCustom21.setLayout(new java.awt.BorderLayout());

        panelCustom2.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom2.setPreferredSize(new java.awt.Dimension(590, 20));
        panelCustom2.setRoundTopLeft(30);
        panelCustom2.setRoundTopRight(30);

        javax.swing.GroupLayout panelCustom2Layout = new javax.swing.GroupLayout(panelCustom2);
        panelCustom2.setLayout(panelCustom2Layout);
        panelCustom2Layout.setHorizontalGroup(
            panelCustom2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 590, Short.MAX_VALUE)
        );
        panelCustom2Layout.setVerticalGroup(
            panelCustom2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 20, Short.MAX_VALUE)
        );

        panelCustom21.add(panelCustom2, java.awt.BorderLayout.PAGE_START);

        panelCustom10.setBackground(new java.awt.Color(255, 255, 255));
        panelCustom10.setPreferredSize(new java.awt.Dimension(590, 20));
        panelCustom10.setRoundBottomLeft(30);
        panelCustom10.setRoundBottomRight(30);

        javax.swing.GroupLayout panelCustom10Layout = new javax.swing.GroupLayout(panelCustom10);
        panelCustom10.setLayout(panelCustom10Layout);
        panelCustom10Layout.setHorizontalGroup(
            panelCustom10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 590, Short.MAX_VALUE)
        );
        panelCustom10Layout.setVerticalGroup(
            panelCustom10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 20, Short.MAX_VALUE)
        );

        panelCustom21.add(panelCustom10, java.awt.BorderLayout.PAGE_END);

        panelUtama.setLayout(new java.awt.CardLayout());
        panelCustom21.add(panelUtama, java.awt.BorderLayout.CENTER);

        JPanel.add(panelCustom21, java.awt.BorderLayout.CENTER);

        add(JPanel, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void bUbahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bUbahActionPerformed
        // TODO add your handling code here:
        if (tID.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Pilih data peminjaman terlebih dahulu!");
            return;
        }

        if (idSiswaTerpilih == null || idSiswaTerpilih.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Pilih siswa terlebih dahulu!");
            return;
        }

        if ("Dikembalikan".equals(cStatus.getSelectedItem().toString())) {
            JOptionPane.showMessageDialog(this,
                    "Status Dikembalikan harus diproses melalui panel pengembalian!");
            return;
        }

        if (!validasi()) {
            return;
        }

        ArrayList<modelDetailPeminjamanMandiri> keranjang =
                panelBuku.getKeranjang();

        if (keranjang.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Pilih minimal satu buku!");
            return;
        }

        int totalBuku = 0;

        for (modelDetailPeminjamanMandiri detail : keranjang) {

            if (detail.getJumlah() <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Jumlah buku harus lebih dari 0!");
                return;
            }

            totalBuku += detail.getJumlah();
        }

        pengaturan.muat();

        if (totalBuku > pengaturan.getMaksBukuMandiri()) {
            JOptionPane.showMessageDialog(this,
                    "Maksimal peminjaman "
                    + pengaturan.getMaksBukuMandiri() + " buku!");
            return;
        }

        // Ambil ID user login
        String idUserLogin = getIdUserLogin();

        if (idUserLogin == null) {
            return;
        }

        String idPinjam = tID.getText();

        modelPeminjamanMandiri pinjam =
                new modelPeminjamanMandiri(
                        idPinjam,
                        formatTanggal(tTanggalPinjam.getDate()),
                        formatTanggal(tTanggalTempo.getDate()),
                        cStatus.getSelectedItem().toString(),
                        idSiswaTerpilih,
                        idUserLogin
                );

        if (!pinjam.ubah()) {
            JOptionPane.showMessageDialog(this,
                    "Data peminjaman gagal diubah!");
            return;
        }

        modelDetailPeminjamanMandiri modelDetail =
                new modelDetailPeminjamanMandiri();

        ArrayList<modelDetailPeminjamanMandiri> detailLama =
                new ArrayList<>(modelDetail.tampilSemua(idPinjam));

        // Proses detail buku
        for (modelDetailPeminjamanMandiri detail : keranjang) {

            boolean ditemukan = false;

            if (detail.getIdDetail() != null
                    && !detail.getIdDetail().isEmpty()) {

                for (modelDetailPeminjamanMandiri lama : detailLama) {

                    if (lama.getIdDetail().equals(detail.getIdDetail())) {

                        ditemukan = true;

                        if (lama.getJumlah() != detail.getJumlah()) {

                            if (!modelDetail.ubahJumlah(
                                    detail.getIdDetail(),
                                    detail.getJumlah())) {

                                JOptionPane.showMessageDialog(this,
                                        "Gagal mengubah jumlah buku: "
                                        + detail.getKodeBuku());
                                return;
                            }
                        }

                        break;
                    }
                }
            }

            // Jika detail baru, tambahkan ke database
            if (!ditemukan) {

                detail.setIdDetail();
                detail.setIdPeminjaman(idPinjam);
                detail.setStatusKembali(statusKembaliAwal);

                if (!detail.tambah()) {
                    JOptionPane.showMessageDialog(this,
                            "Gagal menambahkan buku: "
                            + detail.getKodeBuku());
                    return;
                }
            }
        }

        // Hapus detail lama yang tidak ada di keranjang
        for (modelDetailPeminjamanMandiri lama : detailLama) {

            boolean masihAda = false;

            for (modelDetailPeminjamanMandiri baru : keranjang) {

                if (lama.getIdDetail().equals(baru.getIdDetail())) {
                    masihAda = true;
                    break;
                }
            }

            if (!masihAda) {

                if (!modelDetail.hapusByIdDetail(lama.getIdDetail())) {
                    JOptionPane.showMessageDialog(this,
                            "Gagal menghapus buku: "
                            + lama.getKodeBuku());
                    return;
                }
            }
        }

        JOptionPane.showMessageDialog(this,
                "Data peminjaman berhasil diubah!");

        bersihForm();
        refreshMain();
        panelTabel.loadTable();
    
    }//GEN-LAST:event_bUbahActionPerformed

    private void lKelasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_lKelasActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_lKelasActionPerformed

    private void lCariSiswaMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lCariSiswaMouseClicked
        // TODO add your handling code here:
        cardLayout.show(panelUtama, "pilihSiswaMandiri");
        panelSiswa.muatUlang();
        
    }//GEN-LAST:event_lCariSiswaMouseClicked

    private void lKeranjangMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lKeranjangMouseClicked
        // TODO add your handling code here:
        cardLayout.show(panelUtama, "pilihBukuMandiri");
        
    }//GEN-LAST:event_lKeranjangMouseClicked

    private void bTambahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bTambahActionPerformed
        // TODO add your handling code here:
        // Validasi siswa
        if (idSiswaTerpilih == null || idSiswaTerpilih.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Pilih siswa terlebih dahulu!");
            return;
        }

        // Validasi buku
        ArrayList<modelDetailPeminjamanMandiri> keranjang =
                panelBuku.getKeranjang();

        if (keranjang.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Pilih minimal satu buku!");
            return;
        }

        // Validasi tanggal
        if (!validasi()) {
            return;
        }

        // Validasi jumlah buku
        int totalBuku = 0;

        for (modelDetailPeminjamanMandiri detail : keranjang) {
            if (detail.getJumlah() <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Jumlah buku harus lebih dari 0!");
                return;
            }

            totalBuku += detail.getJumlah();
        }

        pengaturan.muat();

        if (totalBuku > pengaturan.getMaksBukuMandiri()) {
            JOptionPane.showMessageDialog(this,
                    "Maksimal peminjaman "
                    + pengaturan.getMaksBukuMandiri() + " buku!");
            return;
        }

        // Ambil ID user yang sedang login
        String idUserLogin = getIdUserLogin();

        if (idUserLogin == null) {
            return;
        }

        // Buat UUID untuk peminjaman
        String idPinjam = UUID.randomUUID().toString();

        modelPeminjamanMandiri pinjam =
                new modelPeminjamanMandiri(
                        idPinjam,
                        formatTanggal(tTanggalPinjam.getDate()),
                        formatTanggal(tTanggalTempo.getDate()),
                        cStatus.getSelectedItem().toString(),
                        idSiswaTerpilih,
                        idUserLogin
                );

        if (!pinjam.tambah()) {
            JOptionPane.showMessageDialog(this,
                    "Data peminjaman gagal disimpan!");
            return;
        }

        // Simpan detail buku
        modelDetailPeminjamanMandiri modelDetail =
                new modelDetailPeminjamanMandiri();

        for (modelDetailPeminjamanMandiri detail : keranjang) {

            detail.setIdDetail();
            detail.setIdPeminjaman(idPinjam);
            detail.setStatusKembali(statusKembaliAwal);

            if (!detail.tambah()) {

                // Hapus data peminjaman jika detail gagal disimpan.
                // Foreign key ON DELETE CASCADE akan menghapus detail
                // yang sudah berhasil masuk.
                pinjam.hapus();

                JOptionPane.showMessageDialog(this,
                        "Gagal menyimpan detail buku: "
                        + detail.getKodeBuku());
                return;
            }
        }

        JOptionPane.showMessageDialog(this,
                "Data peminjaman berhasil disimpan!");

        bersihForm();
        refreshMain();
        panelTabel.loadTable();
        
    }//GEN-LAST:event_bTambahActionPerformed

    private void bHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bHapusActionPerformed
        // TODO add your handling code here:
         if (tID.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Pilih data peminjaman terlebih dahulu!");
            return;
        }

        int pilihan = JOptionPane.showConfirmDialog(
                this,
                "Apakah kamu yakin ingin menghapus data peminjaman ini?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
        );

        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }

        modelPeminjamanMandiri pinjam =
                new modelPeminjamanMandiri();

        pinjam.setIdPeminjaman(tID.getText());

        if (pinjam.hapus()) {

            JOptionPane.showMessageDialog(this,
                    "Data peminjaman berhasil dihapus!");

            bersihForm();
            refreshMain();
            panelTabel.loadTable();

        } else {

            JOptionPane.showMessageDialog(this,
                    "Data peminjaman gagal dihapus!");
        }
    }//GEN-LAST:event_bHapusActionPerformed

    private void bBatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bBatalActionPerformed
        // TODO add your handling code here:
        bersihForm();
        panelBuku.kosongkan();
    }//GEN-LAST:event_bBatalActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private custom.PanelCustom JPanel;
    private custom.ButtonCustom bBatal;
    private custom.ButtonCustom bHapus;
    private custom.ButtonCustom bTambah;
    private custom.ButtonCustom bUbah;
    private javax.swing.JComboBox<String> cStatus;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lCariSiswa;
    private javax.swing.JLabel lInisial;
    private javax.swing.JTextField lKelas;
    private javax.swing.JLabel lKeranjang;
    private javax.swing.JTextField lNamaSiswa;
    private javax.swing.JList<String> listBuku;
    private custom.PanelCustom panelCustom1;
    private custom.PanelCustom panelCustom10;
    private custom.PanelCustom panelCustom11;
    private custom.PanelCustom panelCustom12;
    private custom.PanelCustom panelCustom13;
    private custom.PanelCustom panelCustom14;
    private custom.PanelCustom panelCustom15;
    private custom.PanelCustom panelCustom17;
    private custom.PanelCustom panelCustom18;
    private custom.PanelCustom panelCustom2;
    private custom.PanelCustom panelCustom21;
    private custom.PanelCustom panelCustom9;
    private custom.PanelCustom panelUtama;
    private javax.swing.JLabel tID;
    private com.toedter.calendar.JDateChooser tTanggalPinjam;
    private com.toedter.calendar.JDateChooser tTanggalTempo;
    // End of variables declaration//GEN-END:variables
}
