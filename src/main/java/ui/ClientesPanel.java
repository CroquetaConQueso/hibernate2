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
    private final JButton btnRefrescar = (JButton) UiTheme.neutral("Refrescar");
    
    private final JButton btnNuevo = (JButton) UiTheme.primary("Nuevo");
    private final JButton btnEditar = (JButton) UiTheme.neutral("Editar");
    private final JButton btnEliminar = (JButton) UiTheme.danger("Eliminar");
    private final JButton btnEliminarSeleccionados = (JButton) UiTheme.danger("Eliminar seleccionados");
    private final JButton btnVerSeleccionados = (JButton) UiTheme.neutral("Ver seleccionados");

    private final JTable table;
    private final ClientesTableModel model = new ClientesTableModel();
    private final JCheckBox chkSelectAll = new JCheckBox("Seleccionar todo");

    public ClientesPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UiTheme.PANEL);
        UiTheme.styleTextField(txtBuscar);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        top.setBackground(UiTheme.PANEL);
        top.add(new JLabel("Buscar Cliente:"));
        top.add(txtBuscar);
        top.add(btnBuscar);
        top.add(btnRefrescar);
        top.add(chkSelectAll);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        actions.setBackground(UiTheme.PANEL);
        actions.add(btnNuevo); actions.add(btnEditar); 
        actions.add(btnEliminar); actions.add(btnEliminarSeleccionados); 
        actions.add(btnVerSeleccionados);

        JPanel north = new JPanel(new BorderLayout());
        north.add(top, BorderLayout.NORTH);
        north.add(actions, BorderLayout.SOUTH);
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
        
        btnVerSeleccionados.addActionListener(e -> {
            List<Cliente> s = model.getSelectedRows();
            if (!s.isEmpty()) JOptionPane.showMessageDialog(this, crearPanelResumen(s), "Clientes Seleccionados", JOptionPane.PLAIN_MESSAGE);
        });

        btnEliminarSeleccionados.addActionListener(e -> {
            List<Cliente> s = model.getSelectedRows();
            if (s.isEmpty()) return;
            if (JOptionPane.showConfirmDialog(this, "¿Eliminar " + s.size() + " clientes?", "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                for (Cliente c : s) dao.borrarPorId(c.getId());
                cargarTodos();
            }
        });

        // Botones de diálogo se completarán en el siguiente lote
    }

    private JScrollPane crearPanelResumen(List<Cliente> lista) {
        ClientesTableModel sm = new ClientesTableModel();
        sm.setData(lista);
        JTable st = new JTable(sm);
        st.getColumnModel().removeColumn(st.getColumnModel().getColumn(0));
        UiTheme.forceTableHeaderStyle(st);
        UiTheme.centerTableCells(st);
        JScrollPane scroll = new JScrollPane(st);
        scroll.setPreferredSize(new Dimension(600, 200));
        return scroll;
    }

    private void cargarTodos() { cargarLista(dao.listarTodos()); }
    private void cargarLista(List<Cliente> l) { 
        model.setData(l); 
        chkSelectAll.setSelected(false);
        UiTheme.centerTableCells(table);
        table.getColumnModel().getColumn(0).setCellRenderer(table.getDefaultRenderer(Boolean.class));
    }

    private static class ClientesTableModel extends AbstractTableModel {
        private final String[] cols = {"Sel", "ID", "Nombre Cliente", "Fecha Alta"};
        private final List<Row> rows = new ArrayList<>();
        private static class Row { boolean selected; Cliente c; Row(Cliente c) { this.c = c; } }
        public void setData(List<Cliente> data) {
            rows.clear();
            if (data != null) for (Cliente c : data) rows.add(new Row(c));
            fireTableDataChanged();
        }
        public List<Cliente> getSelectedRows() {
            List<Cliente> out = new ArrayList<>();
            for (Row r : rows) if (r.selected) out.add(r.c);
            return out;
        }
        public void setAllSelected(boolean s) { for (Row r : rows) r.selected = s; fireTableDataChanged(); }
        @Override public int getRowCount() { return rows.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int c) { return cols[c]; }
        @Override public Class<?> getColumnClass(int c) { return c == 0 ? Boolean.class : (c == 1 ? Integer.class : String.class); }
        @Override public boolean isCellEditable(int r, int c) { return c == 0; }
        @Override public Object getValueAt(int r, int c) {
            Cliente obj = rows.get(r).c;
            switch (c) {
                case 0: return rows.get(r).selected;
                case 1: return obj.getId();
                case 2: return obj.getNombre();
                case 3: return obj.getFechaAlta();
                default: return null;
            }
        }
        @Override public void setValueAt(Object v, int r, int c) { if (c == 0) { rows.get(r).selected = (Boolean) v; fireTableCellUpdated(r, c); } }
    }
}