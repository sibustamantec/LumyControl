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
    private PanelInventario panelInventario;
    private PanelGastoInsumos panelGastoInsumos;

    public VentanaPrincipal(Clinica clinica) {
        setTitle("LumyControl - Gestión veterinaria");
        setSize(1180, 720);
        setLocation(80, 40);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        panelInventario = new PanelInventario(clinica);
        panelGastoInsumos = new PanelGastoInsumos(clinica);

        cartas = new CardLayout();
        panelContenido = new JPanel(cartas);
        panelContenido.add(panelInventario, "Inventario");
        panelContenido.add(panelGastoInsumos, "Gasto de insumos");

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
