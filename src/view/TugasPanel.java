package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

import model.Tugas;
import repository.TugasRepository;
import java.util.Map;
import javax.swing.RowFilter;
import javax.swing.table.TableRowSorter;

public class TugasPanel extends JPanel {

    private DefaultTableModel tableModel;
    private JTable table;

    public TugasPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel("Manajemen Tugas");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));

        JButton tambahButton = new JButton("Tambah Tugas");
        JButton ubahButton = new JButton("Ubah");
        JButton hapusButton = new JButton("Hapus");
        JButton selesaiButton = new JButton("Tandai Selesai");

        tambahButton.addActionListener(e -> {
            JFrame parent =
                (JFrame) SwingUtilities.getWindowAncestor(this);

            TambahTugasDialog dialog =
                new TambahTugasDialog(parent);

            dialog.setVisible(true);

            if (dialog.isBerhasil()) {
                muatTugas();
            }
        });

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(title, BorderLayout.WEST);

        JPanel buttonPanel =
            new JPanel(new FlowLayout(FlowLayout.RIGHT));

        buttonPanel.add(tambahButton);
        ubahButton.addActionListener(e -> {
        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih tugas yang ingin diubah!");
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);
        int id = (int) tableModel.getValueAt(modelRow, 0);

        try {
            List<Tugas> daftar = new TugasRepository().ambilSemua();

            Tugas tugasDipilih = daftar.stream()
                .filter(t -> t.getId() == id)
                .findFirst()
                .orElse(null);

            if (tugasDipilih != null) {
                JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);

                UbahTugasDialog dialog =
                    new UbahTugasDialog(parent, tugasDipilih);

                dialog.setVisible(true);

                if (dialog.isBerhasil()) {
                    muatTugas();
                }
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                this, "Gagal mengambil tugas: " + ex.getMessage()
            );
        }
    });
        buttonPanel.add(ubahButton);
        hapusButton.addActionListener(e -> {
        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih tugas yang ingin dihapus!");
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);
        int id = (int) tableModel.getValueAt(modelRow, 0);

        int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Yakin ingin menghapus tugas ini?",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi == JOptionPane.YES_OPTION) {
            try {
                new TugasRepository().hapus(id);
                muatTugas();

                JOptionPane.showMessageDialog(this, "Tugas berhasil dihapus!");

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                    this, "Gagal menghapus tugas: " + ex.getMessage()
                );
            }
        }
    });
        buttonPanel.add(hapusButton);
        selesaiButton.addActionListener(e -> {
        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih tugas terlebih dahulu!");
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);
        int id = (int) tableModel.getValueAt(modelRow, 0);

        try {
            List<Tugas> daftar = new TugasRepository().ambilSemua();

            Tugas tugasDipilih = daftar.stream()
                .filter(t -> t.getId() == id)
                .findFirst()
                .orElse(null);

            if (tugasDipilih != null) {
                boolean statusBaru = !tugasDipilih.isSelesai();

                new TugasRepository().ubahStatus(id, statusBaru);

                muatTugas();

                JOptionPane.showMessageDialog(
                    this,
                    statusBaru
                        ? "Tugas berhasil ditandai selesai!"
                        : "Status tugas dikembalikan menjadi belum selesai!"
                );
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                this, "Gagal mengubah status: " + ex.getMessage()
            );
        }
    });
        buttonPanel.add(selesaiButton);

        topPanel.add(buttonPanel, BorderLayout.EAST);

        String[] columns = {
            "ID", "Judul Tugas", "Mata Kuliah",
            "Deadline", "Prioritas", "Status", "Total Biaya"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(28);
        table.setAutoCreateRowSorter(true);

        JTextField cariField = new JTextField(20);
        JButton cariButton = new JButton("Cari");
        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filter.add(new JLabel("Cari tugas"));
        filter.add(cariField);
        filter.add(cariButton);
        cariButton.addActionListener(e -> {
            TableRowSorter<DefaultTableModel> sorter =
                new TableRowSorter<>(tableModel);
            table.setRowSorter(sorter);
            String text = cariField.getText().trim();
            sorter.setRowFilter(text.isEmpty() ? null :
                RowFilter.regexFilter("(?i)" + text));
        });
        JPanel north = new JPanel(new BorderLayout());
        north.add(topPanel, BorderLayout.NORTH);
        north.add(filter, BorderLayout.SOUTH);

        add(north, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        muatTugas();
    }

    private void muatTugas() {
        tableModel.setRowCount(0);

        try {
            List<Tugas> daftar =
                new TugasRepository().ambilSemua();
            Map<Integer, Long> biaya =
                new TugasRepository().ambilTotalBiayaPerTugas();

            for (Tugas tugas : daftar) {
                tableModel.addRow(new Object[]{
                    tugas.getId(),
                    tugas.getJudul(),
                    tugas.getMataKuliah(),
                    tugas.getTenggat(),
                    tugas.getPrioritas(),
                    tugas.isSelesai() ? "Selesai" : "Belum Selesai",
                    biaya.getOrDefault(tugas.getId(), 0L)
                });
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                this,
                "Gagal memuat tugas: " + e.getMessage()
            );
        }
    }
}
