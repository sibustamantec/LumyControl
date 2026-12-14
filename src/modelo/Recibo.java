package modelo;
import excepciones.ConsentimientoRequeridoException;
import excepciones.ReciboPagadoException;
import java.time.LocalDate;
import java.util.ArrayList;
public class Recibo {
    private static final double RECARGO_NOCTURNO = 0.20;
    private static final int VALOR_POR_PUNTO = 2000;
    private String numeroRecibo;
    private LocalDate fechaEmision;
    private Tutor tutor;
    private Mascota mascota;
    private ConsultaGeneral consulta;
    private ArrayList<Servicio> servicio;
    private ArrayList<LineaProducto> producto;
    private double costoBaseTotal, recargo, descuento;
    private int totalFinal, puntosGenerados;
    private boolean pagado;
    public Recibo(String numeroRecibo,Tutor tutor,Mascota mascota,ConsultaGeneral consulta){ 
        this.numeroRecibo = numeroRecibo;
        this.fechaEmision = LocalDate.now();
        this.tutor = tutor;
        this.mascota = mascota;
        this.consulta = consulta;
        this.servicio = new ArrayList<>();
        this.producto = new ArrayList<>();
        this.costoBaseTotal = 0;
        this.recargo = 0;
        this.descuento = 0;
        this.totalFinal = 0;
        this.puntosGenerados = 0;
        this.pagado = false;
        for(Servicio servicio : consulta.getServicios()){this.servicio.add(servicio);}
        actualizarTotales();
    }
    public String getNumeroRecibo(){return numeroRecibo;}
    public LocalDate getFechaEmision(){return fechaEmision;}
    public Tutor getTutor(){return tutor;}
    public Mascota getMascota(){return mascota;}
    public ConsultaGeneral getConsulta() {return consulta;}
    public ArrayList<Servicio> getServicio(){return servicio;}
    public ArrayList<LineaProducto> getProducto(){return producto;}
    public double getCostoBaseTotal(){return costoBaseTotal;}
    public double getRecargo(){return recargo;}
    public double getDescuento(){return descuento;}
    public int getTotalFinal(){return totalFinal;}
    public int getPuntosGenerados(){return puntosGenerados;}
    public boolean getPagado(){return pagado;}

    public void agregarServicio(Servicio s, boolean autorizado) throws ReciboPagadoException, ConsentimientoRequeridoException {
        if(pagado){throw new ReciboPagadoException("El recibo ya ha sido pagado.");}
        consulta.agregarServicio(s, autorizado);
        servicio.add(s);
        actualizarTotales();
    }
    public void agregarLineaProducto(LineaProducto p) throws ReciboPagadoException {
        if(pagado){throw new ReciboPagadoException("El recibo ya ha sido pagado.");}
        producto.add(p);
        actualizarTotales();
    }

    public ArrayList<Facturable> getConceptos(){
        ArrayList<Facturable> conceptos = new ArrayList<>(servicio);
        conceptos.addAll(producto);
        return conceptos;
    }
    public double calcularCostoBaseTotal(){
       return getConceptos().stream().mapToDouble(Facturable::calcularImporte).sum();
    }
    public int puntosGenerados(){
        puntosGenerados = (int) (calcularCostoBaseTotal()/VALOR_POR_PUNTO);
        return puntosGenerados;
    }
    public double calcularRecargo() {
        if (!consulta.esNocturno()){return recargo;}
        double costoServicios = servicio.stream()
                .mapToDouble(Servicio::calcularCostoServiciosTotal)
                .sum();
        recargo =  costoServicios * RECARGO_NOCTURNO;
        return recargo;
    }
    public double calcularDescuento(){
        return calcularCostoBaseTotal()*tutor.obtenerPorcentajeDescuento();
    }

    public int calcularTotalFinal(){
        return (int)(calcularCostoBaseTotal()+calcularRecargo()-calcularDescuento());
    }

    public void actualizarTotales(){
        if (pagado){return; }
        costoBaseTotal = calcularCostoBaseTotal();
        recargo = calcularRecargo();
        descuento = calcularDescuento();
        totalFinal = calcularTotalFinal();
    }


    public String imprimirRecibo(){
        StringBuilder sb = new StringBuilder();
        sb.append("Recibo N°: ").append(numeroRecibo)
          .append("\nFecha: ").append(fechaEmision)
          .append("\nDocumento del Tutor: ").append(tutor.getDocumento())
          .append("\nNombre de la Mascota: ").append(mascota.getNombre())
          .append("\nConceptos:");
   
        getConceptos().forEach(f -> sb.append("\n  - ").append(f.getConcepto())
                .append(": $").append(f.calcularImporte()));
        sb.append("\nPrecio Base: ").append(costoBaseTotal)
          .append("\nRecargo: +").append(recargo)
          .append("\nDescuento: -").append(descuento)
          .append("\nPrecio Total: ").append(totalFinal)
          .append("\nPagado: ").append(pagado)
          .append("\nPuntos Generados: ").append(puntosGenerados);
        return sb.toString();
    }
    public void pagar() throws ReciboPagadoException {
        if (pagado){
            throw new ReciboPagadoException("El recibo ya ha sido pagado.");
        }
        actualizarTotales();
        pagado = true;
        puntosGenerados();
        tutor.sumarPuntos(this);
    }
    
    public void restaurar(LocalDate fechaEmision, boolean pagado, double costoBaseTotal, double recargo,
                          double descuento, int totalFinal, int puntosGenerados){
        this.fechaEmision = fechaEmision;
        this.pagado = pagado;
        this.costoBaseTotal = costoBaseTotal;
        this.recargo = recargo;
        this.descuento = descuento;
        this.totalFinal = totalFinal;
        this.puntosGenerados = puntosGenerados;
    }
}
