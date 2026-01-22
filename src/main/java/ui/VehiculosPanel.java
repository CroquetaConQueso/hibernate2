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
    private final JCheckBox chkSelectAll = new JCheckBox("Seleccionar todo");

    private final JTable table;
    private final VehiculosTableModel model = new VehiculosTableModel();

    public VehiculosPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(UiTheme.BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // --- Panel de Filtros ---
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        top.setBackground(UiTheme.BG_DARK);
        top.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(UiTheme.ACCENT), "Filtros de Búsqueda", 0, 0, null, UiTheme.ACCENT));
        
        JLabel lbl = new JLabel("Matrícula/Modelo:");
        UiTheme.styleTextField(txtBuscar);
        
        JButton btnBuscar = UiTheme.neutral("Buscar");
        JButton btnRefrescar = UiTheme.neutral("Refrescar");

        top.add(lbl); top.add(txtBuscar); top.add(btnBuscar); top.add(btnRefrescar); top.add(chkSelectAll);

        // --- Panel de Acciones ---
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        actions.setBackground(UiTheme.BG_DARK);
        
        JButton btnNuevo = UiTheme.primary("Nuevo Vehículo");
        JButton btnEditar = UiTheme.neutral("Editar Selección");
        JButton btnEliminar = UiTheme.danger("Eliminar Marcados");
        JButton btnInspeccionar = UiTheme.primary("Inspeccionar"); // Botón de Ver

        actions.add(btnNuevo); actions.add(btnEditar); actions.add(btnEliminar); actions.add(btnInspeccionar);

        // Contenedor Norte
        JPanel north = new JPanel(new BorderLayout());
        north.setBackground(UiTheme.BG_DARK);
        north.add(top, BorderLayout.NORTH);
        north.add(actions, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        // --- Tabla ---
        table = new JTable(model);
        table.setRowHeight(30);
        UiTheme.forceTableHeaderStyle(table);
        UiTheme.centerTableCells(table);
        table.getColumnModel().getColumn(0).setCellRenderer(table.getDefaultRenderer(Boolean.class));

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(UiTheme.SURFACE);
        scroll.setBorder(BorderFactory.createLineBorder(UiTheme.ACCENT));
        add(scroll, BorderLayout.CENTER);

        // --- Eventos ---
        btnRefrescar.addActionListener(e -> { txtBuscar.setText(""); cargarTodos(); });
        btnBuscar.addActionListener(e -> cargarLista(dao.buscar(txtBuscar.getText())));
        chkSelectAll.addActionListener(e -> model.setAllSelected(chkSelectAll.isSelected()));

        btnNuevo.addActionListener(e -> {
            VehiculoDialog d = new VehiculoDialog(SwingUtilities.getWindowAncestor(this), "Alta Vehículo", null, ModoDialogo.NUEVO);
            d.setVisible(true);
            if(d.isOk()) { dao.insertar(d.getVehiculo()); cargarTodos(); }
        });

        btnEditar.addActionListener(e -> {
            if(model.getSelectedRows().size() != 1) {
                JOptionPane.showMessageDialog(this, "Seleccione UN único vehículo para editar.");
                return;
            }
            Vehiculo v = model.getSelectedRows().get(0);
            VehiculoDialog d = new VehiculoDialog(SwingUtilities.getWindowAncestor(this), "Editar Vehículo", v, ModoDialogo.EDITAR);
            d.setVisible(true);
            if(d.isOk()) { dao.actualizar(d.getVehiculo()); cargarTodos(); }
        });

        btnInspeccionar.addActionListener(e -> {
            List<Vehiculo> s = model.getSelectedRows();
            if(s.isEmpty()) { JOptionPane.showMessageDialog(this, "Seleccione al menos un vehículo."); return; }
            mostrarResumen(s);
        });

        btnEliminar.addActionListener(e -> {
            List<Vehiculo> s = model.getSelectedRows();
            if(s.isEmpty()) { JOptionPane.showMessageDialog(this, "Nada seleccionado."); return; }
            
            // Confirmación con tabla visual
            JScrollPane panelResumen = crearTablaResumen(s);
            Object[] msg = {"¿Eliminar permanentemente estos " + s.size() + " vehículos?", panelResumen};
            
            if(JOptionPane.showConfirmDialog(this, msg, "Confirmar Baja", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                for(Vehiculo v : s) dao.borrarPorId(v.getId());
                cargarTodos();
            }
        });

        cargarTodos();
    }

    private void mostrarResumen(List<Vehiculo> lista) {
        JScrollPane scroll = crearTablaResumen(lista);
        JOptionPane.showMessageDialog(this, scroll, "Inspección de Datos", JOptionPane.PLAIN_MESSAGE);
    }

    private JScrollPane crearTablaResumen(List<Vehiculo> lista) {
        VehiculosTableModel sm = new VehiculosTableModel();
        sm.setData(lista);
        JTable st = new JTable(sm);
        st.getColumnModel().removeColumn(st.getColumnModel().getColumn(0)); // Ocultar check
        UiTheme.forceTableHeaderStyle(st);
        UiTheme.centerTableCells(st);
        JScrollPane scroll = new JScrollPane(st);
        scroll.setPreferredSize(new Dimension(600, 200));
        return scroll;
    }

    private void cargarTodos() { cargarLista(dao.listarTodos()); }
    private void cargarLista(List<Vehiculo> l) { model.setData(l); chkSelectAll.setSelected(false); }

    private static class VehiculosTableModel extends AbstractTableModel {
        private final String[] cols = {"Sel", "ID", "Matrícula", "Modelo", "Propietario"};
        private final List<Row> rows = new ArrayList<>();
        private static class Row { boolean s; Vehiculo v; Row(Vehiculo v){this.v=v;} }

        public void setData(List<Vehiculo> d) {
            rows.clear();
            if(d != null) for(Vehiculo v : d) rows.add(new Row(v));
            fireTableDataChanged();
        }
        public List<Vehiculo> getSelectedRows() {
            List<Vehiculo> l = new ArrayList<>();
            for(Row r : rows) if(r.s) l.add(r.v);
            return l;
        }
        public void setAllSelected(boolean b) { for(Row r : rows) r.s = b; fireTableDataChanged(); }

        @Override public int getRowCount() { return rows.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int i) { return cols[i]; }
        @Override public Class<?> getColumnClass(int i) { return i==0 ? Boolean.class : String.class; }
        @Override public boolean isCellEditable(int r, int c) { return c==0; }
        
        @Override public Object getValueAt(int r, int c) {
            Vehiculo v = rows.get(r).v;
            switch(c) {
                case 0: return rows.get(r).s;
                case 1: return v.getId();
                case 2: return v.getMatricula();
                case 3: return v.getMarcaModelo();
                case 4: return (v.getCliente() != null) ? v.getCliente().getNombre() : "---";
                default: return null;
            }
        }
        @Override public void setValueAt(Object v, int r, int c) {
            if(c==0) { rows.get(r).s = (boolean)v; fireTableCellUpdated(r,c); }
        }
    }
}