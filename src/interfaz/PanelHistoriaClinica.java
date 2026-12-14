package interfaz;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Consulta visual de historias clínicas. */
public class PanelHistoriaClinica extends JPanel {
    public PanelHistoriaClinica() {
        setLayout(new BorderLayout(0, 16)); setBackground(Estilo.FONDO); setBorder(new EmptyBorder(24, 28, 24, 28));
        add(PanelInicio.encabezado("Historia clínica", "Busca la mascota por microchip o nombre"), BorderLayout.NORTH);
        JPanel principal = new JPanel(new BorderLayout(0, 14)); principal.setOpaque(false);
        JPanel busqueda = Estilo.tarjeta(new BorderLayout(10, 0)); busqueda.add(new JLabel("Buscar por microchip o nombre"), BorderLayout.WEST); busqueda.add(PanelInicio.campo(), BorderLayout.CENTER); busqueda.add(PanelInicio.boton("Buscar"), BorderLayout.EAST); principal.add(busqueda, BorderLayout.NORTH);
        JPanel datos = Estilo.tarjeta(new BorderLayout(0, 10)); datos.add(Estilo.subtitulo("Datos del paciente"), BorderLayout.NORTH);
        String[] cols = {"Nombre", "Especie", "Raza", "Sexo", "Microchip", "Tutor"}; JTable tabla = new JTable(new Object[][]{{"—", "—", "—", "—", "—", "—"}}, cols); JScrollPane st = new JScrollPane(tabla); Estilo.tabla(tabla, st); datos.add(st, BorderLayout.CENTER);
        JPanel historial = Estilo.tarjeta(new BorderLayout(0, 10)); historial.add(Estilo.subtitulo("Consultas"), BorderLayout.NORTH);
        String[] c = {"Fecha y hora", "Motivo", "Diagnóstico", "Tratamiento"}; JTable t = new JTable(new Object[][]{{"—", "—", "—", "—"}}, c); JScrollPane sh = new JScrollPane(t); Estilo.tabla(t, sh); historial.add(sh, BorderLayout.CENTER);
        JPanel apilado = new JPanel(new GridLayout(2, 1, 0, 14)); apilado.setOpaque(false); apilado.add(datos); apilado.add(historial); principal.add(apilado, BorderLayout.CENTER);
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT)); pie.setOpaque(false); pie.add(PanelInicio.boton("Ver completa")); principal.add(pie, BorderLayout.SOUTH); add(principal, BorderLayout.CENTER);
    }
}
