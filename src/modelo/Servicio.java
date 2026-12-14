package modelo;
import excepciones.DatoInvalidoException;
import java.time.LocalDate;
public abstract class Servicio implements Facturable {
    private LocalDate fecha;
    private String tipoProcedimiento, descripcion, veterinario, resultado;
    private double costoBase;
    public Servicio(String tipoProcedimiento, String descripcion, String veterinario, String resultado, double costoBase) throws DatoInvalidoException {
        this.fecha = LocalDate.now();
        this.tipoProcedimiento = tipoProcedimiento;
        this.descripcion = descripcion;
        this.veterinario = veterinario;
        this.resultado = resultado;
        setCostoBase(costoBase);
    }
    public LocalDate getFecha() {return fecha;}
    public String getTipoProcedimiento(){return tipoProcedimiento;}
    public String getDescripcion(){return descripcion;}
    public String getVeterinario(){return veterinario;}
    public String getResultado(){return resultado;}
    public double getCostoBase(){return costoBase;}

    public void setVeterinario(String veterinario){this.veterinario = veterinario;}
    public void setResultado(String resultado){this.resultado = resultado;}
    public void setFecha(LocalDate fecha){this.fecha = fecha;}
    public void setCostoBase(double costoBase) throws DatoInvalidoException {
        if(costoBase < 0){throw new DatoInvalidoException("El costo base no puede ser negativo.");}
        this.costoBase = costoBase;
    }
    public abstract String[] aCampos();

    public double calcularCostoServiciosTotal(){
        return costoBase;
    }

    public abstract boolean requiereConsentimiento();

    public abstract Servicio copiar(String veterinario) throws DatoInvalidoException;


    @Override
    public String getConcepto() {
        return getTipoProcedimiento();
    }

    @Override
    public double calcularImporte() {
        return calcularCostoServiciosTotal();
    }

    @Override 
    public String toString(){
        return "Fecha: "+fecha+
                "\nTipo Procedimiento: "+tipoProcedimiento+
                "\nDescripcion: "+descripcion+
                "\nVeterinario: "+veterinario+
                "\nResultado: "+resultado+
                "\nPrecio base: "+costoBase+
                "\nCosto total: "+calcularCostoServiciosTotal()+
                "\nRequiere consentimiento: "+requiereConsentimiento();
    }
}
