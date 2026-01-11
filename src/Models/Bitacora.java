package Models;

import java.util.ArrayList;
import java.util.List;

public class Bitacora {
    private List<Solucion> soluciones;

    public Bitacora() {
        soluciones = new ArrayList<>();
    }

    public void agregarSolucion(Solucion solucion) {
        soluciones.add(solucion);
    }

    public List<Solucion> getSoluciones() { return soluciones; }

    public void mostrarBitacora() {
        if (soluciones.isEmpty()) {
            System.out.println("No hay soluciones registradas.");
        } else {
            System.out.println("=== Bitácora de Soluciones ===");
            for (Solucion s : soluciones) {
                System.out.println(s);
            }
        }
    }
}
