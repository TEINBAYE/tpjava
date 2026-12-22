package app;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** Indicateurs : locations actives, coût prévu, retards. */
class SynthesePanel extends JPanel {
    private final JLabel kpi = new JLabel(" ");
    private final JTable actives = new JTable(), retards = new JTable();
    private final JLabel msgActives = new JLabel(" "), msgRetards = new JLabel(" ");

    SynthesePanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(new EmptyBorder(10, 10, 10, 10));
        JButton b = new JButton("Actualiser");
        b.addActionListener(e -> refresh());
        JPanel top = new JPanel(new BorderLayout());
        top.add(kpi, BorderLayout.CENTER); top.add(b, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        JPanel a = new JPanel(new BorderLayout()); a.setBorder(BorderFactory.createTitledBorder("Locations actives"));
        a.add(new JScrollPane(actives)); a.add(msgActives, BorderLayout.SOUTH);
        JPanel r = new JPanel(new BorderLayout()); r.setBorder(BorderFactory.createTitledBorder("Locations en retard"));
        r.add(new JScrollPane(retards)); r.add(msgRetards, BorderLayout.SOUTH);
        add(new JSplitPane(JSplitPane.VERTICAL_SPLIT, a, r), BorderLayout.CENTER);
        refresh();
    }

    void refresh() {
        String base = "SELECT l.id, CONCAT(c.nom,' ',c.prenom) AS client, m.designation AS materiel, l.date_debut, "
                + "l.date_fin_prevue, DATEDIFF(l.date_fin_prevue,l.date_debut)*l.tarif_applique AS cout_prevu";
        String from = " FROM location l JOIN client c ON c.id=l.id_client JOIN materiel m ON m.id=l.id_materiel "
                + "WHERE l.statut='EN_COURS'";
        try {
            DefaultTableModel ma = Db.query(base + from + " ORDER BY l.date_fin_prevue");
            DefaultTableModel mr = Db.query(base + ", DATEDIFF(CURDATE(),l.date_fin_prevue) AS jours_retard" + from
                    + " AND l.date_fin_prevue<CURDATE() ORDER BY l.date_fin_prevue");
            actives.setModel(ma); retards.setModel(mr);
            msgActives.setText(ma.getRowCount() == 0 ? "Aucune location active." : ma.getRowCount() + " location(s) active(s).");
            msgRetards.setText(mr.getRowCount() == 0 ? "Aucune location en retard." : mr.getRowCount() + " location(s) en retard.");
            double total = 0;
            for (int i = 0; i < ma.getRowCount(); i++) total += ((Number) ma.getValueAt(i, 5)).doubleValue();
            kpi.setText("<html><b>Locations actives :</b> " + ma.getRowCount()
                    + " &nbsp;|&nbsp; <b>Coût prévu total :</b> " + String.format("%.2f", total)
                    + " &nbsp;|&nbsp; <b>En retard :</b> " + Rules.nombreRetards() + "</html>");
        } catch (Exception e) { kpi.setText("Erreur : " + e.getMessage()); }
    }
    public static void main(String[] a) throws Exception {
    	javax.swing.SwingUtilities.invokeLater(()->{
    		javax.swing.JFrame f=new javax.swing.JFrame("Test Synthese");
    		f.setDefaultCloseOperation(javax.swing.JFrame.EXIT_ON_CLOSE);
    		f.add(new SynthesePanel());
    		f.setSize(1000 , 550);
    		f.setLocationRelativeTo(null);
    		f.setVisible(true);
    	});
    	}
}

