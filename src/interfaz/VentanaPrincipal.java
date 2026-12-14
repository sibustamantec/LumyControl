package interfaz;

import java.awt.*;
import javax.swing.*;
import modelo.*;
import servicio.Clinica;
import persistencia.GestorPersistencia;
import excepciones.PersistenciaException;

// Ventana principal: menú a la izquierda y la pantalla activa al centro.
public class VentanaPrincipal extends JFrame {
    private final Clinica clinica;
    // Los paneles llaman a esto tras una operación exitosa; la ventana decide
    // cómo persistir. Así la interfaz no conoce los detalles de persistencia.
    private final Runnable alGuardar = this::guardarDatos;

    private PanelMenu panelMenu;
    private JPanel panelContenido;
    private CardLayout cartas;
    private PanelCatalogoServicios panelCatalogoServicios;
    private PanelCierreDia panelCierreDia;
    private PanelGastoInsumos panelGastoInsumos;
    private PanelHistoriaClinica panelHistoriaClinica;
    private PanelInicio panelInicio;
    private PanelInventario panelInventario;
    private PanelJaulas panelJaulas;
    private PanelNuevaConsulta panelNuevaConsulta;
    private PanelRecibos panelRecibos;
    private PanelRegistrarPaciente panelRegistrarPaciente;
    private PanelTutores panelTutores;


    public VentanaPrincipal(Clinica clinica) {
        this.clinica = clinica;
        setTitle("LumyControl - Gestión veterinaria");
        setSize(1180, 720);
        setLocation(80, 40);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Los paneles que solo consultan no reciben el callback; los que
        // escriben datos reciben alGuardar para persistir tras cada operación.
        panelCatalogoServicios = new PanelCatalogoServicios(clinica, alGuardar);
        panelCierreDia = new PanelCierreDia(clinica, alGuardar);
        panelGastoInsumos = new PanelGastoInsumos(clinica, alGuardar);
        panelHistoriaClinica = new PanelHistoriaClinica(clinica);
        panelInicio = new PanelInicio(clinica);
        panelInventario = new PanelInventario(clinica, alGuardar);
        panelJaulas = new PanelJaulas(clinica, alGuardar);
        panelNuevaConsulta = new PanelNuevaConsulta(clinica, alGuardar);
        panelRecibos = new PanelRecibos(clinica, alGuardar);
        panelRegistrarPaciente = new PanelRegistrarPaciente(clinica, alGuardar);
        panelTutores = new PanelTutores(clinica);

        cartas = new CardLayout();
        panelContenido = new JPanel(cartas);
        panelContenido.add(panelInicio, "Inicio");
        panelContenido.add(panelRegistrarPaciente, "Registrar Paciente");
        panelContenido.add(panelNuevaConsulta, "Nueva Consulta");
        panelContenido.add(panelHistoriaClinica, "Historia Clinica");
        panelContenido.add(panelTutores, "Tutores");
        panelContenido.add(panelJaulas, "Jaulas");
        panelContenido.add(panelRecibos, "Recibos");
        panelContenido.add(panelInventario, "Inventario");
        panelContenido.add(panelCatalogoServicios, "Catálogo de servicios");
        panelContenido.add(panelGastoInsumos, "Gasto de insumos");
        panelContenido.add(panelCierreDia, "Cierre del día");

        panelMenu = new PanelMenu(this);

        add(panelMenu, BorderLayout.WEST);
        add(panelContenido, BorderLayout.CENTER);

        mostrar("Inicio");
    }
    public void mostrar(String nombre) {
        if (nombre.equals("Inicio")) {
            panelInicio.actualizar();
        } else if (nombre.equals("Inventario")) {
            panelInventario.actualizarTabla();
        } else if (nombre.equals("Gasto de insumos")) {
            panelGastoInsumos.actualizar();
        } else if (nombre.equals("Jaulas")) {
            panelJaulas.actualizarMatriz();
        } else if (nombre.equals("Cierre del día")) {
            panelCierreDia.actualizarResumen();
        } else if (nombre.equals("Catálogo de servicios")) {
            panelCatalogoServicios.actualizarTabla();
        } else if (nombre.equals("Recibos")) {
            panelRecibos.actualizarLista();
        }
        cartas.show(panelContenido, nombre);
        panelMenu.marcar(nombre);
    }
    /**
     * Punto único de persistencia de la interfaz. Los paneles lo invocan
     * mediante el callback {@code alGuardar} tras una operación exitosa.
     */
    public void guardarDatos() {
        try {
            GestorPersistencia.guardar(clinica);
        } catch (PersistenciaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "No se pudieron guardar los datos", JOptionPane.ERROR_MESSAGE);
        }
    }
}
