package Utils;

import Models.Bitacora;
import Models.EstadoTicket;
import Models.Ticket;
import Models.Usuario;

import java.util.List;

public class SistemaEstadistica {
    private Bitacora bitacora;

    public SistemaEstadistica() {
        bitacora = new Bitacora();
    }

    // Registrar solución en bitácora (respaldo)
    public void documentarSolucion(int idTicket, String descripcionSolucion) {
        bitacora.agregarSolucion(new Models.Solucion(idTicket, descripcionSolucion));
    }

    public void mostrarBitacora() {
        bitacora.mostrarBitacora();
    }

    // 1) Estadística general de tickets + conteo por usuario
    public void estadisticaGeneral(List<Ticket> tickets, List<Usuario> usuarios) {
        int iniciados = 0, revision = 0, pospuestos = 0, finalizados = 0;

        for (Ticket t : tickets) {
            switch (t.getEstado()) {
                case INICIADO -> iniciados++;
                case EN_REVISION -> revision++;
                case POSPUESTO -> pospuestos++;
                case FINALIZADO -> finalizados++;
            }
        }

        System.out.println("Total de tickets creados: " + tickets.size());
        System.out.println("Tickets iniciados: " + iniciados);
        System.out.println("Tickets en revisión: " + revision);
        System.out.println("Tickets pospuesto: " + pospuestos);
        System.out.println("Tickets finalizados: " + finalizados);

        System.out.println("\nID Nombre Área Tickets creados");
        for (Usuario u : usuarios) {
            int contador = 0;
            for (Ticket t : tickets) {
                if (t.getUsuarioReporta().getId().equals(u.getId())) {
                    contador++;
                }
            }
            System.out.println(u.getId() + " " + u.getNombre() + " " + u.getArea() + " " + contador);
        }
    }

    // 2) Tickets por usuario (listado con número, fecha y estado)
    public void ticketsPorUsuario(List<Ticket> tickets, String idUsuario) {
        boolean hay = false;
        System.out.println("#ticket Fecha de creación Estado");
        for (Ticket t : tickets) {
            if (t.getUsuarioReporta().getId().equals(idUsuario)) {
                hay = true;
                System.out.println(String.format("%03d", t.getIdTicket()) + " " +
                        t.getFechaCreacion() + " " + formatearEstado(t.getEstado()));
            }
        }
        if (!hay) {
            System.out.println("El usuario no tiene tickets registrados.");
        }
    }

    // 3) Tickets por técnico (conteo y listado con número, fecha y estado)
    public void ticketsPorTecnico(List<Ticket> tickets, String idTecnico) {
        int contador = 0;
        for (Ticket t : tickets) {
            if (t.getTecnicoAsignado() != null && t.getTecnicoAsignado().getId().equals(idTecnico)) {
                contador++;
            }
        }
        System.out.println("Total de tickets asignados al técnico: " + contador);
        System.out.println("# ticket Fecha de creación Estado");
        for (Ticket t : tickets) {
            if (t.getTecnicoAsignado() != null && t.getTecnicoAsignado().getId().equals(idTecnico)) {
                System.out.println(String.format("%03d", t.getIdTicket()) + " " +
                        t.getFechaCreacion() + " " + formatearEstado(t.getEstado()));
            }
        }
    }

    // 4) Bitácora de soluciones desde tickets finalizados (incidente + método de solución)
    public void mostrarBitacoraFinalizados(List<Ticket> tickets) {
        System.out.println("BITÁCORA DE SOLUCIONES");
        System.out.println("# ticket Incidente Solución");
        boolean hay = false;
        for (Ticket t : tickets) {
            if (t.getEstado() == EstadoTicket.FINALIZADO) {
                hay = true;
                String id = String.format("%03d", t.getIdTicket());
                String incidente = t.getDescripcion();
                String solucion = (t.getMetodoSolucion() != null ? t.getMetodoSolucion() : "N/A");
                System.out.println(id + " " + incidente + " " + solucion + ".");
            }
        }
        if (!hay) {
            System.out.println("No hay tickets finalizados.");
        }
    }

    // Utilidad para formatear estado como texto "humano"
    private String formatearEstado(EstadoTicket estado) {
        return switch (estado) {
            case INICIADO -> "Iniciado";
            case EN_REVISION -> "En revisión";
            case POSPUESTO -> "Pospuesto";
            case FINALIZADO -> "Finalizado";
        };
    }
}
