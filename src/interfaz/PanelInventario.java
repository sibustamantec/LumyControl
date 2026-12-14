package interfaz;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import app.*;
import modelo.*;
import servicio.*;
import excepciones.*;

import java.awt.*;
import java.util.ArrayList;

// Pantalla Inventario: búsqueda, filtro por tipo y tabla de productos.
public class PanelInventario extends JPanel {
    private Clinica clinica;
    private JTextField jTextFieldBuscar;
    private JButton jButtonBuscar;
    private JButton jButtonAgregar;
    private JRadioButton jRadioTodos;
    private JRadioButton jRadioVenta;
    private JRadioButton jRadioInsumo;
    private JScrollPane jScrollPane;

    public PanelInventario(Clinica clinica) {
        this.clinica = clinica; // se guarda una referencia a la clínica que ya existe
        initComponents();
        actualizarTabla();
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
        JPanel panelBoton = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        panelBoton.setBackground(Estilo.FONDO);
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
        jButtonAgregar.addActionListener(e -> {
            try {
                Main.registrarProducto();
                actualizarTabla();
            } catch (ClinicaException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });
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
