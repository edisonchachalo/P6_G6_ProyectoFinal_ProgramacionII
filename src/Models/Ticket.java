package Models;

import java.time.LocalDate;

public class Ticket {
    private static int contador = 1;

    private int idTicket;
    private LocalDate fechaCreacion;
    private String descripcion;
    private EstadoTicket estado;

    private Usuario usuarioReporta;
    private Usuario tecnicoAsignado;

    // Datos de pospuesto
    private String motivoPospuesto;
    private LocalDate fechaPospuesto;

    // Datos de finalización
    private String metodoSolucion;
    private LocalDate fechaFinalizacion;

    public Ticket(String descripcion, Usuario usuarioReporta) {
        this.idTicket = contador++;
        this.fechaCreacion = LocalDate.now();
        this.descripcion = descripcion;
        this.estado = EstadoTicket.INICIADO;
        this.usuarioReporta = usuarioReporta;
    }

    public int getIdTicket() { return idTicket; }
    public LocalDate getFechaCreacion() { return fechaCreacion; }
    public String getDescripcion() { return descripcion; }
    public EstadoTicket getEstado() { return estado; }
    public Usuario getUsuarioReporta() { return usuarioReporta; }
    public Usuario getTecnicoAsignado() { return tecnicoAsignado; }

    public String getMotivoPospuesto() { return motivoPospuesto; }
    public LocalDate getFechaPospuesto() { return fechaPospuesto; }

    public String getMetodoSolucion() { return metodoSolucion; }
    public LocalDate getFechaFinalizacion() { return fechaFinalizacion; }

    public void setFechaCreacion(LocalDate fechaCreacion) { this.fechaCreacion = fechaCreacion; }
    public void setEstado(EstadoTicket estado) { this.estado = estado; }
    public void setTecnicoAsignado(Usuario tecnicoAsignado) { this.tecnicoAsignado = tecnicoAsignado; }

    public void registrarPospuesto(String motivo, LocalDate fecha) {
        this.motivoPospuesto = motivo;
        this.fechaPospuesto = fecha;
        this.estado = EstadoTicket.POSPUESTO;
    }

    public void registrarFinalizacion(String metodoSolucion, LocalDate fecha) {
        this.metodoSolucion = metodoSolucion;
        this.fechaFinalizacion = fecha;
        this.estado = EstadoTicket.FINALIZADO;
    }

    @Override
    public String toString() {
        String base = "Ticket #" + String.format("%03d", idTicket) +
                " | Fecha: " + fechaCreacion +
                " | Descripción: " + descripcion +
                " | Estado: " + estado +
                " | Reportado por: " + usuarioReporta.getNombre();

        if (tecnicoAsignado != null) base += " | Técnico: " + tecnicoAsignado.getNombre();
        if (estado == EstadoTicket.POSPUESTO) base += " | Motivo: " + motivoPospuesto + " | Fecha pospuesto: " + fechaPospuesto;
        if (estado == EstadoTicket.FINALIZADO) base += " | Solución: " + metodoSolucion + " | Fecha fin: " + fechaFinalizacion;

        return base;
    }
}
