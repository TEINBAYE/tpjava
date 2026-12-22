package app;

import javax.swing.*;
import javax.swing.table.TableModel;

class MaterielPanel extends CrudPanel {
    private final JTextField designation = new JTextField(), categorie = new JTextField(), tarif = new JTextField();

    MaterielPanel() {
        form.add(new JLabel("Désignation *")); form.add(designation);
        form.add(new JLabel("Catégorie")); form.add(categorie);
        form.add(new JLabel("Tarif / jour * (> 0)")); form.add(tarif);
        refresh();
    }

    TableModel data() throws Exception {
        return Db.query("SELECT id, designation, categorie, tarif_jour FROM materiel ORDER BY designation");
    }

    private void check() throws Exception {
        if (designation.getText().isBlank()) throw new Exception("La désignation est obligatoire.");
    }

    void add() throws Exception {
        check();
        Db.exec("INSERT INTO materiel(designation,categorie,tarif_jour) VALUES(?,?,?)",
                designation.getText().trim(), categorie.getText().trim(), Rules.tarif(tarif.getText()));
    }

    void update() throws Exception {
        int id = selectedId(); check();
        Db.exec("UPDATE materiel SET designation=?,categorie=?,tarif_jour=? WHERE id=?",
                designation.getText().trim(), categorie.getText().trim(), Rules.tarif(tarif.getText()), id);
    }

    void delete() throws Exception { Db.exec("DELETE FROM materiel WHERE id=?", selectedId()); }

    void clearForm() { designation.setText(""); categorie.setText(""); tarif.setText(""); }

    void fillForm(int r) {
        TableModel m = table.getModel();
        designation.setText(String.valueOf(m.getValueAt(r, 1)));
        categorie.setText(m.getValueAt(r, 2) == null ? "" : m.getValueAt(r, 2).toString());
        tarif.setText(String.valueOf(m.getValueAt(r, 3)));
    }
    public static void main(String[] a) throws Exception {
    	javax.swing.SwingUtilities.invokeLater(()->{
    		javax.swing.JFrame f=new javax.swing.JFrame("Test client");
    		f.setDefaultCloseOperation(javax.swing.JFrame.EXIT_ON_CLOSE);
    		f.add(new MaterielPanel());
    		f.setSize(800 , 500);
    		f.setLocationRelativeTo(null);
    		f.setVisible(true);
    	});
    	}
}

