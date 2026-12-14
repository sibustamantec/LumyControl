package interfaz;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import modelo.Jaula;
import modelo.Mascota;
import servicio.Clinica;
import excepciones.ClinicaException;

/**
 * Matriz de jaulas (2 filas x 5 columnas).
 * La interfaz muestra el estado y delega cada acción (consultar, hospitalizar,
 * dar de alta, adecuar) en {@link Clinica}. No contiene reglas de negocio:
 * la disponibilidad y los cambios de estado los decide el modelo/servicio.
 */
public class PanelJaulas extends JPanel {
    private final Clinica clinica;
    private final Runnable alGuardar;

    private JPanel matriz;
    private JButton[][] celdas;
    private int filaSeleccionada = -1;
    private int columnaSeleccionada = -1;

    private JLabel etiquetaSeleccion;
    private JTextField campoPaciente;
    private JButton botonConsultar;
    private JButton botonHospitalizar;
    private JButton botonDarAlta;
    private JButton botonAdecuar;

    public PanelJaulas(Clinica clinica, Runnable alGuardar) {
        this.clinica = clinica;
        this.alGuardar = alGuardar;
        setLayout(new BorderLayout(0, 16));
        setBackground(Estilo.FONDO);
        setBorder(new EmptyBorder(24, 28, 24, 28));
        add(PanelInicio.encabezado("Matriz de jaulas", "Selecciona una posición para consultarla o modificarla"), BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(0, 14));
        centro.setOpaque(false);

        JPanel leyenda = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 4));
        leyenda.setOpaque(false);
        leyenda.add(new JLabel("● Libre"));
        leyenda.add(new JLabel("● Ocupada"));
        leyenda.add(new JLabel("● Sin adecuar"));
        centro.add(leyenda, BorderLayout.NORTH);

        int filas = clinica.getCantidadFilasJaulas();
        int columnas = clinica.getCantidadColumnasJaulas();
        matriz = new JPanel(new GridLayout(filas, columnas, 14, 14));
        matriz.setOpaque(false);
        celdas = new JButton[filas][columnas];
        for (int i = 0; i < filas; i++) {
            for (int j = 0; j < columnas; j++) {
                final int fila = i;
                final int columna = j;
                JButton celda = new JButton();
                celda.setFocusPainted(false);
                celda.setHorizontalAlignment(SwingConstants.CENTER);
                celda.addActionListener(e -> seleccionar(fila, columna));
                celdas[i][j] = celda;
                matriz.add(celda);
            }
        }
        JScrollPane scrollMatriz = new JScrollPane(matriz,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollMatriz.setOpaque(false);
        scrollMatriz.getViewport().setOpaque(false);
        scrollMatriz.setBorder(null);
        centro.add(scrollMatriz, BorderLayout.CENTER);

        // Barra de acciones
        etiquetaSeleccion = new JLabel("Jaula seleccionada: —");
        campoPaciente = PanelInicio.campo();
        campoPaciente.setColumns(14);
        botonConsultar = PanelInicio.boton("Consultar");
        botonHospitalizar = PanelInicio.boton("Hospitalizar");
        botonDarAlta = PanelInicio.boton("Dar de alta");
        botonAdecuar = PanelInicio.boton("Adecuar");

        // Fila superior: selección y paciente. Fila inferior: botones de acción.
        JPanel fila1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        fila1.setOpaque(false);
        fila1.add(etiquetaSeleccion);
        fila1.add(new JLabel("Paciente (microchip o nombre)"));
        fila1.add(campoPaciente);

        JPanel fila2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        fila2.setOpaque(false);
        fila2.add(botonConsultar);
        fila2.add(botonHospitalizar);
        fila2.add(botonDarAlta);
        fila2.add(botonAdecuar);

        JPanel detalle = Estilo.tarjeta(new GridLayout(2, 1, 0, 10));
        detalle.add(fila1);
        detalle.add(fila2);
        centro.add(detalle, BorderLayout.SOUTH);

        add(centro, BorderLayout.CENTER);

        botonConsultar.addActionListener(e -> consultar());
        botonHospitalizar.addActionListener(e -> hospitalizar());
        botonDarAlta.addActionListener(e -> darAlta());
        botonAdecuar.addActionListener(e -> adecuar());

        actualizarMatriz();
    }
    private void seleccionar(int fila, int columna) {
        filaSeleccionada = fila;
        columnaSeleccionada = columna;
        etiquetaSeleccion.setText("Jaula seleccionada: [" + (fila + 1) + "," + (columna + 1) + "]");
        actualizarMatriz();
    }
    /** Redibuja cada celda a partir del estado real que mantiene la clínica. */
    public void actualizarMatriz() {
        for (int i = 0; i < celdas.length; i++) {
            for (int j = 0; j < celdas[i].length; j++) {
                Jaula jaula = clinica.buscarJaula(i, j);
                JButton celda = celdas[i][j];
                String estado = jaula.getEstado();
                Mascota paciente = jaula.getPaciente();
                String pos = "[" + (i + 1) + "," + (j + 1) + "]";
                String nombre = paciente != null ? paciente.getNombre() : "—";
                celda.setText("<html><center>" + pos + "<br>" + estado + "<br>" + nombre + "</center></html>");
                celda.setBackground(colorEstado(estado));
                celda.setForeground(Estilo.TEXTO);
                boolean seleccionada = (i == filaSeleccionada && j == columnaSeleccionada);
                celda.setBorder(seleccionada
                        ? new LineBorder(Estilo.PRIMARIO, 3)
                        : new LineBorder(Estilo.BORDE, 1));
            }
        }
    }
    private Color colorEstado(String estado) {
        switch (estado.toLowerCase()) {
            case "libre": return new Color(0xDCFCE7);
            case "ocupada": return new Color(0xFEE2E2);
            case "sin adecuar": return new Color(0xFEF3C7);
            default: return Color.WHITE;
        }
    }
    private boolean haySeleccion() {
        if (filaSeleccionada < 0 || columnaSeleccionada < 0) {
            JOptionPane.showMessageDialog(this,
                    "Selecciona primero una jaula en la matriz.",
                    "Sin selección", JOptionPane.INFORMATION_MESSAGE);
            return false;
        }
        return true;
    }
    /**
     * Cada listener solo recoge la selección (y el paciente si aplica) y
     * delega en la clínica; luego muestra el mensaje que esta devuelve o el
     * error que lanza. Las validaciones de estado viven en el modelo/servicio.
     */
    private void consultar() {
        if (!haySeleccion()) return;
        try {
            String info = clinica.consultarJaula(filaSeleccionada, columnaSeleccionada);
            JOptionPane.showMessageDialog(this, info, "Jaula", JOptionPane.INFORMATION_MESSAGE);
        } catch (ClinicaException ex) {
            mostrarError(ex);
        }
    }
    private void hospitalizar() {
        if (!haySeleccion()) return;
        String dato = campoPaciente.getText().trim();
        if (dato.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Escribe el microchip o nombre del paciente a hospitalizar.",
                    "Falta el paciente", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Mascota paciente = clinica.buscarMascota(dato);
        if (paciente == null) {
            JOptionPane.showMessageDialog(this,
                    "No se encontró una mascota con ese dato.",
                    "Paciente no encontrado", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            String msg = clinica.hospitalizarPaciente(paciente, filaSeleccionada, columnaSeleccionada);
            alGuardar.run();
            actualizarMatriz();
            JOptionPane.showMessageDialog(this, msg, "Hospitalización", JOptionPane.INFORMATION_MESSAGE);
        } catch (ClinicaException ex) {
            mostrarError(ex);
        }
    }
    private void darAlta() {
        String dato = campoPaciente.getText().trim();
        if (dato.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Escribe el microchip o nombre del paciente a dar de alta.",
                    "Falta el paciente", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Mascota paciente = clinica.buscarMascota(dato);
        if (paciente == null) {
            JOptionPane.showMessageDialog(this,
                    "No se encontró una mascota con ese dato.",
                    "Paciente no encontrado", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            String msg = clinica.darAltaPaciente(paciente);
            alGuardar.run();
            actualizarMatriz();
            JOptionPane.showMessageDialog(this, msg, "Alta", JOptionPane.INFORMATION_MESSAGE);
        } catch (ClinicaException ex) {
            mostrarError(ex);
        }
    }
    private void adecuar() {
        if (!haySeleccion()) return;
        try {
            String msg = clinica.adecuarJaula(filaSeleccionada, columnaSeleccionada);
            alGuardar.run();
            actualizarMatriz();
            JOptionPane.showMessageDialog(this, msg, "Adecuar", JOptionPane.INFORMATION_MESSAGE);
        } catch (ClinicaException ex) {
            mostrarError(ex);
        }
    }
    private void mostrarError(ClinicaException ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo completar", JOptionPane.ERROR_MESSAGE);
    }
}
