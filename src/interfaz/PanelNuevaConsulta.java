package interfaz;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Maqueta visual de atención clínica y recibo. */
public class PanelNuevaConsulta extends JPanel {
    public PanelNuevaConsulta() {
        setLayout(new BorderLayout(0, 14)); setBackground(Estilo.FONDO); setBorder(new EmptyBorder(24, 28, 24, 28));
        add(PanelInicio.encabezado("Nueva consulta", "Genera la historia clínica y el recibo"), BorderLayout.NORTH);
        JPanel centro = new JPanel(new BorderLayout(0, 12)); centro.setOpaque(false);
        JPanel buscar = Estilo.tarjeta(new BorderLayout(10, 0)); buscar.add(new JLabel("Buscar por microchip o nombre"), BorderLayout.WEST); buscar.add(PanelInicio.campo(), BorderLayout.CENTER); buscar.add(PanelInicio.boton("Buscar"), BorderLayout.EAST); centro.add(buscar, BorderLayout.NORTH);
        JPanel columnas = new JPanel(new GridLayout(1, 2, 14, 0)); columnas.setOpaque(false);
        JPanel datos = Estilo.tarjeta(new BorderLayout(0, 10)); datos.add(Estilo.subtitulo("Información clínica y de identificación"), BorderLayout.NORTH);
        JPanel campos = new JPanel(new GridLayout(0, 2, 8, 8)); campos.setBackground(Color.WHITE);
        for (String s : new String[]{"Fecha y hora", "Motivo de consulta", "Temperatura (°C)", "FC (lpm)", "FR (rpm)", "Peso (kg)", "Diagnóstico", "Tratamiento", "Veterinario"}) { campos.add(new JLabel(s)); campos.add(PanelInicio.campo()); }
        datos.add(new JScrollPane(campos), BorderLayout.CENTER);
        JPanel examen = Estilo.tarjeta(new BorderLayout(0, 8)); examen.add(Estilo.subtitulo("Examen clínico"), BorderLayout.NORTH); examen.add(new JScrollPane(PanelInicio.area("Examen por sistemas\n\nObservaciones por sistema\n\nAnamnesis (lo que reporta el tutor)")), BorderLayout.CENTER);
        columnas.add(datos); columnas.add(examen); centro.add(columnas, BorderLayout.CENTER);
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT)); pie.setOpaque(false); pie.add(PanelInicio.boton("Agregar servicio o producto")); pie.add(PanelInicio.boton("Guardar consulta y recibo")); centro.add(pie, BorderLayout.SOUTH);
        add(centro, BorderLayout.CENTER);
    }
}
