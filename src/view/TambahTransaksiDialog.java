package view;

import model.Kategori;
import model.Tugas;
import model.Transaksi;
import repository.KategoriRepository;
import repository.TugasRepository;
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
    private JComboBox<Tugas> tugasCombo;

    private Transaksi transaksiLama;
    private boolean berhasil = false;

    public TambahTransaksiDialog(JFrame parent) {
        this(parent, false);
    }

    public TambahTransaksiDialog(JFrame parent, boolean pemasukanSaja) {
        super(
            parent,
            pemasukanSaja ? "Tambah Saldo" : "Tambah Transaksi",
            true
        );

        setSize(400, 400);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(6, 2, 10, 10));
        form.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        jenisCombo = new JComboBox<>(
            new String[]{"PEMASUKAN", "PENGELUARAN"}
        );
        if (pemasukanSaja) {
            jenisCombo.setSelectedItem("PEMASUKAN");
            jenisCombo.setEnabled(false);
        }

        tanggalField = new JTextField(LocalDate.now().toString());
        jumlahField = new JTextField();
        kategoriCombo = new JComboBox<>();
        tugasCombo = new JComboBox<>();
        catatanField = new JTextField();

        form.add(new JLabel("Jenis"));
        form.add(jenisCombo);

        form.add(new JLabel("Tanggal (YYYY-MM-DD)"));
        form.add(tanggalField);

        form.add(new JLabel("Jumlah (Rp)"));
        form.add(jumlahField);

        form.add(new JLabel("Kategori"));
        form.add(kategoriCombo);

        form.add(new JLabel("Tugas Terkait"));
        form.add(tugasCombo);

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
        muatTugas();

        jenisCombo.addActionListener(e -> muatKategori());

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

        tugasCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                JList<?> list, Object value, int index,
                boolean isSelected, boolean cellHasFocus
            ) {
                super.getListCellRendererComponent(
                    list, value, index, isSelected, cellHasFocus
                );

                if (value == null) {
                    setText("Tanpa Tugas");
                } else if (value instanceof Tugas) {
                    setText(((Tugas) value).getJudul());
                }

                return this;
            }
        });

        simpanButton.addActionListener(e -> simpan());
        batalButton.addActionListener(e -> dispose());
    }

    private void muatKategori() {
        kategoriCombo.removeAllItems();

        try {
            List<Kategori> daftar =
                new KategoriRepository().ambilSemua();

            String jenis = (String) jenisCombo.getSelectedItem();

            for (Kategori kategori : daftar) {
                if (kategori.getJenis().equals(jenis)) {
                    kategoriCombo.addItem(kategori);
                }
            }

            if (kategoriCombo.getItemCount() == 0) {
                JOptionPane.showMessageDialog(
                    this,
                    "Belum ada kategori untuk jenis " + jenis + "."
                );
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                this, "Gagal memuat kategori: " + e.getMessage()
            );
        }
    }

    private void muatTugas() {
        tugasCombo.removeAllItems();
        tugasCombo.addItem(null);

        try {
            List<Tugas> daftar =
                new TugasRepository().ambilSemua();

            for (Tugas tugas : daftar) {
                tugasCombo.addItem(tugas);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                this, "Gagal memuat tugas: " + e.getMessage()
            );
        }
    }

    private void simpan() {
        try {
            LocalDate tanggal =
                LocalDate.parse(tanggalField.getText().trim());

            long jumlah =
                Long.parseLong(jumlahField.getText().trim());

            Kategori kategori =
                (Kategori) kategoriCombo.getSelectedItem();

            Tugas tugas =
                (Tugas) tugasCombo.getSelectedItem();

            if (jumlah <= 0 || kategori == null) {
                JOptionPane.showMessageDialog(
                    this,
                    "Jumlah harus lebih dari 0 dan kategori wajib dipilih."
                );
                return;
            }

            Integer tugasId =
                tugas == null ? null : tugas.getId();

            Transaksi transaksi = new Transaksi(
                transaksiLama == null ? 0 : transaksiLama.getId(),
                tanggal,
                jumlah,
                kategori.getId(),
                tugasId,
                catatanField.getText()
            );

            TransaksiRepository repository =
                new TransaksiRepository();

            if (transaksiLama == null) {
                repository.tambah(transaksi);
            } else {
                repository.ubah(transaksi);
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

    public TambahTransaksiDialog(
        JFrame parent, Transaksi transaksiLama
    ) {
        this(parent);
        this.transaksiLama = transaksiLama;

        if (transaksiLama != null) {
            tanggalField.setText(
                transaksiLama.getTanggal().toString()
            );

            jumlahField.setText(
                String.valueOf(transaksiLama.getJumlah())
            );

            catatanField.setText(transaksiLama.getCatatan());

            try {
                List<Kategori> daftar =
                    new KategoriRepository().ambilSemua();

                for (Kategori kategori : daftar) {
                    if (kategori.getId() ==
                        transaksiLama.getKategoriId()) {

                        jenisCombo.setSelectedItem(kategori.getJenis());

                        for (int i = 0; i < kategoriCombo.getItemCount(); i++) {
                            Kategori pilihan = kategoriCombo.getItemAt(i);

                            if (pilihan != null &&
                                pilihan.getId() == kategori.getId()) {
                                kategoriCombo.setSelectedIndex(i);
                                break;
                            }
                        }
                        break;
                    }
                }

                for (int i = 0; i < tugasCombo.getItemCount(); i++) {
                    Tugas tugas = tugasCombo.getItemAt(i);

                    if (tugas != null &&
                        transaksiLama.getTugasId() != null &&
                        tugas.getId() ==
                        transaksiLama.getTugasId()) {

                        tugasCombo.setSelectedIndex(i);
                        break;
                    }
                }

            } catch (Exception e) {
                JOptionPane.showMessageDialog(
                    this, "Gagal memuat data transaksi: " + e.getMessage()
                );
            }
        }
    }
}
