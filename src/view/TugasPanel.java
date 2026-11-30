package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class TugasPanel extends JPanel {

    private DefaultTableModel tableModel;

    public TugasPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel("Manajemen Tugas");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));

        JButton tambahButton = new JButton("Tambah Tugas");
        JButton ubahButton = new JButton("Ubah");
        JButton hapusButton = new JButton("Hapus");
        JButton selesaiButton = new JButton("Tandai Selesai");

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(title, BorderLayout.WEST);

        JPanel buttonPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT)
        );

        buttonPanel.add(tambahButton);
        buttonPanel.add(ubahButton);
        buttonPanel.add(hapusButton);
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

        JTable table = new JTable(tableModel);
        table.setRowHeight(28);
        table.setAutoCreateRowSorter(true);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }
}
