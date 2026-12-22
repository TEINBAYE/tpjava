package app;

	import javax.swing.*;
	import javax.swing.table.TableModel;

	class ClientPanel extends CrudPanel {
	    private final JTextField nom = new JTextField(), prenom = new JTextField(),
	            tel = new JTextField(), email = new JTextField();

	    ClientPanel() {
	        form.add(new JLabel("Nom *")); form.add(nom);
	        form.add(new JLabel("Prénom *")); form.add(prenom);
	        form.add(new JLabel("Téléphone")); form.add(tel);
	        form.add(new JLabel("Email")); form.add(email);
	        refresh();
	    }

	    TableModel data() throws Exception {
	        return Db.query("SELECT id, nom, prenom, telephone, email FROM client ORDER BY nom");
	    }

	    private void check() throws Exception {
	        if (nom.getText().isBlank() || prenom.getText().isBlank())
	            throw new Exception("Nom et prénom obligatoires.");
	        String m = email.getText().trim();
	        if (!m.isEmpty() && !m.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) throw new Exception("Email invalide.");
	    }

	    void add() throws Exception {
	        check();
	        Db.exec("INSERT INTO client(nom,prenom,telephone,email) VALUES(?,?,?,?)",
	                nom.getText().trim(), prenom.getText().trim(), tel.getText().trim(), email.getText().trim());
	    }

	    void update() throws Exception {
	        int id = selectedId(); check();
	        Db.exec("UPDATE client SET nom=?,prenom=?,telephone=?,email=? WHERE id=?",
	                nom.getText().trim(), prenom.getText().trim(), tel.getText().trim(), email.getText().trim(), id);
	    }

	    void delete() throws Exception { Db.exec("DELETE FROM client WHERE id=?", selectedId()); }

	    void clearForm() { nom.setText(""); prenom.setText(""); tel.setText(""); email.setText(""); }

	    void fillForm(int r) {
	        TableModel m = table.getModel();
	        nom.setText(String.valueOf(m.getValueAt(r, 1)));
	        prenom.setText(String.valueOf(m.getValueAt(r, 2)));
	        tel.setText(m.getValueAt(r, 3) == null ? "" : m.getValueAt(r, 3).toString());
	        email.setText(m.getValueAt(r, 4) == null ? "" : m.getValueAt(r, 4).toString());
	    }
	}

