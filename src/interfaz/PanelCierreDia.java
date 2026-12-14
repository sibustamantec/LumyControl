package interfaz;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Resumen visual de cierre de jornada. */
public class PanelCierreDia extends JPanel {
    public PanelCierreDia() {
        setLayout(new BorderLayout(0, 16)); setBackground(Estilo.FONDO); setBorder(new EmptyBorder(24, 28, 24, 28));
        add(PanelInicio.encabezado("Cierre del día", "Resumen de la jornada"), BorderLayout.NORTH);
        JPanel centro = new JPanel(new BorderLayout(0, 16)); centro.setOpaque(false);
        JPanel indicadores = new JPanel(new GridLayout(1, 3, 14, 0)); indicadores.setOpaque(false);
        indicadores.add(PanelInicio.indicador("Consultas", "—", "En la jornada actual")); indicadores.add(PanelInicio.indicador("Pacientes atendidos", "—", "Durante el día")); indicadores.add(PanelInicio.indicador("Total de ventas", "$ —", "Ingresos del día")); centro.add(indicadores, BorderLayout.NORTH);
        JPanel dos = new JPanel(new GridLayout(1, 2, 14, 0)); dos.setOpaque(false);
        JPanel ingresos = Estilo.tarjeta(new BorderLayout(0, 10)); ingresos.add(Estilo.subtitulo("Ingresos de la jornada"), BorderLayout.NORTH); ingresos.add(new JScrollPane(PanelInicio.area("Consultas                         $ —\nVentas de productos            $ —\nOtros ingresos                    $ —\n\nTotal de ingresos                $ —")), BorderLayout.CENTER);
        JPanel gastos = Estilo.tarjeta(new BorderLayout(0, 10)); gastos.add(Estilo.subtitulo("Consumo de insumos del día"), BorderLayout.NORTH); gastos.add(new JScrollPane(PanelInicio.area("Insumos gastados\n[Insumo] × —                 $ —\n[Insumo] × —                 $ —\n\nTotal de gastos                 $ —")), BorderLayout.CENTER);
        dos.add(ingresos); dos.add(gastos); centro.add(dos, BorderLayout.CENTER);
        JPanel balance = Estilo.tarjeta(new BorderLayout(0, 8)); balance.add(Estilo.subtitulo("Balance de la jornada"), BorderLayout.NORTH); balance.add(new JLabel("Ingresos totales:  $ —                 Gastos totales:  $ —                 Utilidad:  $ —"), BorderLayout.CENTER); centro.add(balance, BorderLayout.SOUTH);
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT)); pie.setOpaque(false); pie.add(PanelInicio.boton("Actualizar resumen")); pie.add(PanelInicio.boton("Cerrar jornada"));
        add(centro, BorderLayout.CENTER); add(pie, BorderLayout.SOUTH);
    }
}
