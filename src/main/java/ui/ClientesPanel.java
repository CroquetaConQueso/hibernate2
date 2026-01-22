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
    private final JCheckBox chkAll = new JCheckBox("Seleccionar todo");
    private final JTable table;
    private final ClientesTableModel model = new ClientesTableModel();

    public ClientesPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(UiTheme.BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        top.setBackground(UiTheme.BG_DARK);
        top.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(UiTheme.ACCENT), "Filtros", 0,0,null, UiTheme.ACCENT));
        
        UiTheme.styleTextField(txtBuscar);
        top.add(new JLabel("Nombre:")); top.add(txtBuscar);
        
        JButton btnBuscar = UiTheme.neutral("Buscar");
        JButton btnRef = UiTheme.neutral("Refrescar");
        top.add(btnBuscar); top.add(btnRef); top.add(chkAll);

        JPanel acts = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        acts.setBackground(UiTheme.BG_DARK);
        JButton btnN = UiTheme.primary("Nuevo Cliente");
        JButton btnE = UiTheme.neutral("Editar");
        JButton btnD = UiTheme.danger("Eliminar");
        JButton btnV = UiTheme.primary("Inspeccionar");
        acts.add(btnN); acts.add(btnE); acts.add(btnD); acts.add(btnV);

        JPanel north = new JPanel(new BorderLayout());
        north.setBackground(UiTheme.BG_DARK);
        north.add(top, BorderLayout.NORTH); north.add(acts, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        table = new JTable(model);
        table.setRowHeight(30);
        UiTheme.forceTableHeaderStyle(table);
        UiTheme.centerTableCells(table);
        table.getColumnModel().getColumn(0).setCellRenderer(table.getDefaultRenderer(Boolean.class));

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(UiTheme.SURFACE);
        scroll.setBorder(BorderFactory.createLineBorder(UiTheme.ACCENT));
        add(scroll, BorderLayout.CENTER);

        // Eventos
        btnRef.addActionListener(e -> { txtBuscar.setText(""); cargarTodos(); });
        btnBuscar.addActionListener(e -> cargarLista(dao.buscar(txtBuscar.getText())));
        chkAll.addActionListener(e -> model.setAll(chkAll.isSelected()));

        btnN.addActionListener(e -> {
            ClienteDialog d = new ClienteDialog(SwingUtilities.getWindowAncestor(this), "Alta Cliente", null, ModoDialogo.NUEVO);
            d.setVisible(true);
            if(d.isOk()) { dao.insertar(d.getCliente()); cargarTodos(); }
        });

        btnE.addActionListener(e -> {
            if(model.getSelected().size() != 1) { JOptionPane.showMessageDialog(this, "Seleccione UNO solo."); return; }
            ClienteDialog d = new ClienteDialog(SwingUtilities.getWindowAncestor(this), "Editar", model.getSelected().get(0), ModoDialogo.EDITAR);
            d.setVisible(true);
            if(d.isOk()) { dao.actualizar(d.getCliente()); cargarTodos(); }
        });

        btnD.addActionListener(e -> {
            List<Cliente> s = model.getSelected();
            if(s.isEmpty()) return;
            // Confirmar visualmente
            if(JOptionPane.showConfirmDialog(this, new Object[]{"¿Borrar " + s.size() + " clientes?", crearResumen(s)}, "Confirmar", 0) == 0) {
                try {
                    for(Cliente c : s) dao.borrarPorId(c.getId());
                    cargarTodos();
                } catch(Exception ex) { JOptionPane.showMessageDialog(this, "Error al borrar (¿Tiene vehículos?)."); }
            }
        });

        btnV.addActionListener(e -> {
            if(!model.getSelected().isEmpty()) JOptionPane.showMessageDialog(this, crearResumen(model.getSelected()), "Inspección", 1);
        });

        cargarTodos();
    }

    private JScrollPane crearResumen(List<Cliente> l) {
        ClientesTableModel m = new ClientesTableModel(); m.setData(l);
        JTable t = new JTable(m); t.getColumnModel().removeColumn(t.getColumnModel().getColumn(0));
        UiTheme.forceTableHeaderStyle(t); UiTheme.centerTableCells(t);
        return new JScrollPane(t) { @Override public Dimension getPreferredSize() { return new Dimension(500, 200); }};
    }

    private void cargarTodos() { cargarLista(dao.listarTodos()); }
    private void cargarLista(List<Cliente> l) { model.setData(l); chkAll.setSelected(false); }

    private static class ClientesTableModel extends AbstractTableModel {
        private final String[] cols = {"Sel", "ID", "Nombre", "Alta"};
        private final List<Row> rows = new ArrayList<>();
        private static class Row { boolean s; Cliente c; Row(Cliente c){this.c=c;} }
        public void setData(List<Cliente> d) { rows.clear(); if(d!=null) for(Cliente c:d) rows.add(new Row(c)); fireTableDataChanged(); }
        public List<Cliente> getSelected() { List<Cliente> l = new ArrayList<>(); for(Row r:rows) if(r.s) l.add(r.c); return l; }
        public void setAll(boolean b) { for(Row r:rows) r.s=b; fireTableDataChanged(); }
        
        @Override public int getRowCount() { return rows.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int i) { return cols[i]; }
        @Override public Class<?> getColumnClass(int i) { return i==0 ? Boolean.class : String.class; }
        @Override public boolean isCellEditable(int r, int c) { return c==0; }
        @Override public Object getValueAt(int r, int c) {
            Cliente obj = rows.get(r).c;
            switch(c) {
                case 0: return rows.get(r).s;
                case 1: return obj.getId();
                case 2: return obj.getNombre();
                case 3: return obj.getFechaAlta();
                default: return null;
            }
        }
        @Override public void setValueAt(Object v, int r, int c) { if(c==0) { rows.get(r).s=(boolean)v; fireTableCellUpdated(r,c); } }
    }
}