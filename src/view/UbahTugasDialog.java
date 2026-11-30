package view;

import model.Tugas;
import repository.TugasRepository;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class UbahTugasDialog extends JDialog {

    private JTextField judulField;
    private JTextField mataKuliahField;
    private JTextField deadlineField;
    private JComboBox<String> prioritasCombo;

    private Tugas tugas;
    private boolean berhasil = false;

    public UbahTugasDialog(JFrame parent, Tugas tugas) {
        super(parent, "Ubah Tugas", true);

        this.tugas = tugas;

        setSize(400, 300);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));
        form.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        judulField = new JTextField(tugas.getJudul());
        mataKuliahField = new JTextField(tugas.getMataKuliah());
        deadlineField = new JTextField(tugas.getTenggat().toString());

        prioritasCombo = new JComboBox<>(
            new String[]{"TINGGI", "SEDANG", "RENDAH"}
        );
        prioritasCombo.setSelectedItem(tugas.getPrioritas());

        form.add(new JLabel("Judul Tugas:"));
        form.add(judulField);

        form.add(new JLabel("Mata Kuliah:"));
        form.add(mataKuliahField);

        form.add(new JLabel("Deadline (YYYY-MM-DD):"));
        form.add(deadlineField);

        form.add(new JLabel("Prioritas:"));
        form.add(prioritasCombo);

        JButton simpanButton = new JButton("Simpan Perubahan");
        JButton batalButton = new JButton("Batal");

        JPanel buttons = new JPanel();
        buttons.add(simpanButton);
        buttons.add(batalButton);

        simpanButton.addActionListener(e -> simpan());
        batalButton.addActionListener(e -> dispose());

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    private void simpan() {
        try {
            String judul = judulField.getText().trim();
            String mataKuliah = mataKuliahField.getText().trim();
            LocalDate deadline = LocalDate.parse(
                deadlineField.getText().trim()
            );
            String prioritas = (String) prioritasCombo.getSelectedItem();

            if (judul.isEmpty() || mataKuliah.isEmpty()) {
                JOptionPane.showMessageDialog(
                    this, "Judul dan mata kuliah wajib diisi!"
                );
                return;
            }

            tugas.setJudul(judul);
            tugas.setMataKuliah(mataKuliah);
            tugas.setTenggat(deadline);
            tugas.setPrioritas(prioritas);

            new TugasRepository().ubah(tugas);

            berhasil = true;

            JOptionPane.showMessageDialog(
                this, "Tugas berhasil diperbarui!"
            );

            dispose();

        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(
                this, "Format tanggal harus YYYY-MM-DD!"
            );
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                this, "Gagal mengubah tugas: " + e.getMessage()
            );
        }
    }

    public boolean isBerhasil() {
        return berhasil;
    }
}
