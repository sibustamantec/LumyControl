package modelo;
import excepciones.DatoInvalidoException;
import java.time.LocalDate;

public class Anamnesis {
  private String motivoConsulta, tipoAlimento, racion, heces, orina;
  private LocalDate ultimaVacunacion, ultimaDesparacitacion;

  public Anamnesis(String motivoConsulta, String tipoAlimento, String racion, String heces, String orina, String ultimaVacunacion, String ultimaDesparacitacion) throws DatoInvalidoException {
    this.motivoConsulta = motivoConsulta;
    this.tipoAlimento = tipoAlimento;
    this.racion = racion;
    this.heces = heces;
    this.orina = orina;
    setUltimaVacunacion(ultimaVacunacion);
    setUltimaDesparacitacion(ultimaDesparacitacion);
  }

  public String getMotivoConsulta(){return motivoConsulta;}
  public String getTipoAlimento(){return tipoAlimento;}
  public String getRacion(){return racion;}
  public String getHeces(){return heces;}
  public String getOrina(){return orina;}
  public LocalDate getUltimaVacunacion(){return ultimaVacunacion;}
  public LocalDate getUltimaDesparacitacion(){return ultimaDesparacitacion;}

  public void setUltimaDesparacitacion(String ultimaDesparacitacion) throws DatoInvalidoException {
    this.ultimaDesparacitacion = leerFecha(ultimaDesparacitacion, "desparasitación"); 
  }

  public void setUltimaVacunacion(String ultimaVacunacion) throws DatoInvalidoException {
    this.ultimaVacunacion = leerFecha(ultimaVacunacion, "vacunación");
  }

  public static LocalDate leerFecha(String texto, String campo) throws DatoInvalidoException {
    if (texto == null || texto.isBlank()) {
      return null;
    }
    try {
      LocalDate fecha = LocalDate.parse(texto);
      if (fecha.isAfter(LocalDate.now())) {
        throw new DatoInvalidoException("La fecha de " + campo + " no puede ser futura.");
      }
      return fecha;
    } catch (java.time.format.DateTimeParseException e) {
      throw new DatoInvalidoException("Fecha de " + campo + " inválida, use aaaa-mm-dd.");
    }
  }

  @Override
  public String toString() {
    return "Motivo de Consulta: " + motivoConsulta +
            "\nTipo de Alimento: " + tipoAlimento +
            "\nRación: " + racion +
            "\nHeces: " + heces +
            "\nOrina: " + orina +
            "\nÚltima Vacunación: " + ultimaVacunacion +
            "\nÚltima Desparacitación: " + ultimaDesparacitacion;
  }
  public boolean requiereVacunacion() {
    LocalDate fechaActual = LocalDate.now();
    if (ultimaVacunacion == null || ultimaVacunacion.plusYears(1).isBefore(fechaActual)) {
        return true;
    }
    return false;
  }

    public boolean requiereDesparacitacion() {
    LocalDate fechaActual = LocalDate.now();
    if (ultimaDesparacitacion == null || ultimaDesparacitacion.plusMonths(3).isBefore(fechaActual)) {
        return true;
    }
    return false;
  }
}
