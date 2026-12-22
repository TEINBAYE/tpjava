package app;

	import java.time.LocalDate;
	import javax.swing.*;
	import javax.swing.table.TableModel;

	/** Réservations et restitutions. Colonnes modèle : 0 id, 1 id_client, 2 id_materiel, 3.. affichage. */
	class LocationPanel extends CrudPanel {
	    private final JComboBox<Db.Item> client = new JComboBox<>(), materiel = new JComboBox<>();
	    private final JTextField debut = new JTextField(LocalDate.now().toString()),
	            fin = new JTextField(), retour = new JTextField(LocalDate.now().toString());

	    LocationPanel() {
	        form.add(new JLabel("Client *")); form.add(client);
	        form.add(new JLabel("Matériel *")); form.add(materiel);
	        form.add(new JLabel("Début * (AAAA-MM-JJ)")); form.add(debut);
	        form.add(new JLabel("Fin prévue * (AAAA-MM-JJ)")); form.add(fin);
	        form.add(new JLabel("Date de retour (restitution)")); form.add(retour);
	        // Libellés adaptés au métier
	        ((JButton) buttons.getComponent(0)).setText("Réserver");
	        JButton rest = new JButton("Enregistrer restitution");
	        rest.addActionListener(e -> run(() -> Rules.restituer(selectedId(), Rules.date(retour.getText(), "Date de retour")),
	                "Restitution enregistrée."));
	        buttons.add(rest);
	        refresh();
	    }

	    void reloadLists() throws Exception {
	        Object c = client.getSelectedItem(), m = materiel.getSelectedItem();
	        client.removeAllItems(); materiel.removeAllItems();
	        for (Db.Item i : Db.items("SELECT id, CONCAT(nom,' ',prenom) FROM client ORDER BY nom")) client.addItem(i);
	        for (Db.Item i : Db.items("SELECT id, CONCAT(designation,' (',tarif_jour,'/j)') FROM materiel ORDER BY designation")) materiel.addItem(i);
	        if (c != null) client.setSelectedItem(c);
	        if (m != null) materiel.setSelectedItem(m);
	    }

	    TableModel data() throws Exception {
	        return Db.query("SELECT l.id, l.id_client, l.id_materiel, CONCAT(c.nom,' ',c.prenom) AS client, "
	                + "m.designation AS materiel, l.date_debut, l.date_fin_prevue, l.date_retour, l.tarif_applique, l.statut, "
	                + "DATEDIFF(l.date_fin_prevue,l.date_debut)*l.tarif_applique AS cout_prevu "
	                + "FROM location l JOIN client c ON c.id=l.id_client JOIN materiel m ON m.id=l.id_materiel ORDER BY l.id DESC");
	    }

	    void afterLoad() { // masque id_client et id_materiel (restent dans le modèle)
	        table.removeColumn(table.getColumnModel().getColumn(1));
	        table.removeColumn(table.getColumnModel().getColumn(1));
	    }

	    private Db.Item sel(JComboBox<Db.Item> c, String nom) throws Exception {
	        Db.Item i = (Db.Item) c.getSelectedItem();
	        if (i == null) throw new Exception("Choisissez un " + nom + " (créez-en un dans son onglet si la liste est vide).");
	        return i;
	    }

	    void add() throws Exception {
	        Rules.reserver(sel(client, "client").id(), sel(materiel, "matériel").id(),
	                Rules.date(debut.getText(), "Date de début"), Rules.date(fin.getText(), "Date de fin prévue"));
	    }

	    void update() throws Exception {
	        int id = selectedId();
	        Rules.modifier(id, sel(client, "client").id(), sel(materiel, "matériel").id(),
	                Rules.date(debut.getText(), "Date de début"), Rules.date(fin.getText(), "Date de fin prévue"));
	    }

	    void delete() throws Exception { Db.exec("DELETE FROM location WHERE id=?", selectedId()); }

	    void clearForm() { debut.setText(LocalDate.now().toString()); fin.setText(""); retour.setText(LocalDate.now().toString()); }

	    void fillForm(int r) {
	        TableModel m = table.getModel();
	        select(client, ((Number) m.getValueAt(r, 1)).intValue());
	        select(materiel, ((Number) m.getValueAt(r, 2)).intValue());
	        debut.setText(String.valueOf(m.getValueAt(r, 5)));
	        fin.setText(String.valueOf(m.getValueAt(r, 6)));
	    }

	    private void select(JComboBox<Db.Item> c, int id) {
	        for (int i = 0; i < c.getItemCount(); i++) if (c.getItemAt(i).id() == id) { c.setSelectedIndex(i); return; }
	    }
	    public static void main(String[] a) throws Exception {
	    	javax.swing.SwingUtilities.invokeLater(()->{
	    		javax.swing.JFrame f=new javax.swing.JFrame("Test Location");
	    		f.setDefaultCloseOperation(javax.swing.JFrame.EXIT_ON_CLOSE);
	    		f.add(new LocationPanel());
	    		f.setSize(1000 , 550);
	    		f.setLocationRelativeTo(null);
	    		f.setVisible(true);
	    	});
	    	}
	}


	
