package interfaz;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Catálogo visual de servicios; sin persistencia ni operaciones. */
public class PanelCatalogoServicios extends JPanel {
    public PanelCatalogoServicios() {
        setLayout(new BorderLayout(0, 16)); setBackground(Estilo.FONDO); setBorder(new EmptyBorder(24, 28, 24, 28));
        add(PanelInicio.encabezado("Catálogo de servicios", "Servicios que ofrece la clínica y su costo base"), BorderLayout.NORTH);
        JPanel centro = new JPanel(new BorderLayout(0, 14)); centro.setOpaque(false);
        JPanel nuevo = Estilo.tarjeta(new BorderLayout(0, 10)); nuevo.add(Estilo.subtitulo("Nuevo servicio"), BorderLayout.NORTH);
        JPanel campos = new JPanel(new GridLayout(0, 2, 10, 8)); campos.setBackground(Color.WHITE);
        for (String s : new String[]{"Código", "Nombre del servicio", "Tipo", "Costo base"}) { campos.add(new JLabel(s)); campos.add(s.equals("Tipo") ? new JComboBox<>(new String[]{"Consulta general", "Consulta especializada", "Procedimiento quirúrgico", "Servicio preventivo"}) : PanelInicio.campo()); }
        nuevo.add(campos, BorderLayout.CENTER); JPanel btn = new JPanel(new FlowLayout(FlowLayout.RIGHT)); btn.setBackground(Color.WHITE); btn.add(PanelInicio.boton("Registrar servicio")); nuevo.add(btn, BorderLayout.SOUTH); centro.add(nuevo, BorderLayout.NORTH);
        JPanel tabla = Estilo.tarjeta(new BorderLayout(0, 10)); tabla.add(Estilo.subtitulo("Servicios"), BorderLayout.NORTH); JTable t = new JTable(new Object[][]{{"S-01", "Consulta general", "Servicio", "$ —"}, {"S-02", "Consulta con especialista", "Consulta especializada", "$ —"}, {"S-03", "Cirugía", "Procedimiento quirúrgico", "$ —"}, {"S-04", "Vacuna", "Servicio preventivo", "$ —"}}, new String[]{"Código", "Servicio", "Tipo", "Costo base"}); JScrollPane sc = new JScrollPane(t); Estilo.tabla(t, sc); tabla.add(sc, BorderLayout.CENTER); centro.add(tabla, BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);
    }
}
