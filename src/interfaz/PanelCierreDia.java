package interfaz;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import servicio.Clinica;
/**
 * Resumen de cierre de jornada.
 * La interfaz solo pide el resumen a {@link Clinica} y lo muestra, y delega el
 * inicio de un nuevo día en el servicio. Todo el cómputo del cierre (ventas,
 * utilidad, insumos, stock bajo) vive en {@link Clinica#generarCierreDelDia()}.
 */
public class PanelCierreDia extends JPanel {
    private final Clinica clinica;
    private final Runnable alGuardar;

    private JTextArea areaResumen;
    private JButton botonActualizar;
    private JButton botonCerrarJornada;

    public PanelCierreDia(Clinica clinica, Runnable alGuardar) {
        this.clinica = clinica;
        this.alGuardar = alGuardar;
        setLayout(new BorderLayout(0, 16));
        setBackground(Estilo.FONDO);
        setBorder(new EmptyBorder(24, 28, 24, 28));
        add(PanelInicio.encabezado("Cierre del día", "Resumen de la jornada"), BorderLayout.NORTH);

        areaResumen = PanelInicio.area("");
        areaResumen.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JPanel tarjeta = Estilo.tarjeta(new BorderLayout(0, 10));
        tarjeta.add(Estilo.subtitulo("Resumen de la jornada"), BorderLayout.NORTH);
        tarjeta.add(new JScrollPane(areaResumen), BorderLayout.CENTER);
        add(tarjeta, BorderLayout.CENTER);

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pie.setOpaque(false);
        botonActualizar = PanelInicio.boton("Actualizar resumen");
        botonCerrarJornada = PanelInicio.boton("Cerrar jornada");
        pie.add(botonActualizar);
        pie.add(botonCerrarJornada);
        add(pie, BorderLayout.SOUTH);

        botonActualizar.addActionListener(e -> actualizarResumen());
        botonCerrarJornada.addActionListener(e -> cerrarJornada());

        actualizarResumen();
    }
    /** Pide el resumen ya calculado a la clínica y lo muestra tal cual. */
    public void actualizarResumen() {
        areaResumen.setText(clinica.generarCierreDelDia());
        areaResumen.setCaretPosition(0);
    }
    /**
     * Listener: confirma con el usuario y delega en la clínica el inicio de un
     * nuevo día. El panel no decide qué se limpia; eso lo hace el servicio.
     */
    private void cerrarJornada() {
        int opcion = JOptionPane.showConfirmDialog(this,
                "Esto inicia un nuevo día y limpia las consultas e insumos de la jornada.\n"
                        + "¿Ya revisaste el cierre y deseas continuar?",
                "Cerrar jornada", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }
        clinica.iniciarNuevoDia();
        alGuardar.run();
        actualizarResumen();
        JOptionPane.showMessageDialog(this,
                "Nuevo día iniciado.",
                "Jornada cerrada", JOptionPane.INFORMATION_MESSAGE);
    }
}
