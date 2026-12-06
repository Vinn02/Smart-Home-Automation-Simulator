package smarthome.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import smarthome.model.AC;
import smarthome.model.AturanOtomatisasi;
import smarthome.model.CCTV;
import smarthome.model.Lampu;
import smarthome.model.LogAktivitas;
import smarthome.model.PerangkatElektronik;
import smarthome.model.Ruangan;
import smarthome.model.SmartTV;
import smarthome.service.PengelolaSimulasi;

/**
 * Antarmuka utama aplikasi berbasis Java Swing.
 */
public class DashboardUI extends JFrame {
    private static final Color COLOR_HEADER = new Color(30, 41, 59);
    private static final Color COLOR_BG = new Color(241, 245, 249);
    private static final Color COLOR_CARD = Color.WHITE;
    private static final Color COLOR_PRIMARY = new Color(37, 99, 235);
    private static final Color COLOR_SUCCESS = new Color(22, 163, 74);
    private static final Color COLOR_DANGER = new Color(220, 38, 38);
    private static final Color COLOR_WARNING = new Color(217, 119, 6);
    private static final Color COLOR_MUTED = new Color(100, 116, 139);

    private static final int LEFT_PANEL_WIDTH = 240;

    private final PengelolaSimulasi pengelola;

    private DefaultListModel<Ruangan> listModelRuangan;
    private JList<Ruangan> listRuangan;

    private DefaultTableModel tableModelPerangkat;
    private JTable tablePerangkat;
    private JLabel lblJudulRuangan;

    private JTextField txtSuhu;
    private JRadioButton rbSiang;
    private JRadioButton rbMalam;
    private JButton btnEcoMode;
    private JLabel lblBadgeEco;

    private JLabel lblTotalDaya;
    private JLabel lblInfoRingkas;
    private JTextArea txtAreaLog;

    public DashboardUI() {
        this.pengelola = new PengelolaSimulasi();
        initUI();
        muatOtomatisJikaAda();
        refreshSeluruhTampilan();
    }

    private void initUI() {
        setTitle("Smart Home Automation Simulator (Tema D02 - PBO)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1180, 720));
        setSize(1260, 760);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(COLOR_BG);
        root.setBorder(new EmptyBorder(0, 0, 10, 0));
        setContentPane(root);

        root.add(buatHeaderPanel(), BorderLayout.NORTH);

        JPanel centerContainer = new JPanel(new BorderLayout(10, 10));
        centerContainer.setOpaque(false);
        centerContainer.setBorder(new EmptyBorder(0, 10, 0, 10));
        centerContainer.add(buatPanelKiriRuangan(), BorderLayout.WEST);
        centerContainer.add(buatPanelTengahPerangkat(), BorderLayout.CENTER);
        centerContainer.add(buatPanelKananSimulasi(), BorderLayout.EAST);

        root.add(centerContainer, BorderLayout.CENTER);
        root.add(buatPanelBawahMonitoring(), BorderLayout.SOUTH);
    }

    private JPanel buatHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(COLOR_HEADER);
        header.setBorder(new EmptyBorder(14, 18, 14, 18));

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Smart Home Automation Simulator");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));

        JLabel subtitle = new JLabel("Kendali Perangkat Elektronik, Penjadwalan, Eco Mode, & Otomatisasi Lingkungan");
        subtitle.setForeground(new Color(203, 213, 225));
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));

        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(2));
        titleBox.add(subtitle);

        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightHeader.setOpaque(false);

        lblBadgeEco = new JLabel("ECO MODE: OFF");
        lblBadgeEco.setOpaque(true);
        lblBadgeEco.setBackground(new Color(71, 85, 105));
        lblBadgeEco.setForeground(Color.WHITE);
        lblBadgeEco.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblBadgeEco.setBorder(new EmptyBorder(6, 12, 6, 12));

        JButton btnAturan = buatTombol("Aturan Otomatisasi", new Color(51, 65, 85));
        btnAturan.addActionListener(e -> tampilkanDialogAturan());

        JButton btnDataContoh = buatTombol("Muat Data Contoh", new Color(15, 118, 110));
        btnDataContoh.addActionListener(e -> {
            pengelola.muatDataContoh();
            refreshSeluruhTampilan();
        });

        rightHeader.add(lblBadgeEco);
        rightHeader.add(btnAturan);
        rightHeader.add(btnDataContoh);

        header.add(titleBox, BorderLayout.WEST);
        header.add(rightHeader, BorderLayout.EAST);
        return header;
    }

    private JPanel buatPanelKiriRuangan() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(COLOR_CARD);
        panel.setPreferredSize(new Dimension(LEFT_PANEL_WIDTH, 0));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225)),
            new EmptyBorder(10, 10, 10, 10)
        ));

        JLabel lblJudul = new JLabel("Daftar Ruangan");
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblJudul.setForeground(COLOR_HEADER);
        panel.add(lblJudul, BorderLayout.NORTH);

        listModelRuangan = new DefaultListModel<>();
        listRuangan = new JList<>(listModelRuangan);
        listRuangan.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listRuangan.setFont(new Font("SansSerif", Font.PLAIN, 13));
        listRuangan.setFixedCellHeight(30);
        listRuangan.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                refreshTabelPerangkat();
            }
        });

        panel.add(new JScrollPane(listRuangan), BorderLayout.CENTER);

        JPanel btnGroup = new JPanel(new GridLayout(4, 1, 6, 6));
        btnGroup.setOpaque(false);

        JButton btnTambahRuangan = buatTombol("+ Tambah Ruangan", COLOR_PRIMARY);
        btnTambahRuangan.addActionListener(e -> aksiTambahRuangan());

        JButton btnHapusRuangan = buatTombol("Hapus Ruangan", COLOR_DANGER);
        btnHapusRuangan.addActionListener(e -> aksiHapusRuangan());

        JButton btnSemuaOn = buatTombol("Nyalakan Semua (Ruang)", COLOR_SUCCESS);
        btnSemuaOn.addActionListener(e -> aksiKontrolRuangan(true));

        JButton btnSemuaOff = buatTombol("Matikan Semua (Ruang)", COLOR_MUTED);
        btnSemuaOff.addActionListener(e -> aksiKontrolRuangan(false));

        btnGroup.add(btnTambahRuangan);
        btnGroup.add(btnHapusRuangan);
        btnGroup.add(btnSemuaOn);
        btnGroup.add(btnSemuaOff);

        panel.add(btnGroup, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buatPanelTengahPerangkat() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(COLOR_CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225)),
            new EmptyBorder(10, 10, 10, 10)
        ));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        lblJudulRuangan = new JLabel("Daftar Perangkat Elektronik (Pilih Ruangan)");
        lblJudulRuangan.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblJudulRuangan.setForeground(COLOR_HEADER);
        topBar.add(lblJudulRuangan, BorderLayout.WEST);
        panel.add(topBar, BorderLayout.NORTH);

        String[] kolom = {"ID", "Nama Perangkat", "Tipe", "Status", "Daya (W)", "Parameter", "Jadwal"};
        tableModelPerangkat = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablePerangkat = new JTable(tableModelPerangkat);
        tablePerangkat.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablePerangkat.setRowHeight(28);
        tablePerangkat.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tablePerangkat.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tablePerangkat.getColumnModel().getColumn(0).setPreferredWidth(65);
        tablePerangkat.getColumnModel().getColumn(1).setPreferredWidth(145);
        tablePerangkat.getColumnModel().getColumn(2).setPreferredWidth(70);
        tablePerangkat.getColumnModel().getColumn(3).setPreferredWidth(60);
        tablePerangkat.getColumnModel().getColumn(4).setPreferredWidth(70);
        tablePerangkat.getColumnModel().getColumn(5).setPreferredWidth(190);
        tablePerangkat.getColumnModel().getColumn(6).setPreferredWidth(130);

        tablePerangkat.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                String status = String.valueOf(value);
                if (!isSelected) {
                    c.setForeground("ON".equals(status) ? COLOR_SUCCESS : COLOR_DANGER);
                }
                setFont(getFont().deriveFont(Font.BOLD));
                return c;
            }
        });

        panel.add(new JScrollPane(tablePerangkat), BorderLayout.CENTER);

        JPanel toolbar = new JPanel(new GridBagLayout());
        toolbar.setOpaque(false);
        toolbar.setBorder(new EmptyBorder(4, 0, 2, 0));

        JButton btnTambah = buatTombol("+ Tambah Perangkat", COLOR_PRIMARY);
        btnTambah.addActionListener(e -> aksiTambahPerangkat());

        JButton btnToggle = buatTombol("ON / OFF", COLOR_SUCCESS);
        btnToggle.addActionListener(e -> aksiTogglePerangkat());

        JButton btnParam = buatTombol("Ubah Parameter", new Color(79, 70, 229));
        btnParam.addActionListener(e -> aksiUbahParameter());

        JButton btnJadwal = buatTombol("Atur Jadwal", COLOR_WARNING);
        btnJadwal.addActionListener(e -> aksiAturJadwal());

        JButton btnHapus = buatTombol("Hapus Perangkat", COLOR_DANGER);
        btnHapus.addActionListener(e -> aksiHapusPerangkat());

        JButton[] tombolAksi = {btnTambah, btnToggle, btnParam, btnJadwal, btnHapus};
        double[] bobotLebar = {1.35, 0.70, 1.15, 0.90, 1.20};
        Font toolbarFont = new Font("SansSerif", Font.BOLD, 11);

        GridBagConstraints tgbc = new GridBagConstraints();
        tgbc.gridy = 0;
        tgbc.fill = GridBagConstraints.HORIZONTAL;
        for (int i = 0; i < tombolAksi.length; i++) {
            JButton btn = tombolAksi[i];
            btn.setFont(toolbarFont);
            btn.setBorder(new EmptyBorder(6, 6, 6, 6));

            tgbc.gridx = i;
            tgbc.weightx = bobotLebar[i];
            tgbc.insets = new Insets(0, 0, 0, (i < tombolAksi.length - 1) ? 5 : 0);
            toolbar.add(btn, tgbc);
        }

        panel.add(toolbar, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buatPanelKananSimulasi() {
        JPanel cardLingkungan = new JPanel(new GridBagLayout());
        cardLingkungan.setBackground(COLOR_CARD);
        cardLingkungan.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                "Simulasi Kondisi Lingkungan",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 12), COLOR_HEADER
            ),
            new EmptyBorder(2, 8, 5, 8)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(2, 3, 2, 3);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        gbc.gridx = 0; gbc.gridy = 0;
        JLabel lblSuhu = new JLabel("Suhu Ruangan (°C) [-10 s/d 60]:");
        lblSuhu.setFont(new Font("SansSerif", Font.PLAIN, 12));
        cardLingkungan.add(lblSuhu, gbc);

        gbc.gridy = 1;
        txtSuhu = new JTextField("25");
        txtSuhu.setFont(new Font("SansSerif", Font.PLAIN, 12));
        cardLingkungan.add(txtSuhu, gbc);

        gbc.gridy = 2;
        JLabel lblCahaya = new JLabel("Kondisi Cahaya Lingkungan:");
        lblCahaya.setFont(new Font("SansSerif", Font.PLAIN, 12));
        cardLingkungan.add(lblCahaya, gbc);

        gbc.gridy = 3;
        JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        radioPanel.setOpaque(false);
        rbSiang = new JRadioButton("Siang (Terang)", true);
        rbMalam = new JRadioButton("Malam (Gelap)");
        rbSiang.setOpaque(false);
        rbMalam.setOpaque(false);
        rbSiang.setFont(new Font("SansSerif", Font.PLAIN, 12));
        rbMalam.setFont(new Font("SansSerif", Font.PLAIN, 12));
        rbSiang.setMargin(new Insets(0, 0, 0, 0));
        rbMalam.setMargin(new Insets(0, 0, 0, 0));
        ButtonGroup bg = new ButtonGroup();
        bg.add(rbSiang);
        bg.add(rbMalam);
        radioPanel.add(rbSiang);
        radioPanel.add(rbMalam);
        cardLingkungan.add(radioPanel, gbc);

        gbc.gridy = 4;
        JButton btnTerapkan = buatTombol("Terapkan Kondisi Lingkungan", COLOR_PRIMARY);
        btnTerapkan.setMargin(new Insets(5, 10, 5, 10));
        btnTerapkan.addActionListener(e -> aksiSimulasiLingkungan());
        cardLingkungan.add(btnTerapkan, gbc);

        gbc.gridy = 5;
        JLabel hint = new JLabel("<html><small style='color:#64748b'>AB-01: &gt;30°C AC ON (22°C), &lt;20°C AC OFF<br>AB-02: Malam Lampu ON, Siang Lampu OFF</small></html>");
        cardLingkungan.add(hint, gbc);

        JPanel cardEco = new JPanel(new BorderLayout(4, 4));
        cardEco.setBackground(COLOR_CARD);
        cardEco.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                "Mode Hemat Energi (Eco Mode)",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 12), COLOR_HEADER
            ),
            new EmptyBorder(2, 8, 6, 8)
        ));

        JLabel infoEco = new JLabel("<html><small style='color:#475569'>"
                + "• Lampu: Kecerahan turun ke 50%<br>"
                + "• AC: Suhu target disesuaikan ke 25°C<br>"
                + "• SmartTV: Otomatis dimatikan (OFF)<br>"
                + "• CCTV: Tetap menyala normal (Keamanan)</small></html>");
        btnEcoMode = buatTombol("Aktifkan Eco Mode", COLOR_SUCCESS);
        btnEcoMode.setMargin(new Insets(5, 10, 5, 10));
        btnEcoMode.addActionListener(e -> aksiToggleEcoMode());

        cardEco.add(infoEco, BorderLayout.CENTER);
        cardEco.add(btnEcoMode, BorderLayout.SOUTH);

        JPanel cardStorage = new JPanel(new GridLayout(1, 2, 8, 0));
        cardStorage.setBackground(COLOR_CARD);
        cardStorage.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                "Penyimpanan Lokal (data_smarthome.txt)",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 12), COLOR_HEADER
            ),
            new EmptyBorder(4, 8, 6, 8)
        ));

        JButton btnSimpan = buatTombol("Simpan Data", new Color(30, 64, 175));
        btnSimpan.setMargin(new Insets(5, 8, 5, 8));
        btnSimpan.addActionListener(e -> aksiSimpanData());

        JButton btnMuat = buatTombol("Muat Data", new Color(71, 85, 105));
        btnMuat.setMargin(new Insets(5, 8, 5, 8));
        btnMuat.addActionListener(e -> aksiMuatData());

        cardStorage.add(btnSimpan);
        cardStorage.add(btnMuat);

        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setOpaque(false);
        wrapper.setPreferredSize(new Dimension(310, 0));

        GridBagConstraints wgbc = new GridBagConstraints();
        wgbc.gridx = 0;
        wgbc.weightx = 1.0;

        wgbc.gridy = 0;
        wgbc.weighty = 0.55;
        wgbc.fill = GridBagConstraints.BOTH;
        wgbc.insets = new Insets(0, 0, 6, 0);
        wrapper.add(cardLingkungan, wgbc);

        wgbc.gridy = 1;
        wgbc.weighty = 0.45;
        wgbc.fill = GridBagConstraints.BOTH;
        wgbc.insets = new Insets(0, 0, 6, 0);
        wrapper.add(cardEco, wgbc);

        wgbc.gridy = 2;
        wgbc.weighty = 0.0;
        wgbc.fill = GridBagConstraints.HORIZONTAL;
        wgbc.insets = new Insets(0, 0, 0, 0);
        wrapper.add(cardStorage, wgbc);

        return wrapper;
    }

    private JPanel buatPanelBawahMonitoring() {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(0, 165));
        panel.setBorder(new EmptyBorder(0, 10, 0, 10));

        JPanel cardDaya = new JPanel(new BorderLayout(4, 4));
        cardDaya.setBackground(COLOR_CARD);
        cardDaya.setPreferredSize(new Dimension(LEFT_PANEL_WIDTH, 0));
        cardDaya.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225)),
            new EmptyBorder(12, 12, 12, 12)
        ));

        JLabel lblKetDaya = new JLabel("TOTAL KONSUMSI DAYA LISTRIK");
        lblKetDaya.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblKetDaya.setForeground(COLOR_MUTED);

        lblTotalDaya = new JLabel("0.0 Watt");
        lblTotalDaya.setFont(new Font("SansSerif", Font.BOLD, 26));
        lblTotalDaya.setForeground(COLOR_PRIMARY);

        lblInfoRingkas = new JLabel("<html>Perangkat Aktif: 0 / 0<br>Sensor: 25.0°C | Siang</html>");
        lblInfoRingkas.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblInfoRingkas.setForeground(COLOR_HEADER);

        cardDaya.add(lblKetDaya, BorderLayout.NORTH);
        cardDaya.add(lblTotalDaya, BorderLayout.CENTER);
        cardDaya.add(lblInfoRingkas, BorderLayout.SOUTH);

        JPanel cardLog = new JPanel(new BorderLayout(4, 4));
        cardLog.setBackground(COLOR_CARD);
        cardLog.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225)),
            new EmptyBorder(8, 10, 8, 10)
        ));

        JLabel lblLog = new JLabel("Riwayat Log Aktivitas & Otomatisasi");
        lblLog.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblLog.setForeground(COLOR_HEADER);

        txtAreaLog = new JTextArea();
        txtAreaLog.setEditable(false);
        txtAreaLog.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtAreaLog.setBackground(new Color(248, 250, 252));

        cardLog.add(lblLog, BorderLayout.NORTH);
        cardLog.add(new JScrollPane(txtAreaLog), BorderLayout.CENTER);

        panel.add(cardDaya, BorderLayout.WEST);
        panel.add(cardLog, BorderLayout.CENTER);
        return panel;
    }

    private JButton buatTombol(String teks, Color bg) {
        JButton btn = new JButton(teks);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setMargin(new Insets(6, 12, 6, 12));
        return btn;
    }

    private void muatOtomatisJikaAda() {
        File f = new File(PengelolaSimulasi.DEFAULT_FILE);
        if (f.exists()) {
            try {
                pengelola.muatData(PengelolaSimulasi.DEFAULT_FILE);
            } catch (IOException | IllegalArgumentException ex) {
                pengelola.catatLog("Gagal memuat data otomatis: " + ex.getMessage());
            }
        }
    }

    private Ruangan getRuanganTerpilih() {
        return listRuangan.getSelectedValue();
    }

    private PerangkatElektronik getPerangkatTerpilih() {
        Ruangan ruangan = getRuanganTerpilih();
        int row = tablePerangkat.getSelectedRow();
        if (ruangan == null || row < 0) {
            return null;
        }
        String id = String.valueOf(tableModelPerangkat.getValueAt(row, 0));
        return ruangan.cariPerangkat(id);
    }

    private void aksiTambahRuangan() {
        JTextField tfNama = new JTextField();
        JTextField tfLantai = new JTextField("1");
        JPanel form = new JPanel(new GridLayout(2, 2, 6, 6));
        form.add(new JLabel("Nama Ruangan:"));
        form.add(tfNama);
        form.add(new JLabel("Lantai:"));
        form.add(tfLantai);

        int res = JOptionPane.showConfirmDialog(
            this, form, "Tambah Ruangan Baru", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
        if (res == JOptionPane.OK_OPTION) {
            try {
                String nama = tfNama.getText().trim();
                int lantai = Integer.parseInt(tfLantai.getText().trim());
                pengelola.tambahRuangan(nama, lantai);
                refreshDaftarRuangan(nama);
                refreshMonitoringDanLog();
            } catch (NumberFormatException ex) {
                tampilkanError("Nomor lantai harus berupa bilangan bulat valid!");
            } catch (IllegalArgumentException ex) {
                tampilkanError(ex.getMessage());
            }
        }
    }

    private void aksiHapusRuangan() {
        Ruangan ruangan = getRuanganTerpilih();
        if (ruangan == null) {
            tampilkanError("Pilih ruangan yang ingin dihapus terlebih dahulu.");
            return;
        }
        int konfirm = JOptionPane.showConfirmDialog(
            this,
            "Hapus ruangan '" + ruangan.getNamaRuangan() + "' beserta seluruh perangkat di dalamnya?",
            "Konfirmasi Hapus Ruangan",
            JOptionPane.YES_NO_OPTION
        );
        if (konfirm == JOptionPane.YES_OPTION) {
            pengelola.hapusRuangan(ruangan.getNamaRuangan());
            refreshSeluruhTampilan();
        }
    }

    private void aksiKontrolRuangan(boolean nyala) {
        Ruangan ruangan = getRuanganTerpilih();
        if (ruangan == null) {
            tampilkanError("Pilih ruangan terlebih dahulu.");
            return;
        }
        pengelola.kontrolSemuaPerangkatRuangan(ruangan.getNamaRuangan(), nyala);
        refreshTabelPerangkat();
        refreshMonitoringDanLog();
    }

    private void aksiTambahPerangkat() {
        Ruangan ruangan = getRuanganTerpilih();
        if (ruangan == null) {
            tampilkanError("Tambahkan dan pilih ruangan terlebih dahulu sebelum menambah perangkat.");
            return;
        }

        JComboBox<String> cbTipe = new JComboBox<>(new String[]{"Lampu", "AC", "CCTV", "SmartTV"});
        JTextField tfNama = new JTextField();
        JTextField tfDaya = new JTextField();

        JPanel form = new JPanel(new GridLayout(3, 2, 6, 6));
        form.add(new JLabel("Jenis Perangkat:"));
        form.add(cbTipe);
        form.add(new JLabel("Nama Perangkat:"));
        form.add(tfNama);
        form.add(new JLabel("Daya Listrik (Watt):"));
        form.add(tfDaya);

        int res = JOptionPane.showConfirmDialog(
            this, form, "Tambah Perangkat ke " + ruangan.getNamaRuangan(),
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );

        if (res == JOptionPane.OK_OPTION) {
            try {
                String tipe = String.valueOf(cbTipe.getSelectedItem());
                String nama = tfNama.getText().trim();
                double daya = Double.parseDouble(tfDaya.getText().trim());
                pengelola.tambahPerangkat(ruangan.getNamaRuangan(), tipe, nama, daya);
                refreshTabelPerangkat();
                refreshMonitoringDanLog();
            } catch (NumberFormatException ex) {
                tampilkanError("Input daya tidak valid! Masukkan angka numerik positif (contoh: 100 atau 800).");
            } catch (IllegalArgumentException ex) {
                tampilkanError(ex.getMessage());
            }
        }
    }

    private void aksiTogglePerangkat() {
        PerangkatElektronik p = getPerangkatTerpilih();
        if (p == null) {
            tampilkanError("Pilih perangkat pada tabel terlebih dahulu.");
            return;
        }
        int selectedRow = tablePerangkat.getSelectedRow();
        pengelola.toggleStatusPerangkat(p);
        refreshTabelPerangkat();
        if (selectedRow >= 0 && selectedRow < tablePerangkat.getRowCount()) {
            tablePerangkat.setRowSelectionInterval(selectedRow, selectedRow);
        }
        refreshMonitoringDanLog();
    }

    private void aksiUbahParameter() {
        PerangkatElektronik p = getPerangkatTerpilih();
        if (p == null) {
            tampilkanError("Pilih perangkat yang ingin diubah parameternya.");
            return;
        }

        try {
            if (p instanceof Lampu) {
                Lampu lampu = (Lampu) p;
                JSpinner spKecerahan = new JSpinner(new SpinnerNumberModel(lampu.getTingkatKecerahan(), 0, 100, 10));
                JTextField tfWarna = new JTextField(lampu.getWarnaCahaya());
                JPanel form = new JPanel(new GridLayout(2, 2, 6, 6));
                form.add(new JLabel("Tingkat Kecerahan (%):"));
                form.add(spKecerahan);
                form.add(new JLabel("Warna Cahaya:"));
                form.add(tfWarna);
                if (JOptionPane.showConfirmDialog(this, form, "Parameter Lampu", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                    pengelola.ubahParameterLampu(lampu, (Integer) spKecerahan.getValue(), tfWarna.getText());
                }
            } else if (p instanceof AC) {
                AC ac = (AC) p;
                JSpinner spSuhu = new JSpinner(new SpinnerNumberModel(ac.getSuhuTarget(), 16, 30, 1));
                JComboBox<String> cbKipas = new JComboBox<>(new String[]{"Rendah", "Sedang", "Tinggi", "Otomatis"});
                cbKipas.setSelectedItem(ac.getKecepatanKipas());
                JPanel form = new JPanel(new GridLayout(2, 2, 6, 6));
                form.add(new JLabel("Suhu Target (16-30°C):"));
                form.add(spSuhu);
                form.add(new JLabel("Kecepatan Kipas:"));
                form.add(cbKipas);
                if (JOptionPane.showConfirmDialog(this, form, "Parameter AC", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                    pengelola.ubahParameterAC(ac, (Integer) spSuhu.getValue(), String.valueOf(cbKipas.getSelectedItem()));
                }
            } else if (p instanceof CCTV) {
                CCTV cctv = (CCTV) p;
                JComboBox<String> cbRes = new JComboBox<>(new String[]{"720p", "1080p", "2K", "4K"});
                cbRes.setSelectedItem(cctv.getResolusiKamera());
                String labelRekam = cctv.isStatusNyala() ? "Aktifkan Perekaman" : "Aktifkan Perekaman (Nyalakan CCTV dulu)";
                JCheckBox chkRekam = new JCheckBox(labelRekam, cctv.isStatusRekam());
                chkRekam.setEnabled(cctv.isStatusNyala());
                JPanel form = new JPanel(new GridLayout(2, 2, 6, 6));
                form.add(new JLabel("Resolusi Kamera:"));
                form.add(cbRes);
                form.add(new JLabel("Status Rekam:"));
                form.add(chkRekam);
                if (JOptionPane.showConfirmDialog(this, form, "Parameter CCTV", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                    pengelola.ubahParameterCCTV(cctv, String.valueOf(cbRes.getSelectedItem()), chkRekam.isSelected());
                }
            } else if (p instanceof SmartTV) {
                SmartTV tv = (SmartTV) p;
                JSpinner spVol = new JSpinner(new SpinnerNumberModel(tv.getVolume(), 0, 100, 5));
                JTextField tfSaluran = new JTextField(tv.getSaluranAktif());
                JPanel form = new JPanel(new GridLayout(2, 2, 6, 6));
                form.add(new JLabel("Volume (0-100):"));
                form.add(spVol);
                form.add(new JLabel("Saluran Aktif:"));
                form.add(tfSaluran);
                if (JOptionPane.showConfirmDialog(this, form, "Parameter SmartTV", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                    pengelola.ubahParameterSmartTV(tv, (Integer) spVol.getValue(), tfSaluran.getText());
                }
            }
            refreshTabelPerangkat();
            refreshMonitoringDanLog();
        } catch (IllegalArgumentException ex) {
            tampilkanError(ex.getMessage());
        }
    }

    private void aksiAturJadwal() {
        PerangkatElektronik p = getPerangkatTerpilih();
        if (p == null) {
            tampilkanError("Pilih perangkat yang akan dijadwalkan terlebih dahulu.");
            return;
        }
        String defaultNyala = p.getJadwal() != null ? p.getJadwal().getJamNyala() : "18:00";
        String defaultMati = p.getJadwal() != null ? p.getJadwal().getJamMati() : "22:00";

        JTextField tfNyala = new JTextField(defaultNyala);
        JTextField tfMati = new JTextField(defaultMati);
        JPanel form = new JPanel(new GridLayout(2, 2, 6, 6));
        form.add(new JLabel("Jam Nyala (HH:mm):"));
        form.add(tfNyala);
        form.add(new JLabel("Jam Mati (HH:mm):"));
        form.add(tfMati);

        int res = JOptionPane.showConfirmDialog(
            this, form, "Atur Jadwal - " + p.getNamaPerangkat(),
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
        if (res == JOptionPane.OK_OPTION) {
            try {
                pengelola.aturJadwal(p, tfNyala.getText(), tfMati.getText());
                refreshTabelPerangkat();
                refreshMonitoringDanLog();
            } catch (IllegalArgumentException ex) {
                tampilkanError(ex.getMessage());
            }
        }
    }

    private void aksiHapusPerangkat() {
        Ruangan ruangan = getRuanganTerpilih();
        PerangkatElektronik p = getPerangkatTerpilih();
        if (ruangan == null || p == null) {
            tampilkanError("Pilih perangkat yang ingin dihapus terlebih dahulu.");
            return;
        }
        pengelola.hapusPerangkat(ruangan.getNamaRuangan(), p.getIdPerangkat());
        refreshTabelPerangkat();
        refreshMonitoringDanLog();
    }

    private void aksiSimulasiLingkungan() {
        try {
            double suhu = Double.parseDouble(txtSuhu.getText().trim());
            boolean kondisiMalam = rbMalam.isSelected();
            pengelola.evaluasiLingkungan(suhu, kondisiMalam);
            refreshTabelPerangkat();
            refreshMonitoringDanLog();
        } catch (NumberFormatException ex) {
            tampilkanError("Input suhu tidak valid! Masukkan angka suhu yang benar (contoh: 33 atau 18).");
        } catch (IllegalArgumentException ex) {
            tampilkanError(ex.getMessage());
        }
    }

    private void aksiToggleEcoMode() {
        boolean targetAktif = !pengelola.getRumah().isStatusEcoMode();
        pengelola.aktifkanEcoMode(targetAktif);
        refreshEcoStatus();
        refreshTabelPerangkat();
        refreshMonitoringDanLog();
    }

    private void aksiSimpanData() {
        try {
            pengelola.simpanData(PengelolaSimulasi.DEFAULT_FILE);
            refreshMonitoringDanLog();
            JOptionPane.showMessageDialog(
                this,
                "Data konfigurasi berhasil disimpan ke '" + PengelolaSimulasi.DEFAULT_FILE + "'.",
                "Simpan Berhasil",
                JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IOException ex) {
            tampilkanError("Gagal menyimpan data: " + ex.getMessage());
        }
    }

    private void aksiMuatData() {
        try {
            pengelola.muatData(PengelolaSimulasi.DEFAULT_FILE);
            refreshSeluruhTampilan();
            JOptionPane.showMessageDialog(
                this,
                "Data konfigurasi berhasil dimuat dari '" + PengelolaSimulasi.DEFAULT_FILE + "'.",
                "Muat Berhasil",
                JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IOException | IllegalArgumentException ex) {
            tampilkanError("Gagal memuat data: " + ex.getMessage());
        }
    }

    private void tampilkanDialogAturan() {
        JDialog dialog = new JDialog(this, "Kelola Aturan Otomatisasi (UC-06)", true);
        dialog.setSize(520, 290);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel listPanel = new JPanel(new GridLayout(0, 1, 6, 6));
        listPanel.setBorder(new EmptyBorder(12, 14, 12, 14));

        ArrayList<AturanOtomatisasi> aturanList = pengelola.getDaftarAturan();
        ArrayList<JCheckBox> checkboxes = new ArrayList<>();
        for (AturanOtomatisasi a : aturanList) {
            JCheckBox cb = new JCheckBox(
                a.getKodeAturan() + " | " + a.getKondisiPemicu() + " -> " + a.getAksiOtomatis(),
                a.isAktif()
            );
            checkboxes.add(cb);
            listPanel.add(cb);
        }

        JButton btnSimpanAturan = buatTombol("Simpan Pengaturan Aturan", COLOR_PRIMARY);
        btnSimpanAturan.addActionListener(e -> {
            for (int i = 0; i < aturanList.size(); i++) {
                aturanList.get(i).setAktif(checkboxes.get(i).isSelected());
            }
            pengelola.catatLog("Pengaturan aturan otomatisasi (UC-06) diperbarui.");
            refreshMonitoringDanLog();
            dialog.dispose();
        });

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.add(btnSimpanAturan);

        dialog.add(listPanel, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void refreshSeluruhTampilan() {
        refreshDaftarRuangan(null);
        refreshEcoStatus();
        txtSuhu.setText(String.valueOf(pengelola.getSensorLingkungan().getSuhuRuangan()));
        if (pengelola.getSensorLingkungan().isKondisiMalam()) {
            rbMalam.setSelected(true);
        } else {
            rbSiang.setSelected(true);
        }
        refreshTabelPerangkat();
        refreshMonitoringDanLog();
    }

    private void refreshDaftarRuangan(String pilihNama) {
        Ruangan terpilih = getRuanganTerpilih();
        String sebelumnya = pilihNama != null ? pilihNama : (terpilih != null ? terpilih.getNamaRuangan() : null);

        listModelRuangan.clear();
        int idxPilih = 0;
        ArrayList<Ruangan> daftar = pengelola.getRumah().getDaftarRuangan();
        for (int i = 0; i < daftar.size(); i++) {
            Ruangan r = daftar.get(i);
            listModelRuangan.addElement(r);
            if (sebelumnya != null && r.getNamaRuangan().equalsIgnoreCase(sebelumnya)) {
                idxPilih = i;
            }
        }
        if (!daftar.isEmpty()) {
            listRuangan.setSelectedIndex(idxPilih);
        }
    }

    private void refreshTabelPerangkat() {
        tableModelPerangkat.setRowCount(0);
        Ruangan ruangan = getRuanganTerpilih();
        if (ruangan == null) {
            lblJudulRuangan.setText("Daftar Perangkat Elektronik (Belum Ada Ruangan Dipilih)");
            return;
        }

        lblJudulRuangan.setText("Perangkat di " + ruangan.getNamaRuangan()
                + " (Daya Ruangan: " + String.format("%.1f W", ruangan.hitungDayaRuangan()) + ")");

        for (PerangkatElektronik p : ruangan.getDaftarPerangkat()) {
            String jadwalStr = p.getJadwal() != null ? p.getJadwal().toString() : "-";
            tableModelPerangkat.addRow(new Object[]{
                p.getIdPerangkat(),
                p.getNamaPerangkat(),
                p.getTipePerangkat(),
                p.isStatusNyala() ? "ON" : "OFF",
                String.format("%.1f", p.hitungDayaAktual()),
                p.getInfoParameter(),
                jadwalStr
            });
        }
    }

    private void refreshEcoStatus() {
        boolean ecoAktif = pengelola.getRumah().isStatusEcoMode();
        if (ecoAktif) {
            lblBadgeEco.setText("ECO MODE: ON");
            lblBadgeEco.setBackground(COLOR_SUCCESS);
            btnEcoMode.setText("Nonaktifkan Eco Mode");
            btnEcoMode.setBackground(COLOR_WARNING);
        } else {
            lblBadgeEco.setText("ECO MODE: OFF");
            lblBadgeEco.setBackground(new Color(71, 85, 105));
            btnEcoMode.setText("Aktifkan Eco Mode");
            btnEcoMode.setBackground(COLOR_SUCCESS);
        }
    }

    private void refreshMonitoringDanLog() {
        double totalDaya = pengelola.hitungTotalDaya();
        lblTotalDaya.setText(String.format("%.1f Watt", totalDaya));
        if (totalDaya > 1000) {
            lblTotalDaya.setForeground(COLOR_DANGER);
        } else if (totalDaya > 0) {
            lblTotalDaya.setForeground(COLOR_PRIMARY);
        } else {
            lblTotalDaya.setForeground(COLOR_MUTED);
        }

        lblInfoRingkas.setText(String.format(
            "<html>Perangkat Aktif: %d / %d<br>Sensor: %.1f°C | %s</html>",
            pengelola.hitungPerangkatAktif(),
            pengelola.hitungTotalPerangkat(),
            pengelola.getSensorLingkungan().getSuhuRuangan(),
            pengelola.getSensorLingkungan().getLabelCahaya()
        ));

        StringBuilder sb = new StringBuilder();
        for (LogAktivitas log : pengelola.getDaftarLog()) {
            sb.append(log.toString()).append("\n");
        }
        txtAreaLog.setText(sb.toString());
        txtAreaLog.setCaretPosition(txtAreaLog.getDocument().getLength());
    }

    private void tampilkanError(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Peringatan Kesalahan Input", JOptionPane.ERROR_MESSAGE);
    }
}
