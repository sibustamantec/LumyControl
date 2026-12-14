package interfaz;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import modelo.Mascota;
import modelo.Tutor;
import servicio.Clinica;
import excepciones.ClinicaException;

/**
 * Formulario de registro de tutor y mascota.
 * La interfaz solo recoge los datos y delega en {@link Clinica}; no contiene
 * reglas de negocio (las validaciones viven en el modelo y en el servicio).
 */
public class PanelRegistrarPaciente extends JPanel {
    private final Clinica clinica;
    private final Runnable alGuardar;

    // Campos del tutor
    private JTextField campoDocumento;
    private JTextField campoNombreTutor;
    private JTextField campoTelefono;
    private JTextField campoCorreo;
    private JTextField campoDireccion;

    // Campos de la mascota
    private JTextField campoNombreMascota;
    private JTextField campoEspecie;
    private JTextField campoRaza;
    private JTextField campoSexo;
    private JTextField campoColor;
    private JTextField campoPeso;
    private JTextField campoMicrochip;
    private JTextField campoAlimentacion;
    private JTextField campoAlergias;
    private JTextField campoFechaNacimiento;
    private JTextField campoTemperamento;
    private JTextField campoEstReproductivo;

    private JButton botonRegistrar;
    private JButton botonCancelar;

    public PanelRegistrarPaciente(Clinica clinica, Runnable alGuardar) {
        this.clinica = clinica;
        this.alGuardar = alGuardar;
        setLayout(new BorderLayout(0, 16));
        setBackground(Estilo.FONDO);
        setBorder(new EmptyBorder(24, 28, 24, 28));
        add(PanelInicio.encabezado("Registrar paciente", "Primero el tutor (propietario) y luego su mascota"), BorderLayout.NORTH);

        JPanel columnas = new JPanel(new GridLayout(1, 2, 16, 0));
        columnas.setOpaque(false);
        columnas.add(formularioTutor());
        columnas.add(formularioMascota());
        add(columnas, BorderLayout.CENTER);

        JPanel sur = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        sur.setOpaque(false);
        botonCancelar = PanelInicio.boton("Cancelar");
        botonRegistrar = PanelInicio.boton("Registrar paciente");
        sur.add(botonCancelar);
        sur.add(botonRegistrar);
        add(sur, BorderLayout.SOUTH);

        botonRegistrar.addActionListener(e -> registrarPaciente());
        botonCancelar.addActionListener(e -> limpiarCampos());
    }
    private JPanel formularioTutor() {
        campoDocumento = PanelInicio.campo();
        campoNombreTutor = PanelInicio.campo();
        campoTelefono = PanelInicio.campo();
        campoCorreo = PanelInicio.campo();
        campoDireccion = PanelInicio.campo();

        JPanel interior = new JPanel(new GridLayout(0, 2, 10, 12));
        interior.setBackground(Color.WHITE);
        agregarFila(interior, "Documento de identidad", campoDocumento);
        agregarFila(interior, "Nombre completo", campoNombreTutor);
        agregarFila(interior, "Teléfono", campoTelefono);
        agregarFila(interior, "Correo", campoCorreo);
        agregarFila(interior, "Dirección", campoDireccion);
        return PanelInicio.tarjetaFormulario("Datos del propietario", new JScrollPane(interior));
    }
    private JPanel formularioMascota() {
        campoNombreMascota = PanelInicio.campo();
        campoEspecie = PanelInicio.campo();
        campoRaza = PanelInicio.campo();
        campoSexo = PanelInicio.campo();
        campoColor = PanelInicio.campo();
        campoPeso = PanelInicio.campo();
        campoMicrochip = PanelInicio.campo();
        campoAlimentacion = PanelInicio.campo();
        campoAlergias = PanelInicio.campo();
        campoFechaNacimiento = PanelInicio.campo();
        campoTemperamento = PanelInicio.campo();
        campoEstReproductivo = PanelInicio.campo();

        JPanel interior = new JPanel(new GridLayout(0, 2, 10, 12));
        interior.setBackground(Color.WHITE);
        agregarFila(interior, "Nombre", campoNombreMascota);
        agregarFila(interior, "Especie", campoEspecie);
        agregarFila(interior, "Raza", campoRaza);
        agregarFila(interior, "Sexo", campoSexo);
        agregarFila(interior, "Color", campoColor);
        agregarFila(interior, "Peso (kg)", campoPeso);
        agregarFila(interior, "Fecha nacimiento (aaaa-mm-dd)", campoFechaNacimiento);
        agregarFila(interior, "Temperamento", campoTemperamento);
        agregarFila(interior, "Estado reproductivo", campoEstReproductivo);
        agregarFila(interior, "Microchip", campoMicrochip);
        agregarFila(interior, "Alimentación", campoAlimentacion);
        agregarFila(interior, "Alergias (separadas por coma)", campoAlergias);
        return PanelInicio.tarjetaFormulario("Información de la mascota", new JScrollPane(interior));
    }
    private void agregarFila(JPanel contenedor, String etiqueta, JTextField campo) {
        contenedor.add(new JLabel(etiqueta));
        contenedor.add(campo);
    }
    /**
     * Listener del botón: solo recoge datos, crea los objetos del modelo y
     * delega el registro en la clínica. Las reglas de validación y de
     * duplicados las aplican el modelo y {@link Clinica}.
     */
    private void registrarPaciente() {
        String documento = campoDocumento.getText().trim();
        try {
            // Reutiliza el tutor si ya existe; si no, lo crea y lo registra.
            Tutor tutor = clinica.buscarTutor(documento);
            if (tutor == null) {
                tutor = new Tutor(
                        campoNombreTutor.getText().trim(),
                        campoDireccion.getText().trim(),
                        campoCorreo.getText().trim(),
                        campoTelefono.getText().trim(),
                        documento,
                        0);
                clinica.registrarTutor(tutor);
            }
            double peso = Double.parseDouble(campoPeso.getText().trim().replace(',', '.'));
            Mascota mascota = new Mascota(
                    tutor,
                    campoNombreMascota.getText().trim(),
                    campoRaza.getText().trim(),
                    campoTemperamento.getText().trim(),
                    campoFechaNacimiento.getText().trim(),
                    campoSexo.getText().trim(),
                    campoAlimentacion.getText().trim(),
                    campoEspecie.getText().trim(),
                    campoColor.getText().trim(),
                    campoEstReproductivo.getText().trim(),
                    campoMicrochip.getText().trim(),
                    peso);
            String alergias = campoAlergias.getText().trim();
            if (!alergias.isEmpty()) {
                for (String a : alergias.split(",")) {
                    mascota.agregarAlergia(a.trim());
                }
            }
            clinica.registrarMascota(mascota);
            alGuardar.run();

            JOptionPane.showMessageDialog(this,
                    "Paciente registrado:\n" + mascota.ficha(),
                    "Registro exitoso", JOptionPane.INFORMATION_MESSAGE);
            limpiarCampos();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "El peso debe ser un número válido.",
                    "Dato inválido", JOptionPane.ERROR_MESSAGE);
        } catch (ClinicaException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "No se pudo registrar el paciente", JOptionPane.ERROR_MESSAGE);
        }
    }
    private void limpiarCampos() {
        JTextField[] campos = {
                campoDocumento, campoNombreTutor, campoTelefono, campoCorreo, campoDireccion,
                campoNombreMascota, campoEspecie, campoRaza, campoSexo, campoColor,
                campoPeso, campoMicrochip, campoAlimentacion, campoAlergias,
                campoFechaNacimiento, campoTemperamento, campoEstReproductivo
        };
        for (JTextField c : campos) {
            c.setText("");
        }
    }
}
