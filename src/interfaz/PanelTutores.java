package interfaz;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Pantalla visual de búsqueda y consulta de tutores. */
public class PanelTutores extends JPanel {
    public PanelTutores() {
        setLayout(new BorderLayout(0, 16)); setBackground(Estilo.FONDO); setBorder(new EmptyBorder(24, 28, 24, 28));
        add(PanelInicio.encabezado("Tutores", "Consulta un tutor y sus mascotas"), BorderLayout.NORTH);
        JPanel contenido = new JPanel(new BorderLayout(0, 14)); contenido.setOpaque(false);
        JPanel buscar = Estilo.tarjeta(new BorderLayout(10, 0)); buscar.add(new JLabel("Buscar tutor"), BorderLayout.WEST); buscar.add(PanelInicio.campo(), BorderLayout.CENTER); buscar.add(PanelInicio.boton("Buscar"), BorderLayout.EAST); contenido.add(buscar, BorderLayout.NORTH);
        JPanel dos = new JPanel(new GridLayout(1, 2, 14, 0)); dos.setOpaque(false);
        JPanel datos = Estilo.tarjeta(new BorderLayout(0, 10)); datos.add(Estilo.subtitulo("Información del tutor"), BorderLayout.NORTH);
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 12)); form.setBackground(Color.WHITE);
        for (String s : new String[]{"Documento", "Nombre completo", "Teléfono", "Correo", "Dirección"}) { form.add(new JLabel(s)); form.add(PanelInicio.campo()); }
        datos.add(form, BorderLayout.CENTER);
        JPanel mascotas = Estilo.tarjeta(new BorderLayout(0, 10)); mascotas.add(Estilo.subtitulo("Mascotas"), BorderLayout.NORTH);
        JTable t = new JTable(new Object[][]{{"—", "—", "—", "—"}}, new String[]{"Nombre", "Especie", "Raza", "Microchip"}); JScrollPane sc = new JScrollPane(t); Estilo.tabla(t, sc); mascotas.add(sc, BorderLayout.CENTER);
        dos.add(datos); dos.add(mascotas); contenido.add(dos, BorderLayout.CENTER); add(contenido, BorderLayout.CENTER);
    }
}
