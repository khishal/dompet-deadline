
package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

import model.Transaksi;
import repository.TransaksiRepository;

public class TransaksiPanel extends JPanel {

    private DefaultTableModel tableModel;

    public TransaksiPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel("Manajemen Transaksi");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));

        JButton tambahButton = new JButton("Tambah Transaksi");
        JButton ubahButton = new JButton("Ubah");
        JButton hapusButton = new JButton("Hapus");

        tambahButton.addActionListener(e -> {
            JFrame parent =
                (JFrame) SwingUtilities.getWindowAncestor(this);

            TambahTransaksiDialog dialog =
                new TambahTransaksiDialog(parent);

            dialog.setVisible(true);

            if (dialog.isBerhasil()) {
                muatTransaksi();
            }
        });

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(title, BorderLayout.WEST);

        JPanel buttonPanel =
            new JPanel(new FlowLayout(FlowLayout.RIGHT));

        buttonPanel.add(tambahButton);
        buttonPanel.add(ubahButton);
        buttonPanel.add(hapusButton);

        topPanel.add(buttonPanel, BorderLayout.EAST);

        String[] columns = {
            "ID", "Tanggal", "Kategori", "Jenis",
            "Jumlah", "Tugas Terkait", "Catatan"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(tableModel);
        table.setRowHeight(28);
        table.setAutoCreateRowSorter(true);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        muatTransaksi();
    }

    private void muatTransaksi() {
        tableModel.setRowCount(0);

        try {
            List<Transaksi> daftar =
                new TransaksiRepository().ambilSemuaDenganDetail();

            for (Transaksi transaksi : daftar) {
                tableModel.addRow(new Object[]{
                    transaksi.getId(),
                    transaksi.getTanggal(),
                    transaksi.getKategoriId(),
                    "-",
                    transaksi.getJumlah(),
                    transaksi.getTugasId() == null
                        ? "-" : transaksi.getTugasId(),
                    transaksi.getCatatan()
                });
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                this,
                "Gagal memuat transaksi: " + e.getMessage()
            );
        }
    }
}
