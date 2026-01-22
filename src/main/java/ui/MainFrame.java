package ui;

import javax.swing.*;
import java.awt.*;

/**
 * Ventana Principal de la aplicación NovaGest Taller.
 * Configurada con el tema Carbon Dark para garantizar máxima legibilidad y contraste.
 */
public class MainFrame extends JFrame {

    public MainFrame() {
        // Configuración básica de la ventana
        setTitle("NOVAGEST TALLER - Gestión de Reparaciones (Hibernate)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 850);
        setLocationRelativeTo(null);
        
        // Fondo del contenedor principal (Carbon Dark)
        getContentPane().setBackground(UiTheme.BG_DARK);
        setLayout(new BorderLayout());

        // --- CABECERA (HEADER) ---
        JPanel header = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 30));
        header.setBackground(UiTheme.BG_DARK);
        
        JLabel title = new JLabel("SISTEMA DE GESTIÓN: TALLER MECÁNICO");
        // Fuente en negrita y color Cian (ACCENT) para un contraste nítido sobre el fondo oscuro
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(UiTheme.ACCENT); 
        
        header.add(title);
        add(header, BorderLayout.NORTH);

        // --- SISTEMA DE PESTAÑAS (TABS) ---
        // El JTabbedPane utiliza el estilo Carbon definido en UiTheme.install()
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 15));
        
        // Añadimos los tres paneles de gestión completos
        tabs.addTab(" Gestión de Clientes ", new ClientesPanel());
        tabs.addTab(" Flota de Vehículos ", new VehiculosPanel());
        tabs.addTab(" Órdenes de Trabajo ", new OrdenesPanel());
        
        add(tabs, BorderLayout.CENTER);

        // --- PIE DE PÁGINA (FOOTER) ---
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(UiTheme.BG_DARK);
        footer.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));
        
        // Información de conexión con color de acento
        JLabel lblInfo = new JLabel("Estado de Conexión: Hibernate/MySQL (Activa)");
        lblInfo.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblInfo.setForeground(UiTheme.ACCENT);
        
        // Indicador de modo visual
        JLabel lblMode = new JLabel("NovaGest Taller - Carbon Dark Mode (Alto Contraste)");
        lblMode.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblMode.setForeground(UiTheme.TEXT_MAIN);
        
        footer.add(lblInfo, BorderLayout.WEST);
        footer.add(lblMode, BorderLayout.EAST);
        
        add(footer, BorderLayout.SOUTH);
    }
}