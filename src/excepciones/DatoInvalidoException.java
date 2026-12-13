package excepciones;

public class DatoInvalidoException extends ClinicaException {
    public DatoInvalidoException(String mensaje) {
        super(mensaje);
    }
}