package Utils;

import Models.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SistemaTicket implements ITicket {
    private List<Ticket> tickets;

    public SistemaTicket() {
        tickets = new ArrayList<>();
    }

    @Override
    public void crearTicket(String descripcion, Usuario usuarioReporta) {
        if (usuarioReporta.getEstado() == EstadoUsuario.ELIMINADO) {
            throw new IllegalArgumentException("USUARIO ELIMINADO, no se puede crear ticket.");
        }
        Ticket ticket = new Ticket(descripcion, usuarioReporta);
        tickets.add(ticket);
        System.out.println("Ticket Número: " + String.format("%03d", ticket.getIdTicket()));
        System.out.println("Estado del ticket: " + ticket.getEstado());
    }

    @Override
    public void asignarTecnico(int idTicket, Usuario tecnico) {
        Ticket ticket = buscarTicket(idTicket);
        if (ticket == null) {
            throw new TicketNoEncontradoException("Ticket #" + idTicket + " no encontrado.");
        }
        if (tecnico.getEstado() == EstadoUsuario.ELIMINADO) {
            throw new IllegalArgumentException("USUARIO ELIMINADO, no se puede asignar ticket.");
        }
        // Permitir asignar a cualquier usuario que pertenezca al área TI
        if (tecnico.getArea() != AreaUsuario.TI) {
            throw new IllegalArgumentException("El usuario no pertenece al área TI.");
        }
        if (ticket.getEstado() != EstadoTicket.INICIADO) {
            throw new IllegalArgumentException("El ticket no está disponible para asignación.");
        }
        ticket.setTecnicoAsignado(tecnico);
        ticket.setEstado(EstadoTicket.EN_REVISION);
    }

    @Override
    public void cambiarEstado(int idTicket, EstadoTicket nuevoEstado) {
        Ticket ticket = buscarTicket(idTicket);
        if (ticket == null) {
            throw new TicketNoEncontradoException("Ticket #" + idTicket + " no encontrado.");
        }
        if (ticket.getEstado() == EstadoTicket.FINALIZADO) {
            throw new TicketYaFinalizadoException("El ticket #" + idTicket + " ya está finalizado.");
        }
        ticket.setEstado(nuevoEstado);
    }

    // Métodos específicos para pospuesto y finalizado
    public void posponerTicket(int idTicket, String motivo, LocalDate fecha) {
        Ticket ticket = buscarTicket(idTicket);
        if (ticket == null) throw new TicketNoEncontradoException("Ticket no encontrado.");
        ticket.registrarPospuesto(motivo, fecha);
    }

    public void finalizarTicket(int idTicket, String metodoSolucion, LocalDate fecha) {
        Ticket ticket = buscarTicket(idTicket);
        if (ticket == null) throw new TicketNoEncontradoException("Ticket no encontrado.");
        ticket.registrarFinalizacion(metodoSolucion, fecha);
    }

    public Ticket buscarTicket(int idTicket) {
        for (Ticket t : tickets) {
            if (t.getIdTicket() == idTicket) {
                return t;
            }
        }
        return null;
    }

    public List<Ticket> getTickets() {
        return tickets;
    }

    // Listar tickets por estado
    public List<Ticket> consultarPorEstado(EstadoTicket estado) {
        List<Ticket> resultado = new ArrayList<>();
        for (Ticket t : tickets) {
            if (t.getEstado() == estado) {
                resultado.add(t);
            }
        }
        return resultado;
    }
}
