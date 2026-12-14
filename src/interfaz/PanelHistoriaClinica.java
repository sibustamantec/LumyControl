package interfaz;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import modelo.HistoriaClinica;
import modelo.Mascota;
import servicio.Clinica;

/**
 * Consulta de historias clínicas.
 * La interfaz pide la mascota y su historia a {@link Clinica} y muestra el
 * resultado. La búsqueda y el armado de la historia (resumida/completa) viven
 * en el servicio y en el modelo; el panel no contiene reglas de negocio.
 */
public class PanelHistoriaClinica extends JPanel {
    private final Clinica clinica;

    private JTextField campoBuscar;
    private JButton botonBuscar;
    private JRadioButton radioResumida;
    private JRadioButton radioCompleta;

    private JTextField campoNombre;
    private JTextField campoEspecie;
    private JTextField campoRaza;
    private JTextField campoSexo;
    private JTextField campoMicrochip;
    private JTextField campoTutor;

    private JTextArea areaHistoria;

    private Mascota mascotaActual;

    public PanelHistoriaClinica(Clinica clinica) {
        this.clinica = clinica;
        setLayout(new BorderLayout(0, 16));
        setBackground(Estilo.FONDO);
        setBorder(new EmptyBorder(24, 28, 24, 28));
        add(PanelInicio.encabezado("Historia clínica", "Busca la mascota por microchip o nombre"), BorderLayout.NORTH);

        JPanel principal = new JPanel(new BorderLayout(0, 14));
        principal.setOpaque(false);

        // Búsqueda + selector de modo
        campoBuscar = PanelInicio.campo();
        botonBuscar = PanelInicio.boton("Buscar");
        radioResumida = new JRadioButton("Resumida", true);
        radioCompleta = new JRadioButton("Completa");
        ButtonGroup grupo = new ButtonGroup();
        grupo.add(radioResumida);
        grupo.add(radioCompleta);
        for (JRadioButton r : new JRadioButton[]{radioResumida, radioCompleta}) {
            r.setOpaque(false);
            r.setFont(Estilo.NEGRITA);
            r.setForeground(Estilo.TEXTO);
            r.setFocusPainted(false);
        }
        JPanel modo = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        modo.setOpaque(false);
        modo.add(radioResumida);
        modo.add(radioCompleta);

        JPanel busqueda = Estilo.tarjeta(new BorderLayout(10, 8));
        busqueda.add(new JLabel("Buscar por microchip o nombre"), BorderLayout.WEST);
        busqueda.add(campoBuscar, BorderLayout.CENTER);
        busqueda.add(botonBuscar, BorderLayout.EAST);
        busqueda.add(modo, BorderLayout.SOUTH);
        principal.add(busqueda, BorderLayout.NORTH);

        // Datos del paciente
        JPanel datos = Estilo.tarjeta(new BorderLayout(0, 10));
        datos.add(Estilo.subtitulo("Datos del paciente"), BorderLayout.NORTH);
        campoNombre = campoSoloLectura();
        campoEspecie = campoSoloLectura();
        campoRaza = campoSoloLectura();
        campoSexo = campoSoloLectura();
        campoMicrochip = campoSoloLectura();
        campoTutor = campoSoloLectura();
        JPanel form = new JPanel(new GridLayout(0, 4, 8, 10));
        form.setBackground(Color.WHITE);
        agregarFila(form, "Nombre", campoNombre);
        agregarFila(form, "Especie", campoEspecie);
        agregarFila(form, "Raza", campoRaza);
        agregarFila(form, "Sexo", campoSexo);
        agregarFila(form, "Microchip", campoMicrochip);
        agregarFila(form, "Tutor", campoTutor);
        datos.add(form, BorderLayout.CENTER);

        // Historia (texto)
        JPanel historial = Estilo.tarjeta(new BorderLayout(0, 10));
        historial.add(Estilo.subtitulo("Consultas"), BorderLayout.NORTH);
        areaHistoria = PanelInicio.area("");
        areaHistoria.setFont(new Font("Monospaced", Font.PLAIN, 13));
        historial.add(new JScrollPane(areaHistoria), BorderLayout.CENTER);

        JPanel apilado = new JPanel(new BorderLayout(0, 14));
        apilado.setOpaque(false);
        apilado.add(datos, BorderLayout.NORTH);
        apilado.add(historial, BorderLayout.CENTER);
        principal.add(apilado, BorderLayout.CENTER);

        add(principal, BorderLayout.CENTER);
        limpiar();
        botonBuscar.addActionListener(e -> buscar());
        campoBuscar.addActionListener(e -> buscar());
        radioResumida.addActionListener(e -> mostrarHistoria());
        radioCompleta.addActionListener(e -> mostrarHistoria());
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
     * Listener: recoge el dato y pide la búsqueda a la clínica. Si hay una sola
     * coincidencia la usa; si hay varias, deja elegir. La búsqueda es del servicio.
     */
    private void buscar() {
        String dato = campoBuscar.getText().trim();
        if (dato.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Escribe el microchip o nombre de la mascota.",
                    "Falta el dato", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Mascota m = clinica.buscarMascota(dato);
        if (m == null) {
            ArrayList<Mascota> coincidencias = clinica.buscarMascotasParcial(dato);
            if (coincidencias.isEmpty()) {
                limpiar();
                JOptionPane.showMessageDialog(this,
                        "No se encontró ninguna mascota con ese dato.",
                        "Sin resultados", JOptionPane.WARNING_MESSAGE);
                return;
            } else if (coincidencias.size() == 1) {
                m = coincidencias.get(0);
            } else {
                String[] etiquetas = new String[coincidencias.size()];
                for (int i = 0; i < coincidencias.size(); i++) {
                    Mascota c = coincidencias.get(i);
                    etiquetas[i] = c.getNombre() + " (microchip: "
                            + (c.getMicrochip() == null || c.getMicrochip().isEmpty() ? "—" : c.getMicrochip()) + ")";
                }
                String elegida = (String) JOptionPane.showInputDialog(this,
                        "Hay varias coincidencias. Elige una:",
                        "Seleccionar mascota", JOptionPane.QUESTION_MESSAGE, null,
                        etiquetas, etiquetas[0]);
                if (elegida == null) {
                    return;
                }
                int indice = java.util.Arrays.asList(etiquetas).indexOf(elegida);
                m = coincidencias.get(indice);
            }
        }
        mascotaActual = m;
        mostrarDatos(m);
        mostrarHistoria();
    }
    private void mostrarDatos(Mascota m) {
        campoNombre.setText(m.getNombre());
        campoEspecie.setText(m.getEspecie());
        campoRaza.setText(m.getRaza());
        campoSexo.setText(m.getSexo());
        campoMicrochip.setText(m.getMicrochip());
        campoTutor.setText(m.getTutor() != null ? m.getTutor().getNombre() : "");
    }
    /**
     * Pide a la clínica la historia de la mascota actual y muestra la versión
     * (resumida o completa) que arma el modelo. El panel no construye el texto.
     */
    private void mostrarHistoria() {
        if (mascotaActual == null) {
            return;
        }
        HistoriaClinica historia = clinica.getHistoria(mascotaActual);
        areaHistoria.setText(radioCompleta.isSelected()
                ? historia.historiaCompleta()
                : historia.historiaSencilla());
        areaHistoria.setCaretPosition(0);
    }
    private void limpiar() {
        mascotaActual = null;
        for (JTextField c : new JTextField[]{campoNombre, campoEspecie, campoRaza, campoSexo, campoMicrochip, campoTutor}) {
            c.setText("");
        }
        areaHistoria.setText("");
    }
}
