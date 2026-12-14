package interfaz;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.*;

public class PanelMenu extends JPanel {
    private HashMap<String, JButton> botones = new HashMap<>();
    private VentanaPrincipal ventana;
    
    public PanelMenu(VentanaPrincipal ventana) {
        this.ventana = ventana;
        setLayout(new GridLayout(14, 1, 0, 4));
        setBackground(Estilo.LATERAL);
        setBorder(new EmptyBorder(16, 12, 16, 12));
        setPreferredSize(new Dimension(220, 0));
        JLabel logo = Estilo.titulo("LumyControl");
        JLabel subtitulo1 = Estilo.subtitulo("CLÍNICA");
        JLabel subtitulo2 = Estilo.subtitulo("ADMINISTRACIÓN");
        logo.setForeground(Color.WHITE);
        add(logo);
        add(subtitulo1);
        agregarBotones(new String[]{"Inicio", "Registrar Paciente", "Nueva Consulta", "Historia Clinica", "Tutores", "Jaulas"});
        add(subtitulo2);
        agregarBotones(new String[]{"Recibos", "Inventario", "Catálogo de servicios", "Gasto de insumos", "Cierre del día"});
        configurarEventos();
    }
    private void agregarBotones(String[] nombres){
        for (String nombre : nombres) {
            JButton b = new JButton(nombre);
            Estilo.boton(b);
            b.setHorizontalAlignment(SwingConstants.LEFT);
            botones.put(nombre, b);
            add(b);
        }
    }
    private void configurarEventos() {
        for (Map.Entry<String, JButton> entrada : botones.entrySet()) {
            entrada.getValue().addActionListener(e ->
                    ventana.mostrar(entrada.getKey())
            );
        }
    }
    public void marcar (String nombre) {
        botones.forEach((n, b) -> {
            if (n.equals(nombre)) {
                b.setBackground(Estilo.PRIMARIO);
            } else {
                b.setBackground(Estilo.LATERAL);
            }
        });
      }
}
