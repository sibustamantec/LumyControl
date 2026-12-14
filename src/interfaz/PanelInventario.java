package interfaz;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import modelo.*;
import servicio.*;
import excepciones.*;
import java.awt.*;
import java.util.ArrayList;

// Pantalla Inventario: búsqueda, filtro por tipo y tabla de productos.
public class PanelInventario extends JPanel {
    private Clinica clinica;
    private final Runnable alGuardar;
    private JTextField jTextFieldBuscar;
    private JButton jButtonBuscar;
    private JButton jButtonAgregar;
    private JButton jButtonReabastecer;
    private JRadioButton jRadioTodos;
    private JRadioButton jRadioVenta;
    private JRadioButton jRadioInsumo;
    private JScrollPane jScrollPane;

    public PanelInventario(Clinica clinica, Runnable alGuardar) {
        this.clinica = clinica; // se guarda una referencia a la clínica que ya existe
        this.alGuardar = alGuardar;
        initComponents();
        actualizarTabla();
    }

// Formulario para crear un producto; el registro lo hace Main
private void agregarProducto() {
    JTextField jTextFieldCodigo = new JTextField();
    JTextField jTextFieldNombre = new JTextField();
    JTextField jTextFieldPrecio = new JTextField("0");
    JTextField jTextFieldCosto = new JTextField("0");
    JTextField jTextFieldCantidad = new JTextField("0");
    JTextField jTextFieldMinimo = new JTextField("0");
    JRadioButton jRadioNuevoVenta = new JRadioButton("Venta", true);
    JRadioButton jRadioNuevoInsumo = new JRadioButton("Insumo");
    ButtonGroup grupoTipo = new ButtonGroup();
    grupoTipo.add(jRadioNuevoVenta);
    grupoTipo.add(jRadioNuevoInsumo);

    JPanel panelTipo = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    panelTipo.add(jRadioNuevoVenta);
    panelTipo.add(jRadioNuevoInsumo);

    JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
    form.add(new JLabel("Código:"));
    form.add(jTextFieldCodigo);
    form.add(new JLabel("Nombre:"));
    form.add(jTextFieldNombre);
    form.add(new JLabel("Tipo:"));
    form.add(panelTipo);
    form.add(new JLabel("Precio de venta (0 si es insumo):"));
    form.add(jTextFieldPrecio);
    form.add(new JLabel("Costo de compra:"));
    form.add(jTextFieldCosto);
    form.add(new JLabel("Cantidad inicial:"));
    form.add(jTextFieldCantidad);
    form.add(new JLabel("Stock mínimo:"));
    form.add(jTextFieldMinimo);

    int opcion = JOptionPane.showConfirmDialog(this, form, "Agregar producto",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
    if (opcion != JOptionPane.OK_OPTION) {
        return;
    }
    String codigo = jTextFieldCodigo.getText().trim();
    String nombre = jTextFieldNombre.getText().trim();
    try {
        double precio = Double.parseDouble(jTextFieldPrecio.getText().trim());
        double costo = Double.parseDouble(jTextFieldCosto.getText().trim());
        int cantidad = Integer.parseInt(jTextFieldCantidad.getText().trim());
        int minimo = Integer.parseInt(jTextFieldMinimo.getText().trim());
        Producto.Tipo tipo = jRadioNuevoVenta.isSelected() ? Producto.Tipo.VENTA : Producto.Tipo.INSUMO;
        clinica.registrarProducto(new Producto(codigo, nombre, tipo, precio, costo, cantidad, minimo));
        alGuardar.run();
        actualizarTabla();
    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(this, "Revisa los campos numéricos.", "Dato inválido", JOptionPane.ERROR_MESSAGE);
    } catch (ClinicaException ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo registrar el producto", JOptionPane.ERROR_MESSAGE);
    }
}
    // Suma stock a un producto existente. La validación (cantidad > 0) la hace el modelo.
    private void reabastecerProducto() {
        String texto = JOptionPane.showInputDialog(this,
                "Código o nombre del producto a reabastecer:", "Reabastecer",
                JOptionPane.QUESTION_MESSAGE);
        if (texto == null || texto.trim().isEmpty()) {
            return;
        }
        Producto producto = elegirProducto(texto.trim());
        if (producto == null) {
            return;
        }

        String cantTexto = JOptionPane.showInputDialog(this,
                "Cantidad a agregar a \"" + producto.getNombre() + "\" (stock actual: "
                        + producto.getCantidad() + "):", "1");
        if (cantTexto == null) {
            return;
        }
        try {
            int cantidad = Integer.parseInt(cantTexto.trim());
            producto.agregarCantidad(cantidad);
            alGuardar.run();
            actualizarTabla();
            JOptionPane.showMessageDialog(this,
                    producto.getNombre() + " ahora tiene " + producto.getCantidad() + " unidades.",
                    "Reabastecido", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "La cantidad debe ser un número entero.",
                    "Dato inválido", JOptionPane.ERROR_MESSAGE);
        } catch (ClinicaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "No se pudo reabastecer", JOptionPane.ERROR_MESSAGE);
        }
    }
    // Busca un producto exacto por código; si no, ofrece elegir entre coincidencias parciales.
    private Producto elegirProducto(String texto) {
        Producto exacto = clinica.buscarProducto(texto);
        if (exacto != null) {
            return exacto;
        }
        ArrayList<Producto> coincidencias = clinica.buscarProductosParcial(texto, null);
        if (coincidencias.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Producto no encontrado.",
                    "Sin resultados", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        if (coincidencias.size() == 1) {
            return coincidencias.get(0);
        }
        String[] etiquetas = new String[coincidencias.size()];
        for (int i = 0; i < coincidencias.size(); i++) {
            Producto p = coincidencias.get(i);
            etiquetas[i] = "[" + p.getCodigo() + "] " + p.getNombre() + " (stock: " + p.getCantidad() + ")";
        }
        String elegido = (String) JOptionPane.showInputDialog(this,
                "Hay varias coincidencias. Elige una:", "Seleccionar producto",
                JOptionPane.QUESTION_MESSAGE, null, etiquetas, etiquetas[0]);
        if (elegido == null) {
            return null;
        }
        return coincidencias.get(java.util.Arrays.asList(etiquetas).indexOf(elegido));
    }
    private void initComponents() {
        setLayout(new BorderLayout(0, 16));
        setBackground(Estilo.FONDO);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        // título del panel
        JPanel panelTitulos = new JPanel(new GridLayout(2, 2));
        panelTitulos.setBackground(Estilo.FONDO);
        panelTitulos.add(Estilo.titulo("Inventario"));
        
        JLabel jLabelSub = Estilo.suave("Productos de venta e insumos de la clínica");
        jLabelSub.setFont(Estilo.NORMAL);
        
        panelTitulos.add(new JPanel());
        panelTitulos.add(jLabelSub);
        
        jButtonAgregar = new JButton("Agregar Producto");
        Estilo.boton(jButtonAgregar);
        jButtonReabastecer = new JButton("Reabastecer");
        Estilo.boton(jButtonReabastecer);
        JPanel panelBoton = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panelBoton.setBackground(Estilo.FONDO);
        panelBoton.add(jButtonReabastecer);
        panelBoton.add(jButtonAgregar);
        
        panelTitulos.add(panelBoton);

        // buscador
        jTextFieldBuscar = new JTextField();
        Estilo.campo(jTextFieldBuscar);
        jButtonBuscar = new JButton("Buscar");
        Estilo.boton(jButtonBuscar);

        JPanel panelBuscador = Estilo.tarjeta(new BorderLayout(12, 6));
        panelBuscador.add(Estilo.suave("Buscador (por nombre o código, sin importar mayúsculas ni tildes)"),
                BorderLayout.NORTH);
        panelBuscador.add(jTextFieldBuscar, BorderLayout.CENTER);
        panelBuscador.add(jButtonBuscar, BorderLayout.EAST);
        
        // fila de filtros
        jRadioTodos = new JRadioButton("Todos", true);
        jRadioVenta = new JRadioButton("Venta");
        jRadioInsumo = new JRadioButton("Insumos");
        ButtonGroup grupo = new ButtonGroup();
        grupo.add(jRadioTodos);
        grupo.add(jRadioVenta);
        grupo.add(jRadioInsumo);

        JPanel panelRadios = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        panelRadios.setBackground(Estilo.FONDO);
        JRadioButton[] radios = {jRadioTodos, jRadioVenta, jRadioInsumo};
        for (JRadioButton r : radios) {
            r.setBackground(Estilo.FONDO);
            r.setFont(Estilo.NEGRITA);
            r.setForeground(Estilo.TEXTO);
            r.setFocusPainted(false);
            panelRadios.add(r);
        }
        JPanel panelFiltros = new JPanel(new BorderLayout());
        panelFiltros.setBackground(Estilo.FONDO);
        panelFiltros.add(panelRadios, BorderLayout.WEST);

        JPanel panelAbajoNorte = new JPanel(new BorderLayout(0, 12));
        panelAbajoNorte.setBackground(Estilo.FONDO);
        panelAbajoNorte.add(panelBuscador, BorderLayout.NORTH);
        panelAbajoNorte.add(panelFiltros, BorderLayout.CENTER);

        JPanel panelNorte = new JPanel(new BorderLayout(0, 16));
        panelNorte.setBackground(Estilo.FONDO);
        panelNorte.add(panelTitulos, BorderLayout.NORTH);
        panelNorte.add(panelAbajoNorte, BorderLayout.CENTER);
        
        // tarjeta de la tabla
        jScrollPane = new JScrollPane();

        JPanel panelTabla = Estilo.tarjeta(new BorderLayout(0, 12));
        panelTabla.add(jScrollPane, BorderLayout.CENTER);

        add(panelNorte, BorderLayout.NORTH);
        add(panelTabla, BorderLayout.CENTER);
        // acciones
        jButtonAgregar.addActionListener(e -> agregarProducto());
        jButtonReabastecer.addActionListener(e -> reabastecerProducto());
        jTextFieldBuscar.addCaretListener(e -> actualizarTabla());
        jButtonBuscar.addActionListener(e -> actualizarTabla());
        jRadioTodos.addActionListener(e -> actualizarTabla());
        jRadioVenta.addActionListener(e -> actualizarTabla());
        jRadioInsumo.addActionListener(e -> actualizarTabla());
    }
    // Reconstruye la tabla según el texto buscado y el tipo seleccionado.
    public void actualizarTabla() {
        Producto.Tipo tipo = null;
        if (jRadioVenta.isSelected()) {
            tipo = Producto.Tipo.VENTA;
        } else if (jRadioInsumo.isSelected()) {
            tipo = Producto.Tipo.INSUMO;
        }

        ArrayList<Producto> lista = clinica.buscarProductosParcial(jTextFieldBuscar.getText(), tipo);

        String[] encabezados = {"Código", "Nombre", "Tipo", "Precio venta", "Stock", "Estado"};
        Object[][] datos = new Object[lista.size()][6];
        for (int i = 0; i < lista.size(); i++) {
            Producto p = lista.get(i);
            datos[i][0] = p.getCodigo();
            datos[i][1] = p.getNombre();
            datos[i][2] = p.getTipo();
            datos[i][3] = (p.getTipo() == Producto.Tipo.VENTA) ? "$ " + p.getPrecioVenta() : "—";
            datos[i][4] = p.getCantidad();
            datos[i][5] = estado(p);
        }
        JTable tabla = new JTable(datos, encabezados);
        Estilo.tabla(tabla, jScrollPane);
        jScrollPane.setViewportView(tabla);
    }
    private String estado(Producto p) {
        if (p.getCantidad() <= 0) {
            return "Agotado";
        } else if (p.verificarStockBajo()) {
            return "Stock bajo";
        }
        return "Disponible";
    }
}
