package servicio;
import excepciones.ConsentimientoRequeridoException;
import excepciones.RegistroDuplicadoException;
import excepciones.DatoInvalidoException;
import excepciones.JaulaNoDisponibleException;
import excepciones.ReciboPagadoException;
import excepciones.StockInsuficienteException;
import modelo.ConsultaGeneral;
import modelo.HistoriaClinica;
import modelo.Jaula;
import modelo.LineaProducto;
import modelo.Mascota;
import modelo.Producto;
import modelo.Recibo;
import modelo.Servicio;
import modelo.Tutor;
import modelo.Producto.Tipo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Objects;
import java.text.Normalizer;
import java.util.stream.Collectors;

public class Clinica {
    private ArrayList<Tutor> tutores;
    private ArrayList<Mascota> mascotas;
    private ArrayList<Producto> productos;
    private ArrayList<Servicio> serviciosDisponibles; // catálogo; al usarlos en una consulta se usa servicio.copiar(...)
    private ArrayList<Recibo> recibos;
    private ArrayList<ConsultaGeneral> consultasDelDia;
    private ArrayList<LineaProducto> insumosGastados; // insumos usados en el día, para el cierre
    private final HashMap<Mascota, HistoriaClinica> historias = new HashMap<>();
    private Jaula[][] jaulas; // Matriz de jaulas: 2 filas x 5 columnas

    public Clinica(){
        tutores = new ArrayList<>();
        mascotas = new ArrayList<>();
        productos = new ArrayList<>();
        serviciosDisponibles = new ArrayList<>();
        recibos = new ArrayList<>();
        consultasDelDia = new ArrayList<>();
        insumosGastados = new ArrayList<>();
        jaulas = new Jaula[2][5];
        for(int i = 0; i < jaulas.length; i++){
            for(int j = 0; j < jaulas[i].length; j++){
                jaulas[i][j] = new Jaula(i, j);
            }
        }
    }

    public ArrayList<Tutor> getTutores(){return tutores;}
    public ArrayList<Mascota> getMascotas(){return mascotas;}
    public ArrayList<Producto> getProductos(){return productos;}
    public ArrayList<Servicio> getServiciosDisponibles(){return serviciosDisponibles;}
    public ArrayList<Recibo> getRecibos(){return recibos;}
    public ArrayList<ConsultaGeneral> getConsultasDelDia(){return consultasDelDia;}
    public ArrayList<LineaProducto> getInsumosGastados(){return insumosGastados;}

    public boolean registrarTutor(Tutor t) throws RegistroDuplicadoException {
        if(buscarTutor(t.getDocumento()) != null){
            throw new RegistroDuplicadoException("Ya existe un tutor con ese documento.");
        }
        tutores.add(t);
        return true;
    }

    public boolean registrarMascota(Mascota m)throws RegistroDuplicadoException {
        String chip = m.getMicrochip();
        if(chip != null && !chip.isEmpty()){
            for(Mascota otra : mascotas){
                if(chip.equals(otra.getMicrochip())){
                    throw new RegistroDuplicadoException("Ya existe una mascota con ese microchip.");
                }
            }
        }
        mascotas.add(m);
        // deja la mascota también en la lista de su tutor (agregarMascota evita duplicados)
        if(m.getTutor() != null){m.getTutor().agregarMascota(m);}
        return true;
    }

    public boolean registrarProducto(Producto p) throws RegistroDuplicadoException {
        if(buscarProducto(p.getCodigo()) != null){
            throw new RegistroDuplicadoException("Ya existe un producto con ese código.");
        }
        productos.add(p);
        return true;
    }

    public void registrarServicio(Servicio s) throws RegistroDuplicadoException, DatoInvalidoException {
        if(s == null){throw new DatoInvalidoException("Servicio inválido.");}
        if(buscarServicio(s.getTipoProcedimiento()) != null){
            throw new RegistroDuplicadoException("Ya existe un servicio con ese tipo de procedimiento.");
        }
        serviciosDisponibles.add(s);
    }

    public boolean registrarConsulta(ConsultaGeneral c) throws RegistroDuplicadoException {
        for(ConsultaGeneral otra : consultasDelDia){
            if(otra.getNumeroConsulta().equals(c.getNumeroConsulta())){
                throw new RegistroDuplicadoException("Ya existe una consulta con ese número.");
            }
        }
        consultasDelDia.add(c);
        return true;
    }

    public void registrarRecibo(Recibo r){
        recibos.add(r);
    }

    public boolean registrarGastoInsumo(String codigo, int cantidad) throws DatoInvalidoException, StockInsuficienteException {
        Producto p = buscarProducto(codigo);
        if(p == null){throw new DatoInvalidoException("No se encontró un producto con ese código.");}
        if(p.getTipo() != Producto.Tipo.INSUMO){throw new DatoInvalidoException("El producto no es un insumo.");}
        LineaProducto linea = new LineaProducto(p, cantidad);
        p.reducirCantidad(cantidad);
        insumosGastados.add(linea);
        return true;
    }

    public Tutor buscarTutor(String documento){
        for(Tutor t : tutores){
            if(t.getDocumento().equals(documento)){return t;}
        }
        return null;
    }

    public Mascota buscarMascota(String dato){
        for(Mascota m : mascotas){
            if(m.getMicrochip() != null && m.getMicrochip().equals(dato)){return m;}
        }
        for(Mascota m : mascotas){
            if(m.getNombre().equalsIgnoreCase(dato)){return m;}
        }
        return null;
    }

    public Producto buscarProducto(String codigo){
        for(Producto p : productos){
            if(p.getCodigo().equals(codigo)){return p;}
        }
        return null;
    }

    private static String normalizar(String s){
        if(s == null){return "";}
        return Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase().trim();
    }

    private static boolean contieneTodas(String texto, String consulta){
        String base = normalizar(texto);
        String q = normalizar(consulta);
        if(q.isEmpty()){return false;}
        for(String palabra : q.split("\\s+")){
            if(!base.contains(palabra)){return false;}
        }
        return true;
    }

    public ArrayList<Mascota> buscarMascotasParcial(String texto){
        return mascotas.stream()
            .filter(m -> contieneTodas(m.getNombre() + " " + Objects.toString(m.getMicrochip(), ""), texto))
            .sorted((a, b) -> a.getNombre().compareToIgnoreCase(b.getNombre()))
            .collect(Collectors.toCollection(ArrayList :: new));
    }

    public ArrayList<Producto> buscarProductosParcial(String texto, Producto.Tipo tipo){
        return productos.stream()
            .filter(p -> (tipo == null || p.getTipo() == tipo))
            .filter(p -> texto == null || texto.isBlank() || contieneTodas(p.getNombre() + " " + p.getCodigo(), texto))
            .sorted((a, b) -> a.getNombre().compareToIgnoreCase(b.getNombre()))
            .collect(Collectors.toCollection(ArrayList :: new));
    }

    public Servicio buscarServicio(String tipoProcedimiento){
        for(Servicio s : serviciosDisponibles){
            if(s.getTipoProcedimiento().equalsIgnoreCase(tipoProcedimiento)){return s;}
        }
        return null;
    }

    public String generarCierreDelDia(){
        LocalDate hoy = LocalDate.now();
        HashSet<Mascota> pacientes = new HashSet<>();
        HashSet<Tutor> tutoresAtendidos = new HashSet<>();
        double ventasProductos = 0, costoCompra = 0, ingresosServicios = 0, totalRecaudado = 0;

        for(Recibo r : recibos){
            if(!r.getFechaEmision().equals(hoy)){continue;}
            pacientes.add(r.getMascota());
            tutoresAtendidos.add(r.getTutor());
            if(r.getPagado()){
                for(LineaProducto l : r.getProducto()){
                    ventasProductos += l.calcularSubtotal();
                    costoCompra += l.calcularCostoCompra();
                }
                for(Servicio s : r.getServicio()){
                    ingresosServicios += s.calcularCostoServiciosTotal();
                }
                totalRecaudado += r.getTotalFinal();
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("===== CIERRE DEL DÍA ").append(hoy).append(" =====");
        sb.append("\nConsultas registradas: ").append(consultasDelDia.size());
        sb.append("\nPacientes atendidos: ").append(pacientes.size());
        sb.append("\nTutores atendidos: ").append(tutoresAtendidos.size());
        sb.append("\nVentas de productos: ").append(ventasProductos);
        sb.append("\nCosto de compra de lo vendido: ").append(costoCompra);
        sb.append("\nUtilidad bruta (ventas - costo de compra): ").append(ventasProductos - costoCompra);
        sb.append("\nIngresos por servicios: ").append(ingresosServicios);
        sb.append("\nTotal recaudado (con recargos y descuentos): ").append(totalRecaudado);

        sb.append("\nInsumos gastados:");
        if(insumosGastados.isEmpty()){sb.append(" ninguno");}
        for(LineaProducto l : insumosGastados){
            sb.append("\n  - ").append(l.getProducto().getNombre()).append(" x").append(l.getCantidad());
        }

        sb.append("\nProductos con stock bajo:");
        boolean hayStockBajo = false;
        for(Producto p : productos){
            if(p.verificarStockBajo()){
                sb.append("\n  - ").append(p.getNombre()).append(" (").append(p.getCantidad())
                  .append(" disponibles, mínimo ").append(p.getStockMinimo()).append(")");
                hayStockBajo = true;
            }
        }
        if(!hayStockBajo){sb.append(" ninguno");}
        return sb.toString();
    }

    public void iniciarNuevoDia(){
        consultasDelDia.clear();
        insumosGastados.clear();
    }

    //Matriz de jaulas: 2 filas x 5 columnas

    public int getCantidadFilasJaulas(){return jaulas.length;}
    public int getCantidadColumnasJaulas(){return jaulas[0].length;}

    public Jaula buscarJaula(int fila, int columna){
        if(fila < 0 || fila >= jaulas.length || columna < 0 || columna >= jaulas[0].length){
            return null;
        }
        return jaulas[fila][columna];
    }

    public Jaula buscarMascotaEnJaula(Mascota m){
        for(int i = 0; i < jaulas.length; i++){
            for(int j = 0; j < jaulas[i].length; j++){
                Jaula jActual = jaulas[i][j];
                if(jActual.getPaciente() != null && jActual.getPaciente().equals(m)){
                    return jActual;
                }
            }
        }
        return null;
    }

    public String mostrarCuadricula(){
        StringBuilder sb = new StringBuilder();
        sb.append("==== JAULAS ====\n");
        for(int i = 0; i < jaulas.length; i++){
            for(int j = 0; j < jaulas[i].length; j++){
                Jaula jActual = jaulas[i][j];
                sb.append("[").append(jActual.getEstadoChar()).append("]");
            }
            sb.append("\n");
        }
        sb.append("L: Libre, O: Ocupada, S: Sin adecuar\n");
        return sb.toString();
    }

    public String hospitalizarPaciente(Mascota paciente, int fila, int columna) throws JaulaNoDisponibleException, DatoInvalidoException {
        if(paciente == null){
            throw new DatoInvalidoException("Paciente inválido.");
        }
        Jaula jaula = buscarJaula(fila, columna);
        if(jaula == null){
            throw new DatoInvalidoException("Jaula no encontrada.");
        }
        Jaula actual = buscarMascotaEnJaula(paciente);
        if(actual != null && actual != jaula){
            throw new JaulaNoDisponibleException("La mascota ya está hospitalizada en otra jaula.");
        }
        jaula.ocuparJaula(paciente);
        return "Paciente hospitalizado en la jaula [" + (fila + 1) + "," + (columna + 1) + "].";
    }

    public String darAltaPaciente(Mascota paciente) throws JaulaNoDisponibleException, DatoInvalidoException {
        if(paciente == null){
            throw new DatoInvalidoException("Paciente inválido.");
        }
        Jaula jaula = buscarMascotaEnJaula(paciente);
        if(jaula == null){
            throw new JaulaNoDisponibleException("La mascota no está hospitalizada en ninguna jaula.");
        }
        jaula.liberarJaula();
        return "Paciente dado de alta de la jaula [" + (jaula.getFila() + 1) + "," + (jaula.getColumna() + 1) + "].";
    }
    
    public String adecuarJaula(int fila, int columna) throws JaulaNoDisponibleException, DatoInvalidoException {
        Jaula jaula = buscarJaula(fila, columna);
        if(jaula == null){
            throw new JaulaNoDisponibleException("Jaula no encontrada.");
        }
        if(!jaula.getEstado().equalsIgnoreCase("sin adecuar")){
            throw new JaulaNoDisponibleException("La jaula esta: " + jaula.getEstado() + ", no se puede adecuar.");
        }
        jaula.adecuarJaula();
        return "Jaula [" + (fila + 1) + "," + (columna + 1) + "] preparada.";
    }

    public String consultarJaula(int fila, int columna) throws DatoInvalidoException {
        Jaula jaula = buscarJaula(fila, columna);
        if(jaula == null){
            throw new DatoInvalidoException("Jaula no encontrada.");
        }
        return jaula.toString();
    }
    
    public HistoriaClinica getHistoria(Mascota m){
        return historias.computeIfAbsent(m, HistoriaClinica::new);
    }

    // siguen desde el mayor número existente, también después de cargar
    public String siguienteNumeroConsulta(){
        int mayor = historias.values().stream()
            .flatMap(h -> h.getConsultas().stream())
            .mapToInt(c -> Integer.parseInt(c.getNumeroConsulta().substring(2)))
            .max().orElse(0);
        return String.format("C-%04d", mayor + 1);
    }

    public String siguienteNumeroRecibo(){
        int mayor = recibos.stream()
            .mapToInt(r -> Integer.parseInt(r.getNumeroRecibo().substring(2)))
            .max().orElse(0);
        return String.format("R-%04d", mayor + 1);
    }
}
