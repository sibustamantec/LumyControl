package interfaz;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Pantalla gráfica de inicio. Los datos son ilustrativos. */
public class PanelInicio extends JPanel {
    public PanelInicio() {
        setLayout(new BorderLayout(0, 18));
        setBackground(Estilo.FONDO);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        JPanel encabezado = encabezado("Inicio", "Tu clínica de un vistazo. Todo listo para un nuevo día.");
        add(encabezado, BorderLayout.NORTH);

        JPanel contenido = new JPanel(new BorderLayout(0, 18));
        contenido.setOpaque(false);
        JPanel indicadores = new JPanel(new GridLayout(1, 4, 14, 0));
        indicadores.setOpaque(false);
        indicadores.add(indicador("Consultas", "—", "En la jornada actual"));
        indicadores.add(indicador("Pacientes atendidos", "—", "Durante el día"));
        indicadores.add(indicador("Ventas", "$ —", "Total del día"));
        indicadores.add(indicador("Utilidad", "$ —", "Balance provisional"));

        JPanel inferior = new JPanel(new GridLayout(1, 2, 16, 0));
        inferior.setOpaque(false);
        JPanel alertas = Estilo.tarjeta(new BorderLayout(0, 12));
        alertas.add(Estilo.subtitulo("Alertas clínicas"), BorderLayout.NORTH);
        JTextArea textoAlertas = area("Fiebre\nTemperatura mayor a 39.2 °C\n\nConstantes fuera de rango\nFC o FR\n\nVacunación pendiente\nSin registro o con más de 1 año\n\nDesparasitación pendiente\nMás de 3 meses");
        alertas.add(new JScrollPane(textoAlertas), BorderLayout.CENTER);
        JPanel accesos = Estilo.tarjeta(new BorderLayout(0, 12));
        accesos.add(Estilo.subtitulo("Accesos rápidos"), BorderLayout.NORTH);
        GridLayout botones = new GridLayout(0, 1, 0, 10);
        JPanel lista = new JPanel(botones);
        lista.setBackground(Color.WHITE);
        for (String s : new String[]{"Registrar paciente", "Nueva consulta", "Ver historias clínicas", "Ver recibos", "Ver matriz de jaulas"}) {
            JButton b = new JButton(s); Estilo.boton(b); b.setHorizontalAlignment(SwingConstants.LEFT); lista.add(b);
        }
        accesos.add(lista, BorderLayout.CENTER);
        inferior.add(alertas); inferior.add(accesos);
        contenido.add(indicadores, BorderLayout.NORTH);
        contenido.add(inferior, BorderLayout.CENTER);
        add(contenido, BorderLayout.CENTER);
        add(new JLabel("LumyControl · Tu clínica, en orden"), BorderLayout.SOUTH);
    }

    static JPanel encabezado(String titulo, String subtitulo) {
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 5)); p.setOpaque(false);
        p.add(Estilo.titulo(titulo)); p.add(Estilo.suave(subtitulo)); return p;
    }
    static JPanel indicador(String titulo, String valor, String detalle) {
        JPanel p = Estilo.tarjeta(new GridLayout(3, 1, 0, 7));
        p.add(Estilo.suave(titulo)); JLabel v = new JLabel(valor); v.setFont(new Font("SansSerif", Font.BOLD, 25)); v.setForeground(Estilo.TEXTO); p.add(v); p.add(Estilo.suave(detalle)); return p;
    }
    static JTextArea area(String texto) {
        JTextArea a = new JTextArea(texto); a.setEditable(false); a.setLineWrap(true); a.setWrapStyleWord(true); a.setFont(Estilo.NORMAL); a.setForeground(Estilo.TEXTO); a.setBackground(Color.WHITE); a.setBorder(new EmptyBorder(8, 8, 8, 8)); return a;
    }
    static JPanel tarjetaFormulario(String titulo, JComponent contenido) {
        JPanel p = Estilo.tarjeta(new BorderLayout(0, 12)); p.add(Estilo.subtitulo(titulo), BorderLayout.NORTH); p.add(contenido, BorderLayout.CENTER); return p;
    }
    static JTextField campo() { JTextField f = new JTextField(); Estilo.campo(f); return f; }
    static JButton boton(String texto) { JButton b = new JButton(texto); Estilo.boton(b); return b; }
}
