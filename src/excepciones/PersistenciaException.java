package excepciones;

public class PersistenciaException extends ClinicaException {
    private static final long serialVersionUID = 1L;

    public PersistenciaException(String mensaje){
      super(mensaje);
    }

    public  PersistenciaException(String mensaje, Throwable causa){
      super(mensaje, causa);
    }
  
}
