import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.ArrayList;

//Pantalla Gasto de insumos: formulario, insumos disponibles, gastos del día y alertas
public class PanelGastoInsumos extends JPanel implements ActionListener {
    private Clinica clinica;
    private JTextField jTextFieldCodigo;
    private JTextField jTextFieldCantidad;
    private JTextField jTextFieldFecha;
    private JButton jButtonRegistrar;
    private JScrollPane jScrollPaneInsumos;
    private JTextArea jTextAreaGastos;
    private JTextArea jTextAreaStockBajo;

    public PanelGastoInsumos(Clinica clinica) {
        this.clinica = clinica;
        initComponents();
        actualizar();
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 16));
        setBackground(Estilo.FONDO);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        //título
        JPanel panelTitulos = new JPanel(new GridLayout(2, 1));
        panelTitulos.setBackground(Estilo.FONDO);
        panelTitulos.add(Estilo.titulo("Gasto de insumos"));
        JLabel jLabelSub = Estilo.suave("Registra los insumos que consume la clínica");
        jLabelSub.setFont(Estilo.NORMAL);
        panelTitulos.add(jLabelSub);

        // Nuevo gasto
        jTextFieldCodigo = new JTextField();
        jTextFieldCantidad = new JTextField("1");
        jTextFieldFecha = new JTextField();
        jTextFieldFecha.setEditable(false);
        Estilo.campo(jTextFieldCodigo);
        Estilo.campo(jTextFieldCantidad);
        Estilo.campo(jTextFieldFecha);
        jButtonRegistrar = new JButton("Registrar gasto");
        Estilo.boton(jButtonRegistrar);

        JPanel panelCampos = new JPanel(new GridLayout(0, 1, 0, 6));
        panelCampos.setBackground(Color.WHITE);
        panelCampos.add(Estilo.suave("Código del insumo (ver tabla de abajo)"));
        panelCampos.add(jTextFieldCodigo);
        panelCampos.add(Estilo.suave("Cantidad"));
        panelCampos.add(jTextFieldCantidad);
        panelCampos.add(Estilo.suave("Fecha"));
        panelCampos.add(jTextFieldFecha);

        JPanel panelNuevo = Estilo.tarjeta(new BorderLayout(0, 14));
        JPanel panelNuevoTitulos = new JPanel(new GridLayout(2, 1));
        panelNuevoTitulos.setBackground(Color.WHITE);
        panelNuevoTitulos.add(Estilo.subtitulo("Nuevo gasto"));
        panelNuevoTitulos.add(Estilo.suave("Registra el consumo de insumos de la clínica."));
        panelNuevo.add(panelNuevoTitulos, BorderLayout.NORTH);
        panelNuevo.add(panelCampos, BorderLayout.CENTER);
        panelNuevo.add(jButtonRegistrar, BorderLayout.SOUTH);

        //tarjeta de Insumos disponibles
        jScrollPaneInsumos = new JScrollPane();
        JPanel panelInsumos = Estilo.tarjeta(new BorderLayout(0, 10));
        panelInsumos.add(Estilo.subtitulo("Insumos disponibles"), BorderLayout.NORTH);
        panelInsumos.add(jScrollPaneInsumos, BorderLayout.CENTER);

        JPanel panelIzquierdo = new JPanel(new BorderLayout(0, 16));
        panelIzquierdo.setBackground(Estilo.FONDO);
        panelIzquierdo.add(panelNuevo, BorderLayout.NORTH);
        panelIzquierdo.add(panelInsumos, BorderLayout.CENTER);

        //tarjeta Gastos del día
        jTextAreaGastos = new JTextArea();
        jTextAreaGastos.setEditable(false);
        jTextAreaGastos.setFont(Estilo.NORMAL);
        jTextAreaGastos.setForeground(Estilo.TEXTO);
        JScrollPane scrollGastos = new JScrollPane(jTextAreaGastos);
        scrollGastos.setBorder(null);

        JPanel panelGastos = Estilo.tarjeta(new BorderLayout(0, 10));
        panelGastos.add(Estilo.subtitulo("Gastos del día"), BorderLayout.NORTH);
        panelGastos.add(scrollGastos, BorderLayout.CENTER);

        //tarjeta Stock bajo con caja de alerta ambar
        jTextAreaStockBajo = new JTextArea();
        jTextAreaStockBajo.setEditable(false);
        jTextAreaStockBajo.setFont(Estilo.NORMAL);
        jTextAreaStockBajo.setForeground(Estilo.ALERTA_TEXTO);
        jTextAreaStockBajo.setBackground(Estilo.ALERTA_FONDO);
        jTextAreaStockBajo.setBorder(new EmptyBorder(12, 12, 12, 12));
        JScrollPane scrollAlerta = new JScrollPane(jTextAreaStockBajo);
        scrollAlerta.setBorder(null);

        JPanel panelStockBajo = Estilo.tarjeta(new BorderLayout(0, 10));
        panelStockBajo.add(Estilo.subtitulo("Stock bajo"), BorderLayout.NORTH);
        panelStockBajo.add(scrollAlerta, BorderLayout.CENTER);

        JPanel panelDerecho = new JPanel(new GridLayout(2, 1, 0, 16));
        panelDerecho.setBackground(Estilo.FONDO);
        panelDerecho.add(panelGastos);
        panelDerecho.add(panelStockBajo);

        JPanel panelCentro = new JPanel(new GridLayout(1, 2, 20, 0));
        panelCentro.setBackground(Estilo.FONDO);
        panelCentro.add(panelIzquierdo);
        panelCentro.add(panelDerecho);

        add(panelTitulos, BorderLayout.NORTH);
        add(panelCentro, BorderLayout.CENTER);

        jButtonRegistrar.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent ae) {
        if (ae.getSource() == jButtonRegistrar) {
            registrarGasto();
        }
    }

    private void registrarGasto() {
        String codigo = jTextFieldCodigo.getText().trim();
        int cantidad;
        try {
            cantidad = Integer.parseInt(jTextFieldCantidad.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "La cantidad debe ser un número entero.");
            return;
        }
        if (cantidad <= 0) {
            JOptionPane.showMessageDialog(this, "La cantidad debe ser mayor que cero.");
            return;
        }

        Producto p = clinica.buscarProducto(codigo);
        if (p == null) {
            JOptionPane.showMessageDialog(this, "No existe un producto con el código " + codigo + ".");
            return;
        }
        if (p.getTipo() != Producto.Tipo.INSUMO) {
            JOptionPane.showMessageDialog(this, "Ese producto no es un insumo.");
            return;
        }
        if (cantidad > p.getCantidad()) {
            JOptionPane.showMessageDialog(this, "Stock insuficiente: quedan " + p.getCantidad() + " unidades.");
            return;
        }

        if (clinica.registrarGastoInsumo(codigo, cantidad)) {
            jTextFieldCodigo.setText("");
            jTextFieldCantidad.setText("1");
            actualizar();
        }
    }

    //Refresca fecha, tabla de insumos, gastos del día y alertas de stock bajo
    public void actualizar() {
        jTextFieldFecha.setText(LocalDate.now().toString());

        //tabla de insumos disponibles
        ArrayList<Producto> insumos = new ArrayList<>();
        for (Producto p : clinica.getProductos()) {
            if (p.getTipo() == Producto.Tipo.INSUMO) {
                insumos.add(p);
            }
        }
        String[] encabezados = {"Código", "Nombre", "Stock", "Mínimo"};
        Object[][] datos = new Object[insumos.size()][4];
        for (int i = 0; i < insumos.size(); i++) {
            Producto p = insumos.get(i);
            datos[i][0] = p.getCodigo();
            datos[i][1] = p.getNombre();
            datos[i][2] = p.getCantidad();
            datos[i][3] = p.getStockMinimo();
        }
        JTable tabla = new JTable(datos, encabezados);
        Estilo.tabla(tabla, jScrollPaneInsumos);
        jScrollPaneInsumos.setViewportView(tabla);

        // gastos del día
        jTextAreaGastos.setText("");
        if (clinica.getInsumosGastados().isEmpty()) {
            jTextAreaGastos.setText("Aún no hay gastos registrados.");
        } else {
            for (LineaProducto l : clinica.getInsumosGastados()) {
                jTextAreaGastos.append(l.getProducto().getNombre() + " x" + l.getCantidad() + "\n");
            }
        }

        // alertas de stock bajo
        jTextAreaStockBajo.setText("");
        boolean hay = false;
        for (Producto p : clinica.getProductos()) {
            if (p.verificarStockBajo()) {
                hay = true;
                jTextAreaStockBajo.append("• " + p.getNombre() + " (" + p.getCantidad()
                        + " disponibles, mínimo " + p.getStockMinimo() + ")\n");
            }
        }
        if (!hay) {
            jTextAreaStockBajo.setText("Ningún producto está en el stock mínimo.");
        }
    }
}
