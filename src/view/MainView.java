package view;

import model.Reservacion;
import repository.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class MainView extends JFrame {

    // Repositories
    private final ReservacionRepository repoReserva  = new ReservacionRepository();
    private final AulaRepository        repoAula     = new AulaRepository();
    private final UsuarioRepository     repoUsuario  = new UsuarioRepository();
    private final EmpleadoRepository    repoEmpleado = new EmpleadoRepository();

    // ── Panel Reservaciones ──────────────────────────────────────────────────
    private JComboBox<String> cboEmpleado, cboAula, cboUsuario;
    private int[] idsEmpleados, idsAulas, idsUsuarios;

    private JSpinner spnFecha;
    private JSpinner spnHoras;
    private JTextArea txtComentario;
    private JButton btnReservar;
    private JButton btnCancelarReserva;

    private JTable tablaReservas;
    private DefaultTableModel modeloReservas;
    private TableRowSorter<DefaultTableModel> sorterReservas;

    // ── Panel Reportes ───────────────────────────────────────────────────────
    private JSpinner spnFechaIni, spnFechaFin;
    private JTable tablaReporte;
    private DefaultTableModel modeloReporte;

    // ── Panel Gestión Aulas ──────────────────────────────────────────────────
    private JTable tablaAulas;
    private DefaultTableModel modeloAulas;
    private JTextField txtAulaDesc, txtAulaCapacidad;
    private JComboBox<String> cboEdificio;
    private int[] idsEdificios;

    // ── Panel Gestión Usuarios ───────────────────────────────────────────────
    private JTable tablaUsuarios;
    private DefaultTableModel modeloUsuarios;
    private JTextField txtUsuNombre, txtUsuApellido, txtUsuEmail;
    private JComboBox<String> cboTipoUsuario;

    // ──────────────────────────────────────────────────────────────────────────

    public MainView() {
        setTitle("Sistema de Reservación de Horas – Laboratorios UNAPEC");
        setSize(950, 650);
        setMinimumSize(new Dimension(800, 550));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("📋 Reservaciones",  crearPanelReservaciones());
        tabs.addTab("📊 Reportes",        crearPanelReportes());
        tabs.addTab("🏫 Gestión de Aulas",crearPanelGestionAulas());
        tabs.addTab("👤 Gestión de Usuarios", crearPanelGestionUsuarios());

        add(tabs);

        // Cargar datos iniciales
        cargarCombos();
        cargarTablaReservas();
        cargarTablaAulas();
        cargarTablaUsuarios();
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  PANEL RESERVACIONES
    // ══════════════════════════════════════════════════════════════════════════
    private JPanel crearPanelReservaciones() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ── Formulario ──────────────────────────────────────────────────────
        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBorder(BorderFactory.createTitledBorder("Nueva Reservación"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Empleado (asistente)
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        formulario.add(new JLabel("Empleado (Asistente):"), gbc);
        cboEmpleado = new JComboBox<>();
        gbc.gridx = 1; gbc.weightx = 1;
        formulario.add(cboEmpleado, gbc);

        // Aula
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formulario.add(new JLabel("Aula / Laboratorio:"), gbc);
        cboAula = new JComboBox<>();
        gbc.gridx = 1; gbc.weightx = 1;
        formulario.add(cboAula, gbc);

        // Usuario solicitante
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        formulario.add(new JLabel("Solicitante:"), gbc);
        cboUsuario = new JComboBox<>();
        gbc.gridx = 1; gbc.weightx = 1;
        formulario.add(cboUsuario, gbc);

        // Fecha (con spinner)
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        formulario.add(new JLabel("Fecha de reserva:"), gbc);
        SpinnerDateModel modelFecha = new SpinnerDateModel(new Date(), new Date(), null, java.util.Calendar.DAY_OF_MONTH);
        spnFecha = new JSpinner(modelFecha);
        spnFecha.setEditor(new JSpinner.DateEditor(spnFecha, "dd/MM/yyyy"));
        gbc.gridx = 1; gbc.weightx = 1;
        formulario.add(spnFecha, gbc);

        // Cantidad de horas
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0;
        formulario.add(new JLabel("Cantidad de horas:"), gbc);
        spnHoras = new JSpinner(new SpinnerNumberModel(1, 1, 12, 1));
        gbc.gridx = 1; gbc.weightx = 1;
        formulario.add(spnHoras, gbc);

        // Comentario
        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0;
        formulario.add(new JLabel("Comentario / Motivo:"), gbc);
        txtComentario = new JTextArea(3, 20);
        txtComentario.setLineWrap(true);
        gbc.gridx = 1; gbc.weightx = 1;
        formulario.add(new JScrollPane(txtComentario), gbc);

        // Botones
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnLimpiar = new JButton("Limpiar");
        btnReservar = new JButton("✔ Registrar Reservación");
        btnReservar.setBackground(new Color(0, 71, 171));
        btnReservar.setForeground(Color.BLUE);
        btnReservar.setFont(btnReservar.getFont().deriveFont(Font.BOLD));
        botones.add(btnLimpiar);
        botones.add(btnReservar);

        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        formulario.add(botones, gbc);

        // ── Tabla ────────────────────────────────────────────────────────────
        String[] cols = {"No.", "Empleado", "Aula", "Solicitante", "Fecha", "Horas", "Comentario", "Estado"};
        modeloReservas = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaReservas = new JTable(modeloReservas);
        sorterReservas = new TableRowSorter<>(modeloReservas);
        tablaReservas.setRowSorter(sorterReservas);
        tablaReservas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaReservas.setRowHeight(22);

        JPanel panelTabla = new JPanel(new BorderLayout());
        panelTabla.setBorder(BorderFactory.createTitledBorder("Reservaciones"));

        // Barra de búsqueda
        JPanel barraFiltro = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField txtBuscar = new JTextField(20);
        barraFiltro.add(new JLabel("🔍 Buscar:"));
        barraFiltro.add(txtBuscar);
        btnCancelarReserva = new JButton("✖ Cancelar Reserva");
        btnCancelarReserva.setForeground(new Color(180, 0, 0));
        barraFiltro.add(btnCancelarReserva);
        JButton btnRefrescar = new JButton("↻ Refrescar");
        barraFiltro.add(btnRefrescar);

        panelTabla.add(barraFiltro, BorderLayout.NORTH);
        panelTabla.add(new JScrollPane(tablaReservas), BorderLayout.CENTER);

        panel.add(formulario, BorderLayout.NORTH);
        panel.add(panelTabla, BorderLayout.CENTER);

        // ── Eventos ──────────────────────────────────────────────────────────
        btnReservar.addActionListener(e -> registrarReservacion());
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        btnRefrescar.addActionListener(e -> cargarTablaReservas());
        btnCancelarReserva.addActionListener(e -> cancelarReservaSeleccionada());

        txtBuscar.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) {
                String txt = txtBuscar.getText().trim();
                sorterReservas.setRowFilter(txt.isEmpty() ? null : RowFilter.regexFilter("(?i)" + txt));
            }
        });

        return panel;
    }

    private void registrarReservacion() {
        if (idsEmpleados == null || idsEmpleados.length == 0 ||
            idsAulas == null     || idsAulas.length == 0 ||
            idsUsuarios == null  || idsUsuarios.length == 0) {
            JOptionPane.showMessageDialog(this,
                "No hay empleados, aulas o usuarios disponibles.\nVerifica que existan registros activos.",
                "Sin datos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idEmpleado = idsEmpleados[cboEmpleado.getSelectedIndex()];
        int idAula     = idsAulas[cboAula.getSelectedIndex()];
        int idUsuario  = idsUsuarios[cboUsuario.getSelectedIndex()];
        Date fecha     = (Date) spnFecha.getValue();
        int horas      = (int) spnHoras.getValue();
        String comentario = txtComentario.getText().trim();

        Reservacion r = new Reservacion(idEmpleado, idAula, idUsuario, fecha, horas, comentario, "Activa");

        try {
            int noReserva = repoReserva.registrarReservacion(r);
            if (noReserva == -1) {
                JOptionPane.showMessageDialog(this,
                    "El aula seleccionada no tiene cupos disponibles.",
                    "Sin disponibilidad", JOptionPane.WARNING_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                    "✔ Reservación #" + noReserva + " registrada exitosamente.",
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormulario();
                cargarTablaReservas();
                cargarCombos(); // refrescar cupos en combo
            }
        } catch (SQLException ex) {
            mostrarError("Error al registrar la reservación", ex);
        }
    }

    private void cancelarReservaSeleccionada() {
        int fila = tablaReservas.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona una reservación de la tabla primero.");
            return;
        }
        int noReserva = (int) modeloReservas.getValueAt(tablaReservas.convertRowIndexToModel(fila), 0);
        String estado = (String) modeloReservas.getValueAt(tablaReservas.convertRowIndexToModel(fila), 7);

        if (!"Activa".equals(estado)) {
            JOptionPane.showMessageDialog(this, "Solo se pueden cancelar reservaciones activas.");
            return;
        }

        int conf = JOptionPane.showConfirmDialog(this,
            "¿Cancelar la reservación #" + noReserva + "?",
            "Confirmar", JOptionPane.YES_NO_OPTION);
        if (conf != JOptionPane.YES_OPTION) return;

        try {
            repoReserva.cancelarReservacion(noReserva);
            JOptionPane.showMessageDialog(this, "Reservación cancelada. El cupo fue liberado.");
            cargarTablaReservas();
            cargarCombos();
        } catch (SQLException ex) {
            mostrarError("Error al cancelar la reservación", ex);
        }
    }

    private void limpiarFormulario() {
        if (cboEmpleado.getItemCount() > 0) cboEmpleado.setSelectedIndex(0);
        if (cboAula.getItemCount() > 0)     cboAula.setSelectedIndex(0);
        if (cboUsuario.getItemCount() > 0)  cboUsuario.setSelectedIndex(0);
        spnFecha.setValue(new Date());
        spnHoras.setValue(1);
        txtComentario.setText("");
    }

    private void cargarTablaReservas() {
        modeloReservas.setRowCount(0);
        try {
            for (Object[] fila : repoReserva.listarTodas()) {
                modeloReservas.addRow(fila);
            }
        } catch (SQLException ex) {
            mostrarError("Error al cargar reservaciones", ex);
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  PANEL REPORTES
    // ══════════════════════════════════════════════════════════════════════════
    private JPanel crearPanelReportes() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filtros.setBorder(BorderFactory.createTitledBorder("Filtro por Fechas"));

        SpinnerDateModel mIni = new SpinnerDateModel();
        spnFechaIni = new JSpinner(mIni);
        spnFechaIni.setEditor(new JSpinner.DateEditor(spnFechaIni, "dd/MM/yyyy"));

        SpinnerDateModel mFin = new SpinnerDateModel();
        spnFechaFin = new JSpinner(mFin);
        spnFechaFin.setEditor(new JSpinner.DateEditor(spnFechaFin, "dd/MM/yyyy"));

        JButton btnGenerar = new JButton("📊 Generar Reporte");
        JButton btnTodas   = new JButton("Ver todas");
        JButton btnExportar = new JButton("💾 Exportar CSV");

        filtros.add(new JLabel("Desde:"));
        filtros.add(spnFechaIni);
        filtros.add(new JLabel("Hasta:"));
        filtros.add(spnFechaFin);
        filtros.add(btnGenerar);
        filtros.add(btnTodas);
        filtros.add(btnExportar);

        String[] cols = {"No.", "Empleado", "Aula", "Solicitante", "Fecha", "Horas", "Comentario", "Estado"};
        modeloReporte = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaReporte = new JTable(modeloReporte);
        tablaReporte.setRowHeight(22);

        JLabel lblTotal = new JLabel("Total: 0 registros");
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.add(lblTotal);

        panel.add(filtros, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaReporte), BorderLayout.CENTER);
        panel.add(footer, BorderLayout.SOUTH);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        btnGenerar.addActionListener(e -> {
            modeloReporte.setRowCount(0);
            try {
                String ini = sdf.format((Date) spnFechaIni.getValue());
                String fin = sdf.format((Date) spnFechaFin.getValue());
                List<Object[]> filas = repoReserva.listarPorFechas(ini, fin);
                for (Object[] f : filas) modeloReporte.addRow(f);
                lblTotal.setText("Total: " + filas.size() + " registros");
                if (filas.isEmpty())
                    JOptionPane.showMessageDialog(this, "No hay reservaciones en ese rango de fechas.");
            } catch (SQLException ex) {
                mostrarError("Error al generar reporte", ex);
            }
        });

        btnTodas.addActionListener(e -> {
            modeloReporte.setRowCount(0);
            try {
                List<Object[]> filas = repoReserva.listarTodas();
                for (Object[] f : filas) modeloReporte.addRow(f);
                lblTotal.setText("Total: " + filas.size() + " registros");
            } catch (SQLException ex) {
                mostrarError("Error al cargar reservaciones", ex);
            }
        });

        btnExportar.addActionListener(e -> exportarCSV(tablaReporte, modeloReporte));

        return panel;
    }

    private void exportarCSV(JTable tabla, DefaultTableModel modelo) {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new java.io.File("reporte_reservaciones.csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try (java.io.PrintWriter pw = new java.io.PrintWriter(fc.getSelectedFile(), "UTF-8")) {
            // Header
            StringBuilder sb = new StringBuilder();
            for (int c = 0; c < modelo.getColumnCount(); c++) {
                sb.append(modelo.getColumnName(c));
                if (c < modelo.getColumnCount() - 1) sb.append(",");
            }
            pw.println(sb);
            // Rows
            for (int r = 0; r < modelo.getRowCount(); r++) {
                sb = new StringBuilder();
                for (int c = 0; c < modelo.getColumnCount(); c++) {
                    Object val = modelo.getValueAt(r, c);
                    sb.append(val != null ? val.toString().replace(",", ";") : "");
                    if (c < modelo.getColumnCount() - 1) sb.append(",");
                }
                pw.println(sb);
            }
            JOptionPane.showMessageDialog(this, "✔ Reporte exportado exitosamente.");
        } catch (Exception ex) {
            mostrarError("Error al exportar", ex);
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  PANEL GESTIÓN DE AULAS
    // ══════════════════════════════════════════════════════════════════════════
    private JPanel crearPanelGestionAulas() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Formulario
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Agregar / Editar Aula"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 5, 4, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        form.add(new JLabel("Descripción:"), gbc);
        txtAulaDesc = new JTextField(20);
        gbc.gridx = 1; gbc.weightx = 1;
        form.add(txtAulaDesc, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        form.add(new JLabel("Capacidad:"), gbc);
        txtAulaCapacidad = new JTextField();
        gbc.gridx = 1; gbc.weightx = 1;
        form.add(txtAulaCapacidad, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        form.add(new JLabel("Edificio:"), gbc);
        cboEdificio = new JComboBox<>();
        gbc.gridx = 1; gbc.weightx = 1;
        form.add(cboEdificio, gbc);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnAgregar   = new JButton("➕ Agregar");
        JButton btnActualizar = new JButton("✏ Actualizar");
        JButton btnInactivar  = new JButton("🗑 Inactivar");
        btns.add(btnAgregar);
        btns.add(btnActualizar);
        btns.add(btnInactivar);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        form.add(btns, gbc);

        // Tabla
        String[] cols = {"ID", "Descripción", "Capacidad", "Cupos Usados", "Edificio", "Campus", "Estado"};
        modeloAulas = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaAulas = new JTable(modeloAulas);
        tablaAulas.setRowHeight(22);
        tablaAulas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Al seleccionar una fila, poblar el formulario
        tablaAulas.getSelectionModel().addListSelectionListener(e -> {
            int fila = tablaAulas.getSelectedRow();
            if (fila >= 0) {
                txtAulaDesc.setText((String) modeloAulas.getValueAt(fila, 1));
                txtAulaCapacidad.setText(modeloAulas.getValueAt(fila, 2).toString());
            }
        });

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaAulas), BorderLayout.CENTER);

        // Eventos
        btnAgregar.addActionListener(e -> {
            String desc = txtAulaDesc.getText().trim();
            String capStr = txtAulaCapacidad.getText().trim();
            if (desc.isEmpty() || capStr.isEmpty() || idsEdificios == null || idsEdificios.length == 0) {
                JOptionPane.showMessageDialog(this, "Completa todos los campos.");
                return;
            }
            try {
                int cap = Integer.parseInt(capStr);
                int idEdificio = idsEdificios[cboEdificio.getSelectedIndex()];
                repoAula.agregar(desc, cap, idEdificio);
                JOptionPane.showMessageDialog(this, "✔ Aula agregada.");
                cargarTablaAulas();
                cargarCombos();
                txtAulaDesc.setText(""); txtAulaCapacidad.setText("");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "La capacidad debe ser un número.");
            } catch (SQLException ex) {
                mostrarError("Error al agregar aula", ex);
            }
        });

        btnActualizar.addActionListener(e -> {
            int fila = tablaAulas.getSelectedRow();
            if (fila < 0) { JOptionPane.showMessageDialog(this, "Selecciona un aula."); return; }
            int id = (int) modeloAulas.getValueAt(fila, 0);
            try {
                repoAula.actualizar(id, txtAulaDesc.getText().trim(),
                    Integer.parseInt(txtAulaCapacidad.getText().trim()),
                    (String) modeloAulas.getValueAt(fila, 6));
                JOptionPane.showMessageDialog(this, "✔ Aula actualizada.");
                cargarTablaAulas(); cargarCombos();
            } catch (Exception ex) {
                mostrarError("Error al actualizar aula", ex);
            }
        });

        btnInactivar.addActionListener(e -> {
            int fila = tablaAulas.getSelectedRow();
            if (fila < 0) { JOptionPane.showMessageDialog(this, "Selecciona un aula."); return; }
            int id = (int) modeloAulas.getValueAt(fila, 0);
            int conf = JOptionPane.showConfirmDialog(this, "¿Inactivar este aula?", "Confirmar", JOptionPane.YES_NO_OPTION);
            if (conf != JOptionPane.YES_OPTION) return;
            try {
                repoAula.eliminar(id);
                JOptionPane.showMessageDialog(this, "✔ Aula inactivada.");
                cargarTablaAulas(); cargarCombos();
            } catch (SQLException ex) {
                mostrarError("Error al inactivar aula", ex);
            }
        });

        return panel;
    }

    private void cargarTablaAulas() {
        modeloAulas.setRowCount(0);
        try {
            for (Object[] fila : repoAula.listarTodas()) modeloAulas.addRow(fila);
            // Cargar edificios en el combo
            List<Object[]> edificios = repoAula.listarEdificios();
            cboEdificio.removeAllItems();
            idsEdificios = new int[edificios.size()];
            for (int i = 0; i < edificios.size(); i++) {
                idsEdificios[i] = (int) edificios.get(i)[0];
                cboEdificio.addItem((String) edificios.get(i)[1]);
            }
        } catch (SQLException ex) {
            mostrarError("Error al cargar aulas", ex);
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  PANEL GESTIÓN DE USUARIOS
    // ══════════════════════════════════════════════════════════════════════════
    private JPanel crearPanelGestionUsuarios() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Agregar / Editar Usuario"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 5, 4, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; form.add(new JLabel("Nombre:"), gbc);
        txtUsuNombre = new JTextField(15);
        gbc.gridx = 1; gbc.weightx = 1; form.add(txtUsuNombre, gbc);

        gbc.gridx = 2; gbc.weightx = 0; form.add(new JLabel("Apellido:"), gbc);
        txtUsuApellido = new JTextField(15);
        gbc.gridx = 3; gbc.weightx = 1; form.add(txtUsuApellido, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0; form.add(new JLabel("Email:"), gbc);
        txtUsuEmail = new JTextField();
        gbc.gridx = 1; gbc.gridwidth = 2; gbc.weightx = 1; form.add(txtUsuEmail, gbc);

        gbc.gridx = 3; gbc.gridwidth = 1; gbc.weightx = 0; form.add(new JLabel("Tipo:"), gbc);
        cboTipoUsuario = new JComboBox<>(new String[]{"Estudiante", "Profesor", "Administrativo"});
        gbc.gridx = 4; gbc.weightx = 1; form.add(cboTipoUsuario, gbc);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnAgregar    = new JButton("➕ Agregar");
        JButton btnActualizar = new JButton("✏ Actualizar");
        JButton btnInactivar  = new JButton("🗑 Inactivar");
        btns.add(btnAgregar); btns.add(btnActualizar); btns.add(btnInactivar);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 5;
        form.add(btns, gbc);

        String[] cols = {"ID", "Nombre", "Apellido", "Email", "Tipo", "Estado"};
        modeloUsuarios = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaUsuarios = new JTable(modeloUsuarios);
        tablaUsuarios.setRowHeight(22);
        tablaUsuarios.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        tablaUsuarios.getSelectionModel().addListSelectionListener(e -> {
            int fila = tablaUsuarios.getSelectedRow();
            if (fila >= 0) {
                txtUsuNombre.setText((String) modeloUsuarios.getValueAt(fila, 1));
                txtUsuApellido.setText((String) modeloUsuarios.getValueAt(fila, 2));
                txtUsuEmail.setText((String) modeloUsuarios.getValueAt(fila, 3));
                cboTipoUsuario.setSelectedItem(modeloUsuarios.getValueAt(fila, 4));
            }
        });

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaUsuarios), BorderLayout.CENTER);

        btnAgregar.addActionListener(e -> {
            if (txtUsuNombre.getText().isBlank() || txtUsuApellido.getText().isBlank()) {
                JOptionPane.showMessageDialog(this, "Nombre y apellido son obligatorios.");
                return;
            }
            try {
                repoUsuario.agregar(txtUsuNombre.getText().trim(), txtUsuApellido.getText().trim(),
                    txtUsuEmail.getText().trim(), (String) cboTipoUsuario.getSelectedItem());
                JOptionPane.showMessageDialog(this, "✔ Usuario agregado.");
                cargarTablaUsuarios(); cargarCombos();
                txtUsuNombre.setText(""); txtUsuApellido.setText(""); txtUsuEmail.setText("");
            } catch (SQLException ex) {
                mostrarError("Error al agregar usuario", ex);
            }
        });

        btnActualizar.addActionListener(e -> {
            int fila = tablaUsuarios.getSelectedRow();
            if (fila < 0) { JOptionPane.showMessageDialog(this, "Selecciona un usuario."); return; }
            int id = (int) modeloUsuarios.getValueAt(fila, 0);
            try {
                repoUsuario.actualizar(id, txtUsuNombre.getText().trim(), txtUsuApellido.getText().trim(),
                    txtUsuEmail.getText().trim(), (String) cboTipoUsuario.getSelectedItem(),
                    (String) modeloUsuarios.getValueAt(fila, 5));
                JOptionPane.showMessageDialog(this, "✔ Usuario actualizado.");
                cargarTablaUsuarios(); cargarCombos();
            } catch (SQLException ex) {
                mostrarError("Error al actualizar usuario", ex);
            }
        });

        btnInactivar.addActionListener(e -> {
            int fila = tablaUsuarios.getSelectedRow();
            if (fila < 0) { JOptionPane.showMessageDialog(this, "Selecciona un usuario."); return; }
            int id = (int) modeloUsuarios.getValueAt(fila, 0);
            int conf = JOptionPane.showConfirmDialog(this, "¿Inactivar este usuario?", "Confirmar", JOptionPane.YES_NO_OPTION);
            if (conf != JOptionPane.YES_OPTION) return;
            try {
                repoUsuario.eliminar(id);
                JOptionPane.showMessageDialog(this, "✔ Usuario inactivado.");
                cargarTablaUsuarios(); cargarCombos();
            } catch (SQLException ex) {
                mostrarError("Error al inactivar usuario", ex);
            }
        });

        return panel;
    }

    private void cargarTablaUsuarios() {
        modeloUsuarios.setRowCount(0);
        try {
            for (Object[] fila : repoUsuario.listarTodos()) modeloUsuarios.addRow(fila);
        } catch (SQLException ex) {
            mostrarError("Error al cargar usuarios", ex);
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  UTILIDADES
    // ══════════════════════════════════════════════════════════════════════════
    private void cargarCombos() {
        try {
            // Empleados
            List<Object[]> empleados = repoEmpleado.listarParaCombo();
            cboEmpleado.removeAllItems();
            idsEmpleados = new int[empleados.size()];
            for (int i = 0; i < empleados.size(); i++) {
                idsEmpleados[i] = (int) empleados.get(i)[0];
                cboEmpleado.addItem((String) empleados.get(i)[1]);
            }

            // Aulas
            List<Object[]> aulas = repoAula.listarParaCombo();
            cboAula.removeAllItems();
            idsAulas = new int[aulas.size()];
            for (int i = 0; i < aulas.size(); i++) {
                idsAulas[i] = (int) aulas.get(i)[0];
                cboAula.addItem((String) aulas.get(i)[1]);
            }

            // Usuarios
            List<Object[]> usuarios = repoUsuario.listarParaCombo();
            cboUsuario.removeAllItems();
            idsUsuarios = new int[usuarios.size()];
            for (int i = 0; i < usuarios.size(); i++) {
                idsUsuarios[i] = (int) usuarios.get(i)[0];
                cboUsuario.addItem((String) usuarios.get(i)[1]);
            }

        } catch (SQLException ex) {
            mostrarError("Error al cargar los combos", ex);
        }
    }

    private void mostrarError(String mensaje, Exception ex) {
        JOptionPane.showMessageDialog(this,
            mensaje + ":\n" + ex.getMessage(),
            "Error", JOptionPane.ERROR_MESSAGE);
        ex.printStackTrace();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainView().setVisible(true));
    }
}
