package excepciones;

public class ClinicaException extends Exception {
    private static final long serialVersionUID = 1L;

    public ClinicaException(String mensaje) {
        super(mensaje);
    }

    public ClinicaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}