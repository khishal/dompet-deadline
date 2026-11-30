package view;

import model.Kategori;
import repository.KategoriRepository;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class KategoriDialog extends JDialog {
    private final DefaultTableModel model = new DefaultTableModel(
        new String[]{"ID", "Nama", "Jenis"}, 0
    ) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    public KategoriDialog(JFrame parent) {
        super(parent, "Manajemen Kategori", true);
        setSize(520, 420);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        JTable table = new JTable(model);
        table.setRowHeight(26);

        JTextField namaField = new JTextField();
        JComboBox<String> jenisField =
            new JComboBox<>(new String[]{"PEMASUKAN", "PENGELUARAN"});
        JButton tambah = new JButton("Tambah");
        JButton ubah = new JButton("Ubah");
        JButton hapus = new JButton("Hapus");

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Nama"));
        form.add(namaField);
        form.add(jenisField);
        form.add(tambah);
        form.add(ubah);
        form.add(hapus);

        tambah.addActionListener(e -> simpanBaru(namaField, jenisField, table));
        ubah.addActionListener(e -> ubah(namaField, jenisField, table));
        hapus.addActionListener(e -> hapus(table));
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                namaField.setText(String.valueOf(model.getValueAt(row, 1)));
                jenisField.setSelectedItem(model.getValueAt(row, 2));
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(form, BorderLayout.SOUTH);
        muat();
    }

    private void muat() {
        model.setRowCount(0);
        try {
            List<Kategori> data = new KategoriRepository().ambilSemua();
            for (Kategori k : data) {
                model.addRow(new Object[]{k.getId(), k.getNama(), k.getJenis()});
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat kategori: " + e.getMessage());
        }
    }

    private void simpanBaru(JTextField nama, JComboBox<String> jenis, JTable table) {
        if (nama.getText().trim().isEmpty()) return;
        try {
            new KategoriRepository().tambah(
                new Kategori(nama.getText().trim(), String.valueOf(jenis.getSelectedItem()))
            );
            muat();
            nama.setText("");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal menambah kategori: " + e.getMessage());
        }
    }

    private void ubah(JTextField nama, JComboBox<String> jenis, JTable table) {
        int row = table.getSelectedRow();
        if (row < 0) return;
        try {
            int id = (int) model.getValueAt(row, 0);
            new KategoriRepository().ubah(new Kategori(
                id, nama.getText().trim(), String.valueOf(jenis.getSelectedItem())
            ));
            muat();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal mengubah kategori: " + e.getMessage());
        }
    }

    private void hapus(JTable table) {
        int row = table.getSelectedRow();
        if (row < 0) return;
        if (JOptionPane.showConfirmDialog(this, "Hapus kategori ini?",
            "Konfirmasi", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            new KategoriRepository().hapus((int) model.getValueAt(row, 0));
            muat();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Kategori tidak dapat dihapus jika masih dipakai transaksi.");
        }
    }
}
