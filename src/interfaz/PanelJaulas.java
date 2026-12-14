package interfaz;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Matriz visual de jaulas. Los estados son ilustrativos. */
public class PanelJaulas extends JPanel {
    public PanelJaulas() {
        setLayout(new BorderLayout(0, 16)); setBackground(Estilo.FONDO); setBorder(new EmptyBorder(24, 28, 24, 28));
        add(PanelInicio.encabezado("Matriz de jaulas", "Selecciona una posición para consultarla o modificarla"), BorderLayout.NORTH);
        JPanel centro = new JPanel(new BorderLayout(0, 14)); centro.setOpaque(false);
        JPanel leyenda = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 4)); leyenda.setOpaque(false); leyenda.add(new JLabel("● Libre")); leyenda.add(new JLabel("● Ocupada")); leyenda.add(new JLabel("● Sin adecuar")); centro.add(leyenda, BorderLayout.NORTH);
        JPanel matriz = new JPanel(new GridLayout(3, 4, 14, 14)); matriz.setOpaque(false);
        String[] posiciones = {"A1", "A2", "A3", "A4", "B1", "B2", "B3", "B4", "C1", "C2", "C3", "C4"};
        String[] estados = {"Libre", "Ocupada", "Libre", "Libre", "Libre", "Libre", "Sin adecuar", "Libre", "Libre", "Libre", "Libre", "Libre"};
        for (int i = 0; i < posiciones.length; i++) { JPanel tarjeta = Estilo.tarjeta(new GridLayout(3, 1, 0, 6)); JLabel id = new JLabel(posiciones[i], SwingConstants.CENTER); id.setFont(Estilo.SUBTITULO); JLabel estado = new JLabel(estados[i], SwingConstants.CENTER); estado.setForeground(Estilo.TEXTO_SUAVE); tarjeta.add(id); tarjeta.add(estado); tarjeta.add(new JLabel(estados[i].equals("Ocupada") ? "[Nombre mascota]" : "—", SwingConstants.CENTER)); matriz.add(tarjeta); }
        centro.add(matriz, BorderLayout.CENTER);
        JPanel detalle = Estilo.tarjeta(new FlowLayout(FlowLayout.LEFT, 12, 8)); detalle.add(new JLabel("Jaula seleccionada: A2")); detalle.add(new JLabel("Paciente")); detalle.add(PanelInicio.campo()); detalle.add(PanelInicio.boton("Asignar paciente")); detalle.add(PanelInicio.boton("Actualizar estado")); centro.add(detalle, BorderLayout.SOUTH);
        add(centro, BorderLayout.CENTER);
    }
}
