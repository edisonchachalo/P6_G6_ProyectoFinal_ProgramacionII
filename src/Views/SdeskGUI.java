package Views;

import Models.*;
import Utils.SistemaEstadistica;
import Utils.SistemaTicket;
import Utils.SistemaUsuario;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class SdeskGUI extends JFrame {
    private SistemaUsuario sistemaUsuario;
    private SistemaTicket sistemaTicket;
    private SistemaEstadistica sistemaEstadistica;

    private JTable resultTable;
    private JScrollPane resultScroll;
    private JLabel statusLabel;
    // refs to sub-tab panes so we can react when main tab changes
    private JTabbedPane usuariosSubTabs;
    private JTabbedPane ticketsSubTabs;
    private JTabbedPane consultasSubTabs;

    public SdeskGUI() {
        sistemaUsuario = new SistemaUsuario();
        sistemaTicket = new SistemaTicket();
        sistemaEstadistica = new SistemaEstadistica();

        setTitle("Service Desk UDLA - GUI");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);

        JTabbedPane mainTabs = new JTabbedPane();

        // Sub-pestañas agrupadas
        mainTabs.addTab("Usuarios", createUsuariosPanel());
        mainTabs.addTab("Tickets", createTicketsPanel());
        mainTabs.addTab("Consultas", createConsultasPanel());

        // Cuando cambie el main tab, ajustar la tabla inferior según la subpestaña activa
        mainTabs.addChangeListener(ev -> {
            int mainIdx = mainTabs.getSelectedIndex();
            // 0 Usuarios, 1 Tickets, 2 Consultas
            if (mainIdx == 0 && usuariosSubTabs != null) {
                int sub = usuariosSubTabs.getSelectedIndex();
                if (sub == 1) { // Administrar Usuarios
                    showUsersTable(sistemaUsuario.getUsuarios());
                    showStatus("Listado general de usuarios");
                } else if (sub == 2) { // Consultar Usuario
                    clearResults();
                } else {
                    clearResults();
                }
            } else if (mainIdx == 1 && ticketsSubTabs != null) {
                int sub = ticketsSubTabs.getSelectedIndex();
                if (sub == 1) { // Asignar Técnico
                    showTicketsTable(sistemaTicket.consultarPorEstado(EstadoTicket.INICIADO));
                    showStatus("Tickets disponibles para asignación");
                } else if (sub == 3) { // Consultar Tickets
                    clearResults();
                } else {
                    clearResults();
                }
            } else if (mainIdx == 2) {
                clearResults();
            } else {
                clearResults();
            }
        });

        // Área de resultados (tabla) y estado
        resultTable = new JTable();
        resultScroll = new JScrollPane(resultTable);
        resultScroll.setPreferredSize(new Dimension(980, 240));
        statusLabel = new JLabel(" ");

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(resultScroll, BorderLayout.CENTER);
        bottom.add(statusLabel, BorderLayout.SOUTH);

        JPanel main = new JPanel(new BorderLayout());
        main.add(mainTabs, BorderLayout.CENTER);
        main.add(bottom, BorderLayout.SOUTH);

        setContentPane(main);
    }

    // ---------- MAIN: Usuarios (sub-tabs) ----------
    private JPanel createUsuariosPanel() {
        usuariosSubTabs = new JTabbedPane();
        JTabbedPane tabs = usuariosSubTabs;
        tabs.addTab("Registrar Usuario", createRegistrarUsuarioPanel());
        tabs.addTab("Administrar Usuarios", createAdministrarUsuariosPanel());
        tabs.addTab("Consultar Usuario", createConsultarUsuarioPanel());
        JPanel p = new JPanel(new BorderLayout());
        p.add(tabs, BorderLayout.CENTER);
        // cuando se cambie la subpestaña, actualizar la tabla inferior según la vista
        tabs.addChangeListener(ev -> {
            int idx = tabs.getSelectedIndex();
            // 0: Registrar, 1: Administrar, 2: Consultar
            if (idx == 1) { // Administrar Usuarios -> mostrar listado de usuarios
                showUsersTable(sistemaUsuario.getUsuarios());
                showStatus("Listado general de usuarios");
            } else if (idx == 2) { // Consultar Usuario -> limpiar hasta que el usuario solicite
                clearResults();
            } else {
                clearResults();
            }
        });
        return p;
    }

    // ---------- MAIN: Tickets (sub-tabs) ----------
    private JPanel createTicketsPanel() {
        ticketsSubTabs = new JTabbedPane();
        JTabbedPane tabs = ticketsSubTabs;
        tabs.addTab("Crear Ticket", createCrearTicketPanel());
        tabs.addTab("Asignar Técnico", createAsignarTecnicoPanel());
        tabs.addTab("Cambiar Estado", createCambiarEstadoPanel());
        tabs.addTab("Consultar Tickets", createConsultarTicketsPanel());
        JPanel p = new JPanel(new BorderLayout());
        p.add(tabs, BorderLayout.CENTER);
        // comportamiento dinámico de la tabla inferior según la subpestaña
        tabs.addChangeListener(ev -> {
            int idx = tabs.getSelectedIndex();
            // 0: Crear, 1: Asignar, 2: Cambiar Estado, 3: Consultar Tickets
            if (idx == 1) { // Asignar Técnico -> mostrar tickets iniciados automáticamente
                showTicketsTable(sistemaTicket.consultarPorEstado(EstadoTicket.INICIADO));
                showStatus("Tickets disponibles para asignación");
            } else if (idx == 3) { // Consultar Tickets -> limpiar hasta que se consulte
                clearResults();
            } else {
                clearResults();
            }
        });
        return p;
    }

    // ---------- MAIN: Consultas (sub-tabs) ----------
    private JPanel createConsultasPanel() {
        consultasSubTabs = new JTabbedPane();
        JTabbedPane tabs = consultasSubTabs;
        tabs.addTab("Estadísticas", createEstadisticasPanel());
        tabs.addTab("Bitácora", createBitacoraPanel());
        JPanel p = new JPanel(new BorderLayout());
        p.add(tabs, BorderLayout.CENTER);
        // limpiar resultados al entrar a paneles de consulta (hasta que el usuario solicite)
        tabs.addChangeListener(ev -> clearResults());
        return p;
    }

    // ---------- PANEL: Registrar Usuario ----------
    private JPanel createRegistrarUsuarioPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4,4,4,4);
        c.anchor = GridBagConstraints.WEST;

        JLabel lblId = new JLabel("ID:");
        JTextField tfId = new JTextField(20);
        JLabel lblNombre = new JLabel("Nombre:");
        JTextField tfNombre = new JTextField(20);
        JLabel lblCorreo = new JLabel("Correo:");
        JTextField tfCorreo = new JTextField(20);
        JLabel lblArea = new JLabel("Área:");
        JComboBox<String> cbArea = new JComboBox<>(new String[]{"VENTAS","CONTABILIDAD","ADMINISTRACION","TI"});
        JButton btnRegistrar = new JButton("Registrar");

        c.gridx = 0; c.gridy = 0; p.add(lblId, c);
        c.gridx = 1; p.add(tfId, c);
        c.gridx = 0; c.gridy = 1; p.add(lblNombre, c);
        c.gridx = 1; p.add(tfNombre, c);
        c.gridx = 0; c.gridy = 2; p.add(lblCorreo, c);
        c.gridx = 1; p.add(tfCorreo, c);
        c.gridx = 0; c.gridy = 3; p.add(lblArea, c);
        c.gridx = 1; p.add(cbArea, c);
        c.gridx = 1; c.gridy = 4; p.add(btnRegistrar, c);

        btnRegistrar.addActionListener((e) -> {
            String id = tfId.getText().trim();
            if (id.isEmpty()) { showStatus("ID requerido"); return; }
            if (sistemaUsuario.consultar(id) != null) {
                // Mostrar un diálogo de error claro cuando el ID ya existe
                JOptionPane.showMessageDialog(this, "El usuario con ID '" + id + "' ya existe.", "Error al registrar usuario", JOptionPane.ERROR_MESSAGE);
                showStatus("Error: ID ya existe: " + id);
                return;
            }
            String nombre = tfNombre.getText().trim();
            String correo = tfCorreo.getText().trim();
            String areaSel = (String) cbArea.getSelectedItem();
            Usuario usuario;
            switch (areaSel) {
                case "VENTAS" -> usuario = new Empleado(id, nombre, correo, AreaUsuario.VENTAS);
                case "CONTABILIDAD" -> usuario = new Empleado(id, nombre, correo, AreaUsuario.CONTABILIDAD);
                case "ADMINISTRACION" -> usuario = new Administrador(id, nombre, correo);
                case "TI" -> usuario = new TecnicoTI(id, nombre, correo);
                default -> throw new IllegalArgumentException("Área inválida");
            }
            try {
                sistemaUsuario.crear(usuario);
                JOptionPane.showMessageDialog(this, "Usuario registrado correctamente.");
                tfId.setText(""); tfNombre.setText(""); tfCorreo.setText("");
                showUsersTable(sistemaUsuario.getUsuarios());
                showStatus("Usuario registrado: " + usuario.getId());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error al crear usuario: " + ex.getMessage());
            }
        });

        return p;
    }

    // ---------- PANEL: Administrar Usuarios (Modificar/Eliminar) ----------
    private JPanel createAdministrarUsuariosPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4,4,4,4);
        c.anchor = GridBagConstraints.WEST;

        JLabel lblId = new JLabel("ID a modificar/eliminar:");
        JTextField tfId = new JTextField(15);
        JButton btnCargar = new JButton("Cargar");
        JButton btnRefrescarUsers = new JButton("Refrescar usuarios");

        JLabel lblNuevoId = new JLabel("Nuevo ID:");
        JTextField tfNuevoId = new JTextField(15);
        JLabel lblNombre = new JLabel("Nombre:");
        JTextField tfNombre = new JTextField(15);
        JLabel lblCorreo = new JLabel("Correo:");
        JTextField tfCorreo = new JTextField(15);
        JLabel lblArea = new JLabel("Área:");
        JComboBox<String> cbArea = new JComboBox<>(new String[]{"VENTAS","CONTABILIDAD","ADMINISTRACION","TI"});

        JButton btnModificar = new JButton("Modificar");
        JButton btnEliminar = new JButton("Eliminar");

        c.gridx=0; c.gridy=0; p.add(lblId,c);
        c.gridx=1; p.add(tfId,c);
        c.gridx=2; p.add(btnCargar,c);
        c.gridx=3; p.add(btnRefrescarUsers,c);

        c.gridx=0; c.gridy=1; p.add(lblNuevoId,c);
        c.gridx=1; p.add(tfNuevoId,c);
        c.gridx=0; c.gridy=2; p.add(lblNombre,c);
        c.gridx=1; p.add(tfNombre,c);
        c.gridx=0; c.gridy=3; p.add(lblCorreo,c);
        c.gridx=1; p.add(tfCorreo,c);
        c.gridx=0; c.gridy=4; p.add(lblArea,c);
        c.gridx=1; p.add(cbArea,c);

        c.gridx=1; c.gridy=5; p.add(btnModificar,c);
        c.gridx=2; p.add(btnEliminar,c);

        btnCargar.addActionListener(e -> {
            String id = tfId.getText().trim();
            if (id.isEmpty()) { JOptionPane.showMessageDialog(this, "Ingrese ID"); return; }
            Usuario u = sistemaUsuario.consultar(id);
            if (u == null) { JOptionPane.showMessageDialog(this, "Usuario no encontrado"); return; }
            tfNuevoId.setText(u.getId());
            tfNombre.setText(u.getNombre());
            tfCorreo.setText(u.getCorreo());
            cbArea.setSelectedItem(u.getArea().toString());
            showUsersTable(java.util.Collections.singletonList(u));
            showStatus("Cargado usuario: " + u.getId());
        });

        btnRefrescarUsers.addActionListener(e -> {
            showUsersTable(sistemaUsuario.getUsuarios());
            showStatus("Usuarios refrescados.");
        });

        btnModificar.addActionListener(e -> {
            String idActual = tfId.getText().trim();
            String nuevoId = tfNuevoId.getText().trim();
            if (idActual.isEmpty() || nuevoId.isEmpty()) { JOptionPane.showMessageDialog(this, "ID actual y nuevo ID requeridos"); return; }
            Usuario existente = sistemaUsuario.consultar(idActual);
            if (existente == null) { JOptionPane.showMessageDialog(this, "Usuario actual no existe"); return; }
            if (!nuevoId.equals(idActual) && sistemaUsuario.consultar(nuevoId) != null) { JOptionPane.showMessageDialog(this, "El nuevo ID ya existe"); return; }
            String nombre = tfNombre.getText().trim();
            String correo = tfCorreo.getText().trim();
            AreaUsuario nuevaArea = AreaUsuario.valueOf(((String)cbArea.getSelectedItem()));

            // actualizar campos directamente en instancia (como en CLI)
            existente.setId(nuevoId);
            existente.setNombre(nombre);
            existente.setCorreo(correo);
            existente.setArea(nuevaArea);

            JOptionPane.showMessageDialog(this, "Usuario modificado correctamente.");
            showUsersTable(sistemaUsuario.getUsuarios());
            showStatus("Usuario modificado: " + existente.getId());
        });

        btnEliminar.addActionListener(e -> {
            String id = tfId.getText().trim();
            if (id.isEmpty()) { JOptionPane.showMessageDialog(this, "Ingrese ID"); return; }
            int conf = JOptionPane.showConfirmDialog(this, "¿Está seguro de eliminar el usuario " + id + "?", "Confirmar", JOptionPane.YES_NO_OPTION);
            if (conf == JOptionPane.YES_OPTION) {
                try {
                    sistemaUsuario.eliminar(id);
                    JOptionPane.showMessageDialog(this, "Usuario eliminado (borrado lógico)");
                    showUsersTable(sistemaUsuario.getUsuarios());
                    showStatus("Usuario eliminado: " + id);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
                }
            }
        });

        return p;
    }

    // ---------- PANEL: Consultar Usuario (mejorado con botones de área y habilitado dinámico) ----------
    private JPanel createConsultarUsuarioPanel() {
        JPanel p = new JPanel(new BorderLayout());
        JPanel top = new JPanel();
        JComboBox<String> cbOpc = new JComboBox<>(new String[]{"Por Área","Listado general","Individual","Eliminados"});
        JPanel paramPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField tfParametro = new JTextField(15);
        tfParametro.setVisible(false);
        paramPanel.add(tfParametro);

        // panel con botones de áreas
        JPanel areaButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton bVentas = new JButton("VENTAS");
        JButton bCont = new JButton("CONTABILIDAD");
        JButton bAdmin = new JButton("ADMINISTRACION");
        JButton bTi = new JButton("TI");
        areaButtons.add(bVentas); areaButtons.add(bCont); areaButtons.add(bAdmin); areaButtons.add(bTi);
        areaButtons.setVisible(false);

        JButton btnConsultar = new JButton("Consultar");
        top.add(cbOpc);
        top.add(paramPanel);
        top.add(areaButtons);
        top.add(btnConsultar);
        p.add(top, BorderLayout.NORTH);

        // ajustar visibilidad según selección
        cbOpc.addActionListener(e -> {
            int idx = cbOpc.getSelectedIndex();
            tfParametro.setVisible(false);
            areaButtons.setVisible(false);
            if (idx == 0) { // Por Área -> mostrar botones
                areaButtons.setVisible(true);
            } else if (idx == 2) { // Individual
                tfParametro.setVisible(true);
                tfParametro.setToolTipText("Ingrese ID del usuario");
            }
            top.revalidate(); top.repaint();
        });

        // acciones para botones de área
        ActionListener areaAction = (ev) -> {
            String area = ((JButton) ev.getSource()).getText();
            try {
                List<Usuario> lista = sistemaUsuario.consultarPorArea(AreaUsuario.valueOf(area));
                showUsersTable(lista);
                showStatus("Usuarios en área: " + area);
            } catch (Exception ex) {
                showStatus("Error al consultar por área: " + ex.getMessage());
            }
        };

        bVentas.addActionListener(areaAction);
        bCont.addActionListener(areaAction);
        bAdmin.addActionListener(areaAction);
        bTi.addActionListener(areaAction);

        btnConsultar.addActionListener(e -> {
            int idx = cbOpc.getSelectedIndex();
            String param = tfParametro.getText().trim();
            switch (idx) {
                case 1: // Listado general
                    showUsersTable(sistemaUsuario.getUsuarios());
                    showStatus("Listado general de usuarios");
                    break;
                case 2: // Individual
                    if (param.isEmpty()) { JOptionPane.showMessageDialog(this, "Ingrese ID"); return; }
                    Usuario u = sistemaUsuario.consultar(param);
                    if (u == null) { JOptionPane.showMessageDialog(this, "Usuario no encontrado"); }
                    else { showUsersTable(java.util.Collections.singletonList(u)); showStatus("Usuario: " + u.getId()); }
                    break;
                case 3: // Eliminados
                    showUsersTable(sistemaUsuario.consultarEliminados());
                    showStatus("Usuarios eliminados");
                    break;
                default:
                    JOptionPane.showMessageDialog(this, "Seleccione 'Por Área' y use los botones, o elija otra opción.");
            }
        });

        return p;
    }

    // ---------- PANEL: Crear Ticket ----------
    private JPanel createCrearTicketPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4,4,4,4);
        c.anchor = GridBagConstraints.WEST;

        JLabel lblFecha = new JLabel("Fecha (dd/MM/yyyy):");
        JTextField tfFecha = new JTextField(12);
        tfFecha.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        JLabel lblIdUsuario = new JLabel("ID Usuario que reporta:");
        JTextField tfIdUsuario = new JTextField(12);
        JComboBox<String> cbUsuarios = new JComboBox<>();
        JButton btnRefrescarUsers = new JButton("Refrescar usuarios");
        JLabel lblDesc = new JLabel("Descripción:");
        JTextField tfDesc = new JTextField(30);
        JButton btnCrear = new JButton("Crear Ticket");

        c.gridx=0; c.gridy=0; p.add(lblFecha,c);
        c.gridx=1; p.add(tfFecha,c);
        c.gridx=0; c.gridy=1; p.add(lblIdUsuario,c);
        c.gridx=1; p.add(tfIdUsuario,c);
        c.gridx=2; p.add(cbUsuarios,c);
        c.gridx=3; p.add(btnRefrescarUsers,c);
        c.gridx=0; c.gridy=2; p.add(lblDesc,c);
        c.gridx=1; p.add(tfDesc,c);
        c.gridx=1; c.gridy=3; p.add(btnCrear,c);

        btnRefrescarUsers.addActionListener(e -> {
            cbUsuarios.removeAllItems();
            for (Usuario u : sistemaUsuario.getUsuarios()) {
                // sólo usuarios activos y que NO sean del área TI
                if (u.getEstado() == EstadoUsuario.ACTIVO && u.getArea() != AreaUsuario.TI) {
                    cbUsuarios.addItem(u.getId() + " - " + u.getNombre());
                }
            }
            showStatus("Usuarios activos (no TI) cargados en lista.");
            // no mostrar resultados en la tabla inferior aquí (mantener dinámica según pestaña)
        });

        btnCrear.addActionListener(e -> {
            String fechaStr = tfFecha.getText().trim();
            LocalDate fecha;
            try {
                fecha = LocalDate.parse(fechaStr, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Formato de fecha inválido"); return; }
            String idUsuario = tfIdUsuario.getText().trim();
            if ((idUsuario.isEmpty() || idUsuario.contains(" - ")) && cbUsuarios.getSelectedItem() != null) {
                // preferir selección del combo si existe
                String sel = (String) cbUsuarios.getSelectedItem();
                idUsuario = parseIdFromComboValue(sel);
            }
            // si el usuario escribió "ID - Nombre" manualmente, normalizamos
            idUsuario = parseIdFromComboValue(idUsuario);

            Usuario usuario = sistemaUsuario.consultar(idUsuario);
            if (usuario == null) { JOptionPane.showMessageDialog(this, "Usuario no encontrado"); return; }
            if (usuario.getEstado() == EstadoUsuario.ELIMINADO) { JOptionPane.showMessageDialog(this, "Usuario eliminado, no puede crear ticket"); return; }
            if (usuario.getArea() == AreaUsuario.TI) { JOptionPane.showMessageDialog(this, "No puede usar un usuario de TI para reportar un ticket"); return; }
            String desc = tfDesc.getText().trim();
            try {
                sistemaTicket.crearTicket(desc, usuario);
                // ajustar fecha del último ticket creado
                List<Ticket> lista = sistemaTicket.getTickets();
                Ticket ultimo = lista.get(lista.size()-1);
                ultimo.setFechaCreacion(fecha);
                JOptionPane.showMessageDialog(this, "Ticket creado correctamente: " + String.format("%03d", ultimo.getIdTicket()));
                showTicketsTable(sistemaTicket.getTickets());
                showStatus("Ticket creado: " + String.format("%03d", ultimo.getIdTicket()));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        return p;
    }

    // ---------- PANEL: Asignar Técnico ----------
    private JPanel createAsignarTecnicoPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4,4,4,4);
        c.anchor = GridBagConstraints.WEST;

        JLabel lblTecnico = new JLabel("Técnico (ID):");
        JComboBox<String> cbTecnicos = new JComboBox<>();
        JButton btnRefrescarTec = new JButton("Refrescar técnicos");
        JLabel lblTickets = new JLabel("Tickets disponibles:");
        JComboBox<String> cbTickets = new JComboBox<>();
        JButton btnAsignar = new JButton("Asignar");

        c.gridx=0; c.gridy=0; p.add(lblTecnico,c);
        c.gridx=1; p.add(cbTecnicos,c);
        c.gridx=2; p.add(btnRefrescarTec,c);
        c.gridx=0; c.gridy=1; p.add(lblTickets,c);
        c.gridx=1; p.add(cbTickets,c);
        c.gridx=1; c.gridy=2; p.add(btnAsignar,c);

        btnRefrescarTec.addActionListener(e -> {
            cbTecnicos.removeAllItems();
            for (Usuario u : sistemaUsuario.getUsuarios()) {
                // considerar técnico según su área (no por clase) y activo
                if (u.getArea() == AreaUsuario.TI && u.getEstado() == EstadoUsuario.ACTIVO) cbTecnicos.addItem(u.getId() + " - " + u.getNombre());
            }
            cbTickets.removeAllItems();
            for (Ticket t : sistemaTicket.consultarPorEstado(EstadoTicket.INICIADO)) cbTickets.addItem(String.valueOf(t.getIdTicket()));
            showStatus("Técnicos y tickets actualizados.");
            // Mostrar tickets disponibles automáticamente
            showTicketsTable(sistemaTicket.consultarPorEstado(EstadoTicket.INICIADO));
        });

        btnAsignar.addActionListener(e -> {
            String idTecItem = (String) cbTecnicos.getSelectedItem();
            String idTec = parseIdFromComboValue(idTecItem);
            String idTicketStr = (String) cbTickets.getSelectedItem();
            if (idTec == null || idTec.isEmpty() || idTicketStr == null) { JOptionPane.showMessageDialog(this, "Seleccione técnico y ticket"); return; }
            Usuario tecnico = sistemaUsuario.consultar(idTec);
            int idTicket = Integer.parseInt(idTicketStr);
            try {
                sistemaTicket.asignarTecnico(idTicket, tecnico);
                JOptionPane.showMessageDialog(this, "Ticket asignado correctamente.");
                showTicketsTable(sistemaTicket.getTickets());
                showStatus("Ticket " + String.format("%03d", idTicket) + " asignado a " + idTec);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        return p;
    }

    // ---------- PANEL: Cambiar Estado Ticket (detalle convertido a tabla) ----------
    private JPanel createCambiarEstadoPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4,4,4,4);
        c.anchor = GridBagConstraints.WEST;

        JLabel lblId = new JLabel("ID Ticket:");
        JTextField tfId = new JTextField(8);
        JButton btnCargar = new JButton("Cargar");
        JLabel lblInfo = new JLabel("Info del ticket:");

        // detalle en tabla (Propiedad / Valor)
        JTable detailTable = new JTable();
        JScrollPane spDetail = new JScrollPane(detailTable);
        spDetail.setPreferredSize(new Dimension(600,120));

        JRadioButton rbPosponer = new JRadioButton("Posponer");
        JRadioButton rbFinalizar = new JRadioButton("Finalizar");
        ButtonGroup bg = new ButtonGroup(); bg.add(rbPosponer); bg.add(rbFinalizar);
        JLabel lblMotivo = new JLabel("Motivo/Metodo:");
        JTextField tfMotivo = new JTextField(25);
        JLabel lblFecha = new JLabel("Fecha (dd/MM/yyyy):");
        JTextField tfFecha = new JTextField(12);
        tfFecha.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        JButton btnAplicar = new JButton("Aplicar");

        c.gridx=0; c.gridy=0; p.add(lblId,c);
        c.gridx=1; p.add(tfId,c);
        c.gridx=2; p.add(btnCargar,c);
        c.gridx=0; c.gridy=1; p.add(lblInfo,c);
        c.gridx=1; c.gridwidth=2; p.add(spDetail,c); c.gridwidth=1;

        c.gridx=0; c.gridy=2; p.add(rbPosponer,c);
        c.gridx=1; p.add(rbFinalizar,c);
        c.gridx=0; c.gridy=3; p.add(lblMotivo,c);
        c.gridx=1; p.add(tfMotivo,c);
        c.gridx=0; c.gridy=4; p.add(lblFecha,c);
        c.gridx=1; p.add(tfFecha,c);
        c.gridx=1; c.gridy=5; p.add(btnAplicar,c);

        btnCargar.addActionListener(e -> {
            String idStr = tfId.getText().trim();
            if (idStr.isEmpty()) { JOptionPane.showMessageDialog(this, "Ingrese ID de ticket"); return; }
            try {
                int id = Integer.parseInt(idStr);
                Ticket t = sistemaTicket.buscarTicket(id);
                if (t == null) { JOptionPane.showMessageDialog(this, "Ticket no encontrado"); return; }
                // poblar tabla de detalle
                DefaultTableModel model = new DefaultTableModel(new Object[]{"Propiedad","Valor"}, 0) {
                    @Override public boolean isCellEditable(int r, int c) { return false; }
                };
                model.addRow(new Object[]{"Número", String.format("%03d", t.getIdTicket())});
                model.addRow(new Object[]{"Fecha creación", t.getFechaCreacion()});
                model.addRow(new Object[]{"Usuario reporta", t.getUsuarioReporta() != null ? t.getUsuarioReporta().getId() : "N/A"});
                model.addRow(new Object[]{"Técnico asignado", t.getTecnicoAsignado() != null ? t.getTecnicoAsignado().getId() : "N/A"});
                model.addRow(new Object[]{"Estado", t.getEstado()});
                model.addRow(new Object[]{"Incidente", t.getDescripcion()});
                if (t.getEstado() == EstadoTicket.POSPUESTO) {
                    model.addRow(new Object[]{"Fecha pospuesto", t.getFechaPospuesto()});
                    model.addRow(new Object[]{"Motivo pospuesto", t.getMotivoPospuesto()});
                }
                if (t.getEstado() == EstadoTicket.FINALIZADO) {
                    model.addRow(new Object[]{"Fecha finalización", t.getFechaFinalizacion()});
                    model.addRow(new Object[]{"Método solución", t.getMetodoSolucion()});
                }
                detailTable.setModel(model);
            } catch (NumberFormatException ex) { JOptionPane.showMessageDialog(this, "ID inválido"); }
        });

        btnAplicar.addActionListener(e -> {
            String idStr = tfId.getText().trim();
            if (idStr.isEmpty()) { JOptionPane.showMessageDialog(this, "Ingrese ID de ticket"); return; }
            int id = Integer.parseInt(idStr);
            try {
                if (rbPosponer.isSelected()) {
                    String motivo = tfMotivo.getText().trim();
                    LocalDate fecha = LocalDate.parse(tfFecha.getText().trim(), DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                    sistemaTicket.posponerTicket(id, motivo, fecha);
                    JOptionPane.showMessageDialog(this, "Ticket pospuesto correctamente.");
                    showTicketsTable(sistemaTicket.getTickets());
                    showStatus("Ticket pospuesto: " + id + " motivo:" + motivo + " fecha:" + fecha);
                } else if (rbFinalizar.isSelected()) {
                    String metodo = tfMotivo.getText().trim();
                    LocalDate fecha = LocalDate.parse(tfFecha.getText().trim(), DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                    sistemaTicket.finalizarTicket(id, metodo, fecha);
                    // documentar solución en bitácora
                    sistemaEstadistica.documentarSolucion(id, metodo);
                    JOptionPane.showMessageDialog(this, "Ticket finalizado correctamente.");
                    showTicketsTable(sistemaTicket.getTickets());
                    showStatus("Ticket finalizado: " + id + " metodo:" + metodo + " fecha:" + fecha);
                } else {
                    JOptionPane.showMessageDialog(this, "Seleccione Posponer o Finalizar");
                }
                // refrescar detalle si sigue visible
                try {
                    Ticket t2 = sistemaTicket.buscarTicket(id);
                    if (t2 != null) btnIdempotentRefreshDetail(detailTable, t2);
                } catch (Exception ignore) {}

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        return p;
    }

    // helper para refrescar detalle
    private void btnIdempotentRefreshDetail(JTable detailTable, Ticket t) {
        DefaultTableModel model = new DefaultTableModel(new Object[]{"Propiedad","Valor"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        model.addRow(new Object[]{"Número", String.format("%03d", t.getIdTicket())});
        model.addRow(new Object[]{"Fecha creación", t.getFechaCreacion()});
        model.addRow(new Object[]{"Usuario reporta", t.getUsuarioReporta() != null ? t.getUsuarioReporta().getId() : "N/A"});
        model.addRow(new Object[]{"Técnico asignado", t.getTecnicoAsignado() != null ? t.getTecnicoAsignado().getId() : "N/A"});
        model.addRow(new Object[]{"Estado", t.getEstado()});
        model.addRow(new Object[]{"Incidente", t.getDescripcion()});
        if (t.getEstado() == EstadoTicket.POSPUESTO) {
            model.addRow(new Object[]{"Fecha pospuesto", t.getFechaPospuesto()});
            model.addRow(new Object[]{"Motivo pospuesto", t.getMotivoPospuesto()});
        }
        if (t.getEstado() == EstadoTicket.FINALIZADO) {
            model.addRow(new Object[]{"Fecha finalización", t.getFechaFinalizacion()});
            model.addRow(new Object[]{"Método solución", t.getMetodoSolucion()});
        }
        detailTable.setModel(model);
    }

    // helper para limpiar la tabla de resultados
    private void clearResults() {
        resultTable.setModel(new DefaultTableModel());
        statusLabel.setText(" ");
    }

    // helper para parsear ID si el combo contiene "ID - Nombre"
    private String parseIdFromComboValue(String value) {
        if (value == null) return null;
        String s = value.trim();
        int idx = s.indexOf(" - ");
        if (idx > 0) return s.substring(0, idx).trim();
        return s;
    }

    // ---------- PANEL: Consultar Tickets ----------
    private JPanel createConsultarTicketsPanel() {
        JPanel p = new JPanel(new BorderLayout());
        JPanel top = new JPanel();
        JComboBox<String> cbOpc = new JComboBox<>(new String[]{"Iniciados","En Revisión","Pospuestos","Finalizados","Todos","Individual"});
        JTextField tfParametro = new JTextField(12);
        tfParametro.setVisible(false);
        JButton btnConsultar = new JButton("Consultar");
        top.add(cbOpc); top.add(tfParametro); top.add(btnConsultar);
        p.add(top, BorderLayout.NORTH);

        cbOpc.addActionListener(e -> {
            int idx = cbOpc.getSelectedIndex();
            tfParametro.setVisible(idx == 5);
            top.revalidate(); top.repaint();
        });

        btnConsultar.addActionListener(e -> {
            int idx = cbOpc.getSelectedIndex();
            String param = tfParametro.getText().trim();
            switch (idx) {
                case 0:
                    showTicketsTable(sistemaTicket.consultarPorEstado(EstadoTicket.INICIADO));
                    showStatus("Tickets iniciados");
                    break;
                case 1:
                    showTicketsTable(sistemaTicket.consultarPorEstado(EstadoTicket.EN_REVISION));
                    showStatus("Tickets en revisión");
                    break;
                case 2:
                    showTicketsTable(sistemaTicket.consultarPorEstado(EstadoTicket.POSPUESTO));
                    showStatus("Tickets pospuestos");
                    break;
                case 3:
                    showTicketsTable(sistemaTicket.consultarPorEstado(EstadoTicket.FINALIZADO));
                    showStatus("Tickets finalizados");
                    break;
                case 4:
                    showTicketsTable(sistemaTicket.getTickets());
                    showStatus("Todos los tickets");
                    break;
                case 5:
                    if (param.isEmpty()) { JOptionPane.showMessageDialog(this, "Ingrese ID de ticket"); return; }
                    try {
                        int id = Integer.parseInt(param);
                        Ticket t = sistemaTicket.buscarTicket(id);
                        if (t == null) JOptionPane.showMessageDialog(this, "Ticket no encontrado");
                        else { showTicketsTable(java.util.Collections.singletonList(t)); showStatus("Ticket: " + String.format("%03d", t.getIdTicket())); }
                    } catch (NumberFormatException ex) { JOptionPane.showMessageDialog(this, "ID inválido"); }
                    break;
            }
        });

        return p;
    }

    // ---------- PANEL: Estadísticas (combos y refrescar usuarios/técnicos) ----------
    private JPanel createEstadisticasPanel() {
        JPanel p = new JPanel(new BorderLayout());
        JPanel top = new JPanel();
        JComboBox<String> cbOpc = new JComboBox<>(new String[]{"General de tickets","Tickets por usuario","Tickets por técnico"});
        JTextField tfParametro = new JTextField(12);
        tfParametro.setVisible(false);
        JComboBox<String> comboUsuarios = new JComboBox<>();
        JComboBox<String> comboTecnicos = new JComboBox<>();
        comboUsuarios.setVisible(false); comboTecnicos.setVisible(false);
        JButton btnRefrescarUsers = new JButton("Refrescar usuarios");
        JButton btnRefrescarTecnicos = new JButton("Refrescar técnicos");
        btnRefrescarUsers.setVisible(false); btnRefrescarTecnicos.setVisible(false);
        JButton btnConsultar = new JButton("Mostrar");
        top.add(cbOpc); top.add(tfParametro); top.add(comboUsuarios); top.add(comboTecnicos); top.add(btnRefrescarUsers); top.add(btnRefrescarTecnicos); top.add(btnConsultar);
        p.add(top, BorderLayout.NORTH);

        cbOpc.addActionListener(e -> {
            int idx = cbOpc.getSelectedIndex();
            tfParametro.setVisible(false);
            comboUsuarios.setVisible(false);
            comboTecnicos.setVisible(false);
            btnRefrescarUsers.setVisible(false);
            btnRefrescarTecnicos.setVisible(false);
            if (idx == 1) { // Tickets por usuario
                comboUsuarios.setVisible(true);
                btnRefrescarUsers.setVisible(true);
            } else if (idx == 2) { // Tickets por técnico
                comboTecnicos.setVisible(true);
                btnRefrescarTecnicos.setVisible(true);
            }
            top.revalidate(); top.repaint();
        });

        btnRefrescarUsers.addActionListener(e -> {
            comboUsuarios.removeAllItems();
            for (Usuario u : sistemaUsuario.getUsuarios()) if (u.getEstado() == EstadoUsuario.ACTIVO) comboUsuarios.addItem(u.getId() + " - " + u.getNombre());
            showStatus("Usuarios activos cargados.");
        });
        btnRefrescarTecnicos.addActionListener(e -> {
            comboTecnicos.removeAllItems();
            for (Usuario u : sistemaUsuario.getUsuarios()) if (u.getArea() == AreaUsuario.TI && u.getEstado() == EstadoUsuario.ACTIVO) comboTecnicos.addItem(u.getId() + " - " + u.getNombre());
            showStatus("Técnicos activos cargados.");
        });

        btnConsultar.addActionListener(e -> {
            int idx = cbOpc.getSelectedIndex();
            String param = tfParametro.getText().trim();
            List<Ticket> tickets = sistemaTicket.getTickets();
            switch (idx) {
                case 0:
                    showStatistics(tickets, sistemaUsuario.getUsuarios());
                    showStatus("Estadística general");
                    break;
                case 1:
                    String rawUser = comboUsuarios.isVisible() && comboUsuarios.getSelectedItem() != null ? (String)comboUsuarios.getSelectedItem() : param;
                    String userId = parseIdFromComboValue(rawUser);
                    if (userId == null || userId.isEmpty()) { JOptionPane.showMessageDialog(this, "Ingrese ID de usuario"); return; }
                    List<Ticket> listaU = new java.util.ArrayList<>();
                    for (Ticket t : tickets) if (t.getUsuarioReporta() != null && t.getUsuarioReporta().getId().equals(userId)) listaU.add(t);
                    if (listaU.isEmpty()) JOptionPane.showMessageDialog(this, "El usuario no tiene tickets registrados.");
                    showTicketsTable(listaU);
                    showStatus("Tickets por usuario: " + userId);
                    break;
                case 2:
                    String rawTech = comboTecnicos.isVisible() && comboTecnicos.getSelectedItem() != null ? (String)comboTecnicos.getSelectedItem() : param;
                    String techId = parseIdFromComboValue(rawTech);
                    if (techId == null || techId.isEmpty()) { JOptionPane.showMessageDialog(this, "Ingrese ID de técnico"); return; }
                    List<Ticket> listaT = new java.util.ArrayList<>();
                    for (Ticket t : tickets) if (t.getTecnicoAsignado() != null && t.getTecnicoAsignado().getId().equals(techId)) listaT.add(t);
                    showTicketsTable(listaT);
                    showStatus("Tickets por técnico: " + techId);
                    break;
            }
        });

        return p;
    }

    // ---------- PANEL: Bitácora ----------
    private JPanel createBitacoraPanel() {
        JPanel p = new JPanel(new BorderLayout());
        JButton btnMostrar = new JButton("Mostrar bitácora de finalizados");
        p.add(btnMostrar, BorderLayout.NORTH);
        btnMostrar.addActionListener(e -> {
            List<Ticket> finalizados = sistemaTicket.consultarPorEstado(EstadoTicket.FINALIZADO);
            if (finalizados.isEmpty()) {
                showStatus("No hay tickets finalizados.");
                // limpiar tabla
                showTicketsTable(java.util.Collections.emptyList());
                return;
            }
            // la bitácora es similar a una tabla de tickets pero mostrará incidente y solución
            DefaultTableModel model = new DefaultTableModel(new Object[]{"#","Incidente","Solución"}, 0);
            for (Ticket t : finalizados) {
                model.addRow(new Object[]{String.format("%03d", t.getIdTicket()), t.getDescripcion(), t.getMetodoSolucion() != null ? t.getMetodoSolucion() : "N/A"});
            }
            resultTable.setModel(model);
            showStatus("Bitácora mostrada (finalizados)");
        });
        return p;
    }

    // ---------- Helpers para tablas y estado ----------
    private void showUsersTable(List<Usuario> users) {
        String[] cols = new String[]{"ID","Área","Nombre","Correo","Estado"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        for (Usuario u : users) {
            model.addRow(new Object[]{u.getId(), u.getArea(), u.getNombre(), u.getCorreo(), u.getEstado()});
        }
        resultTable.setModel(model);
    }

    private void showTicketsTable(List<Ticket> tickets) {
        String[] cols = new String[]{"#","Descripción","Estado","FechaCreación","FechaPospuesto","MotivoPospuesto","FechaFinalización","MétodoSolución","Usuario","Técnico"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        for (Ticket t : tickets) {
            model.addRow(new Object[]{String.format("%03d", t.getIdTicket()), t.getDescripcion(), t.getEstado(), t.getFechaCreacion(), t.getFechaPospuesto(), t.getMotivoPospuesto(), t.getFechaFinalizacion(), t.getMetodoSolucion(), t.getUsuarioReporta() != null ? t.getUsuarioReporta().getId() : "N/A", t.getTecnicoAsignado() != null ? t.getTecnicoAsignado().getId() : "N/A"});
        }
        resultTable.setModel(model);
    }

    private void showStatistics(List<Ticket> tickets, List<Usuario> usuarios) {
        // Mostramos dos secciones en la misma tabla: primero conteo por estado, luego por usuario
        String[] cols = new String[]{"Clave","Descripción","Valor"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        int iniciados=0, revision=0, pospuestos=0, finalizados=0;
        for (Ticket t : tickets) {
            switch (t.getEstado()) {
                case INICIADO -> iniciados++;
                case EN_REVISION -> revision++;
                case POSPUESTO -> pospuestos++;
                case FINALIZADO -> finalizados++;
            }
        }
        model.addRow(new Object[]{"Total tickets", "", tickets.size()});
        model.addRow(new Object[]{"Iniciados", "", iniciados});
        model.addRow(new Object[]{"En revisión", "", revision});
        model.addRow(new Object[]{"Pospuestos", "", pospuestos});
        model.addRow(new Object[]{"Finalizados", "", finalizados});
        model.addRow(new Object[]{"", "", ""});
        model.addRow(new Object[]{"ID Usuario", "Nombre (Área)", "Tickets creados"});
        for (Usuario u : usuarios) {
            int contador = 0;
            for (Ticket t : tickets) if (t.getUsuarioReporta() != null && t.getUsuarioReporta().getId().equals(u.getId())) contador++;
            model.addRow(new Object[]{u.getId(), u.getNombre() + " (" + u.getArea() + ")", contador});
        }
        resultTable.setModel(model);
    }

    private void showStatus(String msg) {
        statusLabel.setText(msg);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SdeskGUI gui = new SdeskGUI();
            gui.setVisible(true);
        });
    }
}

