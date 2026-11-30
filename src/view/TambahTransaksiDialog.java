
package view;

import model.Kategori;
import model.Transaksi;
import repository.KategoriRepository;
import repository.TransaksiRepository;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class TambahTransaksiDialog extends JDialog {

    private JTextField tanggalField;
    private JTextField jumlahField;
    private JTextField catatanField;
    private JComboBox<Kategori> kategoriCombo;
    private JComboBox<String> jenisCombo;
    private Transaksi transaksiLama;

    private boolean berhasil = false;

    public TambahTransaksiDialog(JFrame parent) {
        super(parent, "Tambah Transaksi", true);

        setSize(400, 350);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(5, 2, 10, 10));
        form.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        jenisCombo = new JComboBox<>(
            new String[]{"PEMASUKAN", "PENGELUARAN"}
        );

        tanggalField = new JTextField(LocalDate.now().toString());
        jumlahField = new JTextField();
        kategoriCombo = new JComboBox<>();
        catatanField = new JTextField();

        form.add(new JLabel("Jenis"));
        form.add(jenisCombo);

        form.add(new JLabel("Tanggal (YYYY-MM-DD)"));
        form.add(tanggalField);

        form.add(new JLabel("Jumlah (Rp)"));
        form.add(jumlahField);

        form.add(new JLabel("Kategori"));
        form.add(kategoriCombo);

        form.add(new JLabel("Catatan"));
        form.add(catatanField);

        JButton simpanButton = new JButton("Simpan");
        JButton batalButton = new JButton("Batal");

        JPanel buttons = new JPanel();
        buttons.add(simpanButton);
        buttons.add(batalButton);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        muatKategori();

        jenisCombo.addActionListener(e -> muatKategori());

        simpanButton.addActionListener(e -> simpan());
        batalButton.addActionListener(e -> dispose());
    }

    private void muatKategori() {
        kategoriCombo.removeAllItems();

        try {
            List<Kategori> daftar = new KategoriRepository().ambilSemua();
            String jenis = (String) jenisCombo.getSelectedItem();

            for (Kategori kategori : daftar) {
                if (kategori.getJenis().equals(jenis)) {
                    kategoriCombo.addItem(kategori);
                }
            }

            kategoriCombo.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus
                ) {
                    super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus
                    );

                    if (value instanceof Kategori) {
                        setText(((Kategori) value).getNama());
                    }

                    return this;
                }
            });

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                this, "Gagal memuat kategori: " + e.getMessage()
            );
        }
    }

    private void simpan() {
        try {
            LocalDate tanggal = LocalDate.parse(tanggalField.getText());
            long jumlah = Long.parseLong(jumlahField.getText());

            Kategori kategori =
                (Kategori) kategoriCombo.getSelectedItem();

            if (jumlah <= 0 || kategori == null) {
                JOptionPane.showMessageDialog(
                    this, "Jumlah harus lebih dari 0 dan kategori wajib dipilih."
                );
                return;
            }

            Transaksi transaksi;

            if (transaksiLama == null) {
                transaksi = new Transaksi(
                    0, tanggal, jumlah, kategori.getId(),
                    null, catatanField.getText()
                );

                new TransaksiRepository().tambah(transaksi);
            } else {
                transaksi = new Transaksi(
                    transaksiLama.getId(),
                    tanggal,
                    jumlah,
                    kategori.getId(),
                    transaksiLama.getTugasId(),
                    catatanField.getText()
                );

                new TransaksiRepository().ubah(transaksi);
            }

            berhasil = true;

            JOptionPane.showMessageDialog(
                this, "Transaksi berhasil disimpan!"
            );

            dispose();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                this, "Jumlah harus berupa angka."
            );
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(
                this, "Format tanggal harus YYYY-MM-DD."
            );
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                this, "Gagal menyimpan transaksi: " + e.getMessage()
            );
        }
    }

    public boolean isBerhasil() {
        return berhasil;
    }


    public TambahTransaksiDialog(JFrame parent, Transaksi transaksiLama) {
        this(parent);
        this.transaksiLama = transaksiLama;

        if (transaksiLama != null) {
            tanggalField.setText(transaksiLama.getTanggal().toString());
            jumlahField.setText(String.valueOf(transaksiLama.getJumlah()));
            catatanField.setText(transaksiLama.getCatatan());

            for (int i = 0; i < kategoriCombo.getItemCount(); i++) {
                Kategori kategori = kategoriCombo.getItemAt(i);

                if (kategori.getId() == transaksiLama.getKategoriId()) {
                    kategoriCombo.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

}
