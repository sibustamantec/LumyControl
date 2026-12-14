package interfaz;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import modelo.Producto;
import modelo.Recibo;
import servicio.Clinica;

/**
 * Pantalla de inicio: muestra un resumen del estado actual del negocio con
 * datos que provee {@link Clinica}. La interfaz solo lee las colecciones del
 * servicio y las cuenta para mostrarlas; no contiene reglas de negocio.
 */
public class PanelInicio extends JPanel {
    private final Clinica clinica;

    private JLabel valorConsultas;
    private JLabel valorPacientes;
    private JLabel valorRecibosPendientes;
    private JLabel valorStockBajo;
    private JTextArea textoAlertas;

    public PanelInicio(Clinica clinica) {
        this.clinica = clinica;
        setLayout(new BorderLayout(0, 18));
        setBackground(Estilo.FONDO);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        add(encabezado("Inicio", "Tu clínica de un vistazo. Todo listo para un nuevo día."), BorderLayout.NORTH);

        JPanel contenido = new JPanel(new BorderLayout(0, 18));
        contenido.setOpaque(false);

        JPanel indicadores = new JPanel(new GridLayout(1, 4, 14, 0));
        indicadores.setOpaque(false);
        valorConsultas = new JLabel("—");
        valorPacientes = new JLabel("—");
        valorRecibosPendientes = new JLabel("—");
        valorStockBajo = new JLabel("—");
        indicadores.add(indicadorVivo("Consultas del día", valorConsultas, "En la jornada actual"));
        indicadores.add(indicadorVivo("Pacientes registrados", valorPacientes, "Mascotas en el sistema"));
        indicadores.add(indicadorVivo("Recibos pendientes", valorRecibosPendientes, "Sin pagar"));
        indicadores.add(indicadorVivo("Productos con stock bajo", valorStockBajo, "Requieren reabastecer"));

        JPanel inferior = new JPanel(new GridLayout(1, 2, 16, 0));
        inferior.setOpaque(false);
        JPanel alertas = Estilo.tarjeta(new BorderLayout(0, 12));
        alertas.add(Estilo.subtitulo("Alertas de inventario"), BorderLayout.NORTH);
        textoAlertas = area("");
        alertas.add(new JScrollPane(textoAlertas), BorderLayout.CENTER);

        JPanel reglas = Estilo.tarjeta(new BorderLayout(0, 12));
        reglas.add(Estilo.subtitulo("Recordatorios clínicos"), BorderLayout.NORTH);
        reglas.add(new JScrollPane(area(
                "Fiebre: temperatura mayor a 39.2 °C\n"
                        + "Constantes fuera de rango: FC o FR\n"
                        + "Vacunación: sin registro o con más de 1 año\n"
                        + "Desparasitación: más de 3 meses")), BorderLayout.CENTER);

        inferior.add(alertas);
        inferior.add(reglas);
        contenido.add(indicadores, BorderLayout.NORTH);
        contenido.add(inferior, BorderLayout.CENTER);
        add(contenido, BorderLayout.CENTER);
        add(new JLabel("LumyControl · Tu clínica, en orden"), BorderLayout.SOUTH);

        actualizar();
    }
    /**
     * Relee del servicio los datos del resumen. Contar colecciones no es lógica
     * de negocio: los valores y las reglas (stock bajo, pagado) los define el
     * modelo y el servicio.
     */
    public void actualizar() {
        valorConsultas.setText(String.valueOf(clinica.getConsultasDelDia().size()));
        valorPacientes.setText(String.valueOf(clinica.getMascotas().size()));

        int pendientes = 0;
        for (Recibo r : clinica.getRecibos()) {
            if (!r.getPagado()) {
                pendientes++;
            }
        }
        valorRecibosPendientes.setText(String.valueOf(pendientes));

        int stockBajo = 0;
        StringBuilder sb = new StringBuilder();
        for (Producto p : clinica.getProductos()) {
            if (p.verificarStockBajo()) {
                stockBajo++;
                sb.append("• ").append(p.getNombre())
                        .append(" (").append(p.getCantidad())
                        .append(" disponibles, mínimo ").append(p.getStockMinimo()).append(")\n");
            }
        }
        valorStockBajo.setText(String.valueOf(stockBajo));
        textoAlertas.setText(stockBajo == 0 ? "Ningún producto está en el stock mínimo." : sb.toString());
        textoAlertas.setCaretPosition(0);
    }
    private JPanel indicadorVivo(String titulo, JLabel valor, String detalle) {
        JPanel p = Estilo.tarjeta(new GridLayout(3, 1, 0, 7));
        p.add(Estilo.suave(titulo));
        valor.setFont(new Font("SansSerif", Font.BOLD, 25));
        valor.setForeground(Estilo.TEXTO);
        p.add(valor);
        p.add(Estilo.suave(detalle));
        return p;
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
