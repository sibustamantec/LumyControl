package app;

import excepciones.PersistenciaException;
import interfaz.VentanaPrincipal;
import persistencia.GestorPersistencia;
import servicio.Clinica;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Punto de entrada de LumyControl.
 * La aplicación funciona únicamente con la interfaz gráfica (Swing): carga los
 * datos persistidos, abre la ventana principal y los vuelve a guardar al cerrar.
 */
public class Main {

    private static final Clinica clinica = new Clinica();

    public static void main(String[] args) {
        try {
            GestorPersistencia.cargar(clinica);
        } catch (PersistenciaException e) {
            // Si la carga falla, se avisa y se sale para no sobrescribir los
            // archivos con datos a medias.
            JOptionPane.showMessageDialog(null, e.getMessage(),
                    "No se pudieron cargar los datos", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
        SwingUtilities.invokeLater(Main::abrirVentana);
    }

    private static void abrirVentana() {
        VentanaPrincipal ventana = new VentanaPrincipal(clinica);
        ventana.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        ventana.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent ev) {
                try {
                    GestorPersistencia.guardar(clinica);
                    System.exit(0);
                } catch (PersistenciaException e) {
                    JOptionPane.showMessageDialog(ventana, e.getMessage(),
                            "No se pudo guardar", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        ventana.setVisible(true);
    }
}
