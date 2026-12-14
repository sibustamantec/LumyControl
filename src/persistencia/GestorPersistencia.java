package persistencia;

import excepciones.ClinicaException;
import excepciones.PersistenciaException;
import modelo.Anamnesis;
import modelo.ConsultaEspecializada;
import modelo.ConsultaGeneral;
import modelo.ExamenClinico;
import modelo.Jaula;
import modelo.LineaProducto;
import modelo.Mascota;
import modelo.ProcedimientoQuirurgico;
import modelo.Producto;
import modelo.Recibo;
import modelo.Servicio;
import modelo.ServicioPreventivo;
import modelo.Tutor;
import servicio.Clinica;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * Guarda y carga la información en archivos de texto dentro de la 
 * carpeta "datos". Cada línea es un registro y sus campos van
 * separados por ";".
 */

public class GestorPersistencia {

    private static final Path CARPETA = Paths.get("datos");
    private static final String SEPARADOR = ";";

  
    private interface Fila {
        void procesar(String[] campos) throws ClinicaException;
    }

    private GestorPersistencia() {
    }

    //Guardar

    public static void guardar(Clinica c) throws PersistenciaException {
        try {
            Files.createDirectories(CARPETA);

        
            Map<Mascota, Integer> idMascota = new IdentityHashMap<>();
            for (int i = 0; i < c.getMascotas().size(); i++) {
                idMascota.put(c.getMascotas().get(i), i);
            }

            List<String> tutores = new ArrayList<>();
            c.getTutores().forEach(t -> tutores.add(linea(t.getDocumento(), t.getNombre(), t.getDireccion(),
                    t.getCorreo(), t.getTelefono(), String.valueOf(t.getPuntosFidelidad()))));
            escribir("tutores.txt", tutores);

            List<String> mascotas = new ArrayList<>();
            c.getMascotas().forEach(m -> mascotas.add(linea(m.getTutor().getDocumento(), m.getNombre(), m.getRaza(),
                    m.getTemperamento(), String.valueOf(m.getFechaNacimiento()), m.getSexo(), m.getAlimentacion(),
                    m.getEspecie(), m.getColor(), m.getEstReproductivo(), m.getMicrochip(),
                    String.valueOf(m.getPeso()), unirAlergias(m.getAlergias()))));
            escribir("mascotas.txt", mascotas);

            List<String> productos = new ArrayList<>();
            c.getProductos().forEach(p -> productos.add(linea(p.getCodigo(), p.getNombre(), p.getTipo().name(),
                    String.valueOf(p.getPrecioVenta()), String.valueOf(p.getCostoCompra()),
                    String.valueOf(p.getCantidad()), String.valueOf(p.getStockMinimo()))));
            escribir("productos.txt", productos);

            List<String> catalogo = new ArrayList<>();
            c.getServiciosDisponibles().forEach(s -> catalogo.add(linea(camposServicio(s))));
            escribir("servicios.txt", catalogo);

            List<String> consultas = new ArrayList<>();
            List<String> serviciosConsulta = new ArrayList<>();
            for (Mascota m : c.getMascotas()) {
                for (ConsultaGeneral cg : c.getHistoria(m).getConsultas()) {
                    consultas.add(lineaConsulta(idMascota.get(m), cg));
                    for (Servicio s : cg.getServicios()) {
                        serviciosConsulta.add(linea(concatenar(new String[]{cg.getNumeroConsulta()}, camposServicio(s))));
                    }
                }
            }
            escribir("consultas.txt", consultas);
            escribir("consulta_servicios.txt", serviciosConsulta);

            List<String> delDia = new ArrayList<>();
            c.getConsultasDelDia().forEach(cg -> delDia.add(linea(cg.getNumeroConsulta())));
            escribir("consultas_dia.txt", delDia);

            List<String> recibos = new ArrayList<>();
            List<String> productosRecibo = new ArrayList<>();
            for (Recibo r : c.getRecibos()) {
                recibos.add(linea(r.getNumeroRecibo(), String.valueOf(r.getFechaEmision()),
                        r.getTutor().getDocumento(), String.valueOf(idMascota.get(r.getMascota())),
                        r.getConsulta().getNumeroConsulta(), String.valueOf(r.getPagado()),
                        String.valueOf(r.getCostoBaseTotal()), String.valueOf(r.getRecargo()),
                        String.valueOf(r.getDescuento()), String.valueOf(r.getTotalFinal()),
                        String.valueOf(r.getPuntosGenerados())));
                for (LineaProducto l : r.getProducto()) {
                    productosRecibo.add(linea(r.getNumeroRecibo(), l.getProducto().getCodigo(),
                            String.valueOf(l.getCantidad()), String.valueOf(l.getPrecioUnitario())));
                }
            }
            escribir("recibos.txt", recibos);
            escribir("recibo_productos.txt", productosRecibo);

            List<String> insumos = new ArrayList<>();
            c.getInsumosGastados().forEach(l -> insumos.add(linea(l.getProducto().getCodigo(),
                    String.valueOf(l.getCantidad()), String.valueOf(l.getPrecioUnitario()))));
            escribir("insumos.txt", insumos);

            List<String> jaulas = new ArrayList<>();
            for (int i = 0; i < c.getCantidadFilasJaulas(); i++) {
                for (int j = 0; j < c.getCantidadColumnasJaulas(); j++) {
                    Jaula jaula = c.buscarJaula(i, j);
                    int id = jaula.getPaciente() == null ? -1 : idMascota.get(jaula.getPaciente());
                    jaulas.add(linea(String.valueOf(i), String.valueOf(j), jaula.getEstado(), String.valueOf(id)));
                }
            }
            escribir("jaulas.txt", jaulas);
        } catch (IOException e) {
            throw new PersistenciaException("No se pudieron guardar los datos: " + e.getMessage(), e);
        }
    }

    private static String lineaConsulta(int idMascota, ConsultaGeneral cg) {
        Anamnesis a = cg.getAnamnesis();
        ExamenClinico e = cg.getExamenClinico();
        String[] anamnesis = a == null ? vacios(7) : new String[]{a.getMotivoConsulta(), a.getTipoAlimento(),
                a.getRacion(), a.getHeces(), a.getOrina(), String.valueOf(a.getUltimaVacunacion()),
                String.valueOf(a.getUltimaDesparacitacion())};
        if (a != null) {
            if (a.getUltimaVacunacion() == null) anamnesis[5] = "";
            if (a.getUltimaDesparacitacion() == null) anamnesis[6] = "";
        }
        String[] examen = e == null ? vacios(15) : new String[]{String.valueOf(e.getTemperatura()),
                String.valueOf(e.getPeso()), String.valueOf(e.getFrecuenciaCardiaca()),
                String.valueOf(e.getFrecuenciaRespiratoria()), e.getActitud(), e.getOrganosDeLosSentidos(),
                e.getGangliosLinfaticos(), e.getSistemaRespiratorio(), e.getSistemaCardiovascular(),
                e.getSistemaMusculoesqueletico(), e.getSistemaDigestivo(), e.getSistemaNeurologico(),
                e.getPielYPelaje(), e.getSistemaReproductivo(), e.getSistemaUrinario()};
        String[] base = {String.valueOf(idMascota), cg.getNumeroConsulta(), cg.getFechaHora().toString(),
                cg.getVeterinario(), cg.getDiagnostico(), cg.getTratamiento(), a == null ? "0" : "1"};
        return linea(concatenar(concatenar(base, anamnesis), concatenar(new String[]{e == null ? "0" : "1"}, examen)));
    }

   
    private static String[] camposServicio(Servicio s) {
        String[] propios = s.aCampos();
        String[] base = {propios[0], String.valueOf(s.getFecha()), s.getTipoProcedimiento(), s.getDescripcion(),
                s.getVeterinario(), s.getResultado(), String.valueOf(s.getCostoBase())};
        String[] resto = new String[propios.length - 1];
        System.arraycopy(propios, 1, resto, 0, resto.length);
        return concatenar(base, resto);
    }

    // Cargar

   
    public static void cargar(Clinica c) throws PersistenciaException {
        Map<String, ConsultaGeneral> consultasPorNumero = new HashMap<>();

        leer("tutores.txt", f -> c.registrarTutor(
                new Tutor(f[1], f[2], f[3], f[4], f[0], Integer.parseInt(f[5]))));

        leer("mascotas.txt", f -> {
            Tutor t = c.buscarTutor(f[0]);
            if (t == null) throw new PersistenciaException("Tutor no encontrado: " + f[0]);
            Mascota m = new Mascota(t, f[1], f[2], f[3], f[4], f[5], f[6], f[7], f[8], f[9], f[10],
                    Double.parseDouble(f[11]));
            partirAlergias(f[12]).forEach(m::agregarAlergia);
            c.registrarMascota(m);
        });

        leer("productos.txt", f -> c.registrarProducto(new Producto(f[0], f[1], Producto.Tipo.valueOf(f[2]),
                Double.parseDouble(f[3]), Double.parseDouble(f[4]), Integer.parseInt(f[5]), Integer.parseInt(f[6]))));

        leer("servicios.txt", f -> c.registrarServicio(servicioDesde(f, 0)));

        leer("consultas.txt", f -> {
            Mascota m = mascotaPorId(c, f[0]);
            Anamnesis a = f[6].equals("1")
                    ? new Anamnesis(f[7], f[8], f[9], f[10], f[11], f[12], f[13]) : null;
            ExamenClinico e = f[14].equals("1")
                    ? new ExamenClinico(Double.parseDouble(f[15]), Double.parseDouble(f[16]),
                    Integer.parseInt(f[17]), Integer.parseInt(f[18]), f[19], f[20], f[21], f[22], f[23], f[24],
                    f[25], f[26], f[27], f[28], f[29]) : null;
            ConsultaGeneral cg = new ConsultaGeneral(f[1], LocalDateTime.parse(f[2]), f[3], a, e, f[4], f[5]);
            c.getHistoria(m).agregarConsulta(cg);
            consultasPorNumero.put(cg.getNumeroConsulta(), cg);
        });

        leer("consulta_servicios.txt", f -> {
            ConsultaGeneral cg = consultasPorNumero.get(f[0]);
            if (cg == null) throw new PersistenciaException("Consulta no encontrada: " + f[0]);
            cg.agregarServicio(servicioDesde(f, 1), true);
        });

        leer("consultas_dia.txt", f -> {
            ConsultaGeneral cg = consultasPorNumero.get(f[0]);
            if (cg == null) throw new PersistenciaException("Consulta no encontrada: " + f[0]);
            c.registrarConsulta(cg);
        });

      
        Map<String, List<String[]>> productosPorRecibo = new HashMap<>();
        leer("recibo_productos.txt", f -> productosPorRecibo.computeIfAbsent(f[0], k -> new ArrayList<>()).add(f));

        leer("recibos.txt", f -> {
            Tutor t = c.buscarTutor(f[2]);
            ConsultaGeneral cg = consultasPorNumero.get(f[4]);
            if (t == null || cg == null) throw new PersistenciaException("Recibo " + f[0] + " con datos incompletos.");
            Recibo r = new Recibo(f[0], t, mascotaPorId(c, f[3]), cg);
            for (String[] p : productosPorRecibo.getOrDefault(f[0], List.of())) {
                Producto producto = c.buscarProducto(p[1]);
                if (producto == null) throw new PersistenciaException("Producto no encontrado: " + p[1]);
                r.agregarLineaProducto(new LineaProducto(producto, Integer.parseInt(p[2]), Double.parseDouble(p[3])));
            }
            r.restaurar(LocalDate.parse(f[1]), Boolean.parseBoolean(f[5]), Double.parseDouble(f[6]),
                    Double.parseDouble(f[7]), Double.parseDouble(f[8]), Integer.parseInt(f[9]),
                    Integer.parseInt(f[10]));
            c.registrarRecibo(r);
        });

        leer("insumos.txt", f -> {
            Producto p = c.buscarProducto(f[0]);
            if (p == null) throw new PersistenciaException("Insumo no encontrado: " + f[0]);
            // solo se vuelve a listar el gasto: el stock ya quedó guardado en productos.txt
            c.getInsumosGastados().add(new LineaProducto(p, Integer.parseInt(f[1]), Double.parseDouble(f[2])));
        });

        leer("jaulas.txt", f -> {
            Jaula j = c.buscarJaula(Integer.parseInt(f[0]), Integer.parseInt(f[1]));
            if (j == null) throw new PersistenciaException("Jaula inexistente: " + f[0] + "," + f[1]);
            j.restaurar(f[2], f[3].equals("-1") ? null : mascotaPorId(c, f[3]));
        });
    }

    private static Servicio servicioDesde(String[] f, int o) throws ClinicaException {
        String tipo = f[o + 2], descripcion = f[o + 3], veterinario = f[o + 4], resultado = f[o + 5];
        double costo = Double.parseDouble(f[o + 6]);
        Servicio s;
        switch (f[o]) {
            case "ESP" -> s = new ConsultaEspecializada(tipo, descripcion, veterinario, resultado, costo,
                    f[o + 7], f[o + 8], f[o + 9], Double.parseDouble(f[o + 10]), Boolean.parseBoolean(f[o + 11]));
            case "QUI" -> s = new ProcedimientoQuirurgico(tipo, descripcion, veterinario, resultado, costo,
                    f[o + 7], f[o + 8], Boolean.parseBoolean(f[o + 9]), Integer.parseInt(f[o + 10]),
                    Integer.parseInt(f[o + 11]), Integer.parseInt(f[o + 12]));
            case "PRE" -> s = new ServicioPreventivo(tipo, descripcion, veterinario, resultado, costo,
                    f[o + 7], f[o + 8], f[o + 9]);
            default -> throw new PersistenciaException("Tipo de servicio desconocido: " + f[o]);
        }
        s.setFecha(LocalDate.parse(f[o + 1]));
        return s;
    }

    private static Mascota mascotaPorId(Clinica c, String id) throws PersistenciaException {
        int i = Integer.parseInt(id);
        if (i < 0 || i >= c.getMascotas().size()) throw new PersistenciaException("Mascota inexistente: " + id);
        return c.getMascotas().get(i);
    }

    //Utilidades

  
    private static void leer(String nombre, Fila fila) throws PersistenciaException {
        Path archivo = CARPETA.resolve(nombre);
        if (!Files.exists(archivo)) return;
        int numero = 0;
        try {
            for (String linea : Files.readAllLines(archivo, StandardCharsets.UTF_8)) {
                numero++;
                if (linea.isBlank()) continue;
                fila.procesar(partir(linea));
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo leer " + nombre + ": " + e.getMessage(), e);
        } catch (PersistenciaException e) {
            throw new PersistenciaException(nombre + ", línea " + numero + ": " + e.getMessage(), e);
        } catch (ClinicaException | RuntimeException e) { // dato inválido, número mal escrito, falta un campo...
            throw new PersistenciaException(nombre + ", línea " + numero + ": " + e.getMessage(), e);
        }
    }

  
    private static void escribir(String nombre, List<String> lineas) throws IOException {
        Path temporal = CARPETA.resolve(nombre + ".tmp");
        Files.write(temporal, lineas, StandardCharsets.UTF_8);
        Files.move(temporal, CARPETA.resolve(nombre), StandardCopyOption.REPLACE_EXISTING);
    }

    private static String linea(String... campos) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < campos.length; i++) {
            if (i > 0) sb.append(SEPARADOR);
            sb.append(escapar(campos[i]));
        }
        return sb.toString();
    }

    private static String[] partir(String linea) {
        String[] campos = linea.split(SEPARADOR, -1);
        for (int i = 0; i < campos.length; i++) {
            campos[i] = desescapar(campos[i]);
        }
        return campos;
    }

  
    private static String escapar(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace(";", "\\p").replace(",", "\\c")
                .replace("\r", "").replace("\n", "\\n");
    }

    private static String desescapar(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch == '\\' && i + 1 < s.length()) {
                char sig = s.charAt(++i);
                switch (sig) {
                    case 'p' -> sb.append(';');
                    case 'c' -> sb.append(',');
                    case 'n' -> sb.append('\n');
                    default -> sb.append(sig);
                }
            } else {
                sb.append(ch);
            }
        }
        return sb.toString();
    }

    private static String unirAlergias(List<String> alergias) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < alergias.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(escapar(alergias.get(i)));
        }
        return sb.toString();
    }

    private static List<String> partirAlergias(String texto) {
        List<String> alergias = new ArrayList<>();
        if (texto.isEmpty()) return alergias;
        for (String a : texto.split(",", -1)) {
            alergias.add(desescapar(a));
        }
        return alergias;
    }

    private static String[] concatenar(String[] a, String[] b) {
        String[] r = new String[a.length + b.length];
        System.arraycopy(a, 0, r, 0, a.length);
        System.arraycopy(b, 0, r, a.length, b.length);
        return r;
    }

    private static String[] vacios(int n) {
        String[] r = new String[n];
        java.util.Arrays.fill(r, "");
        return r;
    }
}