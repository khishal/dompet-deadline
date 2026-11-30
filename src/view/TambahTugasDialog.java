
package view;

import model.Tugas;
import repository.TugasRepository;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class TambahTugasDialog extends JDialog {

    private JTextField judulField;
    private JTextField mataKuliahField;
    private JTextField deadlineField;
    private JComboBox<String> prioritasCombo;

    private boolean berhasil = false;

    public TambahTugasDialog(JFrame parent) {
        super(parent, "Tambah Tugas", true);

        setSize(400, 300);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));
        form.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        judulField = new JTextField();
        mataKuliahField = new JTextField();
        deadlineField = new JTextField(LocalDate.now().toString());

        prioritasCombo = new JComboBox<>(
            new String[]{"TINGGI", "SEDANG", "RENDAH"}
        );

        form.add(new JLabel("Judul Tugas"));
        form.add(judulField);

        form.add(new JLabel("Mata Kuliah"));
        form.add(mataKuliahField);

        form.add(new JLabel("Deadline (YYYY-MM-DD)"));
        form.add(deadlineField);

        form.add(new JLabel("Prioritas"));
        form.add(prioritasCombo);

        JButton simpanButton = new JButton("Simpan");
        JButton batalButton = new JButton("Batal");

        JPanel buttons = new JPanel();
        buttons.add(simpanButton);
        buttons.add(batalButton);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        simpanButton.addActionListener(e -> simpan());
        batalButton.addActionListener(e -> dispose());
    }

    private void simpan() {
        try {
            String judul = judulField.getText().trim();
            String mataKuliah = mataKuliahField.getText().trim();
            LocalDate deadline =
                LocalDate.parse(deadlineField.getText().trim());

            String prioritas =
                (String) prioritasCombo.getSelectedItem();

            if (judul.isEmpty() || mataKuliah.isEmpty()) {
                JOptionPane.showMessageDialog(
                    this, "Judul dan mata kuliah wajib diisi."
                );
                return;
            }

            Tugas tugas = new Tugas(
                0,
                judul,
                mataKuliah,
                deadline,
                prioritas,
                false
            );

            new TugasRepository().tambah(tugas);

            berhasil = true;

            JOptionPane.showMessageDialog(
                this, "Tugas berhasil disimpan!"
            );

            dispose();

        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(
                this, "Format deadline harus YYYY-MM-DD."
            );
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                this, "Gagal menyimpan tugas: " + e.getMessage()
            );
        }
    }

    public boolean isBerhasil() {
        return berhasil;
    }
}
