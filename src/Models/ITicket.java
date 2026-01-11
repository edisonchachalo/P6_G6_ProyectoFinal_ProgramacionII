package Models;

public interface ITicket {
    void crearTicket(String descripcion, Usuario usuarioReporta);
    void asignarTecnico(int idTicket, Usuario tecnico);
    void cambiarEstado(int idTicket, EstadoTicket nuevoEstado);
}
