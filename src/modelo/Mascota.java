package modelo;
import excepciones.DatoInvalidoException;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
public class Mascota {
    private String nombre, raza, temperamento, sexo, alimentacion, especie, color, estReproductivo, microchip;
    private ArrayList<String> alergias;
    private LocalDate fechaNacimiento;
    private double peso;
    private Tutor tutor;
    public Mascota(Tutor tutor, String nombre, String raza, String temperamento,  String fechaNacimiento, String sexo, String alimentacion, String especie, String color, String estReproductivo,  String microchip, double peso) throws DatoInvalidoException {
        if(nombre == null || nombre.isBlank()){throw new DatoInvalidoException("El nombre de la mascota es obligatorio.");}
        if(tutor == null){throw new DatoInvalidoException("La mascota debe tener un tutor.");}
        this.tutor = tutor;
        this.nombre = nombre;
        this.raza = raza;
        this.temperamento = temperamento;
        setFechaNacimiento(fechaNacimiento);
        this.sexo = sexo;
        this.alimentacion = alimentacion;
        this.especie = especie;
        this.color = color;
        this.estReproductivo = estReproductivo;
        this.alergias = new ArrayList<>();
        setPeso(peso);
        this.microchip = microchip;
    }
    public void setFechaNacimiento(String fechaNacimiento)throws DatoInvalidoException{
        if(fechaNacimiento == null){throw new DatoInvalidoException("La fecha de nacimiento es obligatoria.");}
        try{
            LocalDate fecha = LocalDate.parse(fechaNacimiento);
            if(fecha.isAfter(LocalDate.now())){throw new DatoInvalidoException("La fecha de nacimiento no puede ser futura.");}
            this.fechaNacimiento = fecha;
        }catch(java.time.format.DateTimeParseException e){
            throw new DatoInvalidoException("Formato de fecha inválido.");
        }
    }
    public String getNombre(){return nombre;}
    public String getRaza(){return raza;}
    public String getTemperamento(){return temperamento;}
    public String getSexo(){return sexo;}
    public String getAlimentacion(){return alimentacion;}
    public String getEspecie(){return especie;}
    public String getColor(){return color;}
    public String getEstReproductivo(){return estReproductivo;}
    public ArrayList<String> getAlergias(){return alergias;}
    public Tutor getTutor(){return tutor;}
    public double getPeso(){return peso;}
    public String getMicrochip(){return microchip;}
    public LocalDate getFechaNacimiento(){return fechaNacimiento;}

    public void setPeso(double peso) throws DatoInvalidoException {
        if(peso <= 0){throw new DatoInvalidoException("El peso debe ser mayor que cero.");}
        this.peso = peso;
    }
    public void setEstReproductivo(String estReproductivo){
        this.estReproductivo = estReproductivo;
    }
    public void setAlimentacion(String alimentacion){
        this.alimentacion = alimentacion;
    }
    public void agregarAlergia(String alergia){
        if(alergia != null && !alergia.isBlank() && !alergias.contains(alergia)){alergias.add(alergia);}
    }
    public boolean eliminarAlergia(String alergia){
        return alergias.remove(alergia);
    }
    public String calcularEdad(){
        LocalDate hoy = LocalDate.now();
        if(fechaNacimiento!=null){
            Period edad = Period.between(fechaNacimiento, hoy);
            return edad.getYears() + " años y " + edad.getMonths() + " meses.";
        }
        else{
            return "Fecha de nacimiento no registrada";
        }
    }
    public String ficha(){
        String ficha = """
                Nombre: %s.
                Microchip: %s
                Especie: %s.
                Propietario: %s.
                """.formatted(nombre, microchip, especie, tutor.getNombre());
        return ficha;
    }
    @Override
    public String toString(){
        return "Nombre: " + nombre +
                "\nFecha nacimiento: " + fechaNacimiento +
                "\nEdad: " + calcularEdad() +
                "\nNumero microhip: " + microchip +
                "\nEspecie: " + especie +
                "\nRaza: " + raza +
                "\nSexo: " + sexo +
                "\nColor: " + color +
                "\nEstado reproductivo: " + estReproductivo +
                "\nAlergias: " + alergias;
    }
}
