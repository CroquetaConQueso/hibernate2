package ui;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    public MainFrame() {
        setTitle("NOVAGEST TALLER - Carbon High-Contrast Edition");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 850);
        setLocationRelativeTo(null);
        getContentPane().setBackground(UiTheme.BG_DARK);

        // Header
        JLabel title = new JLabel("SISTEMA DE GESTIÓN INTEGRAL", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(UiTheme.ACCENT);
        title.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        add(title, BorderLayout.NORTH);

        // Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabs.addTab("  CLIENTES  ", new ClientesPanel());
        tabs.addTab("  VEHÍCULOS  ", new VehiculosPanel());
        tabs.addTab("  ÓRDENES  ", new OrdenesPanel());
        add(tabs, BorderLayout.CENTER);

        // Footer
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 10));
        footer.setBackground(UiTheme.BG_DARK);
        JLabel lbl = new JLabel("Conexión Establecida: Hibernate + MySQL");
        lbl.setForeground(UiTheme.NEUTRAL);
        footer.add(lbl);
        add(footer, BorderLayout.SOUTH);
    }
}