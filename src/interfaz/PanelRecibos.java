package interfaz;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Consulta gráfica de recibos y pagos. */
public class PanelRecibos extends JPanel {
    public PanelRecibos() {
        setLayout(new BorderLayout(0, 16)); setBackground(Estilo.FONDO); setBorder(new EmptyBorder(24, 28, 24, 28));
        add(PanelInicio.encabezado("Recibos", "Ver, agregar servicios o productos y registrar el pago"), BorderLayout.NORTH);
        JPanel centro = new JPanel(new BorderLayout(0, 14)); centro.setOpaque(false);
        JPanel filtros = Estilo.tarjeta(new FlowLayout(FlowLayout.LEFT, 12, 4)); filtros.add(new JLabel("Estado:")); filtros.add(new JComboBox<>(new String[]{"Todos", "Pendiente", "Pagados"})); filtros.add(new JLabel("Buscar recibo o tutor:")); filtros.add(PanelInicio.campo()); filtros.add(PanelInicio.boton("Buscar")); centro.add(filtros, BorderLayout.NORTH);
        JPanel cuerpo = new JPanel(new GridLayout(1, 2, 14, 0)); cuerpo.setOpaque(false);
        JPanel lista = Estilo.tarjeta(new BorderLayout(0, 10)); lista.add(Estilo.subtitulo("Recibos"), BorderLayout.NORTH); JTable t = new JTable(new Object[][]{{"#1", "[Tutor]", "$ —", "Pendiente"}, {"#2", "[Tutor]", "$ —", "Pagado"}, {"#3", "[Tutor]", "$ —", "Pendiente"}}, new String[]{"Número", "Tutor", "Total", "Estado"}); JScrollPane sc = new JScrollPane(t); Estilo.tabla(t, sc); lista.add(sc, BorderLayout.CENTER);
        JPanel detalle = Estilo.tarjeta(new BorderLayout(0, 10)); detalle.add(Estilo.subtitulo("Detalle del recibo #1"), BorderLayout.NORTH); detalle.add(new JScrollPane(PanelInicio.area("Tutor: [Tutor]\nFecha: —\n\nServicios\n[Consulta general]                         $ —\n\nProductos\n[Producto] × 1                       $ —\n\nRecargo nocturno (20 %)           $ —\nDescuento por fidelidad             − $ —\n\nTOTAL                                      $ —\n\nEstado: Pendiente")), BorderLayout.CENTER);
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT)); acciones.setOpaque(false); acciones.add(PanelInicio.boton("Agregar servicio o producto")); acciones.add(PanelInicio.boton("Registrar pago")); detalle.add(acciones, BorderLayout.SOUTH);
        cuerpo.add(lista); cuerpo.add(detalle); centro.add(cuerpo, BorderLayout.CENTER); add(centro, BorderLayout.CENTER);
    }
}
