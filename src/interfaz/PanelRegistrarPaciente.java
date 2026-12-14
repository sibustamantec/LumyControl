package interfaz;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Formulario visual de tutor y mascota; no registra información. */
public class PanelRegistrarPaciente extends JPanel {
    public PanelRegistrarPaciente() {
        setLayout(new BorderLayout(0, 16)); setBackground(Estilo.FONDO); setBorder(new EmptyBorder(24, 28, 24, 28));
        add(PanelInicio.encabezado("Registrar paciente", "Primero el tutor (propietario) y luego su mascota"), BorderLayout.NORTH);
        JPanel columnas = new JPanel(new GridLayout(1, 2, 16, 0)); columnas.setOpaque(false);
        JPanel tutor = formulario("Datos del propietario", new String[]{"Documento de identidad", "Nombre completo", "Teléfono", "Correo"});
        JPanel mascota = formulario("Información de la mascota", new String[]{"Nombre", "Especie", "Raza", "Sexo", "Color", "Peso (kg)", "Microchip", "Alimentación", "Alergias"});
        columnas.add(tutor); columnas.add(mascota); add(columnas, BorderLayout.CENTER);
        JPanel sur = new JPanel(new FlowLayout(FlowLayout.RIGHT)); sur.setOpaque(false); sur.add(PanelInicio.boton("Cancelar")); sur.add(PanelInicio.boton("Registrar paciente")); add(sur, BorderLayout.SOUTH);
    }
    private JPanel formulario(String titulo, String[] campos) {
        JPanel interior = new JPanel(new GridLayout(0, 2, 10, 12)); interior.setBackground(Color.WHITE);
        for (String s : campos) { interior.add(new JLabel(s)); interior.add(PanelInicio.campo()); }
        return PanelInicio.tarjetaFormulario(titulo, new JScrollPane(interior));
    }
}
