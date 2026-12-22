package app;

import java.sql.*;
import java.util.*;
import javax.swing.table.DefaultTableModel;

	/** Accès JDBC : connexion + petites méthodes utilitaires. */
	public class Db {
	    static final String URL = "jdbc:mysql://localhost:3306/location_materiel?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
	    static final String USER = "root";
	    static final String PASS = "";

	    /** Élément de liste déroulante : identifiant + libellé. */
	    record Item(int id, String label) { public String toString() { return label; } }

	    static Connection get() throws SQLException { return DriverManager.getConnection(URL, USER, PASS); }

	    private static void bind(PreparedStatement ps, Object[] p) throws SQLException {
	        for (int i = 0; i < p.length; i++) ps.setObject(i + 1, p[i]);
	    }

	    static DefaultTableModel query(String sql, Object... p) throws SQLException {
	        try (Connection c = get(); PreparedStatement ps = c.prepareStatement(sql)) {
	            bind(ps, p);
	            try (ResultSet rs = ps.executeQuery()) {
	                ResultSetMetaData md = rs.getMetaData();
	                int n = md.getColumnCount();
	                Vector<String> cols = new Vector<>();
	                for (int i = 1; i <= n; i++) cols.add(md.getColumnLabel(i));
	                Vector<Vector<Object>> rows = new Vector<>();
	                while (rs.next()) {
	                    Vector<Object> r = new Vector<>();
	                    for (int i = 1; i <= n; i++) r.add(rs.getObject(i));
	                    rows.add(r);
	                }
	                return new DefaultTableModel(rows, cols) {
	                    public boolean isCellEditable(int r, int c) { return false; }
	                };
	            }
	        }
	    }

	    static int exec(String sql, Object... p) throws SQLException {
	        try (Connection c = get(); PreparedStatement ps = c.prepareStatement(sql)) {
	            bind(ps, p);
	            return ps.executeUpdate();
	        }
	    }

	    static long scalar(String sql, Object... p) throws SQLException {
	        try (Connection c = get(); PreparedStatement ps = c.prepareStatement(sql)) {
	            bind(ps, p);
	            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getLong(1) : 0; }
	        }
	    }

	    /** Requête (id, libellé) pour alimenter une liste déroulante. */
	    static List<Item> items(String sql) throws SQLException {
	        List<Item> l = new ArrayList<>();
	        try (Connection c = get(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
	            while (rs.next()) l.add(new Item(rs.getInt(1), rs.getString(2)));
	        }
	        return l;
	    }
	    public static void main(String[] a) throws Exception {
	    	System.out.println(scalar("SELECT COUNT(*) FROM materiel"));	  
	    	}
	}



