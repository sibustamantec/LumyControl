package interfaz;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;

//creacion del diseno moderno de la interfaz
public class Estilo {
    public static final Color LATERAL = new Color(0x1F3A5F);
    public static final Color FONDO = new Color(0xF1F5F9);
    public static final Color BORDE = new Color(0xE2E8F0);
    public static final Color TEXTO = new Color(0x1E293B);
    public static final Color TEXTO_SUAVE = new Color(0x64748B);
    public static final Color PRIMARIO = new Color(0x24476E);
    public static final Color ALERTA_FONDO = new Color(0xFDF3E3);
    public static final Color ALERTA_TEXTO = new Color(0x92400E);

    public static final Font TITULO = new Font("SansSerif", Font.BOLD, 24);
    public static final Font SUBTITULO = new Font("SansSerif", Font.BOLD, 15);
    public static final Font NORMAL = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font NEGRITA = new Font("SansSerif", Font.BOLD, 13);
    public static final Font PEQUENA = new Font("SansSerif", Font.PLAIN, 12);

    //panel blanco con borde fino y margen interno
    public static JPanel tarjeta(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDE, 1), new EmptyBorder(16, 16, 16, 16)));
        return p;
    }

    public static JLabel titulo(String texto) {
        JLabel titulo = new JLabel(texto);
        titulo.setFont(TITULO);
        titulo.setForeground(TEXTO);
        return titulo;
    }

    public static JLabel subtitulo(String texto) {
        JLabel subtitulo = new JLabel(texto);
        subtitulo.setFont(SUBTITULO);
        subtitulo.setForeground(TEXTO);
        return subtitulo;
    }

    public static JLabel suave(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(PEQUENA);
        etiqueta.setForeground(TEXTO_SUAVE);
        return etiqueta;
    }

    public static void boton(JButton b) {
        b.setBackground(PRIMARIO);
        b.setForeground(Color.WHITE);
        b.setFont(NEGRITA);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setBorder(new EmptyBorder(10, 20, 10, 20));
    }

    public static void campo(JTextField c) {
        c.setFont(NORMAL);
        c.setForeground(TEXTO);
        c.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDE, 1), new EmptyBorder(7, 10, 7, 10)));
    }

    //Tabla de solo lectura, con filas altas y sin líneas verticales
    public static void tabla(JTable t, JScrollPane scroll) {
        t.setRowHeight(34);
        t.setFont(NORMAL);
        t.setForeground(TEXTO);
        t.setShowVerticalLines(false);
        t.setGridColor(BORDE);
        t.setDefaultEditor(Object.class, null);
        t.setFillsViewportHeight(true);
        t.getTableHeader().setFont(NEGRITA);
        t.getTableHeader().setBackground(Color.WHITE);
        t.getTableHeader().setForeground(TEXTO);
        t.getTableHeader().setReorderingAllowed(false);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Color.WHITE);
    }
}
