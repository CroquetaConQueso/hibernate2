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
    private final JTextField txtBuscar = new JTextField(20);
    private final JCheckBox chkSelectAll = new JCheckBox("Seleccionar todo");
    
    // Botones temáticos
    private final JButton btnBuscar = UiTheme.neutral("Filtrar");
    private final JButton btnRefrescar = UiTheme.neutral("Refrescar");
    private final JButton btnNuevo = UiTheme.primary("Nueva Orden");
    private final JButton btnEditar = UiTheme.neutral("Editar Selección"); // Corrección: Solo uno
    private final JButton btnEliminar = UiTheme.danger("Eliminar Marcados");
    private final JButton btnVerSel = UiTheme.primary("Inspeccionar");

    private final JTable table;
    private final OrdenesTableModel model = new OrdenesTableModel();

    public OrdenesPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(UiTheme.BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // --- Panel Superior ---
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        top.setBackground(UiTheme.BG_DARK);
        top.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(UiTheme.ACCENT), "Gestión de Taller", 0, 0, null, UiTheme.ACCENT));
        
        JLabel lbl = new JLabel("Descripción/Estado:");
        UiTheme.styleTextField(txtBuscar);
        
        top.add(lbl); top.add(txtBuscar); top.add(btnBuscar); top.add(btnRefrescar); top.add(chkSelectAll);

        // --- Panel Acciones ---
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        actions.setBackground(UiTheme.BG_DARK);
        actions.add(btnNuevo);
        actions.add(btnEditar);
        actions.add(btnEliminar);
        actions.add(btnVerSel);

        JPanel north = new JPanel(new BorderLayout());
        north.setBackground(UiTheme.BG_DARK);
        north.add(top, BorderLayout.NORTH);
        north.add(actions, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        // --- Tabla ---
        table = new JTable(model);
        table.setRowHeight(32);
        UiTheme.forceTableHeaderStyle(table);
        UiTheme.centerTableCells(table);
        table.getColumnModel().getColumn(0).setCellRenderer(table.getDefaultRenderer(Boolean.class));

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(UiTheme.SURFACE);
        scroll.setBorder(BorderFactory.createLineBorder(UiTheme.ACCENT));
        add(scroll, BorderLayout.CENTER);

        wireEvents();
        cargarTodos();
    }

    private void wireEvents() {
        btnRefrescar.addActionListener(e -> { txtBuscar.setText(""); cargarTodos(); });
        btnBuscar.addActionListener(e -> cargarLista(dao.buscar(txtBuscar.getText())));
        chkSelectAll.addActionListener(e -> model.setAllSelected(chkSelectAll.isSelected()));

        btnNuevo.addActionListener(e -> {
            OrdenReparacionDialog d = new OrdenReparacionDialog(SwingUtilities.getWindowAncestor(this), "Nueva Orden", null, ModoDialogo.NUEVO);
            d.setVisible(true);
            if(d.isOk()) { dao.insertar(d.getOrden()); cargarTodos(); }
        });

        // Lógica estricta de edición (solo 1 a la vez)
        btnEditar.addActionListener(e -> {
            if(model.getSelectedRows().size() != 1) {
                JOptionPane.showMessageDialog(this, "Seleccione UNA sola orden para editar.");
                return;
            }
            OrdenReparacion o = model.getSelectedRows().get(0);
            OrdenReparacionDialog d = new OrdenReparacionDialog(SwingUtilities.getWindowAncestor(this), "Editar Orden", o, ModoDialogo.EDITAR);
            d.setVisible(true);
            if(d.isOk()) { dao.actualizar(d.getOrden()); cargarTodos(); }
        });

        btnEliminar.addActionListener(e -> {
            List<OrdenReparacion> s = model.getSelectedRows();
            if(s.isEmpty()) { JOptionPane.showMessageDialog(this, "Nada seleccionado."); return; }
            
            JScrollPane resumen = crearResumen(s);
            if(JOptionPane.showConfirmDialog(this, new Object[]{"¿Eliminar " + s.size() + " órdenes?", resumen}, "Confirmar", 0) == 0) {
                for(OrdenReparacion o : s) dao.borrarPorId(o.getId());
                cargarTodos();
            }
        });

        btnVerSel.addActionListener(e -> {
            if(!model.getSelectedRows().isEmpty()) JOptionPane.showMessageDialog(this, crearResumen(model.getSelectedRows()), "Detalles", 1);
        });
    }

    private JScrollPane crearResumen(List<OrdenReparacion> l) {
        OrdenesTableModel m = new OrdenesTableModel(); m.setData(l);
        JTable t = new JTable(m); t.getColumnModel().removeColumn(t.getColumnModel().getColumn(0));
        UiTheme.forceTableHeaderStyle(t); UiTheme.centerTableCells(t);
        return new JScrollPane(t) { @Override public Dimension getPreferredSize() { return new Dimension(600, 200); }};
    }

    private void cargarTodos() { cargarLista(dao.listarTodos()); }
    private void cargarLista(List<OrdenReparacion> l) { model.setData(l); chkSelectAll.setSelected(false); }

    private static class OrdenesTableModel extends AbstractTableModel {
        private final String[] cols = {"Sel", "ID", "Descripción", "Estado", "Fecha", "Vehículo"};
        private final List<Row> rows = new ArrayList<>();
        private static class Row { boolean s; OrdenReparacion o; Row(OrdenReparacion o){this.o=o;} }

        public void setData(List<OrdenReparacion> d) { rows.clear(); if(d!=null) for(OrdenReparacion o:d) rows.add(new Row(o)); fireTableDataChanged(); }
        public List<OrdenReparacion> getSelectedRows() { List<OrdenReparacion> l=new ArrayList<>(); for(Row r:rows) if(r.s) l.add(r.o); return l; }
        public void setAllSelected(boolean b) { for(Row r:rows) r.s=b; fireTableDataChanged(); }

        @Override public int getRowCount() { return rows.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int i) { return cols[i]; }
        @Override public Class<?> getColumnClass(int i) { return i==0 ? Boolean.class : String.class; }
        @Override public boolean isCellEditable(int r, int c) { return c==0; }
        
        @Override public Object getValueAt(int r, int c) {
            OrdenReparacion o = rows.get(r).o;
            switch(c) {
                case 0: return rows.get(r).s;
                case 1: return o.getId();
                case 2: return o.getDescripcion();
                case 3: return o.getEstado();
                case 4: return o.getFechaEntrada();
                // Importante: Lazy=false o EAGER evita error aquí
                case 5: return (o.getVehiculo() != null) ? o.getVehiculo().getMatricula() : "---";
                default: return null;
            }
        }
        @Override public void setValueAt(Object v, int r, int c) { if(c==0) { rows.get(r).s=(boolean)v; fireTableCellUpdated(r,c); } }
    }
}