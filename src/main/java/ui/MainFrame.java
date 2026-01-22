package ui;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    public MainFrame() {
        setTitle("NovaGest Taller - Gestión de Reparaciones");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 750);
        setLocationRelativeTo(null);
        
        // Estilo oscuro corporativo
        getContentPane().setBackground(UiTheme.PANEL);
        setLayout(new BorderLayout());

        // Header Corporativo
        JPanel header = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 20));
        header.setBackground(UiTheme.PANEL);
        JLabel title = new JLabel("NOVAGEST SOLUCIONES: TALLER MECÁNICO");
        UiTheme.styleTitle(title);
        header.add(title);
        add(header, BorderLayout.NORTH);

        // Sistema de Pestañas
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Clientes", new ClientesPanel());
        tabs.addTab("Vehículos", new VehiculosPanel());
        // El panel de órdenes se añadiría aquí siguiendo la misma lógica
        
        add(tabs, BorderLayout.CENTER);

        // Footer Informativo
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 10));
        footer.setBackground(UiTheme.PANEL);
        footer.add(new JLabel("Conexión: Hibernate/MySQL (Activa)"));
        add(footer, BorderLayout.SOUTH);
    }
}