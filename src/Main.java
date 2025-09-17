import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableColumn;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class Main {
    private static List<Cliente> clientes = new ArrayList<>();
    private static List<Producto> productos = new ArrayList<>();
    private static List<Pedido> pedidos = new ArrayList<>();

    private static DefaultTableModel modeloProductos;
    private static DefaultTableModel modeloClientes;
    private static DefaultTableModel modeloPedidos;

    private static int clientIdCounter = 1, productIdCounter = 1, pedidoIdCounter = 1;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Datos de ejemplo
            productos.add(new Producto(productIdCounter++, "Laptop Dell", 1200.99));
            productos.add(new Producto(productIdCounter++, "Mouse Logitech", 25.50));
            clientes.add(new Cliente(clientIdCounter++, "Carlos López", "carlos@example.com"));

            createAndShowUI();
        });
    }

    private static void createAndShowUI() {
        JFrame frame = new JFrame("Sistema de Ventas - GUI Profesional");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1100, 600);

        JSplitPane horizontalSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        horizontalSplit.setDividerLocation(370);

        JPanel leftPanel = createProductsPanel();
        JPanel rightPanel = createRightPanel();

        horizontalSplit.setLeftComponent(leftPanel);
        horizontalSplit.setRightComponent(rightPanel);

        frame.getContentPane().add(horizontalSplit);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static JPanel createProductsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("📦 Productos"));

        modeloProductos = new DefaultTableModel(new Object[]{"ID", "Nombre", "Precio"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        JTable tableProd = new JTable(modeloProductos);
        tableProd.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        refreshProductsTable();

        panel.add(new JScrollPane(tableProd), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        form.add(new JLabel("Nombre:"), gbc);
        gbc.gridx = 1;
        JTextField txtProdName = new JTextField(15);
        form.add(txtProdName, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        form.add(new JLabel("Precio:"), gbc);
        gbc.gridx = 1;
        JTextField txtProdPrice = new JTextField(15);
        form.add(txtProdPrice, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        JButton btnAddProd = new JButton("Agregar Producto");
        form.add(btnAddProd, gbc);

        btnAddProd.addActionListener(e -> {
            String name = txtProdName.getText().trim();
            String priceStr = txtProdPrice.getText().trim();
            if (name.isEmpty() || priceStr.isEmpty()) {
                JOptionPane.showMessageDialog(panel, "❌ Todos los campos son obligatorios.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            try {
                double price = Double.parseDouble(priceStr);
                if (price <= 0) throw new NumberFormatException();
                Producto p = new Producto(productIdCounter++, name, price);
                productos.add(p);
                modeloProductos.addRow(new Object[]{p.getId(), p.getNombre(), String.format("%.2f", p.getPrecio())});
                txtProdName.setText(""); txtProdPrice.setText("");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(panel, "❌ El precio debe ser un número positivo.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(form, BorderLayout.SOUTH);
        return panel;
    }

    private static JPanel createRightPanel() {
        JPanel right = new JPanel(new BorderLayout());

        JSplitPane verticalSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        verticalSplit.setDividerLocation(280);

        JPanel clientsPanel = createClientsPanel();
        JPanel ordersPanel = createOrdersPanel();

        verticalSplit.setTopComponent(clientsPanel);
        verticalSplit.setBottomComponent(ordersPanel);

        right.add(verticalSplit, BorderLayout.CENTER);
        return right;
    }

    private static JPanel createClientsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("👥 Clientes"));

        modeloClientes = new DefaultTableModel(new Object[]{"ID", "Nombre", "Correo"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        JTable tableClients = new JTable(modeloClientes);
        tableClients.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        refreshClientsTable();

        panel.add(new JScrollPane(tableClients), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        form.add(new JLabel("Nombre:"), gbc);
        gbc.gridx = 1;
        JTextField txtName = new JTextField(15);
        form.add(txtName, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        form.add(new JLabel("Correo:"), gbc);
        gbc.gridx = 1;
        JTextField txtEmail = new JTextField(15);
        form.add(txtEmail, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        JButton btnAddClient = new JButton("Agregar Cliente");
        form.add(btnAddClient, gbc);

        btnAddClient.addActionListener(e -> {
            String name = txtName.getText().trim();
            String email = txtEmail.getText().trim();
            if (name.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(panel, "❌ Todos los campos son obligatorios.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!isValidEmail(email)) {
                JOptionPane.showMessageDialog(panel, "❌ Correo inválido.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Cliente c = new Cliente(clientIdCounter++, name, email);
            clientes.add(c);
            modeloClientes.addRow(new Object[]{c.getId(), c.getNombre(), c.getCorreo()});
            txtName.setText(""); txtEmail.setText("");
        });

        panel.add(form, BorderLayout.SOUTH);
        return panel;
    }

    private static JPanel createOrdersPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("🧾 Pedidos"));

        modeloPedidos = new DefaultTableModel(new Object[]{"ID", "Cliente", "Items", "Total"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable tableOrders = new JTable(modeloPedidos);
        tableOrders.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(tableOrders), BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        JButton btnNewOrder = new JButton("Nuevo Pedido");
        JButton btnViewDetails = new JButton("Ver Detalle");
        buttons.add(btnNewOrder);
        buttons.add(btnViewDetails);
        panel.add(buttons, BorderLayout.SOUTH);

        btnNewOrder.addActionListener(e -> {
            OrderDialog dialog = new OrderDialog(null, clientes, productos);
            dialog.setVisible(true);
            if (dialog.isSucceeded()) {
                Pedido pedido = dialog.getCreatedPedido();
                pedido.setId(pedidoIdCounter++);
                pedidos.add(pedido);
                modeloPedidos.addRow(new Object[]{pedido.getId(), pedido.getCliente().getNombre(), pedido.getItems().size(), String.format("%.2f", pedido.getTotal())});
            }
        });

        btnViewDetails.addActionListener(e -> {
            int sel = tableOrders.getSelectedRow();
            if (sel == -1) {
                JOptionPane.showMessageDialog(panel, "Seleccione un pedido.", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            int pedidoId = Integer.parseInt(modeloPedidos.getValueAt(sel, 0).toString());
            Pedido ped = pedidos.stream().filter(p -> p.getId() == pedidoId).findFirst().orElse(null);
            if (ped != null) {
                StringBuilder sb = new StringBuilder();
                sb.append("Pedido ID: ").append(ped.getId()).append("\n");
                sb.append("Cliente: ").append(ped.getCliente().getNombre()).append(" (").append(ped.getCliente().getCorreo()).append(")\n");
                sb.append("Items:\n");
                for (Pedido.Item item : ped.getItems()) {
                    sb.append("- ").append(item.getProducto().getNombre()).append(" x").append(item.getCantidad())
                            .append(" -> $").append(String.format("%.2f", item.getProducto().getPrecio() * item.getCantidad())).append("\n");
                }
                sb.append("Total: $").append(String.format("%.2f", ped.getTotal()));
                JOptionPane.showMessageDialog(panel, sb.toString(), "Detalle Pedido", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        return panel;
    }

    private static void refreshProductsTable() {
        modeloProductos.setRowCount(0);
        for (Producto p : productos) {
            modeloProductos.addRow(new Object[]{p.getId(), p.getNombre(), String.format("%.2f", p.getPrecio())});
        }
    }

    private static void refreshClientsTable() {
        modeloClientes.setRowCount(0);
        for (Cliente c : clientes) {
            modeloClientes.addRow(new Object[]{c.getId(), c.getNombre(), c.getCorreo()});
        }
    }

    private static boolean isValidEmail(String email) {
        String regex = "^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$";
        return Pattern.matches(regex, email);
    }

    // ----- Dialog para crear pedidos -----
    static class OrderDialog extends JDialog {
        private boolean succeeded = false;
        private Pedido createdPedido;

        public OrderDialog(Frame owner, List<Cliente> clientes, List<Producto> productos) {
            super(owner, "Crear Nuevo Pedido", true);
            setSize(700, 500);
            setLocationRelativeTo(null);
            setLayout(new BorderLayout());

            JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
            top.add(new JLabel("Cliente:"));
            JComboBox<Cliente> cbClientes = new JComboBox<>(clientes.toArray(new Cliente[0]));
            cbClientes.setPreferredSize(new Dimension(300, 25));
            top.add(cbClientes);
            add(top, BorderLayout.NORTH);

            String[] cols = {"ID", "Nombre", "Precio", "Cantidad"};
            DefaultTableModel prodModel = new DefaultTableModel(cols, 0) {
                @Override
                public boolean isCellEditable(int row, int col) { return col == 3; }

                @Override
                public Class<?> getColumnClass(int columnIndex) {
                    if (columnIndex == 0) return Integer.class;
                    if (columnIndex == 2) return Double.class;
                    if (columnIndex == 3) return Integer.class;
                    return String.class;
                }
            };

            for (Producto p : productos) {
                prodModel.addRow(new Object[]{p.getId(), p.getNombre(), p.getPrecio(), 0});
            }

            JTable prodTable = new JTable(prodModel);
            prodTable.setRowHeight(25);

            // Editor tipo spinner para cantidad
            TableColumn qtyCol = prodTable.getColumnModel().getColumn(3);
            qtyCol.setCellEditor(new SpinnerEditor(0, 0, 1000, 1));

            add(new JScrollPane(prodTable), BorderLayout.CENTER);

            JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            JButton btnCreate = new JButton("Crear Pedido");
            JButton btnCancel = new JButton("Cancelar");
            bottom.add(btnCancel);
            bottom.add(btnCreate);
            add(bottom, BorderLayout.SOUTH);

            btnCancel.addActionListener(e -> { succeeded = false; dispose(); });

            btnCreate.addActionListener(e -> {
                Cliente selectedClient = (Cliente) cbClientes.getSelectedItem();
                if (selectedClient == null) {
                    JOptionPane.showMessageDialog(this, "Seleccione un cliente", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                Pedido ped = new Pedido(selectedClient);
                for (int i = 0; i < prodModel.getRowCount(); i++) {
                    int qty = ((Number) prodModel.getValueAt(i, 3)).intValue();
                    if (qty > 0) {
                        int prodId = (Integer) prodModel.getValueAt(i, 0);
                        Producto prod = productos.stream().filter(p -> p.getId() == prodId).findFirst().orElse(null);
                        if (prod != null) ped.addItem(prod, qty);
                    }
                }
                if (ped.getItems().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "❌ El pedido no puede estar vacío", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                createdPedido = ped;
                succeeded = true;
                dispose();
            });
        }

        public boolean isSucceeded() { return succeeded; }
        public Pedido getCreatedPedido() { return createdPedido; }
    }

    // Editor spinner para JTable
    static class SpinnerEditor extends AbstractCellEditor implements TableCellEditor {
        final JSpinner spinner;
        public SpinnerEditor(int value, int min, int max, int step) {
            spinner = new JSpinner(new SpinnerNumberModel(value, min, max, step));
        }
        @Override
        public Object getCellEditorValue() { return spinner.getValue(); }
        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            spinner.setValue(value == null ? 0 : value);
            return spinner;
        }
    }
}

// ----------------- Modelos: Cliente, Producto, Pedido -----------------
class Cliente {
    private int id;
    private String nombre;
    private String correo;

    public Cliente(int id, String nombre, String correo) {
        this.id = id;
        this.nombre = nombre;
        this.correo = correo;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getCorreo() { return correo; }

    @Override
    public String toString() { return nombre + " (" + correo + ")"; }
}

class Producto {
    private int id;
    private String nombre;
    private double precio;

    public Producto(int id, String nombre, double precio) {
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public double getPrecio() { return precio; }

    @Override
    public String toString() { return nombre + " - $" + String.format("%.2f", precio); }
}

class Pedido {
    private int id;
    private Cliente cliente;
    private List<Item> items = new ArrayList<>();

    public Pedido(Cliente cliente) { this.cliente = cliente; }

    public void setId(int id) { this.id = id; }
    public int getId() { return id; }
    public Cliente getCliente() { return cliente; }
    // Alias por compatibilidad
    public Cliente getClient() { return cliente; }

    public void addItem(Producto producto, int cantidad) { items.add(new Item(producto, cantidad)); }
    public List<Item> getItems() { return items; }

    public double getTotal() {
        double total = 0;
        for (Item it : items) total += it.getProducto().getPrecio() * it.getCantidad();
        return total;
    }

    static class Item {
        private Producto producto;
        private int cantidad;

        public Item(Producto producto, int cantidad) { this.producto = producto; this.cantidad = cantidad; }
        public Producto getProducto() { return producto; }
        public int getCantidad() { return cantidad; }
    }
}
