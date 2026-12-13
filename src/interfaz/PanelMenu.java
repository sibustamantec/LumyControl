package interfaz;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.HashMap;

public class PanelMenu extends JPanel {
    private HashMap<String, JButton> botones;

    public PanelMenu(VentanaPrincipal ventanaPrincipal) {
      setLayout(new GridLayout(14, 1, 0, 4));
      setBackground(Estilo.LATERAL);
      setBorder(new EmptyBorder(16, 12, 16, 12));
      setPreferredSize(new Dimension(220, 0));
      JLabel logo = Estilo.titulo("LumyControl");
      logo.setForeground(Color.WHITE);
      add(logo);
      for (String nombre : new String[]{"Inventario", "Gasto de insumos"}) {
          JButton b = new JButton(nombre);
          Estilo.boton(b);
          b.setHorizontalAlignment(SwingConstants.LEFT);
          botones.put(nombre, b);
          add(b);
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
