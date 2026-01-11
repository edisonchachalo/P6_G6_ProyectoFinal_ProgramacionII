package Models;

public abstract class Usuario {
    private String id;
    private String nombre;
    private String correo;
    private AreaUsuario area;
    private EstadoUsuario estado;

    public Usuario(String id, String nombre, String correo, AreaUsuario area) {
        this.id = id;
        this.nombre = nombre;
        this.correo = correo;
        this.area = area;
        this.estado = EstadoUsuario.ACTIVO; // por defecto al crear
    }

    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public String getCorreo() { return correo; }
    public AreaUsuario getArea() { return area; }
    public EstadoUsuario getEstado() { return estado; }

    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setCorreo(String correo) { this.correo = correo; }
    public void setArea(AreaUsuario area) { this.area = area; }
    public void setEstado(EstadoUsuario estado) { this.estado = estado; }
    public void setId(String id) {this.id = id; }


    public abstract String mostrarInfo();

    @Override
    public String toString() {
        return "ID: " + id +
                " | Nombre: " + nombre +
                " | Correo: " + correo +
                " | Área: " + area +
                " | Estado: " + estado;
    }

}
