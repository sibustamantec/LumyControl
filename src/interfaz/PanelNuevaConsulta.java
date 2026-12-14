package interfaz;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import modelo.Anamnesis;
import modelo.ConsultaGeneral;
import modelo.ExamenClinico;
import modelo.HistoriaClinica;
import modelo.Mascota;
import servicio.Clinica;
import excepciones.ClinicaException;

/**
 * Nueva consulta — anamnesis, examen clínico, diagnóstico, servicios, productos
 * y recibo.
 * La interfaz recoge los datos, crea los objetos de modelo y delega en
 * {@link Clinica} y en el modelo. Las validaciones (fechas, temperatura, peso,
 * frecuencias, stock, consentimiento) y los cálculos del recibo viven en el
 * modelo y el servicio; el panel solo recoge datos y muestra resultados.
 *
 * Flujo (mismo orden que el de consola):
 *  1. Guardar la consulta (anamnesis + examen + diagnóstico).
 *  2. Agregar servicios del catálogo a la consulta (con consentimiento si aplica).
 *  3. Generar el recibo a partir de la consulta.
 *  4. Vender productos (descuentan inventario) y registrar el pago.
 */
public class PanelNuevaConsulta extends JPanel {
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final String SIN_ALTERACIONES = "Sin alteraciones";

    private final Clinica clinica;
    private final Runnable alGuardar;

    private JTextField campoBuscar;
    private JButton botonBuscar;
    private JLabel etiquetaPaciente;
    private Mascota mascotaActual;

    // Datos generales
    private JTextField campoFechaHora;
    private JTextField campoVeterinario;

    // Anamnesis
    private JTextField campoMotivo;
    private JTextField campoAlimento;
    private JTextField campoRacion;
    private JTextField campoHeces;
    private JTextField campoOrina;
    private JTextField campoVacunacion;
    private JTextField campoDesparasitacion;

    // Examen clínico
    private JTextField campoTemperatura;
    private JTextField campoPeso;
    private JTextField campoFC;
    private JTextField campoFR;
    private JTextField campoActitud;
    private JCheckBox checkPorSistemas;
    private JTextField[] camposSistemas;
    private JPanel panelSistemas;

    // Diagnóstico
    private JTextField campoDiagnostico;
    private JTextField campoTratamiento;

    private JButton botonGuardar;

    // Fase 2: servicios, productos y recibo sobre la consulta/recibo activos
    private ConsultaGeneral consultaActiva;
    private modelo.Recibo reciboActivo;
    private JButton botonAgregarServicio;
    private JButton botonGenerarRecibo;
    private JButton botonVenderProducto;
    private JButton botonPagar;
    private JTextArea areaReciboEnCurso;

    private static final String[] NOMBRES_SISTEMAS = {
            "Órganos de los sentidos", "Ganglios linfáticos", "Sistema respiratorio",
            "Sistema cardiovascular", "Sistema musculoesquelético", "Sistema digestivo",
            "Sistema neurológico", "Piel y pelaje", "Sistema reproductivo", "Sistema urinario"
    };
    public PanelNuevaConsulta(Clinica clinica, Runnable alGuardar) {
        this.clinica = clinica;
        this.alGuardar = alGuardar;
        setLayout(new BorderLayout(0, 14));
        setBackground(Estilo.FONDO);
        setBorder(new EmptyBorder(24, 28, 24, 28));
        add(PanelInicio.encabezado("Nueva consulta", "Registra la anamnesis, el examen clínico y el diagnóstico"), BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(0, 12));
        centro.setOpaque(false);

        // Buscar paciente
        campoBuscar = PanelInicio.campo();
        botonBuscar = PanelInicio.boton("Buscar");
        etiquetaPaciente = new JLabel("Paciente: (ninguno seleccionado)");
        etiquetaPaciente.setFont(Estilo.NEGRITA);
        etiquetaPaciente.setForeground(Estilo.TEXTO);
        JPanel buscar = Estilo.tarjeta(new BorderLayout(10, 8));
        buscar.add(new JLabel("Buscar por microchip o nombre"), BorderLayout.WEST);
        buscar.add(campoBuscar, BorderLayout.CENTER);
        buscar.add(botonBuscar, BorderLayout.EAST);
        buscar.add(etiquetaPaciente, BorderLayout.SOUTH);
        centro.add(buscar, BorderLayout.NORTH);

        JPanel columnas = new JPanel(new GridLayout(1, 2, 14, 0));
        columnas.setOpaque(false);
        columnas.add(construirColumnaDatos());
        columnas.add(construirColumnaExamen());
        centro.add(new JScrollPane(columnas), BorderLayout.CENTER);

        centro.add(construirPieYRecibo(), BorderLayout.SOUTH);

        add(centro, BorderLayout.CENTER);

        botonBuscar.addActionListener(e -> buscarPaciente());
        campoBuscar.addActionListener(e -> buscarPaciente());
        botonGuardar.addActionListener(e -> guardarConsulta());
        botonAgregarServicio.addActionListener(e -> agregarServicio());
        botonGenerarRecibo.addActionListener(e -> generarRecibo());
        botonVenderProducto.addActionListener(e -> venderProducto());
        botonPagar.addActionListener(e -> pagarRecibo());

        actualizarEstadoBotones();
    }
    private JPanel construirPieYRecibo() {
        botonGuardar = PanelInicio.boton("Guardar consulta");
        botonAgregarServicio = PanelInicio.boton("Agregar servicio");
        botonGenerarRecibo = PanelInicio.boton("Generar recibo");
        botonVenderProducto = PanelInicio.boton("Vender producto");
        botonPagar = PanelInicio.boton("Registrar pago");

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        acciones.setOpaque(false);
        acciones.add(botonGuardar);
        acciones.add(botonAgregarServicio);
        acciones.add(botonGenerarRecibo);
        acciones.add(botonVenderProducto);
        acciones.add(botonPagar);

        areaReciboEnCurso = PanelInicio.area("");
        areaReciboEnCurso.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JPanel recibo = Estilo.tarjeta(new BorderLayout(0, 8));
        recibo.add(Estilo.subtitulo("Consulta / recibo en curso"), BorderLayout.NORTH);
        JScrollPane sc = new JScrollPane(areaReciboEnCurso);
        sc.setPreferredSize(new Dimension(0, 130));
        recibo.add(sc, BorderLayout.CENTER);

        JPanel pie = new JPanel(new BorderLayout(0, 8));
        pie.setOpaque(false);
        pie.add(acciones, BorderLayout.NORTH);
        pie.add(recibo, BorderLayout.CENTER);
        return pie;
    }
    /** Habilita cada acción según la etapa del flujo en que está la consulta. */
    private void actualizarEstadoBotones() {
        boolean hayConsulta = consultaActiva != null;
        boolean hayRecibo = reciboActivo != null;
        boolean pagado = hayRecibo && reciboActivo.getPagado();
        botonGuardar.setEnabled(!hayConsulta);
        botonAgregarServicio.setEnabled(hayConsulta && !hayRecibo);
        botonGenerarRecibo.setEnabled(hayConsulta && !hayRecibo);
        botonVenderProducto.setEnabled(hayRecibo && !pagado);
        botonPagar.setEnabled(hayRecibo && !pagado);
        // Mientras haya una consulta en curso no se cambia de paciente.
        botonBuscar.setEnabled(!hayConsulta);
        campoBuscar.setEnabled(!hayConsulta);
    }
    private JPanel construirColumnaDatos() {
        campoFechaHora = PanelInicio.campo();
        campoFechaHora.setText(LocalDateTime.now().format(FORMATO));
        campoVeterinario = PanelInicio.campo();
        campoMotivo = PanelInicio.campo();
        campoAlimento = PanelInicio.campo();
        campoRacion = PanelInicio.campo();
        campoHeces = PanelInicio.campo();
        campoHeces.setText("Normales");
        campoOrina = PanelInicio.campo();
        campoOrina.setText("Normal");
        campoVacunacion = PanelInicio.campo();
        campoDesparasitacion = PanelInicio.campo();
        campoDiagnostico = PanelInicio.campo();
        campoTratamiento = PanelInicio.campo();

        JPanel campos = new JPanel(new GridLayout(0, 2, 8, 8));
        campos.setBackground(Color.WHITE);
        fila(campos, "Fecha y hora (aaaa-mm-dd HH:mm)", campoFechaHora);
        fila(campos, "Veterinario", campoVeterinario);
        fila(campos, "Motivo de consulta", campoMotivo);
        fila(campos, "Tipo de alimento", campoAlimento);
        fila(campos, "Ración", campoRacion);
        fila(campos, "Heces", campoHeces);
        fila(campos, "Orina", campoOrina);
        fila(campos, "Última vacunación (aaaa-mm-dd, opcional)", campoVacunacion);
        fila(campos, "Última desparasitación (aaaa-mm-dd, opcional)", campoDesparasitacion);
        fila(campos, "Diagnóstico", campoDiagnostico);
        fila(campos, "Tratamiento", campoTratamiento);

        JPanel tarjeta = Estilo.tarjeta(new BorderLayout(0, 10));
        tarjeta.add(Estilo.subtitulo("Datos de la consulta y anamnesis"), BorderLayout.NORTH);
        tarjeta.add(campos, BorderLayout.CENTER);
        return tarjeta;
    }
    private JPanel construirColumnaExamen() {
        campoTemperatura = PanelInicio.campo();
        campoPeso = PanelInicio.campo();
        campoFC = PanelInicio.campo();
        campoFR = PanelInicio.campo();
        campoActitud = PanelInicio.campo();
        campoActitud.setText("Alerta");

        JPanel constantes = new JPanel(new GridLayout(0, 2, 8, 8));
        constantes.setBackground(Color.WHITE);
        fila(constantes, "Temperatura (°C)", campoTemperatura);
        fila(constantes, "Peso (kg)", campoPeso);
        fila(constantes, "Frecuencia cardíaca (lpm)", campoFC);
        fila(constantes, "Frecuencia respiratoria (rpm)", campoFR);
        fila(constantes, "Actitud", campoActitud);

        checkPorSistemas = new JCheckBox("Registrar examen por sistemas (si no, todo queda \"Sin alteraciones\")");
        checkPorSistemas.setBackground(Color.WHITE);

        camposSistemas = new JTextField[NOMBRES_SISTEMAS.length];
        panelSistemas = new JPanel(new GridLayout(0, 2, 8, 8));
        panelSistemas.setBackground(Color.WHITE);
        for (int i = 0; i < NOMBRES_SISTEMAS.length; i++) {
            camposSistemas[i] = PanelInicio.campo();
            camposSistemas[i].setText(SIN_ALTERACIONES);
            camposSistemas[i].setEnabled(false);
            fila(panelSistemas, NOMBRES_SISTEMAS[i], camposSistemas[i]);
        }
        checkPorSistemas.addActionListener(e -> {
            boolean on = checkPorSistemas.isSelected();
            for (JTextField c : camposSistemas) {
                c.setEnabled(on);
            }
        });
        JPanel cuerpo = new JPanel(new BorderLayout(0, 8));
        cuerpo.setBackground(Color.WHITE);
        cuerpo.add(constantes, BorderLayout.NORTH);
        JPanel sur = new JPanel(new BorderLayout(0, 6));
        sur.setBackground(Color.WHITE);
        sur.add(checkPorSistemas, BorderLayout.NORTH);
        sur.add(panelSistemas, BorderLayout.CENTER);
        cuerpo.add(sur, BorderLayout.CENTER);

        JPanel tarjeta = Estilo.tarjeta(new BorderLayout(0, 10));
        tarjeta.add(Estilo.subtitulo("Examen clínico"), BorderLayout.NORTH);
        tarjeta.add(new JScrollPane(cuerpo), BorderLayout.CENTER);
        return tarjeta;
    }
    private void fila(JPanel contenedor, String etiqueta, JComponent campo) {
        contenedor.add(new JLabel(etiqueta));
        contenedor.add(campo);
    }
    /** Listener: busca la mascota mediante la clínica y la fija como paciente. */
    private void buscarPaciente() {
        String dato = campoBuscar.getText().trim();
        if (dato.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Escribe el microchip o nombre de la mascota.",
                    "Falta el dato", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Mascota m = clinica.buscarMascota(dato);
        if (m == null) {
            ArrayList<Mascota> coincidencias = clinica.buscarMascotasParcial(dato);
            if (coincidencias.isEmpty()) {
                mascotaActual = null;
                etiquetaPaciente.setText("Paciente: (no encontrado)");
                JOptionPane.showMessageDialog(this, "No se encontró ninguna mascota con ese dato.",
                        "Sin resultados", JOptionPane.WARNING_MESSAGE);
                return;
            } else if (coincidencias.size() == 1) {
                m = coincidencias.get(0);
            } else {
                String[] etiquetas = new String[coincidencias.size()];
                for (int i = 0; i < coincidencias.size(); i++) {
                    Mascota c = coincidencias.get(i);
                    etiquetas[i] = c.getNombre() + " (microchip: "
                            + (c.getMicrochip() == null || c.getMicrochip().isEmpty() ? "—" : c.getMicrochip()) + ")";
                }
                String elegida = (String) JOptionPane.showInputDialog(this,
                        "Hay varias coincidencias. Elige una:", "Seleccionar mascota",
                        JOptionPane.QUESTION_MESSAGE, null, etiquetas, etiquetas[0]);
                if (elegida == null) {
                    return;
                }
                m = coincidencias.get(java.util.Arrays.asList(etiquetas).indexOf(elegida));
            }
        }
        mascotaActual = m;
        etiquetaPaciente.setText("Paciente: " + m.getNombre()
                + " (" + m.getEspecie() + ", tutor: " + m.getTutor().getNombre() + ")");
        if (campoAlimento.getText().trim().isEmpty()) {
            campoAlimento.setText(m.getAlimentacion());
        }
    }
    /**
     * Listener: arma anamnesis, examen y consulta a partir del formulario y los
     * registra mediante la clínica. Solo recoge y convierte datos; las reglas
     * de validación y las alertas las resuelven el modelo y el servicio.
     */
    private void guardarConsulta() {
        if (mascotaActual == null) {
            JOptionPane.showMessageDialog(this, "Primero busca y selecciona un paciente.",
                    "Falta el paciente", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        try {
            LocalDateTime fechaHora = LocalDateTime.parse(campoFechaHora.getText().trim(), FORMATO);

            Anamnesis anamnesis = new Anamnesis(
                    campoMotivo.getText().trim(),
                    campoAlimento.getText().trim(),
                    campoRacion.getText().trim(),
                    campoHeces.getText().trim(),
                    campoOrina.getText().trim(),
                    vacioANull(campoVacunacion.getText().trim()),
                    vacioANull(campoDesparasitacion.getText().trim()));

            double temperatura = Double.parseDouble(campoTemperatura.getText().trim().replace(',', '.'));
            double peso = Double.parseDouble(campoPeso.getText().trim().replace(',', '.'));
            int fc = Integer.parseInt(campoFC.getText().trim());
            int fr = Integer.parseInt(campoFR.getText().trim());
            String[] s = new String[NOMBRES_SISTEMAS.length];
            for (int i = 0; i < s.length; i++) {
                String v = checkPorSistemas.isSelected() ? camposSistemas[i].getText().trim() : SIN_ALTERACIONES;
                s[i] = v.isEmpty() ? SIN_ALTERACIONES : v;
            }
            ExamenClinico examen = new ExamenClinico(temperatura, peso, fc, fr, campoActitud.getText().trim(),
                    s[0], s[1], s[2], s[3], s[4], s[5], s[6], s[7], s[8], s[9]);

            String numero = clinica.siguienteNumeroConsulta();
            ConsultaGeneral consulta = new ConsultaGeneral(numero, fechaHora,
                    campoVeterinario.getText().trim(), anamnesis, examen,
                    campoDiagnostico.getText().trim(), campoTratamiento.getText().trim());

            clinica.registrarConsulta(consulta);
            HistoriaClinica historia = clinica.getHistoria(mascotaActual);
            historia.agregarConsulta(consulta);
            mascotaActual.setPeso(examen.getPeso());
            alGuardar.run();

            consultaActiva = consulta;
            reciboActivo = null;
            actualizarEstadoBotones();
            mostrarResumenEnCurso();

            JOptionPane.showMessageDialog(this,
                    "Consulta " + numero + " registrada para " + mascotaActual.getNombre() + "."
                            + construirAvisos(consulta, anamnesis)
                            + "\n\nAhora puedes agregar servicios y generar el recibo.",
                    "Consulta guardada", JOptionPane.INFORMATION_MESSAGE);
        } catch (java.time.format.DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "La fecha y hora deben tener el formato aaaa-mm-dd HH:mm.",
                    "Dato inválido", JOptionPane.ERROR_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Revisa los campos numéricos (temperatura, peso, FC y FR).",
                    "Dato inválido", JOptionPane.ERROR_MESSAGE);
        } catch (ClinicaException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "No se pudo registrar la consulta", JOptionPane.ERROR_MESSAGE);
        }
    }
    /**
     * Listener: elige un servicio del catálogo, lo copia (como el flujo de
     * consola) y lo agrega a la consulta. El consentimiento y su exigencia los
     * decide el modelo; aquí solo se pregunta y se pasa la autorización.
     */
    private void agregarServicio() {
        if (consultaActiva == null) {
            return;
        }
        ArrayList<modelo.Servicio> catalogo = clinica.getServiciosDisponibles();
        if (catalogo.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No hay servicios en el catálogo. Regístralos en \"Catálogo de servicios\".",
                    "Catálogo vacío", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String[] etiquetas = new String[catalogo.size()];
        for (int i = 0; i < catalogo.size(); i++) {
            modelo.Servicio s = catalogo.get(i);
            etiquetas[i] = s.getTipoProcedimiento() + " — $" + s.calcularCostoServiciosTotal();
        }
        String elegido = (String) JOptionPane.showInputDialog(this,
                "Elige un servicio para agregar a la consulta:", "Agregar servicio",
                JOptionPane.QUESTION_MESSAGE, null, etiquetas, etiquetas[0]);
        if (elegido == null) {
            return;
        }
        modelo.Servicio base = catalogo.get(java.util.Arrays.asList(etiquetas).indexOf(elegido));

        try {
            modelo.Servicio servicio = base.copiar(campoVeterinario.getText().trim());
            boolean autorizado = true;
            if (servicio.requiereConsentimiento()) {
                int r = JOptionPane.showConfirmDialog(this,
                        "Este servicio requiere consentimiento del tutor.\n¿El tutor lo autoriza?",
                        "Consentimiento", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
                autorizado = (r == JOptionPane.YES_OPTION);
            }
            consultaActiva.agregarServicio(servicio, autorizado);
            alGuardar.run();
            mostrarResumenEnCurso();
        } catch (ClinicaException ex) {
            mostrarError(ex, "No se pudo agregar el servicio");
        }
    }
    /**
     * Listener: genera el recibo de la consulta activa mediante el modelo y lo
     * registra en la clínica. Los totales los calcula el recibo.
     */
    private void generarRecibo() {
        if (consultaActiva == null || reciboActivo != null) {
            return;
        }
        reciboActivo = consultaActiva.generarRecibo(
                clinica.siguienteNumeroRecibo(), mascotaActual.getTutor(), mascotaActual);
        clinica.registrarRecibo(reciboActivo);
        alGuardar.run();
        actualizarEstadoBotones();
        mostrarResumenEnCurso();
        JOptionPane.showMessageDialog(this,
                "Recibo " + reciboActivo.getNumeroRecibo() + " generado.\n"
                        + "Ahora puedes vender productos o registrar el pago.",
                "Recibo generado", JOptionPane.INFORMATION_MESSAGE);
    }
    /**
     * Listener: elige un producto de venta y una cantidad; descuenta el
     * inventario y lo agrega al recibo. El control de stock lo hace el modelo.
     */
    private void venderProducto() {
        if (reciboActivo == null) {
            return;
        }
        ArrayList<modelo.Producto> ventas = clinica.buscarProductosParcial("", modelo.Producto.Tipo.VENTA);
        if (ventas.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No hay productos de venta en el inventario.",
                    "Sin productos", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String[] etiquetas = new String[ventas.size()];
        for (int i = 0; i < ventas.size(); i++) {
            modelo.Producto p = ventas.get(i);
            etiquetas[i] = "[" + p.getCodigo() + "] " + p.getNombre()
                    + " — $" + p.getPrecioVenta() + " (stock: " + p.getCantidad() + ")";
        }
        String elegido = (String) JOptionPane.showInputDialog(this,
                "Elige un producto para vender:", "Vender producto",
                JOptionPane.QUESTION_MESSAGE, null, etiquetas, etiquetas[0]);
        if (elegido == null) {
            return;
        }
        modelo.Producto producto = ventas.get(java.util.Arrays.asList(etiquetas).indexOf(elegido));

        String texto = JOptionPane.showInputDialog(this, "Cantidad de " + producto.getNombre() + ":", "1");
        if (texto == null) {
            return;
        }
        try {
            int cantidad = Integer.parseInt(texto.trim());
            producto.reducirCantidad(cantidad); // el modelo valida el stock
            reciboActivo.agregarLineaProducto(new modelo.LineaProducto(producto, cantidad));
            alGuardar.run();
            mostrarResumenEnCurso();
            if (producto.verificarStockBajo()) {
                JOptionPane.showMessageDialog(this,
                        "⚠ Stock bajo de " + producto.getNombre() + " (" + producto.getCantidad() + " restantes).",
                        "Aviso de inventario", JOptionPane.WARNING_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "La cantidad debe ser un número entero.",
                    "Dato inválido", JOptionPane.ERROR_MESSAGE);
        } catch (ClinicaException ex) {
            mostrarError(ex, "No se pudo vender el producto");
        }
    }
    /**
     * Listener: delega el pago en el recibo. El cálculo de totales y puntos lo
     * hace el modelo; aquí solo se muestra el resultado y se reinicia el flujo.
     */
    private void pagarRecibo() {
        if (reciboActivo == null) {
            return;
        }
        try {
            reciboActivo.pagar();
            alGuardar.run();
            mostrarResumenEnCurso();
            actualizarEstadoBotones();
            JOptionPane.showMessageDialog(this,
                    "Recibo " + reciboActivo.getNumeroRecibo() + " pagado.\n"
                            + "Puntos de fidelidad del tutor: " + reciboActivo.getTutor().getPuntosFidelidad(),
                    "Pago registrado", JOptionPane.INFORMATION_MESSAGE);
            limpiarConsulta();
        } catch (ClinicaException ex) {
            mostrarError(ex, "No se pudo registrar el pago");
        }
    }
    /** Muestra el estado actual de la consulta/recibo usando el texto del modelo. */
    private void mostrarResumenEnCurso() {
        if (reciboActivo != null) {
            areaReciboEnCurso.setText(reciboActivo.imprimirRecibo());
        } else if (consultaActiva != null) {
            StringBuilder sb = new StringBuilder(consultaActiva.resumen());
            sb.append("\n\nServicios:");
            if (consultaActiva.getServicios().isEmpty()) {
                sb.append(" (ninguno)");
            }
            for (modelo.Servicio s : consultaActiva.getServicios()) {
                sb.append("\n  - ").append(s.getTipoProcedimiento())
                        .append(": $").append(s.calcularCostoServiciosTotal());
            }
            areaReciboEnCurso.setText(sb.toString());
        } else {
            areaReciboEnCurso.setText("");
        }
        areaReciboEnCurso.setCaretPosition(0);
    }
    private void mostrarError(ClinicaException ex, String titulo) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), titulo, JOptionPane.ERROR_MESSAGE);
    }
    /** Las condiciones de alerta las evalúa el modelo; aquí solo se listan. */
    private String construirAvisos(ConsultaGeneral consulta, Anamnesis anamnesis) {
        StringBuilder sb = new StringBuilder();
        if (consulta.hayAlerta(mascotaActual.getEspecie())) {
            sb.append("\n⚠ Fiebre o constantes vitales fuera de rango.");
        }
        if (anamnesis.requiereVacunacion()) {
            sb.append("\n⚠ El paciente requiere vacunación.");
        }
        if (anamnesis.requiereDesparacitacion()) {
            sb.append("\n⚠ El paciente requiere desparasitación.");
        }
        if (consulta.esNocturno()) {
            sb.append("\nℹ Horario nocturno: se aplicará recargo del 20% a los servicios.");
        }
        return sb.toString();
    }
    private String vacioANull(String s) {
        return s.isEmpty() ? null : s;
    }
    private void limpiarConsulta() {
        mascotaActual = null;
        consultaActiva = null;
        reciboActivo = null;
        if (areaReciboEnCurso != null) {
            areaReciboEnCurso.setText("");
        }
        actualizarEstadoBotones();
        etiquetaPaciente.setText("Paciente: (ninguno seleccionado)");
        campoBuscar.setText("");
        campoFechaHora.setText(LocalDateTime.now().format(FORMATO));
        campoVeterinario.setText("");
        campoMotivo.setText("");
        campoAlimento.setText("");
        campoRacion.setText("");
        campoHeces.setText("Normales");
        campoOrina.setText("Normal");
        campoVacunacion.setText("");
        campoDesparasitacion.setText("");
        campoDiagnostico.setText("");
        campoTratamiento.setText("");
        campoTemperatura.setText("");
        campoPeso.setText("");
        campoFC.setText("");
        campoFR.setText("");
        campoActitud.setText("Alerta");
        checkPorSistemas.setSelected(false);
        for (JTextField c : camposSistemas) {
            c.setText(SIN_ALTERACIONES);
            c.setEnabled(false);
        }
    }
}
