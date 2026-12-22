package app;


import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("Gestion des locations de matériel");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            ClientPanel clients = new ClientPanel();
            MaterielPanel materiels = new MaterielPanel();
            LocationPanel locations = new LocationPanel();
            SynthesePanel synthese = new SynthesePanel();
            JTabbedPane tabs = new JTabbedPane();
            tabs.addTab("Matériel", materiels);
            tabs.addTab("Clients", clients);
            tabs.addTab("Locations", locations);
            tabs.addTab("Synthèse", synthese);
            tabs.addChangeListener(e -> {
                java.awt.Component c = tabs.getSelectedComponent();
                if (c == locations) locations.refresh();      
                if (c == synthese) synthese.refresh();
            });
            f.add(tabs);
            f.setSize(950, 600);
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }
}

