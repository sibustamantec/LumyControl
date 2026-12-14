package interfaz;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;

import modelo.ConsultaEspecializada;
import modelo.ProcedimientoQuirurgico;
import modelo.Servicio;
import modelo.ServicioPreventivo;
import servicio.Clinica;
import excepciones.ClinicaException;

/**
 * Catálogo de servicios.
 * La interfaz recoge los datos del tipo elegido, crea el objeto de modelo
 * correspondiente y delega el registro en {@link Clinica}. Las validaciones
 * (costo negativo, tipo preventivo válido, duplicados) y el cálculo de costos
 * viven en el modelo y en el servicio; el panel no contiene reglas de negocio.
 */
public class PanelCatalogoServicios extends JPanel {
    private static final String ESPECIALIZADA = "Consulta especializada";
    private static final String QUIRURGICO = "Procedimiento quirúrgico";
    private static final String PREVENTIVO = "Servicio preventivo";

    private final Clinica clinica;
    private final Runnable alGuardar;

    private JComboBox<String> comboTipo;
    private JTextField campoDescripcion;
    private JTextField campoCostoBase;
    private CardLayout cartasCampos;
    private JPanel panelCampos;
    private JButton botonRegistrar;
    private JScrollPane scrollTabla;

    // Consulta especializada
    private JTextField espEspecialidad;
    private JTextField espMotivoRemision;
    private JTextField espProcedimientos;
    private JTextField espCostoProcedimientos;
    private JCheckBox espIntrusivo;

    // Procedimiento quirúrgico
    private JTextField quiNombre;
    private JTextField quiNivelRiesgo;
    private JTextField quiTipoAnestesia;
    private JCheckBox quiUrgencia;
    private JTextField quiDuracion;
    private JTextField quiHorasHospitalizacion;
    private JTextField quiDiasRecuperacion;

    // Servicio preventivo
    private JComboBox<String> preTipo;
    private JTextField preMedicamento;
    private JTextField preDosis;

    public PanelCatalogoServicios(Clinica clinica, Runnable alGuardar) {
        this.clinica = clinica;
        this.alGuardar = alGuardar;
        setLayout(new BorderLayout(0, 16));
        setBackground(Estilo.FONDO);
        setBorder(new EmptyBorder(24, 28, 24, 28));
        add(PanelInicio.encabezado("Catálogo de servicios", "Servicios que ofrece la clínica y su costo base"), BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(0, 14));
        centro.setOpaque(false);

        // Formulario de nuevo servicio
        JPanel nuevo = Estilo.tarjeta(new BorderLayout(0, 10));
        nuevo.add(Estilo.subtitulo("Nuevo servicio"), BorderLayout.NORTH);

        comboTipo = new JComboBox<>(new String[]{ESPECIALIZADA, QUIRURGICO, PREVENTIVO});
        campoDescripcion = PanelInicio.campo();
        campoCostoBase = PanelInicio.campo();

        JPanel comunes = new JPanel(new GridLayout(0, 2, 10, 8));
        comunes.setBackground(Color.WHITE);
        comunes.add(new JLabel("Tipo de servicio"));
        comunes.add(comboTipo);
        comunes.add(new JLabel("Descripción"));
        comunes.add(campoDescripcion);
        comunes.add(new JLabel("Costo base"));
        comunes.add(campoCostoBase);

        cartasCampos = new CardLayout();
        panelCampos = new JPanel(cartasCampos);
        panelCampos.setBackground(Color.WHITE);
        panelCampos.add(construirFormularioEspecializada(), ESPECIALIZADA);
        panelCampos.add(construirFormularioQuirurgico(), QUIRURGICO);
        panelCampos.add(construirFormularioPreventivo(), PREVENTIVO);

        JPanel formulario = new JPanel(new BorderLayout(0, 8));
        formulario.setBackground(Color.WHITE);
        formulario.add(comunes, BorderLayout.NORTH);
        formulario.add(panelCampos, BorderLayout.CENTER);
        nuevo.add(formulario, BorderLayout.CENTER);

        botonRegistrar = PanelInicio.boton("Registrar servicio");
        JPanel btn = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btn.setBackground(Color.WHITE);
        btn.add(botonRegistrar);
        nuevo.add(btn, BorderLayout.SOUTH);
        centro.add(nuevo, BorderLayout.NORTH);
        // Tabla del catálogo
        JPanel tabla = Estilo.tarjeta(new BorderLayout(0, 10));
        tabla.add(Estilo.subtitulo("Servicios"), BorderLayout.NORTH);
        scrollTabla = new JScrollPane();
        tabla.add(scrollTabla, BorderLayout.CENTER);
        centro.add(tabla, BorderLayout.CENTER);

        add(centro, BorderLayout.CENTER);

        comboTipo.addActionListener(e -> cartasCampos.show(panelCampos, (String) comboTipo.getSelectedItem()));
        botonRegistrar.addActionListener(e -> registrarServicio());

        actualizarTabla();
    }
    private JPanel construirFormularioEspecializada() {
        espEspecialidad = PanelInicio.campo();
        espMotivoRemision = PanelInicio.campo();
        espProcedimientos = PanelInicio.campo();
        espCostoProcedimientos = PanelInicio.campo();
        espCostoProcedimientos.setText("0");
        espIntrusivo = new JCheckBox("¿Procedimientos intrusivos? (requieren consentimiento)");
        espIntrusivo.setBackground(Color.WHITE);
        JPanel p = new JPanel(new GridLayout(0, 2, 10, 8));
        p.setBackground(Color.WHITE);
        p.add(new JLabel("Especialidad"));
        p.add(espEspecialidad);
        p.add(new JLabel("Motivo de remisión"));
        p.add(espMotivoRemision);
        p.add(new JLabel("Procedimientos especiales"));
        p.add(espProcedimientos);
        p.add(new JLabel("Costo procedimientos especiales"));
        p.add(espCostoProcedimientos);
        p.add(new JLabel(""));
        p.add(espIntrusivo);
        return p;
    }
    private JPanel construirFormularioQuirurgico() {
        quiNombre = PanelInicio.campo();
        quiNivelRiesgo = PanelInicio.campo();
        quiTipoAnestesia = PanelInicio.campo();
        quiUrgencia = new JCheckBox("¿Es urgencia? (recargo del 30%)");
        quiUrgencia.setBackground(Color.WHITE);
        quiDuracion = PanelInicio.campo();
        quiDuracion.setText("0");
        quiHorasHospitalizacion = PanelInicio.campo();
        quiHorasHospitalizacion.setText("0");
        quiDiasRecuperacion = PanelInicio.campo();
        quiDiasRecuperacion.setText("0");
        JPanel p = new JPanel(new GridLayout(0, 2, 10, 8));
        p.setBackground(Color.WHITE);
        p.add(new JLabel("Nombre del procedimiento"));
        p.add(quiNombre);
        p.add(new JLabel("Nivel de riesgo"));
        p.add(quiNivelRiesgo);
        p.add(new JLabel("Tipo de anestesia"));
        p.add(quiTipoAnestesia);
        p.add(new JLabel("Duración estimada (min)"));
        p.add(quiDuracion);
        p.add(new JLabel("Horas de hospitalización"));
        p.add(quiHorasHospitalizacion);
        p.add(new JLabel("Días de recuperación"));
        p.add(quiDiasRecuperacion);
        p.add(new JLabel(""));
        p.add(quiUrgencia);
        return p;
    }
    private JPanel construirFormularioPreventivo() {
        preTipo = new JComboBox<>(new String[]{"Vacunación", "Desparasitación"});
        preMedicamento = PanelInicio.campo();
        preDosis = PanelInicio.campo();

        JPanel p = new JPanel(new GridLayout(0, 2, 10, 8));
        p.setBackground(Color.WHITE);
        p.add(new JLabel("Tipo de preventivo"));
        p.add(preTipo);
        p.add(new JLabel("Nombre del medicamento"));
        p.add(preMedicamento);
        p.add(new JLabel("Dosis"));
        p.add(preDosis);
        return p;
    }
    /**
     * Listener: según el tipo elegido crea la subclase de {@link Servicio}
     * correspondiente y la registra en la clínica. Solo recoge datos y los
     * convierte; no valida reglas (eso lo hacen el modelo y el servicio).
     */
    private void registrarServicio() {
        String tipo = (String) comboTipo.getSelectedItem();
        String descripcion = campoDescripcion.getText().trim();

        try {
            double costoBase = Double.parseDouble(campoCostoBase.getText().trim().replace(',', '.'));
            Servicio servicio;
            switch (tipo) {
                case ESPECIALIZADA -> {
                    double costoProc = Double.parseDouble(espCostoProcedimientos.getText().trim().replace(',', '.'));
                    String nombre = ESPECIALIZADA + " - " + espEspecialidad.getText().trim();
                    servicio = new ConsultaEspecializada(nombre, descripcion, "", "", costoBase,
                            espEspecialidad.getText().trim(),
                            espMotivoRemision.getText().trim(),
                            espProcedimientos.getText().trim(),
                            costoProc,
                            espIntrusivo.isSelected());
                }
                case QUIRURGICO -> {
                    String nombre = QUIRURGICO + " - " + quiNombre.getText().trim();
                    int duracion = Integer.parseInt(quiDuracion.getText().trim());
                    int horas = Integer.parseInt(quiHorasHospitalizacion.getText().trim());
                    int dias = Integer.parseInt(quiDiasRecuperacion.getText().trim());
                    servicio = new ProcedimientoQuirurgico(nombre, descripcion, "", "", costoBase,
                            quiNivelRiesgo.getText().trim(),
                            quiTipoAnestesia.getText().trim(),
                            quiUrgencia.isSelected(),
                            duracion, horas, dias);
                }
                case PREVENTIVO -> {
                    String tipoPreventivo = (String) preTipo.getSelectedItem();
                    String nombre = PREVENTIVO + ": " + tipoPreventivo;
                    servicio = new ServicioPreventivo(nombre, descripcion, "", "", costoBase,
                            tipoPreventivo,
                            preMedicamento.getText().trim(),
                            preDosis.getText().trim());
                }
                default -> {
                    return;
                }
            }
            clinica.registrarServicio(servicio);
            alGuardar.run();
            actualizarTabla();
            limpiarCampos();
            JOptionPane.showMessageDialog(this,
                    "Servicio agregado al catálogo:\n" + servicio.getTipoProcedimiento(),
                    "Registro exitoso", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Revisa los campos numéricos (costos, duración, horas y días).",
                    "Dato inválido", JOptionPane.ERROR_MESSAGE);
        } catch (ClinicaException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "No se pudo registrar el servicio", JOptionPane.ERROR_MESSAGE);
        }
    }
    /** Reconstruye la tabla a partir del catálogo real de la clínica. */
    public void actualizarTabla() {
        ArrayList<Servicio> lista = clinica.getServiciosDisponibles();
        String[] encabezados = {"Tipo de procedimiento", "Descripción", "Costo base", "Costo total", "Consentimiento"};
        Object[][] datos = new Object[lista.size()][5];
        for (int i = 0; i < lista.size(); i++) {
            Servicio s = lista.get(i);
            datos[i][0] = s.getTipoProcedimiento();
            datos[i][1] = s.getDescripcion();
            datos[i][2] = "$ " + s.getCostoBase();
            datos[i][3] = "$ " + s.calcularCostoServiciosTotal();
            datos[i][4] = s.requiereConsentimiento() ? "Sí" : "No";
        }
        JTable tabla = new JTable(datos, encabezados);
        Estilo.tabla(tabla, scrollTabla);
        scrollTabla.setViewportView(tabla);
    }
    private void limpiarCampos() {
        campoDescripcion.setText("");
        campoCostoBase.setText("");
        espEspecialidad.setText("");
        espMotivoRemision.setText("");
        espProcedimientos.setText("");
        espCostoProcedimientos.setText("0");
        espIntrusivo.setSelected(false);
        quiNombre.setText("");
        quiNivelRiesgo.setText("");
        quiTipoAnestesia.setText("");
        quiUrgencia.setSelected(false);
        quiDuracion.setText("0");
        quiHorasHospitalizacion.setText("0");
        quiDiasRecuperacion.setText("0");
        preMedicamento.setText("");
        preDosis.setText("");
    }
}
