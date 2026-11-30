package view;

import javax.swing.*;
import java.awt.*;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;

import repository.TransaksiRepository;

public class Dashboard extends JFrame {

    private final JLabel saldoBulanIniLabel = new JLabel("Memuat...");
    private final JLabel totalPengeluaranLabel = new JLabel("Memuat...");
    private final JLabel biayaTugasAktifLabel = new JLabel("Memuat...");
    private final TransaksiPanel transaksiPanel = new TransaksiPanel();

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

        JPanel header = new JPanel(new BorderLayout());
        header.add(headerText, BorderLayout.CENTER);
        header.add(tambahSaldoButton, BorderLayout.EAST);

        mainPanel.add(header, BorderLayout.NORTH);

        JPanel content = new JPanel(new GridLayout(1, 3, 15, 15));

        content.add(createCard("Saldo Bulan Ini", saldoBulanIniLabel));
        content.add(createCard("Total Pengeluaran", totalPengeluaranLabel));
        content.add(createCard("Biaya Tugas Aktif", biayaTugasAktifLabel));

        mainPanel.add(content, BorderLayout.CENTER);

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
                    LocalDate.now()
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
}
