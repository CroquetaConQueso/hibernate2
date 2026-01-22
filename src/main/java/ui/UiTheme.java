package ui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.ColorUIResource;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

public final class UiTheme {

    private UiTheme() {}

    // Paleta de colores NovaGest (Contraste Asegurado)
    public static final Color PANEL  = new Color(0x0B1220); // Fondo profundo
    public static final Color CARD   = new Color(0x0F172A); // Fondo de tablas/inputs
    public static final Color BORDER = new Color(0x334155); // Bordes acero
    public static final Color TEXT   = new Color(0xF8FAFC); // Blanco off-white
    public static final Color MUTED  = new Color(0x94A3B8); // Texto secundario
    
    // Colores de Acción
    public static final Color PRIMARY = new Color(0x2563EB); // Azul corporativo
    public static final Color DANGER  = new Color(0xDC2626); // Rojo alerta
    public static final Color SUCCESS = new Color(0x16A34A); // Verde éxito
    public static final Color NEUTRAL = new Color(0x1E293B); // Gris oscuro

    public static final Font FONT_BASE  = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD  = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 20);

    /**
     * Configura el LookAndFeel y las propiedades globales de la UI.
     */
    public static void install() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        UIManager.put("Panel.background", PANEL);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("Label.font", FONT_BASE);
        UIManager.put("CheckBox.background", PANEL);
        UIManager.put("CheckBox.foreground", TEXT);
        
        // Estilo de Tablas
        UIManager.put("Table.background", CARD);
        UIManager.put("Table.foreground", TEXT);
        UIManager.put("Table.gridColor", BORDER);
        UIManager.put("Table.selectionBackground", PRIMARY);
        UIManager.put("Table.selectionForeground", Color.WHITE);
        
        // Estilo de JTabbedPane
        UIManager.put("TabbedPane.background", NEUTRAL);
        UIManager.put("TabbedPane.foreground", TEXT);
        UIManager.put("TabbedPane.selected", PRIMARY);
    }

    // --- MÉTODOS DE ESTILIZACIÓN ESPECÍFICA ---

    public static void styleTextField(JTextField field) {
        field.setBackground(CARD);
        field.setForeground(TEXT);
        field.setCaretColor(TEXT);
        field.setFont(FONT_BASE);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
    }

    public static void styleTitle(JLabel label) {
        label.setFont(FONT_TITLE);
        label.setForeground(TEXT);
    }

    /**
     * Centra el contenido de las celdas de una tabla.
     * Ignora las columnas que contienen Checkboxes (Boolean).
     */
    public static void centerTableCells(JTable table) {
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            if (table.getColumnClass(i) != Boolean.class) {
                table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
            }
        }
    }

    /**
     * Aplica el estilo oscuro y centrado a la cabecera de la tabla.
     */
    public static void forceTableHeaderStyle(JTable table) {
        JTableHeader header = table.getTableHeader();
        header.setBackground(NEUTRAL);
        header.setForeground(TEXT);
        header.setFont(FONT_BOLD);
        header.setBorder(BorderFactory.createLineBorder(BORDER));
        ((DefaultTableCellRenderer)header.getDefaultRenderer()).setHorizontalAlignment(JLabel.CENTER);
    }

    // --- GENERADORES DE BOTONES (Retornan Component para casting) ---

    public static Component primary(String text) { return createBtn(text, PRIMARY, Color.WHITE); }
    public static Component danger(String text) { return createBtn(text, DANGER, Color.WHITE); }
    public static Component neutral(String text) { return createBtn(text, BORDER, TEXT); }

    private static JButton createBtn(String text, Color bg, Color fg) {
        JButton b = new JButton(text);
        b.setFocusPainted(false);
        b.setBorderPainted(true);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setFont(FONT_BOLD);
        b.setBackground(bg);
        b.setForeground(fg);
        b.setOpaque(true);
        b.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(bg.darker(), 1),
            BorderFactory.createEmptyBorder(8, 15, 8, 15)
        ));
        return b;
    }
}