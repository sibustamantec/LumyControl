package interfaz;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import modelo.Mascota;
import modelo.Tutor;
import servicio.Clinica;

/**
 * Pantalla de búsqueda y consulta de tutores.
 * La interfaz solo pide el dato y delega la búsqueda en {@link Clinica};
 * luego muestra la información. No contiene reglas de negocio.
 */
public class PanelTutores extends JPanel {
    private final Clinica clinica;

    private JTextField campoBuscar;
    private JButton botonBuscar;

    private JTextField campoDocumento;
    private JTextField campoNombre;
    private JTextField campoTelefono;
    private JTextField campoCorreo;
    private JTextField campoDireccion;

    private JScrollPane scrollMascotas;

    public PanelTutores(Clinica clinica) {
        this.clinica = clinica;
        setLayout(new BorderLayout(0, 16));
        setBackground(Estilo.FONDO);
        setBorder(new EmptyBorder(24, 28, 24, 28));
        add(PanelInicio.encabezado("Tutores", "Consulta un tutor y sus mascotas"), BorderLayout.NORTH);

        JPanel contenido = new JPanel(new BorderLayout(0, 14));
        contenido.setOpaque(false);

        // Barra de búsqueda
        campoBuscar = PanelInicio.campo();
        botonBuscar = PanelInicio.boton("Buscar");
        JPanel buscar = Estilo.tarjeta(new BorderLayout(10, 0));
        buscar.add(new JLabel("Buscar tutor (documento)"), BorderLayout.WEST);
        buscar.add(campoBuscar, BorderLayout.CENTER);
        buscar.add(botonBuscar, BorderLayout.EAST);
        contenido.add(buscar, BorderLayout.NORTH);

        JPanel dos = new JPanel(new GridLayout(1, 2, 14, 0));
        dos.setOpaque(false);

        // Información del tutor
        JPanel datos = Estilo.tarjeta(new BorderLayout(0, 10));
        datos.add(Estilo.subtitulo("Información del tutor"), BorderLayout.NORTH);
        campoDocumento = campoSoloLectura();
        campoNombre = campoSoloLectura();
        campoTelefono = campoSoloLectura();
        campoCorreo = campoSoloLectura();
        campoDireccion = campoSoloLectura();
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 12));
        form.setBackground(Color.WHITE);
        agregarFila(form, "Documento", campoDocumento);
        agregarFila(form, "Nombre completo", campoNombre);
        agregarFila(form, "Teléfono", campoTelefono);
        agregarFila(form, "Correo", campoCorreo);
        agregarFila(form, "Dirección", campoDireccion);
        datos.add(form, BorderLayout.CENTER);

        // Mascotas del tutor
        JPanel mascotas = Estilo.tarjeta(new BorderLayout(0, 10));
        mascotas.add(Estilo.subtitulo("Mascotas"), BorderLayout.NORTH);
        scrollMascotas = new JScrollPane();
        mascotas.add(scrollMascotas, BorderLayout.CENTER);

        dos.add(datos);
        dos.add(mascotas);
        contenido.add(dos, BorderLayout.CENTER);
        add(contenido, BorderLayout.CENTER);

        limpiar();

        botonBuscar.addActionListener(e -> buscarTutor());
        campoBuscar.addActionListener(e -> buscarTutor());
    }
    private JTextField campoSoloLectura() {
        JTextField f = PanelInicio.campo();
        f.setEditable(false);
        return f;
    }
    private void agregarFila(JPanel contenedor, String etiqueta, JTextField campo) {
        contenedor.add(new JLabel(etiqueta));
        contenedor.add(campo);
    }
    /**
     * Listener del botón: recoge el documento, pide la búsqueda a la clínica
     * y muestra el resultado. La búsqueda la resuelve {@link Clinica}.
     */
    private void buscarTutor() {
        String documento = campoBuscar.getText().trim();
        if (documento.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Escribe el documento del tutor a buscar.",
                    "Falta el dato", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Tutor tutor = clinica.buscarTutor(documento);
        if (tutor == null) {
            limpiar();
            JOptionPane.showMessageDialog(this,
                    "No se encontró un tutor con el documento " + documento + ".",
                    "Tutor no encontrado", JOptionPane.WARNING_MESSAGE);
            return;
        }
        mostrarTutor(tutor);
    }
    private void mostrarTutor(Tutor tutor) {
        campoDocumento.setText(tutor.getDocumento());
        campoNombre.setText(tutor.getNombre());
        campoTelefono.setText(tutor.getTelefono());
        campoCorreo.setText(tutor.getCorreo());
        campoDireccion.setText(tutor.getDireccion());

        String[] encabezados = {"Nombre", "Especie", "Raza", "Microchip"};
        java.util.ArrayList<Mascota> lista = tutor.getMascotas();
        Object[][] datos = new Object[lista.size()][4];
        for (int i = 0; i < lista.size(); i++) {
            Mascota m = lista.get(i);
            datos[i][0] = m.getNombre();
            datos[i][1] = m.getEspecie();
            datos[i][2] = m.getRaza();
            datos[i][3] = m.getMicrochip();
        }
        JTable tabla = new JTable(datos, encabezados);
        Estilo.tabla(tabla, scrollMascotas);
        scrollMascotas.setViewportView(tabla);
    }
    private void limpiar() {
        campoDocumento.setText("");
        campoNombre.setText("");
        campoTelefono.setText("");
        campoCorreo.setText("");
        campoDireccion.setText("");
        JTable vacia = new JTable(new Object[0][4],
                new String[]{"Nombre", "Especie", "Raza", "Microchip"});
        Estilo.tabla(vacia, scrollMascotas);
        scrollMascotas.setViewportView(vacia);
    }
}
