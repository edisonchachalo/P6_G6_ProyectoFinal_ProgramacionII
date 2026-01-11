package Models;

import java.time.LocalDate;

public class Solucion {
    private int idTicket;
    private String descripcionSolucion;
    private LocalDate fechaCierre;

    public Solucion(int idTicket, String descripcionSolucion) {
        this.idTicket = idTicket;
        this.descripcionSolucion = descripcionSolucion;
        this.fechaCierre = LocalDate.now();
    }

    public int getIdTicket() { return idTicket; }
    public String getDescripcionSolucion() { return descripcionSolucion; }
    public LocalDate getFechaCierre() { return fechaCierre; }

    @Override
    public String toString() {
        return "Ticket #" + String.format("%03d", idTicket) +
                " | Solución: " + descripcionSolucion +
                " | Fecha cierre: " + fechaCierre;
    }
}
