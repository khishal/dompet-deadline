package view;

import javax.swing.*;
import java.awt.*;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Map;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

import database.Database;
import repository.TransaksiRepository;
import repository.TugasRepository;
import model.Tugas;

public class Dashboard extends JFrame {

    private final JLabel saldoBulanIniLabel = new JLabel("Memuat...");
    private final JLabel totalPengeluaranLabel = new JLabel("Memuat...");
    private final JLabel biayaTugasAktifLabel = new JLabel("Memuat...");
    private final TransaksiPanel transaksiPanel = new TransaksiPanel();
    private LocalDate ringkasanBulan = LocalDate.now();
    private final ChartPanel chartPanel = new ChartPanel();
    private final DefaultListModel<String> deadlineModel = new DefaultListModel<>();
    private final JList<String> deadlineList = new JList<>(deadlineModel);
    private boolean darkMode = false;

    public Dashboard() {
        setTitle("Dompet Deadline");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Dompet Deadline");
        title.setFont(new Font("SansSerif", Font.BOLD, 28));

        JLabel subtitle = new JLabel("Kelola keuangan dan tugas kuliahmu");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));

        JPanel headerText = new JPanel(new GridLayout(2, 1));
        headerText.add(title);
        headerText.add(subtitle);

        JButton tambahSaldoButton = new JButton("Tambah Saldo");
        tambahSaldoButton.addActionListener(e -> tambahSaldo());

        JComboBox<String> bulanCombo = new JComboBox<>(new String[]{
            "Januari","Februari","Maret","April","Mei","Juni",
            "Juli","Agustus","September","Oktober","November","Desember"
        });
        bulanCombo.setSelectedIndex(LocalDate.now().getMonthValue() - 1);
        JSpinner tahunSpinner = new JSpinner(new SpinnerNumberModel(
            LocalDate.now().getYear(), 2000, 2100, 1));

        JButton kategoriButton = new JButton("Kelola Kategori");
        kategoriButton.addActionListener(e -> {
            new KategoriDialog(this).setVisible(true);
            muatRingkasanKeuangan();
        });
        JButton backupButton = new JButton("Backup");
        backupButton.addActionListener(e -> backupDatabase());
        JButton restoreButton = new JButton("Restore");
        restoreButton.addActionListener(e -> restoreDatabase());
        JButton temaButton = new JButton("Dark Mode");
        temaButton.addActionListener(e -> ubahTema(temaButton));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(bulanCombo);
        actions.add(tahunSpinner);
        actions.add(tambahSaldoButton);
        actions.add(kategoriButton);
        actions.add(backupButton);
        actions.add(restoreButton);
        actions.add(temaButton);

        JPanel header = new JPanel(new BorderLayout());
        header.add(headerText, BorderLayout.CENTER);
        header.add(actions, BorderLayout.EAST);
        java.awt.event.ActionListener periodeListener = e -> {
            ringkasanBulan = LocalDate.of(
                (int) tahunSpinner.getValue(),
                bulanCombo.getSelectedIndex() + 1,
                1
            );
            muatRingkasanKeuangan();
        };
        bulanCombo.addActionListener(periodeListener);
        tahunSpinner.addChangeListener(e -> periodeListener.actionPerformed(null));

        mainPanel.add(header, BorderLayout.NORTH);

        JPanel content = new JPanel(new GridLayout(1, 3, 15, 15));

        content.add(createCard("Saldo Bulan Ini", saldoBulanIniLabel));
        content.add(createCard("Total Pengeluaran", totalPengeluaranLabel));
        content.add(createCard("Biaya Tugas Aktif", biayaTugasAktifLabel));

        JPanel dashboardCenter = new JPanel(new GridLayout(1, 2, 15, 15));
        chartPanel.setBorder(BorderFactory.createTitledBorder("Pengeluaran per Kategori"));
        deadlineList.setBorder(BorderFactory.createTitledBorder("3 Tenggat Terdekat"));
        dashboardCenter.add(chartPanel);
        dashboardCenter.add(new JScrollPane(deadlineList));

        JPanel center = new JPanel(new BorderLayout(15, 15));
        center.add(content, BorderLayout.NORTH);
        center.add(dashboardCenter, BorderLayout.CENTER);
        mainPanel.add(center, BorderLayout.CENTER);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Dashboard", mainPanel);
        tabs.addTab("Transaksi", transaksiPanel);
        tabs.addTab("Tugas", new TugasPanel());
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedIndex() == 0) {
                muatRingkasanKeuangan();
            } else if (tabs.getSelectedIndex() == 1) {
                transaksiPanel.refresh();
            }
        });

        add(tabs);
        muatRingkasanKeuangan();
        periksaPengingat();
    }

    private void tambahSaldo() {
        TambahTransaksiDialog dialog =
            new TambahTransaksiDialog(this, true);
        dialog.setVisible(true);

        if (dialog.isBerhasil()) {
            muatRingkasanKeuangan();
            transaksiPanel.refresh();
        }
    }

    private JPanel createCard(String title, JLabel valueLabel) {
        JPanel card = new JPanel(new GridLayout(2, 1, 5, 5));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 22));

        card.add(titleLabel);
        card.add(valueLabel);

        return card;
    }

    private void muatRingkasanKeuangan() {
        try {
            TransaksiRepository.RingkasanKeuangan ringkasan =
                new TransaksiRepository().ambilRingkasanKeuangan(
                    ringkasanBulan
                );
            NumberFormat rupiah = NumberFormat.getCurrencyInstance(
                Locale.forLanguageTag("id-ID")
            );
            rupiah.setMaximumFractionDigits(0);
            rupiah.setMinimumFractionDigits(0);
            saldoBulanIniLabel.setText(
                rupiah.format(ringkasan.getSaldoBulanIni())
            );
            totalPengeluaranLabel.setText(
                rupiah.format(ringkasan.getTotalPengeluaran())
            );
            biayaTugasAktifLabel.setText(
                rupiah.format(ringkasan.getBiayaTugasAktif())
            );
            chartPanel.setData(
                new TransaksiRepository().ambilPengeluaranPerKategori(ringkasanBulan)
            );
            muatTenggatTerdekat();
        } catch (Exception e) {
            saldoBulanIniLabel.setText("Gagal memuat");
            totalPengeluaranLabel.setText("Gagal memuat");
            biayaTugasAktifLabel.setText("Gagal memuat");
            JOptionPane.showMessageDialog(
                this,
                "Gagal memuat ringkasan keuangan: " + e.getMessage()
            );
        }
    }

    private void muatTenggatTerdekat() {
        deadlineModel.clear();
        try {
            java.util.List<Tugas> tugas =
                new TugasRepository().ambilTenggatTerdekat(3);
            if (tugas.isEmpty()) {
                deadlineModel.addElement("Tidak ada tenggat terdekat.");
            }
            for (Tugas t : tugas) {
                deadlineModel.addElement(t.getTenggat() + " - " +
                    t.getJudul() + " (" + t.getMataKuliah() + ")");
            }
        } catch (Exception e) {
            deadlineModel.addElement("Gagal memuat tenggat.");
        }
    }

    private void backupDatabase() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("dompet_deadline_backup.db"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            Files.copy(Database.getDatabasePath(), chooser.getSelectedFile().toPath(),
                StandardCopyOption.REPLACE_EXISTING);
            JOptionPane.showMessageDialog(this, "Backup database berhasil.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal backup: " + e.getMessage());
        }
    }

    private void restoreDatabase() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        if (JOptionPane.showConfirmDialog(this,
            "Restore akan mengganti seluruh data saat ini. Lanjutkan?",
            "Konfirmasi Restore", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            Files.copy(chooser.getSelectedFile().toPath(), Database.getDatabasePath(),
                StandardCopyOption.REPLACE_EXISTING);
            muatRingkasanKeuangan();
            transaksiPanel.refresh();
            JOptionPane.showMessageDialog(this,
                "Database berhasil direstore. Silakan restart aplikasi.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal restore: " + e.getMessage());
        }
    }

    private void ubahTema(JButton temaButton) {
        darkMode = !darkMode;
        Color bg = darkMode ? new Color(45, 45, 45) : UIManager.getColor("Panel.background");
        Color fg = darkMode ? Color.WHITE : UIManager.getColor("Label.foreground");
        applyTheme(this, bg, fg);
        temaButton.setText(darkMode ? "Light Mode" : "Dark Mode");
        SwingUtilities.updateComponentTreeUI(this);
    }

    private void applyTheme(Container container, Color bg, Color fg) {
        container.setBackground(bg);
        for (Component c : container.getComponents()) {
            c.setBackground(bg);
            c.setForeground(fg);
            if (c instanceof Container) applyTheme((Container) c, bg, fg);
        }
    }

    private void periksaPengingat() {
        try {
            java.util.List<Tugas> dekat =
                new TugasRepository().ambilTenggatTerdekat(3);
            if (!dekat.isEmpty()) {
                StringBuilder pesan = new StringBuilder("Tenggat terdekat:\n");
                for (Tugas tugas : dekat) {
                    pesan.append("- ").append(tugas.getJudul())
                        .append(" (").append(tugas.getTenggat()).append(")\n");
                }
                JOptionPane.showMessageDialog(this, pesan.toString(),
                    "Pengingat Tenggat", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ignored) {
        }
    }

    private static class ChartPanel extends JPanel {
        private Map<String, Long> data = new java.util.LinkedHashMap<>();

        void setData(Map<String, Long> data) {
            this.data = data;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (data.isEmpty()) {
                g.setColor(Color.GRAY);
                g.drawString("Belum ada pengeluaran pada periode ini",
                    20, getHeight() / 2);
                return;
            }
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
            int max = data.values().stream().mapToInt(v ->
                (int) Math.min(v, Integer.MAX_VALUE)).max().orElse(1);
            int y = 30;
            int colorIndex = 0;
            Color[] colors = {new Color(70,130,180), new Color(220,90,90),
                new Color(70,170,120), new Color(230,170,70),
                new Color(150,100,180)};
            for (Map.Entry<String, Long> entry : data.entrySet()) {
                g2.setColor(colors[colorIndex++ % colors.length]);
                int barWidth = (int) ((getWidth() - 180) *
                    ((double) entry.getValue() / max));
                g2.fillRect(130, y, Math.max(barWidth, 2), 22);
                g2.setColor(darkForeground());
                g2.drawString(entry.getKey(), 10, y + 16);
                g2.drawString(String.valueOf(entry.getValue()), 135 + barWidth, y + 16);
                y += 32;
            }
        }

        private Color darkForeground() {
            return getForeground();
        }
    }
}
