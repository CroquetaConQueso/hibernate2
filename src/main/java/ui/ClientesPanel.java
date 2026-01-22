package ui;

import model.Cliente;
import persistence.ClienteDAO;
import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ClientesPanel extends JPanel {
    private final ClienteDAO dao = new ClienteDAO();
    private final JTextField txtBuscar = new JTextField(20);
    private final JButton btnBuscar = (JButton) UiTheme.neutral("Buscar");
    private final JButton btnNuevo = (JButton) UiTheme.primary("Nuevo");
    private final JButton btnEditar = (JButton) UiTheme.neutral("Editar");
    private final JButton btnEliminar = (JButton) UiTheme.danger("Eliminar");
    private final JButton btnVerSel = (JButton) UiTheme.neutral("Ver seleccionados");

    private final JTable table;
    private final ClientesTableModel model = new ClientesTableModel();

    public ClientesPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(UiTheme.BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        UiTheme.styleTextField(txtBuscar);

        // Barra superior: Búsqueda
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        top.setBackground(UiTheme.BG_DARK);
        JLabel lblBusq = new JLabel("Nombre del Cliente:");
        lblBusq.setForeground(UiTheme.ACCENT);
        top.add(lblBusq);
        top.add(txtBuscar);
        top.add(btnBuscar);

        // Barra inferior: Acciones
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        actions.setBackground(UiTheme.BG_DARK);
        actions.add(btnNuevo); 
        actions.add(btnEditar); 
        actions.add(btnEliminar); 
        actions.add(btnVerSel);

        JPanel north = new JPanel(new BorderLayout());
        north.add(top, BorderLayout.NORTH);
        north.add(actions, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        // Configuración de la tabla
        table = new JTable(model);
        table.setRowHeight(30);
        table.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        UiTheme.forceTableHeaderStyle(table);
        UiTheme.centerTableCells(table);
        
        // Renderer para el checkbox de selección
        table.getColumnModel().getColumn(0).setCellRenderer(table.getDefaultRenderer(Boolean.class));

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(UiTheme.SURFACE);
        scroll.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER));
        add(scroll, BorderLayout.CENTER);

        wireEvents();
        cargarTodos();
    }

    private void wireEvents() {
        btnBuscar.addActionListener(e -> cargarLista(dao.buscar(txtBuscar.getText())));
        
        btnNuevo.addActionListener(e -> {
            ClienteDialog dlg = new ClienteDialog(SwingUtilities.getWindowAncestor(this), "Registrar Cliente", null, ModoDialogo.NUEVO);
            dlg.setVisible(true);
            if (dlg.isOk()) {
                dao.insertar(dlg.getCliente());
                cargarTodos();
            }
        });

        btnEditar.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                Cliente sel = model.getAt(row);
                ClienteDialog dlg = new ClienteDialog(SwingUtilities.getWindowAncestor(this), "Modificar Cliente", sel, ModoDialogo.EDITAR);
                dlg.setVisible(true);
                if (dlg.isOk()) {
                    dao.actualizar(dlg.getCliente());
                    cargarTodos();
                }
            } else {
                JOptionPane.showMessageDialog(this, "Seleccione un cliente de la lista.");
            }
        });

        btnEliminar.addActionListener(e -> {
            List<Cliente> seleccionados = model.getSelectedRows();
            if (seleccionados.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No hay clientes seleccionados.");
                return;
            }
            int opt = JOptionPane.showConfirmDialog(this, "¿Eliminar " + seleccionados.size() + " clientes?", "Confirmar Baja", JOptionPane.YES_NO_OPTION);
            if (opt == JOptionPane.YES_OPTION) {
                seleccionados.forEach(c -> dao.borrarPorId(c.getId()));
                cargarTodos();
            }
        });

        btnVerSel.addActionListener(e -> {
            List<Cliente> s = model.getSelectedRows();
            if (!s.isEmpty()) {
                ClientesTableModel sm = new ClientesTableModel();
                sm.setData(s);
                JTable st = new JTable(sm);
                st.getColumnModel().removeColumn(st.getColumnModel().getColumn(0));
                UiTheme.forceTableHeaderStyle(st);
                UiTheme.centerTableCells(st);
                JOptionPane.showMessageDialog(this, new JScrollPane(st), "Resumen Selección", JOptionPane.PLAIN_MESSAGE);
            }
        });
    }

    private void cargarTodos() { cargarLista(dao.listarTodos()); }
    
    private void cargarLista(List<Cliente> l) { 
        model.setData(l); 
        UiTheme.centerTableCells(table);
        table.getColumnModel().getColumn(0).setCellRenderer(table.getDefaultRenderer(Boolean.class));
    }

    private static class ClientesTableModel extends AbstractTableModel {
        private final String[] cols = {"Sel", "ID", "Nombre Cliente", "Fecha Alta"};
        private final List<Row> rows = new ArrayList<>();
        private static class Row { boolean sel; Cliente c; Row(Cliente c) { this.c = c; } }
        
        public void setData(List<Cliente> data) {
            rows.clear();
            if (data != null) for (Cliente c : data) rows.add(new Row(c));
            fireTableDataChanged();
        }

        public Cliente getAt(int r) { return rows.get(r).c; }
        
        public List<Cliente> getSelectedRows() {
            List<Cliente> out = new ArrayList<>();
            for (Row r : rows) if (r.sel) out.add(r.c);
            return out;
        }

        @Override public int getRowCount() { return rows.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int c) { return cols[c]; }
        @Override public Class<?> getColumnClass(int c) { return c == 0 ? Boolean.class : String.class; }
        @Override public boolean isCellEditable(int r, int c) { return c == 0; }
        
        @Override public Object getValueAt(int r, int c) {
            Cliente obj = rows.get(r).c;
            switch (c) {
                case 0: return rows.get(r).sel;
                case 1: return obj.getId();
                case 2: return obj.getNombre();
                case 3: return obj.getFechaAlta() != null ? obj.getFechaAlta().toString() : "";
                default: return null;
            }
        }

        @Override public void setValueAt(Object v, int r, int c) {
            if (c == 0) { rows.get(r).sel = (Boolean) v; fireTableCellUpdated(r, c); }
        }
    }
}