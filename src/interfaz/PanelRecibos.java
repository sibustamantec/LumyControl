package interfaz;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import modelo.Recibo;
import servicio.Clinica;
import excepciones.ClinicaException;
/**
 * Consulta de recibos y registro de pago.
 * La interfaz lista los recibos de {@link Clinica}, muestra el detalle que
 * arma {@link Recibo#imprimirRecibo()} y delega el pago en {@link Recibo#pagar()}.
 * No contiene reglas de negocio: totales, recargos, descuentos y puntos los
 * calcula el modelo.
 */
public class PanelRecibos extends JPanel {
    private final Clinica clinica;
    private final Runnable alGuardar;

    private JComboBox<String> comboEstado;
    private JTextField campoBuscar;
    private JButton botonBuscar;
    private JScrollPane scrollLista;
    private JTextArea areaDetalle;
    private JButton botonPagar;

    private ArrayList<Recibo> visibles = new ArrayList<>();
    private Recibo reciboSeleccionado;

    public PanelRecibos(Clinica clinica, Runnable alGuardar) {
        this.clinica = clinica;
        this.alGuardar = alGuardar;
        setLayout(new BorderLayout(0, 16));
        setBackground(Estilo.FONDO);
        setBorder(new EmptyBorder(24, 28, 24, 28));
        add(PanelInicio.encabezado("Recibos", "Consulta los recibos y registra el pago"), BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(0, 14));
        centro.setOpaque(false);
        
        // Filtros
        comboEstado = new JComboBox<>(new String[]{"Todos", "Pendientes", "Pagados"});
        campoBuscar = PanelInicio.campo();
        campoBuscar.setColumns(16);
        botonBuscar = PanelInicio.boton("Buscar");
        JPanel filtros = Estilo.tarjeta(new FlowLayout(FlowLayout.LEFT, 12, 4));
        filtros.add(new JLabel("Estado:"));
        filtros.add(comboEstado);
        filtros.add(new JLabel("Buscar recibo o tutor:"));
        filtros.add(campoBuscar);
        filtros.add(botonBuscar);
        centro.add(filtros, BorderLayout.NORTH);

        JPanel cuerpo = new JPanel(new GridLayout(1, 2, 14, 0));
        cuerpo.setOpaque(false);

        // Lista de recibos
        JPanel lista = Estilo.tarjeta(new BorderLayout(0, 10));
        lista.add(Estilo.subtitulo("Recibos"), BorderLayout.NORTH);
        scrollLista = new JScrollPane();
        lista.add(scrollLista, BorderLayout.CENTER);

        // Detalle
        JPanel detalle = Estilo.tarjeta(new BorderLayout(0, 10));
        detalle.add(Estilo.subtitulo("Detalle del recibo"), BorderLayout.NORTH);
        areaDetalle = PanelInicio.area("");
        areaDetalle.setFont(new Font("Monospaced", Font.PLAIN, 13));
        detalle.add(new JScrollPane(areaDetalle), BorderLayout.CENTER);
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        acciones.setOpaque(false);
        botonPagar = PanelInicio.boton("Registrar pago");
        acciones.add(botonPagar);
        detalle.add(acciones, BorderLayout.SOUTH);

        cuerpo.add(lista);
        cuerpo.add(detalle);
        centro.add(cuerpo, BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);

        botonBuscar.addActionListener(e -> actualizarLista());
        campoBuscar.addActionListener(e -> actualizarLista());
        comboEstado.addActionListener(e -> actualizarLista());
        botonPagar.addActionListener(e -> pagar());

        actualizarLista();
    }
    /**
     * Reconstruye la lista aplicando el filtro de estado y el texto de
     * búsqueda. Los recibos los provee la clínica; aquí solo se filtra la vista.
     */
    public void actualizarLista() {
        String estado = (String) comboEstado.getSelectedItem();
        String texto = campoBuscar.getText().trim().toLowerCase();
        visibles = new ArrayList<>();
        for (Recibo r : clinica.getRecibos()) {
            if ("Pendientes".equals(estado) && r.getPagado()) continue;
            if ("Pagados".equals(estado) && !r.getPagado()) continue;
            if (!texto.isEmpty()) {
                String enRecibo = (r.getNumeroRecibo() + " " + r.getTutor().getNombre()).toLowerCase();
                if (!enRecibo.contains(texto)) continue;
            }
            visibles.add(r);
        }
        String[] encabezados = {"Número", "Tutor", "Mascota", "Total", "Estado"};
        Object[][] datos = new Object[visibles.size()][5];
        for (int i = 0; i < visibles.size(); i++) {
            Recibo r = visibles.get(i);
            datos[i][0] = r.getNumeroRecibo();
            datos[i][1] = r.getTutor().getNombre();
            datos[i][2] = r.getMascota().getNombre();
            datos[i][3] = "$ " + r.getTotalFinal();
            datos[i][4] = r.getPagado() ? "Pagado" : "Pendiente";
        }
        JTable tabla = new JTable(datos, encabezados);
        Estilo.tabla(tabla, scrollLista);
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int fila = tabla.getSelectedRow();
                mostrarDetalle(fila >= 0 && fila < visibles.size() ? visibles.get(fila) : null);
            }
        });
        scrollLista.setViewportView(tabla);

        // Mantener el detalle solo si el recibo sigue visible
        if (reciboSeleccionado != null && !visibles.contains(reciboSeleccionado)) {
            mostrarDetalle(null);
        }
    }
    private void mostrarDetalle(Recibo recibo) {
        reciboSeleccionado = recibo;
        if (recibo == null) {
            areaDetalle.setText("");
            botonPagar.setEnabled(false);
            return;
        }
        areaDetalle.setText(recibo.imprimirRecibo());
        areaDetalle.setCaretPosition(0);
        botonPagar.setEnabled(!recibo.getPagado());
    }
    /**
     * Listener: delega el pago en el recibo seleccionado. Si ya está pagado,
     * el modelo lanza la excepción y aquí solo se muestra el mensaje.
     */
    private void pagar() {
        if (reciboSeleccionado == null) {
            JOptionPane.showMessageDialog(this,
                    "Selecciona un recibo en la lista.",
                    "Sin selección", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        try {
            reciboSeleccionado.pagar();
            Recibo pagado = reciboSeleccionado;
            alGuardar.run();
            actualizarLista();
            mostrarDetalle(pagado);
            JOptionPane.showMessageDialog(this,
                    "Recibo " + pagado.getNumeroRecibo() + " pagado.\n"
                            + "Puntos de fidelidad del tutor: " + pagado.getTutor().getPuntosFidelidad(),
                    "Pago registrado", JOptionPane.INFORMATION_MESSAGE);
        } catch (ClinicaException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "No se pudo registrar el pago", JOptionPane.ERROR_MESSAGE);
        }
    }
}
