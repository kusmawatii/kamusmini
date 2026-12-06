import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;

// Custom Exception sesuai spesifikasi soal
class KataTidakDitemukanException extends Exception {
    public KataTidakDitemukanException(String pesan) {
        super(pesan);
    }
}

// Panel dengan sudut membulat (Rounded Card)
class RoundedPanel extends JPanel {
    private int radius;
    private Color bgColor;
    private Color borderColor;

    public RoundedPanel(int radius, Color bgColor, Color borderColor) {
        this.radius = radius;
        this.bgColor = bgColor;
        this.borderColor = borderColor;
        setOpaque(false);
    }

    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(bgColor);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}

public class KamusMini extends JFrame {
    // Palet Warna Modern (Deep Teal, Emerald & Warm Slate)
    private static final Color BG_CANVAS      = new Color(255, 247, 214);
    private static final Color HEADER_DARK    = new Color(127, 168, 214);
    private static final Color TEAL_UTAMA     = new Color(168, 198, 231);
    private static final Color TEAL_HOVER     = new Color(110, 150, 200);
    private static final Color TEAL_SOFT      = new Color(255, 242, 178);
    private static final Color TEAL_BORDER    = new Color(255, 224, 138);
    private static final Color CARD_WHITE     = new Color(255, 252, 239);
    private static final Color BORDER_GRAY    = new Color(255, 218, 190);
    private static final Color TEXT_DARK      = new Color(45, 65, 90);
    private static final Color TEXT_MUTED     = new Color(105, 120, 140);
    private static final Color AMBER_ACCENT   = new Color(255, 224, 138);

    // Dua HashMap untuk terjemahan 2 arah
    private HashMap<String, String> kamusEnId;
    private HashMap<String, String> kamusIdEn;

    private boolean isInggrisKeIndo = true;
    private JLabel lblLangAsal;
    private JLabel lblLangTujuan;
    private JLabel lblBadgeJumlah;
    private JLabel lblInfoKatalog;
    private JTextArea txtInput;
    private JTextArea txtOutput;
    private JTextField txtFilter;
    private DefaultTableModel tableModel;
    private JTable tabelKosakata;
    private JPanel panelRiwayat;
    private LinkedList<String> riwayatKata = new LinkedList<>();

    public KamusMini() {
        kamusEnId = new HashMap<>();
        kamusIdEn = new HashMap<>();
        isiSeratusKosakata();

        setTitle("Kamus Mini Pro — Inggris ⇄ Indonesia");
        setSize(880, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_CANVAS);

        // ================= 1. HEADER GRADASI =================
        JPanel headerPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, HEADER_DARK, getWidth(), 0, new Color(168, 198, 231));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        headerPanel.setBorder(new EmptyBorder(16, 24, 16, 24));

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 2));
        titleBox.setOpaque(false);
        JLabel lblJudul = new JLabel("KAMUS MINI DIGITAL");
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblJudul.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Struktur Data HashMap  •  Terjemahan Dua Arah & Katalog Interaktif");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSub.setForeground(new Color(167, 243, 208));
        titleBox.add(lblJudul);
        titleBox.add(lblSub);

        // Badge Jumlah Kosakata di kanan header
        RoundedPanel badgePanel = new RoundedPanel(20, new Color(255, 255, 255, 35), new Color(255, 255, 255, 80));
        badgePanel.setLayout(new FlowLayout(FlowLayout.CENTER, 14, 7));
        lblBadgeJumlah = new JLabel("●  " + kamusEnId.size() + " Kosakata Aktif");
        lblBadgeJumlah.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblBadgeJumlah.setForeground(Color.WHITE);
        badgePanel.add(lblBadgeJumlah);

        JPanel badgeWrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
        badgeWrapper.setOpaque(false);
        badgeWrapper.add(badgePanel);

        headerPanel.add(titleBox, BorderLayout.WEST);
        headerPanel.add(badgeWrapper, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // ================= 2. KONTEN UTAMA (SPLIT 2 KOLOM) =================
        JPanel bodyPanel = new JPanel(new GridBagLayout());
        bodyPanel.setBackground(BG_CANVAS);
        bodyPanel.setBorder(new EmptyBorder(18, 20, 14, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        // ---------- KOLOM KIRI: AREA TERJEMAHAN (55%) ----------
        gbc.gridx = 0;
        gbc.weightx = 0.54;
        gbc.insets = new Insets(0, 0, 0, 14);
        bodyPanel.add(buatPanelKiri(), gbc);

        // ---------- KOLOM KANAN: KATALOG & FILTER REAL-TIME (46%) ----------
        gbc.gridx = 1;
        gbc.weightx = 0.46;
        gbc.insets = new Insets(0, 0, 0, 0);
        bodyPanel.add(buatPanelKanan(), gbc);

        add(bodyPanel, BorderLayout.CENTER);

        // ================= 3. FOOTER =================
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBackground(BG_CANVAS);
        footerPanel.setBorder(new EmptyBorder(0, 22, 10, 22));
        JLabel lblFootKiri = new JLabel("Tip: Tekan ENTER untuk menerjemahkan, atau klik kata pada daftar di sebelah kanan.");
        lblFootKiri.setFont(new Font("SansSerif", Font.ITALIC, 11));
        lblFootKiri.setForeground(TEXT_MUTED);

        JLabel lblFootKanan = new JLabel("Informatika UMM • 2026");
        lblFootKanan.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblFootKanan.setForeground(TEXT_MUTED);

        footerPanel.add(lblFootKiri, BorderLayout.WEST);
        footerPanel.add(lblFootKanan, BorderLayout.EAST);
        add(footerPanel, BorderLayout.SOUTH);

        muatDataTabel("");
    }

    private JPanel buatPanelKiri() {
        JPanel kiri = new JPanel(new BorderLayout(0, 12));
        kiri.setOpaque(false);

        // Baris Pemilih Bahasa & Tombol Tukar
        RoundedPanel barBahasa = new RoundedPanel(14, CARD_WHITE, BORDER_GRAY);
        barBahasa.setLayout(new GridLayout(1, 3));
        barBahasa.setPreferredSize(new Dimension(0, 44));

        lblLangAsal = new JLabel("BAHASA INGGRIS", SwingConstants.CENTER);
        lblLangAsal.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblLangAsal.setForeground(TEAL_UTAMA);

        JButton btnSwap = new JButton("⇄  Tukar Arah");
        btnSwap.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnSwap.setForeground(TEXT_DARK);
        btnSwap.setBackground(new Color(248, 250, 252));
        btnSwap.setFocusPainted(false);
        btnSwap.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 1, BORDER_GRAY));
        btnSwap.setCursor(new Cursor(Cursor.HAND_CURSOR));

        lblLangTujuan = new JLabel("BAHASA INDONESIA", SwingConstants.CENTER);
        lblLangTujuan.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblLangTujuan.setForeground(AMBER_ACCENT);

        barBahasa.add(lblLangAsal);
        barBahasa.add(btnSwap);
        barBahasa.add(lblLangTujuan);

        // Container Input & Output Bertumpuk Rapi
        JPanel stackBox = new JPanel(new GridLayout(2, 1, 0, 12));
        stackBox.setOpaque(false);

        // Card 1: Input
        RoundedPanel cardInput = new RoundedPanel(16, CARD_WHITE, BORDER_GRAY);
        cardInput.setLayout(new BorderLayout(0, 6));
        cardInput.setBorder(new EmptyBorder(12, 16, 12, 16));

        JPanel headInput = new JPanel(new BorderLayout());
        headInput.setOpaque(false);
        JLabel lblHintIn = new JLabel("Masukkan Kata:");
        lblHintIn.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblHintIn.setForeground(TEXT_MUTED);

        JButton btnClear = new JButton("Bersihkan");
        btnClear.setFont(new Font("SansSerif", Font.PLAIN, 11));
        btnClear.setForeground(TEXT_MUTED);
        btnClear.setContentAreaFilled(false);
        btnClear.setBorderPainted(false);
        btnClear.setCursor(new Cursor(Cursor.HAND_CURSOR));

        headInput.add(lblHintIn, BorderLayout.WEST);
        headInput.add(btnClear, BorderLayout.EAST);

        txtInput = new JTextArea();
        txtInput.setFont(new Font("SansSerif", Font.PLAIN, 18));
        txtInput.setForeground(TEXT_DARK);
        txtInput.setLineWrap(true);
        txtInput.setWrapStyleWord(true);
        txtInput.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { cardInput.setBorderColor(TEAL_UTAMA); }
            @Override public void focusLost(FocusEvent e) { cardInput.setBorderColor(BORDER_GRAY); }
        });

        JScrollPane scrollIn = new JScrollPane(txtInput);
        scrollIn.setBorder(null);

        cardInput.add(headInput, BorderLayout.NORTH);
        cardInput.add(scrollIn, BorderLayout.CENTER);

        // Card 2: Output Terjemahan (Warna Mint Lembut)
        RoundedPanel cardOutput = new RoundedPanel(16, TEAL_SOFT, TEAL_BORDER);
        cardOutput.setLayout(new BorderLayout(0, 6));
        cardOutput.setBorder(new EmptyBorder(12, 16, 12, 16));

        JPanel headOutput = new JPanel(new BorderLayout());
        headOutput.setOpaque(false);
        JLabel lblHintOut = new JLabel("Hasil Terjemahan:");
        lblHintOut.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblHintOut.setForeground(TEAL_HOVER);

        JButton btnCopy = new JButton("Salin Hasil");
        btnCopy.setFont(new Font("SansSerif", Font.BOLD, 11));
        btnCopy.setForeground(TEAL_UTAMA);
        btnCopy.setContentAreaFilled(false);
        btnCopy.setBorderPainted(false);
        btnCopy.setCursor(new Cursor(Cursor.HAND_CURSOR));

        headOutput.add(lblHintOut, BorderLayout.WEST);
        headOutput.add(btnCopy, BorderLayout.EAST);

        txtOutput = new JTextArea();
        txtOutput.setFont(new Font("SansSerif", Font.BOLD, 19));
        txtOutput.setForeground(HEADER_DARK);
        txtOutput.setBackground(TEAL_SOFT);
        txtOutput.setEditable(false);
        txtOutput.setLineWrap(true);
        txtOutput.setWrapStyleWord(true);

        JScrollPane scrollOut = new JScrollPane(txtOutput);
        scrollOut.setBorder(null);
        scrollOut.getViewport().setBackground(TEAL_SOFT);

        cardOutput.add(headOutput, BorderLayout.NORTH);
        cardOutput.add(scrollOut, BorderLayout.CENTER);

        stackBox.add(cardInput);
        stackBox.add(cardOutput);

        // Bagian Bawah Kiri: Tombol Terjemahkan + Riwayat Pencarian
        JPanel bottomKiri = new JPanel(new BorderLayout(0, 8));
        bottomKiri.setOpaque(false);

        JButton btnTerjemah = buatTombolUtama("Terjemahkan Sekarang", TEAL_UTAMA, TEAL_HOVER);
        btnTerjemah.setPreferredSize(new Dimension(0, 42));

        panelRiwayat = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        panelRiwayat.setOpaque(false);
        JLabel lblRiw = new JLabel("Riwayat: Belum ada");
        lblRiw.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblRiw.setForeground(TEXT_MUTED);
        panelRiwayat.add(lblRiw);

        bottomKiri.add(btnTerjemah, BorderLayout.NORTH);
        bottomKiri.add(panelRiwayat, BorderLayout.SOUTH);

        kiri.add(barBahasa, BorderLayout.NORTH);
        kiri.add(stackBox, BorderLayout.CENTER);
        kiri.add(bottomKiri, BorderLayout.SOUTH);

        // Event Listeners Kiri
        btnSwap.addActionListener(e -> {
            isInggrisKeIndo = !isInggrisKeIndo;
            lblLangAsal.setText(isInggrisKeIndo ? "BAHASA INGGRIS" : "BAHASA INDONESIA");
            lblLangTujuan.setText(isInggrisKeIndo ? "BAHASA INDONESIA" : "BAHASA INGGRIS");
            String temp = txtInput.getText();
            txtInput.setText(txtOutput.getText());
            txtOutput.setText(temp);
        });

        btnTerjemah.addActionListener(e -> prosesTerjemahan());

        txtInput.getInputMap().put(KeyStroke.getKeyStroke("ENTER"), "aksiTerjemah");
        txtInput.getActionMap().put("aksiTerjemah", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) { prosesTerjemahan(); }
        });

        btnClear.addActionListener(e -> {
            txtInput.setText("");
            txtOutput.setText("");
            txtInput.requestFocus();
        });

        btnCopy.addActionListener(e -> {
            String teks = txtOutput.getText().trim();
            if (!teks.isEmpty()) {
                Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(teks), null);
                btnCopy.setText("✓ Tersalin!");
                Timer t = new Timer(1500, evt -> btnCopy.setText("Salin Hasil"));
                t.setRepeats(false);
                t.start();
            }
        });

        return kiri;
    }

    private JPanel buatPanelKanan() {
        RoundedPanel kanan = new RoundedPanel(16, CARD_WHITE, BORDER_GRAY);
        kanan.setLayout(new BorderLayout(0, 10));
        kanan.setBorder(new EmptyBorder(14, 14, 14, 14));

        // Header Katalog + Tombol Tambah Kosakata
        JPanel topKanan = new JPanel(new BorderLayout(0, 8));
        topKanan.setOpaque(false);

        JPanel barisJudul = new JPanel(new BorderLayout());
        barisJudul.setOpaque(false);
        JLabel lblKatalog = new JLabel("Katalog Kosakata (A - Z)");
        lblKatalog.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblKatalog.setForeground(TEXT_DARK);

        JButton btnTambah = buatTombolUtama("+ Tambah Kata", HEADER_DARK, new Color(30, 58, 95));
        btnTambah.setFont(new Font("SansSerif", Font.BOLD, 11));
        btnTambah.setPreferredSize(new Dimension(115, 28));

        barisJudul.add(lblKatalog, BorderLayout.WEST);
        barisJudul.add(btnTambah, BorderLayout.EAST);

        // Kolom Filter Real-Time
        txtFilter = new JTextField();
        txtFilter.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtFilter.setBorder(new CompoundBorder(
                new LineBorder(BORDER_GRAY, 1, true),
                new EmptyBorder(6, 10, 6, 10)
        ));
        txtFilter.setToolTipText("Ketik untuk memfilter kata Inggris atau Indonesia...");

        JPanel filterBox = new JPanel(new BorderLayout(0, 4));
        filterBox.setOpaque(false);
        JLabel lblFilter = new JLabel("Filter Cepat (Inggris / Indonesia):");
        lblFilter.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblFilter.setForeground(TEXT_MUTED);
        filterBox.add(lblFilter, BorderLayout.NORTH);
        filterBox.add(txtFilter, BorderLayout.CENTER);

        topKanan.add(barisJudul, BorderLayout.NORTH);
        topKanan.add(filterBox, BorderLayout.SOUTH);

        // Tabel 100 Kosakata
        String[] kolom = {"No", "Inggris", "Indonesia"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        tabelKosakata = new JTable(tableModel);
        tabelKosakata.setRowHeight(26);
        tabelKosakata.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tabelKosakata.setGridColor(new Color(241, 245, 249));
        tabelKosakata.setSelectionBackground(new Color(204, 251, 241));
        tabelKosakata.setSelectionForeground(TEXT_DARK);
        tabelKosakata.setShowVerticalLines(false);

        JTableHeader header = tabelKosakata.getTableHeader();
        header.setBackground(new Color(248, 250, 252));
        header.setForeground(TEXT_MUTED);
        header.setFont(new Font("SansSerif", Font.BOLD, 11));
        header.setPreferredSize(new Dimension(0, 28));

        tabelKosakata.getColumnModel().getColumn(0).setPreferredWidth(35);
        tabelKosakata.getColumnModel().getColumn(1).setPreferredWidth(120);
        tabelKosakata.getColumnModel().getColumn(2).setPreferredWidth(135);

        tabelKosakata.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                }
                if (column == 1) {
                    setFont(new Font("SansSerif", Font.BOLD, 12));
                    setForeground(TEXT_DARK);
                } else {
                    setFont(new Font("SansSerif", Font.PLAIN, 12));
                    setForeground(column == 0 ? TEXT_MUTED : TEXT_DARK);
                }
                setBorder(new EmptyBorder(0, 6, 0, 6));
                return c;
            }
        });

        JScrollPane scrollTabel = new JScrollPane(tabelKosakata);
        scrollTabel.setBorder(new LineBorder(BORDER_GRAY, 1, true));
        scrollTabel.getViewport().setBackground(Color.WHITE);

        lblInfoKatalog = new JLabel("Menampilkan 100 kosakata (Urut A - Z)");
        lblInfoKatalog.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblInfoKatalog.setForeground(TEXT_MUTED);

        kanan.add(topKanan, BorderLayout.NORTH);
        kanan.add(scrollTabel, BorderLayout.CENTER);
        kanan.add(lblInfoKatalog, BorderLayout.SOUTH);

        // Listener Filter Real-Time
        txtFilter.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { muatDataTabel(txtFilter.getText()); }
            @Override public void removeUpdate(DocumentEvent e) { muatDataTabel(txtFilter.getText()); }
            @Override public void changedUpdate(DocumentEvent e) { muatDataTabel(txtFilter.getText()); }
        });

        // Klik baris tabel langsung menerjemahkan di panel kiri
        tabelKosakata.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tabelKosakata.getSelectedRow();
                if (row != -1) {
                    String en = tabelKosakata.getValueAt(row, 1).toString();
                    String id = tabelKosakata.getValueAt(row, 2).toString();
                    if (isInggrisKeIndo) {
                        txtInput.setText(en);
                        txtOutput.setText(id);
                    } else {
                        txtInput.setText(id);
                        txtOutput.setText(en);
                    }
                }
            }
        });

        btnTambah.addActionListener(e -> tambahKosakataBaru());

        return kanan;
    }

    private JButton buatTombolUtama(String teks, Color normal, Color hover) {
        JButton btn = new JButton(teks);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setBackground(normal);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(hover); }
            @Override public void mouseExited(MouseEvent e) { btn.setBackground(normal); }
        });
        return btn;
    }

    // Proses Pencarian + Exception Handling
    private void prosesTerjemahan() {
        try {
            String input = txtInput.getText().trim().toLowerCase();
            if (input.isEmpty()) {
                throw new IllegalArgumentException("Silakan ketik kata terlebih dahulu.");
            }

            String hasil = isInggrisKeIndo ? kamusEnId.get(input) : kamusIdEn.get(input);

            if (hasil == null) {
                txtOutput.setText("");
                throw new KataTidakDitemukanException("Kata tidak ada di kamus");
            }

            txtOutput.setText(hasil);
            tambahKeRiwayat(input);

        } catch (KataTidakDitemukanException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Info", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void tambahKeRiwayat(String kata) {
        riwayatKata.remove(kata);
        riwayatKata.addFirst(kata);
        if (riwayatKata.size() > 4) {
            riwayatKata.removeLast();
        }

        panelRiwayat.removeAll();
        JLabel lbl = new JLabel("Riwayat:");
        lbl.setFont(new Font("SansSerif", Font.BOLD, 11));
        lbl.setForeground(TEXT_MUTED);
        panelRiwayat.add(lbl);

        for (String item : riwayatKata) {
            JButton chip = new JButton(item);
            chip.setFont(new Font("SansSerif", Font.PLAIN, 11));
            chip.setBackground(CARD_WHITE);
            chip.setForeground(TEAL_HOVER);
            chip.setBorder(new CompoundBorder(
                    new LineBorder(TEAL_BORDER, 1, true),
                    new EmptyBorder(2, 8, 2, 8)
            ));
            chip.setFocusPainted(false);
            chip.setCursor(new Cursor(Cursor.HAND_CURSOR));
            chip.addActionListener(e -> {
                txtInput.setText(item);
                prosesTerjemahan();
            });
            panelRiwayat.add(chip);
        }
        panelRiwayat.revalidate();
        panelRiwayat.repaint();
    }

    private void muatDataTabel(String filter) {
        tableModel.setRowCount(0);
        String key = filter.trim().toLowerCase();

        List<String> urut = new ArrayList<>(kamusEnId.keySet());
        Collections.sort(urut); // Pengurutan A sampai Z

        int no = 1;
        for (String en : urut) {
            String id = kamusEnId.get(en);
            if (key.isEmpty() || en.contains(key) || id.toLowerCase().contains(key)) {
                tableModel.addRow(new Object[]{no++, en, id});
            }
        }
        lblInfoKatalog.setText("Menampilkan " + tableModel.getRowCount() + " dari " + kamusEnId.size() + " kosakata (Urut A - Z)");
    }

    private void tambahKosakataBaru() {
        JTextField fieldEn = new JTextField();
        JTextField fieldId = new JTextField();
        Object[] form = {
                "Kata (Bahasa Inggris):", fieldEn,
                "Arti (Bahasa Indonesia):", fieldId
        };

        int opt = JOptionPane.showConfirmDialog(this, form, "Tambah Kosakata Baru", JOptionPane.OK_CANCEL_OPTION);
        if (opt == JOptionPane.OK_OPTION) {
            String en = fieldEn.getText().trim().toLowerCase();
            String id = fieldId.getText().trim().toLowerCase();

            if (en.isEmpty() || id.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Kedua kolom wajib diisi!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (kamusEnId.containsKey(en)) {
                String lama = kamusEnId.get(en);
                int tanya = JOptionPane.showConfirmDialog(
                        this,
                        "Kata \"" + en + "\" sudah ada (arti: \"" + lama + "\").\nPerbarui menjadi \"" + id + "\"?",
                        "Kata Sudah Ada",
                        JOptionPane.YES_NO_OPTION
                );
                if (tanya != JOptionPane.YES_OPTION) return;
                kamusIdEn.remove(lama);
            }

            simpanDuaArah(en, id);
            lblBadgeJumlah.setText("●  " + kamusEnId.size() + " Kosakata Aktif");
            muatDataTabel(txtFilter.getText());

            JOptionPane.showMessageDialog(
                    this,
                    "Kosakata \"" + en + " ⇄ " + id + "\" berhasil ditambahkan!",
                    "Sukses",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    private void simpanDuaArah(String inggris, String indonesia) {
        kamusEnId.put(inggris, indonesia);
        kamusIdEn.put(indonesia, inggris);
    }

    // Tepat 100 Kosakata Populer Sehari-hari
    private void isiSeratusKosakata() {
        simpanDuaArah("about", "tentang");
        simpanDuaArah("after", "setelah");
        simpanDuaArah("all", "semua");
        simpanDuaArah("always", "selalu");
        simpanDuaArah("and", "dan");
        simpanDuaArah("bad", "buruk");
        simpanDuaArah("beautiful", "indah");
        simpanDuaArah("because", "karena");
        simpanDuaArah("before", "sebelum");
        simpanDuaArah("big", "besar");
        simpanDuaArah("book", "buku");
        simpanDuaArah("buy", "membeli");
        simpanDuaArah("call", "memanggil");
        simpanDuaArah("change", "mengubah");
        simpanDuaArah("child", "anak");
        simpanDuaArah("city", "kota");
        simpanDuaArah("clean", "bersih");
        simpanDuaArah("close", "menutup");
        simpanDuaArah("cold", "dingin");
        simpanDuaArah("come", "datang");
        simpanDuaArah("day", "hari");
        simpanDuaArah("different", "berbeda");
        simpanDuaArah("difficult", "sulit");
        simpanDuaArah("drink", "minum");
        simpanDuaArah("early", "awal");
        simpanDuaArah("easy", "mudah");
        simpanDuaArah("eat", "makan");
        simpanDuaArah("family", "keluarga");
        simpanDuaArah("fast", "cepat");
        simpanDuaArah("feel", "merasa");
        simpanDuaArah("find", "menemukan");
        simpanDuaArah("first", "pertama");
        simpanDuaArah("food", "makanan");
        simpanDuaArah("friend", "teman");
        simpanDuaArah("get", "mendapatkan");
        simpanDuaArah("give", "memberi");
        simpanDuaArah("go", "pergi");
        simpanDuaArah("good", "baik");
        simpanDuaArah("great", "hebat");
        simpanDuaArah("happy", "bahagia");
        simpanDuaArah("have", "mempunyai");
        simpanDuaArah("help", "membantu");
        simpanDuaArah("home", "rumah");
        simpanDuaArah("hot", "panas");
        simpanDuaArah("house", "gedung");
        simpanDuaArah("how", "bagaimana");
        simpanDuaArah("important", "penting");
        simpanDuaArah("know", "mengetahui");
        simpanDuaArah("late", "terlambat");
        simpanDuaArah("learn", "belajar");
        simpanDuaArah("like", "suka");
        simpanDuaArah("listen", "mendengarkan");
        simpanDuaArah("little", "sedikit");
        simpanDuaArah("live", "tinggal");
        simpanDuaArah("long", "panjang");
        simpanDuaArah("look", "melihat");
        simpanDuaArah("love", "cinta");
        simpanDuaArah("make", "membuat");
        simpanDuaArah("money", "uang");
        simpanDuaArah("morning", "pagi");
        simpanDuaArah("name", "nama");
        simpanDuaArah("need", "membutuhkan");
        simpanDuaArah("never", "tidak pernah");
        simpanDuaArah("new", "baru");
        simpanDuaArah("night", "malam");
        simpanDuaArah("now", "sekarang");
        simpanDuaArah("often", "sering");
        simpanDuaArah("old", "lama");
        simpanDuaArah("open", "membuka");
        simpanDuaArah("people", "orang");
        simpanDuaArah("place", "tempat");
        simpanDuaArah("play", "bermain");
        simpanDuaArah("please", "tolong");
        simpanDuaArah("question", "pertanyaan");
        simpanDuaArah("read", "membaca");
        simpanDuaArah("right", "benar");
        simpanDuaArah("run", "berlari");
        simpanDuaArah("say", "mengatakan");
        simpanDuaArah("school", "sekolah");
        simpanDuaArah("see", "menonton");
        simpanDuaArah("sleep", "tidur");
        simpanDuaArah("small", "kecil");
        simpanDuaArah("speak", "berbicara");
        simpanDuaArah("start", "memulai");
        simpanDuaArah("study", "mempelajari");
        simpanDuaArah("take", "mengambil");
        simpanDuaArah("thank", "terima kasih");
        simpanDuaArah("think", "berpikir");
        simpanDuaArah("time", "waktu");
        simpanDuaArah("today", "hari ini");
        simpanDuaArah("tomorrow", "besok");
        simpanDuaArah("toilet", "toilet");
        simpanDuaArah("use", "menggunakan");
        simpanDuaArah("very", "sangat");
        simpanDuaArah("walk", "berjalan");
        simpanDuaArah("want", "ingin");
        simpanDuaArah("water", "air");
        simpanDuaArah("work", "bekerja");
        simpanDuaArah("write", "menulis");
        simpanDuaArah("yesterday", "kemarin");
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            new KamusMini().setVisible(true);
        });
    }
}
