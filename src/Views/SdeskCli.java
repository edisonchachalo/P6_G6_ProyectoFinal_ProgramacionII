package Views;

import Models.*;
import Utils.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class SdeskCli {
    private SistemaUsuario sistemaUsuario;
    private SistemaTicket sistemaTicket;
    private SistemaEstadistica sistemaEstadistica;
    private Scanner sc;

    public SdeskCli() {
        sistemaUsuario = new SistemaUsuario();
        sistemaTicket = new SistemaTicket();
        sistemaEstadistica = new SistemaEstadistica();
        sc = new Scanner(System.in);
    }

    public void menu() {
        int opc;
        do {
            System.out.println("\n==== SERVICE DESK UDLA ====");
            System.out.println("1. Registrar usuario");
            System.out.println("2. Administrar usuarios");
            System.out.println("3. Consultar usuario");
            System.out.println("4. Crear ticket");
            System.out.println("5. Asignar técnico a ticket");
            System.out.println("6. Cambiar estado de ticket");
            System.out.println("7. Consultar tickets");
            System.out.println("8. Mostrar estadísticas");
            System.out.println("9. Bitácora de soluciones");
            System.out.println("10. Salir");
            System.out.print("Seleccione una opción > ");
            opc = Integer.parseInt(sc.nextLine());

            try {
                switch (opc) {
                    case 1 -> registrarUsuario();
                    case 2 -> administrarUsuarios();
                    case 3 -> consultarUsuarios();
                    case 4 -> crearTicket();
                    case 5 -> asignarTecnico();
                    case 6 -> cambiarEstadoTicket();
                    case 7 -> consultarTickets();
                    case 8 -> mostrarEstadisticas();
                    case 9 -> sistemaEstadistica.mostrarBitacoraFinalizados(sistemaTicket.getTickets());
                    case 10 -> System.out.println("Saliendo del sistema...");
                    default -> System.out.println("Opción no válida.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        } while (opc != 10);
    }

    // Métodos se implementarán uno por uno a continuación...

    public static void main(String[] args) {
        SdeskCli cli = new SdeskCli();
        cli.menu();
    }

    //Regitrar usuario
    private void registrarUsuario() {
        String id;
        do {
            System.out.print("Ingrese ID: ");
            id = sc.nextLine();
            if (sistemaUsuario.consultar(id) != null) {
                System.out.println("Error: El usuario con ID " + id + " ya existe. Ingrese otro ID.");
            } else {
                break; // ID válido, salimos del bucle
            }
        } while (true);

        System.out.print("Ingrese nombre: ");
        String nombre = sc.nextLine();
        System.out.print("Ingrese correo: ");
        String correo = sc.nextLine();
        System.out.print("Ingrese área (1. Ventas/2. Contabilidad/3. Administración/4. TI): ");
        int area = Integer.parseInt(sc.nextLine());

        Usuario usuario;
        switch (area) {
            case 1 -> usuario = new Empleado(id, nombre, correo, AreaUsuario.VENTAS);
            case 2 -> usuario = new Empleado(id, nombre, correo, AreaUsuario.CONTABILIDAD);
            case 3 -> usuario = new Administrador(id, nombre, correo);
            case 4 -> usuario = new TecnicoTI(id, nombre, correo);
            default -> throw new IllegalArgumentException("Área inválida.");
        }

        sistemaUsuario.crear(usuario);
        System.out.println("Usuario registrado correctamente.");
    }


    //Administrar usuarios
    private void administrarUsuarios() {
        int opc;
        do {
            System.out.println("Seleccione una opción");
            System.out.println("1. Modificar usuario");
            System.out.println("2. Eliminar usuario");
            System.out.print(">> ");
            opc = Integer.parseInt(sc.nextLine());

            switch (opc) {
                case 1: {
                    modificarUsuario();
                }
                break;
                case 2: {
                    eliminarUsuario();
                }
                break;
                default: {
                    System.out.println("Opción inválida, intente nuevamente.");
                }
                break;
            }
        } while (opc < 1 || opc > 2);
    }


    //Modifica usuario
    private void modificarUsuario() {
        System.out.print("Ingrese ID de usuario a modificar: ");
        String idActual = sc.nextLine();

        Usuario existente = sistemaUsuario.consultar(idActual);
        if (existente == null) {
            System.out.println("Error: Usuario con ID " + idActual + " no encontrado.");
            return;
        }

        System.out.print("Ingrese nuevo ID: ");
        String nuevoId = sc.nextLine();

        // Validar que el nuevo ID no exista en otro usuario
        if (!nuevoId.equals(idActual) && sistemaUsuario.consultar(nuevoId) != null) {
            System.out.println("Error: El usuario con ID " + nuevoId + " ya existe.");
            return;
        }

        System.out.print("Ingrese nombre: ");
        String nombre = sc.nextLine();
        System.out.print("Ingrese nuevo correo: ");
        String correo = sc.nextLine();
        System.out.print("Ingrese nueva área (1. Ventas/2. Contabilidad/3. Administración/4. TI): ");
        int area = Integer.parseInt(sc.nextLine());

        AreaUsuario nuevaArea;
        switch (area) {
            case 1:
                nuevaArea = AreaUsuario.VENTAS;
                break;
            case 2:
                nuevaArea = AreaUsuario.CONTABILIDAD;
                break;
            case 3:
                nuevaArea = AreaUsuario.ADMINISTRACION;
                break;
            case 4:
                nuevaArea = AreaUsuario.TI;
                break;
            default:
                System.out.println("Área inválida.");
                return; // aquí sí es válido porque estamos en un switch clásico
        }

        // Actualizar directamente los datos del usuario existente
        existente.setId(nuevoId);   // necesitas agregar setId en la clase Usuario
        existente.setNombre(nombre);
        existente.setCorreo(correo);
        existente.setArea(nuevaArea);

        System.out.println("Usuario modificado correctamente.");
    }





    //Elim usuario
    private void eliminarUsuario() {
        System.out.print("Ingrese ID del usuario a eliminar: ");
        String id = sc.nextLine();
        System.out.print("¿Está seguro de eliminar los datos de usuario " + id + "? (1.si/2.no): ");
        int conf = Integer.parseInt(sc.nextLine());

        if (conf == 1) {
            try {
                sistemaUsuario.eliminar(id);
                System.out.println("Usuario eliminado");
            } catch (UsuarioNoEncontradoException e) {
                System.out.println("Error: " + e.getMessage());
            }
        } else {
            System.out.println("Operación cancelada");
        }


    }

    //Consultar usuario
    private void consultarUsuarios() {
        int opc;
        do {
            System.out.println("Consultar usuario por:");
            System.out.println("1. Área");
            System.out.println("2. Listado general");
            System.out.println("3. Individual");
            System.out.println("4. Eliminados");
            System.out.print(">> ");
            opc = Integer.parseInt(sc.nextLine());

            switch (opc) {
                case 1 -> {
                    int a;
                    do {
                        System.out.println("Seleccione el área:");
                        System.out.println("1. Ventas");
                        System.out.println("2. Contabilidad");
                        System.out.println("3. Administración");
                        System.out.println("4. TI");
                        System.out.print(">> ");
                        a = Integer.parseInt(sc.nextLine());

                        AreaUsuario area = switch (a) {
                            case 1 -> AreaUsuario.VENTAS;
                            case 2 -> AreaUsuario.CONTABILIDAD;
                            case 3 -> AreaUsuario.ADMINISTRACION;
                            case 4 -> AreaUsuario.TI;
                            default -> null;
                        };

                        if (area != null) {
                            List<Usuario> lista = sistemaUsuario.consultarPorArea(area);
                            System.out.println("ID  Área    Nombre      Correo      Estado");
                            for (Usuario u : lista) {
                                System.out.println(u.getId() + "  " + u.getArea() + "      " + u.getNombre() + "       " + u.getCorreo() + "       " + u.getEstado());
                            }
                        } else {
                            System.out.println("Opción inválida, intente nuevamente.");
                        }
                    } while (a < 1 || a > 4);
                }
                case 2 -> {
                    System.out.println("ID  Área    Nombre      Correo      Estado");
                    for (Usuario u : sistemaUsuario.getUsuarios()) {
                        System.out.println(u.getId() + "  " + u.getArea() + "      " + u.getNombre() + "       " + u.getCorreo() + "       " + u.getEstado());
                    }
                }
                case 3 -> {
                    System.out.print("Ingrese el ID del usuario a consultar: ");
                    String id = sc.nextLine();
                    Usuario u = sistemaUsuario.consultar(id);
                    if (u != null) {
                        System.out.println("ID  Área    Nombre      Correo      Estado");
                        System.out.println(u.getId() + "  " + u.getArea() + "      " + u.getNombre() + "       " + u.getCorreo() + "       " + u.getEstado());
                    } else {
                        System.out.println("Usuario no encontrado.");
                    }
                }
                case 4 -> {
                    System.out.println("ID  Área    Nombre      Correo      Estado");
                    for (Usuario u : sistemaUsuario.consultarEliminados()) {
                        System.out.println(u.getId() + "  " + u.getArea() + "       " + u.getNombre() + "       " + u.getCorreo() + "       " + u.getEstado());
                    }
                }
                default -> System.out.println("Opción inválida, intente nuevamente.");
            }
        } while (opc < 1 || opc > 4);
    }


    //Crea ticket
    private void crearTicket() {
        // Solicitar fecha con validación (ya no necesitas fechaStr)
        LocalDate fecha = parseFechaConValidacion();

        // Validación de usuario ACTIVO
        Usuario usuario;
        do {
            System.out.print("Ingrese ID del usuario que reporta: ");
            String idUsuario = sc.nextLine();
            usuario = sistemaUsuario.consultar(idUsuario);
            if (usuario == null) {
                System.out.println("Usuario no encontrado, intente nuevamente.");
                continue;
            }
            if (usuario.getEstado() == EstadoUsuario.ELIMINADO) {
                System.out.println("USUARIO ELIMINADO, no se puede proceder. Ingrese otro ID.");
                continue;
            }
            break;
        } while (true);

        System.out.print("Ingrese descripción del incidente: ");
        String descripcion = sc.nextLine();

        sistemaTicket.crearTicket(descripcion, usuario);

        // Ajustar fecha de creación al valor ingresado
        List<Ticket> lista = sistemaTicket.getTickets();
        Ticket ultimo = lista.get(lista.size() - 1);
        ultimo.setFechaCreacion(fecha);

        System.out.println("Ticket creado correctamente");
        /*System.out.println("Ticket Número: " + String.format("%03d", ultimo.getIdTicket()));
        System.out.println("Estado del ticket: INICIADO");*/
    }


    //Asignar tec
    private void asignarTecnico() {
        System.out.println("Seleccione un técnico del siguiente listado (solo TI con estado ACTIVO):");
        for (Usuario u : sistemaUsuario.getUsuarios()) {
            if (u instanceof TecnicoTI && u.getEstado() == EstadoUsuario.ACTIVO) {
                System.out.println("Técnico: " + u.getNombre() + " – ID: " + u.getId());
            }
        }

        // Validación de técnico ACTIVO
        Usuario tecnico;
        while (true) {
            System.out.print("Ingrese ID del técnico asignado: ");
            String idTecnico = sc.nextLine();
            tecnico = sistemaUsuario.consultar(idTecnico);
            if (tecnico == null) {
                System.out.println("Técnico no encontrado, intente nuevamente.");
                continue;
            }
            if (tecnico.getEstado() == EstadoUsuario.ELIMINADO || !(tecnico instanceof TecnicoTI)) {
                System.out.println("USUARIO ELIMINADO o no es TI, no se puede proceder. Ingrese otro ID.");
                continue;
            }
            break;
        }

        System.out.println("Tickets Disponibles");
        System.out.println("# Descripción Estado Fecha");
        for (Ticket t : sistemaTicket.consultarPorEstado(EstadoTicket.INICIADO)) {
            System.out.println(String.format("%03d", t.getIdTicket()) + " " + t.getDescripcion() + " Iniciado " + t.getFechaCreacion());
        }

        System.out.print("Seleccione el número de ticket: ");
        int idTicket = Integer.parseInt(sc.nextLine());

        sistemaTicket.asignarTecnico(idTicket, tecnico);
        System.out.println("Ticket " + String.format("%03d", idTicket) + " asignado correctamente a Técnico " + tecnico.getId());
        System.out.println("Estado del ticket: EN REVISION");
    }

    //Cambiar estado ticet
    private void cambiarEstadoTicket() {
        System.out.print("Ingrese el número de ticket: ");
        int idTicket = Integer.parseInt(sc.nextLine());
        Ticket ticket = sistemaTicket.buscarTicket(idTicket);
        if (ticket == null) throw new TicketNoEncontradoException("Ticket no encontrado.");

        System.out.println("Estado del ticket: " + (ticket.getEstado() == EstadoTicket.EN_REVISION ? "En revisión" : ticket.getEstado()));
        System.out.println("Fecha de creación: " + ticket.getFechaCreacion());
        System.out.println("ID usuario que reporta: " + ticket.getUsuarioReporta().getId());

        int opc;
        do {
            System.out.println("Seleccione nuevo estado para el ticket");
            System.out.println("1. Pospuesto");
            System.out.println("2. Finalizado");
            System.out.print(">> ");
            opc = Integer.parseInt(sc.nextLine());

            switch (opc) {
                case 1: {
                    System.out.print("Ingrese motivo: ");
                    String motivo = sc.nextLine();
                    LocalDate fecha = parseFechaConValidacion();
                    sistemaTicket.posponerTicket(idTicket, motivo, fecha);
                    System.out.println("Estado de ticket cambiado correctamente a POSPUESTO");
                } break;
                case 2: {
                    System.out.print("Método de solución: ");
                    String metodo = sc.nextLine();
                    LocalDate fecha = parseFechaConValidacion();
                    sistemaTicket.finalizarTicket(idTicket, metodo, fecha);
                    System.out.println("Ticket finalizado correctamente.");
                } break;
                default: {
                    System.out.println("Opción inválida, intente nuevamente.");
                }
            }
        } while (opc < 1 || opc > 2);
    }


    //Consultar tikets
    private void consultarTickets() {
        int opc;
        do {
            System.out.println("Seleccione qué tickets desea consultar");
            System.out.println("1. Iniciados");
            System.out.println("2. En Revisión");
            System.out.println("3. Pospuestos");
            System.out.println("4. Finalizados");
            System.out.println("5. Todos");
            System.out.println("6. Individual");
            System.out.print(">> ");
            opc = Integer.parseInt(sc.nextLine());

            switch (opc) {
                case 1 -> {
                    System.out.println("# Descripción Estado Fecha");
                    for (Ticket t : sistemaTicket.consultarPorEstado(EstadoTicket.INICIADO)) {
                        System.out.println(String.format("%03d", t.getIdTicket()) + " " +
                                t.getDescripcion() + " Iniciado " + t.getFechaCreacion());
                    }
                }
                case 2 -> {
                    System.out.println("# Descripción Estado Fecha");
                    for (Ticket t : sistemaTicket.consultarPorEstado(EstadoTicket.EN_REVISION)) {
                        System.out.println(String.format("%03d", t.getIdTicket()) + " " +
                                t.getDescripcion() + " En revisión " + t.getFechaCreacion());
                    }
                }
                case 3 -> {
                    System.out.println("# Descripción Estado Fecha");
                    for (Ticket t : sistemaTicket.consultarPorEstado(EstadoTicket.POSPUESTO)) {
                        System.out.println(String.format("%03d", t.getIdTicket()) + " " +
                                t.getDescripcion() + " Pospuesto " + t.getFechaPospuesto() +
                                " Motivo: " + t.getMotivoPospuesto());
                    }
                }
                case 4 -> {
                    System.out.println("# Descripción Estado Fecha");
                    for (Ticket t : sistemaTicket.consultarPorEstado(EstadoTicket.FINALIZADO)) {
                        System.out.println(String.format("%03d", t.getIdTicket()) + " " +
                                t.getDescripcion() + " Finalizado " + t.getFechaFinalizacion() +
                                " Solución: " + t.getMetodoSolucion());
                    }
                }
                case 5 -> {
                    System.out.println("# Descripción Estado Fecha");
                    for (Ticket t : sistemaTicket.getTickets()) {
                        String estadoTxt = switch (t.getEstado()) {
                            case INICIADO -> "Iniciado";
                            case EN_REVISION -> "En revisión";
                            case POSPUESTO -> "Pospuesto";
                            case FINALIZADO -> "Finalizado";
                        };
                        System.out.println(String.format("%03d", t.getIdTicket()) + " " +
                                t.getDescripcion() + " " + estadoTxt + " " + t.getFechaCreacion());
                    }
                }
                case 6 -> {
                    System.out.print("Ingrese el número de ticket a consultar: ");
                    int idTicket = Integer.parseInt(sc.nextLine());
                    Ticket t = sistemaTicket.buscarTicket(idTicket);
                    if (t == null) {
                        System.out.println("Ticket no encontrado.");
                    } else {
                        System.out.println("Número de ticket " + String.format("%03d", t.getIdTicket()));
                        System.out.println("Fecha de creación: " + t.getFechaCreacion());
                        System.out.println("ID usuario que reporta: " + t.getUsuarioReporta().getId());
                        System.out.println("Técnico asignado: " + (t.getTecnicoAsignado() != null ? t.getTecnicoAsignado().getId() : "N/A"));
                        System.out.println("Incidente: " + t.getDescripcion());
                        System.out.println("Estado: " + (t.getEstado() == EstadoTicket.EN_REVISION ? "En revisión" : t.getEstado()));

                        if (t.getEstado() == EstadoTicket.POSPUESTO) {
                            System.out.println("Fecha que se pospone: " + t.getFechaPospuesto());
                            System.out.println("Motivo: " + t.getMotivoPospuesto());
                        } else if (t.getEstado() == EstadoTicket.FINALIZADO) {
                            System.out.println("Fecha de finalización: " + t.getFechaFinalizacion());
                            System.out.println("Método solución: " + t.getMetodoSolucion());
                        }
                    }
                }
                default -> System.out.println("Opción inválida.");
            }
        } while (opc < 1 || opc > 6);

    }

    //mostrar estaditiscas
    private void mostrarEstadisticas() {
        int opc;
        do {
            System.out.println("Seleccione la estadística que desea revisar");
            System.out.println("1. General de tickets");
            System.out.println("2. Tickets por usuario");
            System.out.println("3. Tickets por técnico");
            System.out.print(">> ");
            opc = Integer.parseInt(sc.nextLine());

            switch (opc) {
                case 1 ->
                        sistemaEstadistica.estadisticaGeneral(sistemaTicket.getTickets(), sistemaUsuario.getUsuarios());
                case 2 -> {
                    System.out.print("Ingrese el ID del usuario: ");
                    String idUsuario = sc.nextLine();
                    sistemaEstadistica.ticketsPorUsuario(sistemaTicket.getTickets(), idUsuario);
                }
                case 3 -> {
                    System.out.print("Ingrese el ID del técnico: ");
                    String idTecnico = sc.nextLine();
                    sistemaEstadistica.ticketsPorTecnico(sistemaTicket.getTickets(), idTecnico);
                }
                default -> System.out.println("Opción inválida, intente nuevamente.");
            }
        } while (opc < 1 || opc > 3);
    }


    //ayuda para fechas
    private LocalDate parseFechaConValidacion() {
        java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
        LocalDate fecha = null;

        do {
            System.out.print("Ingrese fecha (dd/mm/yyyy): ");
            String fechaStr = sc.nextLine();
            try {
                fecha = LocalDate.parse(fechaStr, fmt);
            } catch (Exception e) {
                System.out.println("Formato inválido. \nPor favor ingrese nuevamente la fecha en formato dd/mm/yyyy.");
            }
        } while (fecha == null);

        /*while (fecha == null) {
            System.out.print("Ingrese fecha (dd/mm/yyyy): ");
            String fechaStr = sc.nextLine();
            try {
                fecha = java.time.LocalDate.parse(fechaStr, fmt);
            } catch (Exception e) {
                System.out.println("Formato inválido. \nPor favor ingrese nuevamente la fecha en formato dd/mm/yyyy.");
            }
        }*/
        return fecha;
    }

    /*private java.time.LocalDate parseFecha(String fechaStr) {
        try {
            java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yy");
            return java.time.LocalDate.parse(fechaStr, fmt);
        } catch (Exception e) {
            System.out.println("Fecha inválida, se usará la fecha actual.");
            return java.time.LocalDate.now();
        }
    }*/

}


