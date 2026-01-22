package ui;

import model.OrdenReparacion;
import persistence.OrdenReparacionDAO;
import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class OrdenesPanel extends JPanel {
    private final OrdenReparacionDAO dao = new OrdenReparacionDAO();
    private final JTable table;
    private final OrdenesTableModel model = new OrdenesTableModel();
    private final JTextField txtBusq = new JTextField(20);

    public OrdenesPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(UiTheme.BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        UiTheme.styleTextField(txtBusq);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        top.setBackground(UiTheme.BG_DARK);
        JLabel lbl = new JLabel("Filtrar órdenes:");
        lbl.setForeground(UiTheme.ACCENT);
        top.add(lbl); top.add(txtBusq);
        top.add(UiTheme.neutral("Buscar"));

        JPanel acts = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        acts.setBackground(UiTheme.BG_DARK);
        JButton btnN = (JButton) UiTheme.primary("Nueva Orden");
        JButton btnE = (JButton) UiTheme.danger("Eliminar");
        JButton btnV = (JButton) UiTheme.neutral("Resumen");
        acts.add(btnN); acts.add(btnE); acts.add(btnV);

        JPanel north = new JPanel(new BorderLayout());
        north.add(top, BorderLayout.NORTH);
        north.add(acts, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        table = new JTable(model);
        table.setRowHeight(30);
        UiTheme.forceTableHeaderStyle(table);
        UiTheme.centerTableCells(table);
        table.getColumnModel().getColumn(0).setCellRenderer(table.getDefaultRenderer(Boolean.class));

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(UiTheme.SURFACE);
        scroll.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER));
        add(scroll, BorderLayout.CENTER);

        btnN.addActionListener(e -> {
            OrdenReparacionDialog d = new OrdenReparacionDialog(SwingUtilities.getWindowAncestor(this), "Apertura de Orden", null, ModoDialogo.NUEVO);
            d.setVisible(true);
            if (d.isOk()) { dao.insertar(d.getOrden()); cargar(); }
        });

        cargar();
    }

    private void cargar() { 
        model.setData(dao.listarTodos()); 
        UiTheme.centerTableCells(table);
        table.getColumnModel().getColumn(0).setCellRenderer(table.getDefaultRenderer(Boolean.class));
    }

    private static class OrdenesTableModel extends AbstractTableModel {
        private final String[] cols = {"Sel", "ID", "Descripción", "Estado", "Matrícula Vehículo"};
        private final List<Row> rows = new ArrayList<>();
        private static class Row { boolean sel; OrdenReparacion o; Row(OrdenReparacion o) { this.o = o; } }

        public void setData(List<OrdenReparacion> data) {
            rows.clear();
            if (data != null) for (OrdenReparacion o : data) rows.add(new Row(o));
            fireTableDataChanged();
        }

        @Override public int getRowCount() { return rows.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int c) { return cols[c]; }
        @Override public Class<?> getColumnClass(int c) { return c == 0 ? Boolean.class : String.class; }
        @Override public boolean isCellEditable(int r, int c) { return c == 0; }
        
        @Override public Object getValueAt(int r, int c) {
            OrdenReparacion obj = rows.get(r).o;
            switch (c) {
                case 0: return rows.get(r).sel;
                case 1: return obj.getId();
                case 2: return obj.getDescripcion();
                case 3: return obj.getEstado();
                case 4: return obj.getVehiculo() != null ? obj.getVehiculo().getMatricula() : "N/A";
                default: return null;
            }
        }
        @Override public void setValueAt(Object v, int r, int c) { if (c == 0) { rows.get(r).sel = (Boolean) v; fireTableCellUpdated(r, c); } }
    }
}