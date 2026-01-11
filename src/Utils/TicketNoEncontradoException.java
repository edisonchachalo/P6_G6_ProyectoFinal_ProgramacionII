package Utils;

public class TicketNoEncontradoException extends RuntimeException {
    public TicketNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
