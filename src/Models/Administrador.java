package Models;

public class Administrador extends Usuario {
    public Administrador(String id, String nombre, String correo) {
        super(id, nombre, correo, AreaUsuario.ADMINISTRACION);
    }

    @Override
    public String mostrarInfo() {
        return "Administrador: " + getNombre() + " | Correo: " + getCorreo() +
                " | Estado: " + getEstado();
    }
}
