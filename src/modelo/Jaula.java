package modelo;
import excepciones.DatoInvalidoException;
import excepciones.JaulaNoDisponibleException;

public class Jaula {
  private final int fila, columna;
  private String estado; // "libre","ocupada" o "sin adecuar"
  private Mascota paciente;

  public Jaula(int fila, int columna){
    this.fila = fila;
    this.columna = columna;
    this.estado = "libre";
    this.paciente = null;
  }

  public int getFila(){return fila;}
  public int getColumna(){return columna;}
  public String getEstado(){return estado;}
  public char getEstadoChar(){
    switch(estado.toLowerCase()){
      case "libre": return 'L';
      case "ocupada": return 'O';
      case "sin adecuar": return 'S';
      default: return '?';
    }
  }
  public Mascota getPaciente(){return paciente;}

  public void ocuparJaula(Mascota paciente)throws JaulaNoDisponibleException, DatoInvalidoException {
    if(paciente == null){
      throw new DatoInvalidoException("Paciente inválido.");
    }
    if(estado.equalsIgnoreCase("sin adecuar")){
      throw new JaulaNoDisponibleException("La jaula no está adecuada para recibir pacientes.");
    }
    if(estado.equalsIgnoreCase("ocupada")){
      throw new JaulaNoDisponibleException("La jaula está ocupada.");
    }
    this.paciente = paciente;
    this.estado = "ocupada";
  }

  public void liberarJaula()throws JaulaNoDisponibleException {
    if(!estado.equalsIgnoreCase("ocupada")){
      throw new JaulaNoDisponibleException("La jaula no está ocupada.");
    }
    this.paciente = null;
    this.estado = "sin adecuar";
  }

  public void adecuarJaula()throws JaulaNoDisponibleException {
    if(!estado.equalsIgnoreCase("sin adecuar")){
      throw new JaulaNoDisponibleException("No se puede adecuar: la jaula está " + estado + ".");
    }
    this.estado = "libre";
      
  }
    
  @Override 
  public String toString(){
    return "Jaula [" + (fila + 1) + "," + (columna + 1) + "] - Estado: " + estado + (paciente != null ? " - Paciente: " + paciente.getNombre() : "");
  }

public void restaurar(String estado, Mascota paciente){
    this.estado = estado;
    this.paciente = paciente;
  }
}
