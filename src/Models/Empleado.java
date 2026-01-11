package Models;

public class Empleado extends Usuario {
    public Empleado(String id, String nombre, String correo, AreaUsuario area) {
        super(id, nombre, correo, area);
    }

    @Override
    public String mostrarInfo() {
        return "Empleado (" + getArea() + "): " + getNombre() + " | Correo: " + getCorreo() +
                " | Estado: " + getEstado();
    }
}
