
package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

import model.Transaksi;
import model.Kategori;
import repository.KategoriRepository;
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
        hapusButton.addActionListener(e -> hapusTransaksi(table));
        ubahButton.addActionListener(e -> ubahTransaksi(table));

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
                Kategori kategori =
                    new KategoriRepository().ambilBerdasarkanId(
                        transaksi.getKategoriId()
                    );

                tableModel.addRow(new Object[]{
                    transaksi.getId(),
                    transaksi.getTanggal(),
                    kategori == null ? "-" : kategori.getNama(),
                    kategori == null ? "-" : kategori.getJenis(),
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

    public void refresh() {
        muatTransaksi();
    }

    private void hapusTransaksi(JTable table) {
        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih transaksi dahulu.");
            return;
        }

        int modelRow = table.convertRowIndexToModel(row);
        int id = (int) tableModel.getValueAt(modelRow, 0);

        int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Yakin ingin menghapus transaksi ini?",
            "Konfirmasi",
            JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi == JOptionPane.YES_OPTION) {
            try {
                new TransaksiRepository().hapus(id);
                muatTransaksi();
                JOptionPane.showMessageDialog(this, "Transaksi berhasil dihapus.");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(
                    this, "Gagal menghapus: " + e.getMessage()
                );
            }
        }
    }

    private void ubahTransaksi(JTable table) {
        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih transaksi dahulu.");
            return;
        }

        int modelRow = table.convertRowIndexToModel(row);
        int id = (int) tableModel.getValueAt(modelRow, 0);

        try {
            Transaksi transaksi =
                new TransaksiRepository().ambilBerdasarkanId(id);

            JFrame parent =
                (JFrame) SwingUtilities.getWindowAncestor(this);

            TambahTransaksiDialog dialog =
                new TambahTransaksiDialog(parent, transaksi);

            dialog.setVisible(true);

            if (dialog.isBerhasil()) {
                muatTransaksi();
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                this, "Gagal mengubah transaksi: " + e.getMessage()
            );
        }
    }


}
