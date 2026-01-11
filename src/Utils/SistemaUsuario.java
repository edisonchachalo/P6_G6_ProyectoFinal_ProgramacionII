package Utils;

import Models.AreaUsuario;
import Models.EstadoUsuario;
import Models.IRegistrable;
import Models.Usuario;

import java.util.ArrayList;
import java.util.List;

public class SistemaUsuario implements IRegistrable {
    private List<Usuario> usuarios;

    public SistemaUsuario() {
        usuarios = new ArrayList<>();
    }

    @Override
    public void crear(Usuario usuario) {
        for (Usuario u : usuarios) {
            if (u.getId().equals(usuario.getId())) {
                throw new UsuarioDuplicadoException("El usuario con ID " + usuario.getId() + " ya existe.");
            }
        }
        usuarios.add(usuario);
    }

    @Override
    public void modificar(String id, Usuario usuario) {
        Usuario existente = consultar(id);
        if (existente == null) {
            throw new UsuarioNoEncontradoException("Usuario con ID " + id + " no encontrado.");
        }
        existente.setNombre(usuario.getNombre());
        existente.setCorreo(usuario.getCorreo());
        existente.setArea(usuario.getArea());
        existente.setEstado(EstadoUsuario.ACTIVO); // siempre queda activo al modificar
    }

    @Override
    public void eliminar(String id) {
        Usuario existente = consultar(id);
        if (existente == null) {
            throw new UsuarioNoEncontradoException("Usuario con ID " + id + " no encontrado.");
        }
        existente.setEstado(EstadoUsuario.ELIMINADO); // borrado lógico
    }

    @Override
    public Usuario consultar(String id) {
        for (Usuario u : usuarios) {
            if (u.getId().equals(id)) {
                return u;
            }
        }
        return null;
    }

    public List<Usuario> getUsuarios() {
        return usuarios;
    }

    // Filtrar usuarios por área
    public List<Usuario> consultarPorArea(AreaUsuario area) {
        List<Usuario> resultado = new ArrayList<>();
        for (Usuario u : usuarios) {
            if (u.getArea() == area) {
                resultado.add(u);
            }
        }
        return resultado;
    }

    // Listar eliminados
    public List<Usuario> consultarEliminados() {
        List<Usuario> resultado = new ArrayList<>();
        for (Usuario u : usuarios) {
            if (u.getEstado() == EstadoUsuario.ELIMINADO) {
                resultado.add(u);
            }
        }
        return resultado;
    }
}
