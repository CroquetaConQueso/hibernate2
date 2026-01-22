package ui;

import model.Vehiculo;
import persistence.VehiculoDAO;
import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class VehiculosPanel extends JPanel {
    private final VehiculoDAO dao = new VehiculoDAO();
    private final JTextField txtBuscar = new JTextField(20);
    private final JButton btnBuscar = (JButton) UiTheme.neutral("Buscar");
    private final JButton btnRefrescar = (JButton) UiTheme.neutral("Refrescar");
    
    private final JButton btnNuevo = (JButton) UiTheme.primary("Nuevo");
    private final JButton btnEditar = (JButton) UiTheme.neutral("Editar");
    private final JButton btnEliminar = (JButton) UiTheme.danger("Eliminar");
    private final JButton btnVerSel = (JButton) UiTheme.neutral("Ver seleccionados");

    private final JTable table;
    private final VehiculosTableModel model = new VehiculosTableModel();
    private final JCheckBox chkSelectAll = new JCheckBox("Seleccionar todo");

    public VehiculosPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UiTheme.PANEL);
        UiTheme.styleTextField(txtBuscar);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        top.setBackground(UiTheme.PANEL);
        top.add(new JLabel("Matrícula/Modelo:"));
        top.add(txtBuscar); top.add(btnBuscar); top.add(btnRefrescar); top.add(chkSelectAll);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        actions.setBackground(UiTheme.PANEL);
        actions.add(btnNuevo); actions.add(btnEditar); actions.add(btnEliminar); actions.add(btnVerSel);

        JPanel north = new JPanel(new BorderLayout());
        north.add(top, BorderLayout.NORTH); north.add(actions, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        table = new JTable(model);
        table.setRowHeight(28);
        UiTheme.forceTableHeaderStyle(table);
        UiTheme.centerTableCells(table);
        table.getColumnModel().getColumn(0).setCellRenderer(table.getDefaultRenderer(Boolean.class));

        add(new JScrollPane(table), BorderLayout.CENTER);
        wireEvents();
        cargarTodos();
    }

    private void wireEvents() {
        btnRefrescar.addActionListener(e -> cargarTodos());
        btnBuscar.addActionListener(e -> cargarLista(dao.buscar(txtBuscar.getText())));
        chkSelectAll.addActionListener(e -> model.setAllSelected(chkSelectAll.isSelected()));
        
        btnVerSel.addActionListener(e -> {
            List<Vehiculo> s = model.getSelectedRows();
            if (!s.isEmpty()) mostrarResumen(s);
        });
    }

    private void mostrarResumen(List<Vehiculo> lista) {
        VehiculosTableModel sm = new VehiculosTableModel();
        sm.setData(lista);
        JTable st = new JTable(sm);
        st.getColumnModel().removeColumn(st.getColumnModel().getColumn(0));
        UiTheme.forceTableHeaderStyle(st);
        UiTheme.centerTableCells(st);
        JOptionPane.showMessageDialog(this, new JScrollPane(st), "Resumen Selección", JOptionPane.PLAIN_MESSAGE);
    }

    private void cargarTodos() { cargarLista(dao.listarTodos()); }
    private void cargarLista(List<Vehiculo> l) { 
        model.setData(l); 
        chkSelectAll.setSelected(false);
        UiTheme.centerTableCells(table);
        table.getColumnModel().getColumn(0).setCellRenderer(table.getDefaultRenderer(Boolean.class));
    }

    private static class VehiculosTableModel extends AbstractTableModel {
        private final String[] cols = {"Sel", "ID", "Matrícula", "Marca/Modelo", "Dueño"};
        private final List<Row> rows = new ArrayList<>();
        private static class Row { boolean selected; Vehiculo v; Row(Vehiculo v) { this.v = v; } }
        public void setData(List<Vehiculo> data) {
            rows.clear();
            if (data != null) for (Vehiculo v : data) rows.add(new Row(v));
            fireTableDataChanged();
        }
        public List<Vehiculo> getSelectedRows() {
            List<Vehiculo> out = new ArrayList<>();
            for (Row r : rows) if (r.selected) out.add(r.v);
            return out;
        }
        public void setAllSelected(boolean s) { for (Row r : rows) r.selected = s; fireTableDataChanged(); }
        @Override public int getRowCount() { return rows.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int c) { return cols[c]; }
        @Override public Class<?> getColumnClass(int c) { return c == 0 ? Boolean.class : (c == 1 ? Integer.class : String.class); }
        @Override public boolean isCellEditable(int r, int c) { return c == 0; }
        @Override public Object getValueAt(int r, int c) {
            Vehiculo obj = rows.get(r).v;
            switch (c) {
                case 0: return rows.get(r).selected;
                case 1: return obj.getId();
                case 2: return obj.getMatricula();
                case 3: return obj.getMarcaModelo();
                case 4: return obj.getCliente().getNombre();
                default: return null;
            }
        }
        @Override public void setValueAt(Object v, int r, int c) { if (c == 0) { rows.get(r).selected = (Boolean) v; fireTableCellUpdated(r, c); } }
    }
}