package excepciones;

public class StockInsuficienteException extends ClinicaException {
    public StockInsuficienteException(String mensaje) {
        super(mensaje);
    }
}