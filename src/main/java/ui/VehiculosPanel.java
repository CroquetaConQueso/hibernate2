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
        setLayout(new BorderLayout(15, 15));
        setBackground(UiTheme.BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        UiTheme.styleTextField(txtBuscar);
        chkSelectAll.setForeground(UiTheme.ACCENT);

        // Barra superior
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        top.setBackground(UiTheme.BG_DARK);
        JLabel lbl = new JLabel("Matrícula/Modelo:");
        lbl.setForeground(UiTheme.ACCENT);
        top.add(lbl); top.add(txtBuscar); top.add(btnBuscar); top.add(btnRefrescar); top.add(chkSelectAll);

        // Barra de acciones
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        actions.setBackground(UiTheme.BG_DARK);
        actions.add(btnNuevo); actions.add(btnEditar); actions.add(btnEliminar); actions.add(btnVerSel);

        JPanel north = new JPanel(new BorderLayout());
        north.add(top, BorderLayout.NORTH); north.add(actions, BorderLayout.SOUTH);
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

        wireEvents();
        cargarTodos();
    }

    private void wireEvents() {
        btnRefrescar.addActionListener(e -> cargarTodos());
        btnBuscar.addActionListener(e -> cargarLista(dao.buscar(txtBuscar.getText())));
        chkSelectAll.addActionListener(e -> model.setAllSelected(chkSelectAll.isSelected()));
        
        btnNuevo.addActionListener(e -> {
            VehiculoDialog dlg = new VehiculoDialog(SwingUtilities.getWindowAncestor(this), "Alta de Vehículo", null, ModoDialogo.NUEVO);
            dlg.setVisible(true);
            if (dlg.isOk()) { dao.insertar(dlg.getVehiculo()); cargarTodos(); }
        });

        btnEditar.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                Vehiculo sel = model.getAt(row);
                VehiculoDialog dlg = new VehiculoDialog(SwingUtilities.getWindowAncestor(this), "Editar Vehículo", sel, ModoDialogo.EDITAR);
                dlg.setVisible(true);
                if (dlg.isOk()) { dao.actualizar(dlg.getVehiculo()); cargarTodos(); }
            }
        });

        btnEliminar.addActionListener(e -> {
            List<Vehiculo> s = model.getSelectedRows();
            if (s.isEmpty()) return;
            if (JOptionPane.showConfirmDialog(this, "¿Eliminar " + s.size() + " vehículos?", "Baja", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                s.forEach(v -> dao.borrarPorId(v.getId()));
                cargarTodos();
            }
        });

        btnVerSel.addActionListener(e -> {
            List<Vehiculo> s = model.getSelectedRows();
            if (!s.isEmpty()) {
                VehiculosTableModel sm = new VehiculosTableModel();
                sm.setData(s);
                JTable st = new JTable(sm);
                st.getColumnModel().removeColumn(st.getColumnModel().getColumn(0));
                UiTheme.forceTableHeaderStyle(st);
                UiTheme.centerTableCells(st);
                JOptionPane.showMessageDialog(this, new JScrollPane(st), "Resumen", JOptionPane.PLAIN_MESSAGE);
            }
        });
    }

    private void cargarTodos() { cargarLista(dao.listarTodos()); }
    private void cargarLista(List<Vehiculo> l) { 
        model.setData(l); 
        chkSelectAll.setSelected(false);
        UiTheme.centerTableCells(table);
        table.getColumnModel().getColumn(0).setCellRenderer(table.getDefaultRenderer(Boolean.class));
    }

    private static class VehiculosTableModel extends AbstractTableModel {
        private final String[] cols = {"Sel", "ID", "Matrícula", "Modelo", "Dueño"};
        private final List<Row> rows = new ArrayList<>();
        private static class Row { boolean s; Vehiculo v; Row(Vehiculo v) { this.v = v; } }
        public void setData(List<Vehiculo> data) {
            rows.clear();
            if (data != null) for (Vehiculo v : data) rows.add(new Row(v));
            fireTableDataChanged();
        }
        public Vehiculo getAt(int r) { return rows.get(r).v; }
        public List<Vehiculo> getSelectedRows() {
            List<Vehiculo> out = new ArrayList<>();
            for (Row r : rows) if (r.s) out.add(r.v);
            return out;
        }
        public void setAllSelected(boolean s) { for (Row r : rows) r.s = s; fireTableDataChanged(); }
        @Override public int getRowCount() { return rows.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int c) { return cols[c]; }
        @Override public Class<?> getColumnClass(int c) { return c == 0 ? Boolean.class : String.class; }
        @Override public boolean isCellEditable(int r, int c) { return c == 0; }
        @Override public Object getValueAt(int r, int c) {
            Vehiculo obj = rows.get(r).v;
            switch (c) {
                case 0: return rows.get(r).s;
                case 1: return obj.getId();
                case 2: return obj.getMatricula();
                case 3: return obj.getMarcaModelo();
                case 4: return obj.getCliente() != null ? obj.getCliente().getNombre() : "S/A";
                default: return null;
            }
        }
        @Override public void setValueAt(Object v, int r, int c) { if (c == 0) { rows.get(r).s = (Boolean) v; fireTableCellUpdated(r, c); } }
    }
}