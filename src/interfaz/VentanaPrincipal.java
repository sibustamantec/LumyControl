package interfaz;
import java.awt.*;
import javax.swing.*;
import modelo.*;

import servicio.Clinica;

// Ventana principal: menú a la izquierda y la pantalla activa al centro. 
public class VentanaPrincipal extends JFrame {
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
        setTitle("LumyControl - Gestión veterinaria");
        setSize(1180, 720);
        setLocation(80, 40);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        panelCatalogoServicios = new PanelCatalogoServicios();
        panelCierreDia = new PanelCierreDia();
        panelGastoInsumos = new PanelGastoInsumos(clinica);
        panelHistoriaClinica = new PanelHistoriaClinica();
        panelInicio = new PanelInicio();
        panelInventario = new PanelInventario(clinica);
        panelJaulas = new PanelJaulas();
        panelNuevaConsulta = new PanelNuevaConsulta();
        panelRecibos = new PanelRecibos();
        panelRegistrarPaciente = new PanelRegistrarPaciente();
        panelTutores = new PanelTutores();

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

        mostrar("Inventario");
    }

    public void mostrar(String nombre) {
        if (nombre.equals("Inventario")) {
            panelInventario.actualizarTabla();
        } else if (nombre.equals("Gasto de insumos")) {
            panelGastoInsumos.actualizar();
        }
        cartas.show(panelContenido, nombre);
        panelMenu.marcar(nombre);
    }
}
