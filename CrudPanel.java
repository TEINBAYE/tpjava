package app;

import java.awt.*;
import java.time.LocalDate;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;

	/** Onglet type : formulaire + barre CRUD + tableau avec recherche + message de statut. */
	abstract class CrudPanel extends JPanel {
	    interface Act { void go() throws Exception; }

	    protected final JTable table = new JTable();
	    protected final JLabel status = new JLabel(" ");
	    protected final JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
	    protected final JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
	    private final JTextField search = new JTextField(18);
	    private TableRowSorter<TableModel> sorter;

	    CrudPanel() {
	        setLayout(new BorderLayout(8, 8));
	        setBorder(new EmptyBorder(10, 10, 10, 10));
	        JButton add = new JButton("Ajouter"), upd = new JButton("Modifier"),
	                del = new JButton("Supprimer"), clr = new JButton("Vider");
	        add.addActionListener(e -> run(this::add, "Ajout effectué."));
	        upd.addActionListener(e -> run(this::update, "Modification effectuée."));
	        del.addActionListener(e -> {
	            if (JOptionPane.showConfirmDialog(this, "Confirmer la suppression ?", "Suppression",
	                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) run(this::delete, "Suppression effectuée.");
	        });
	        clr.addActionListener(e -> { clearForm(); table.clearSelection(); info("Formulaire vidé."); });
	        buttons.add(add); buttons.add(upd); buttons.add(del); buttons.add(clr);

	        JPanel top = new JPanel(new BorderLayout(4, 4));
	        top.add(form, BorderLayout.CENTER);
	        top.add(buttons, BorderLayout.SOUTH);
	        add(top, BorderLayout.NORTH);

	        JPanel mid = new JPanel(new BorderLayout(4, 4));
	        JPanel s = new JPanel(new FlowLayout(FlowLayout.LEFT));
	        s.add(new JLabel("Recherche :")); s.add(search);
	        mid.add(s, BorderLayout.NORTH);
	        mid.add(new JScrollPane(table), BorderLayout.CENTER);
	        add(mid, BorderLayout.CENTER);
	        add(status, BorderLayout.SOUTH);

	        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
	        table.getSelectionModel().addListSelectionListener(e -> {
	            int r = table.getSelectedRow();
	            if (!e.getValueIsAdjusting() && r >= 0) fillForm(table.convertRowIndexToModel(r));
	        });
	        search.getDocument().addDocumentListener(new DocumentListener() {
	            public void insertUpdate(DocumentEvent e) { filter(); }
	            public void removeUpdate(DocumentEvent e) { filter(); }
	            public void changedUpdate(DocumentEvent e) { filter(); }
	        });
	    }

	    abstract TableModel data() throws Exception;
	    abstract void add() throws Exception;
	    abstract void update() throws Exception;
	    abstract void delete() throws Exception;
	    abstract void clearForm();
	    abstract void fillForm(int modelRow);
	    void afterLoad() {}
	    void reloadLists() throws Exception {}

	    int selectedId() {
	        int r = table.getSelectedRow();
	        if (r < 0) throw new IllegalStateException("Sélectionnez d'abord une ligne dans le tableau.");
	        return ((Number) table.getModel().getValueAt(table.convertRowIndexToModel(r), 0)).intValue();
	    }

	    private void filter() {
	        if (sorter == null) return;
	        String t = search.getText().trim();
	        sorter.setRowFilter(t.isEmpty() ? null : RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(t)));
	        if (table.getRowCount() == 0) info("Aucun résultat.");
	    }

	    void refresh() {
	        try {
	            reloadLists();
	            TableModel m = data();
	            table.setModel(m);
	            sorter = new TableRowSorter<>(m);
	            table.setRowSorter(sorter);
	            afterLoad();
	            filter();
	            if (m.getRowCount() == 0) info("Aucune donnée disponible.");
	        } catch (Exception e) { error(e); }
	    }

	    void run(Act a, String ok) {
	        try { a.go(); refresh(); clearForm(); info(ok); }
	        catch (Exception e) { error(e); }
	    }

	    void info(String m) { status.setForeground(new Color(0, 110, 50)); status.setText(m); }
	    void error(Exception e) {
	        String m = e.getMessage();
	        if (e instanceof java.sql.SQLIntegrityConstraintViolationException)
	            m = "Opération refusée : donnée liée ou contrainte non respectée.";
	        status.setForeground(Color.RED);
	        status.setText("Erreur : " + m);
	    }
	    public static void main(String[] a) throws Exception {
	    	javax.swing.SwingUtilities.invokeLater(()->{
	    		javax.swing.JFrame f=new javax.swing.JFrame("Test client");
	    		f.setDefaultCloseOperation(javax.swing.JFrame.EXIT_ON_CLOSE);
	    		f.add(new ClientPanel());
	    		f.setSize(800 , 500);
	    		f.setLocationRelativeTo(null);
	    		f.setVisible(true);
	    	});
	    	}
	}

