package com.taller.vista;

import com.taller.excepciones.OrdenNoEncontradaException;
import com.taller.excepciones.PatenteInvalidaException;
import com.taller.excepciones.PresupuestoInvalidoException;
import com.taller.modelo.Auto;
import com.taller.modelo.Cliente;
import com.taller.modelo.DetalleServicio;
import com.taller.modelo.EstadoOrden;
import com.taller.modelo.Moto;
import com.taller.modelo.OrdenReparacion;
import com.taller.modelo.Vehiculo;
import com.taller.servicio.TallerService;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/** Ventana con 3 pestañas: Clientes, Vehículos y Órdenes de Reparación. */
public class VentanaPrincipal extends JFrame {
    private final TallerService servicio;
    /** Una acción de "recargar datos" por pestaña, en el mismo orden que las pestañas. */
    private final List<Runnable> recargas = new ArrayList<>();

    public VentanaPrincipal(TallerService servicio) {
        super("Sistema de Gestión de Taller Mecánico");
        this.servicio = servicio;

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Clientes", panelClientes());
        pestanas.addTab("Vehículos", panelVehiculos());
        pestanas.addTab("Órdenes de Reparación", panelOrdenes());
        // Al cambiar de pestaña se vuelven a leer los datos desde MySQL
        pestanas.addChangeListener(e -> recargas.get(pestanas.getSelectedIndex()).run());

        add(pestanas);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(950, 600);
        setLocationRelativeTo(null);
        recargas.get(0).run();
    }

    // ===================== Pestaña Clientes =====================
    private JPanel panelClientes() {
        JTextField rut = new JTextField(9), nombre = new JTextField(11), telefono = new JTextField(8),
                correo = new JTextField(11), direccion = new JTextField(11);
        DefaultTableModel modelo = nuevoModelo("RUT", "Nombre", "Teléfono", "Correo", "Dirección", "N° vehículos");
        JTable tabla = new JTable(modelo);
        JButton btnGuardar = new JButton("Guardar"), btnEliminar = new JButton("Eliminar");

        Runnable recargar = () -> {
            try {
                modelo.setRowCount(0);
                for (Cliente c : servicio.listarClientes()) {
                    modelo.addRow(new Object[]{c.getRut(), c.getNombre(), c.getTelefono(), c.getCorreo(),
                            c.getDireccion(), c.getVehiculos().size()});
                }
            } catch (SQLException ex) {
                mostrarError(ex);
            }
        };
        recargas.add(recargar);

        btnGuardar.addActionListener(e -> {
            try {
                servicio.guardarCliente(new Cliente(rut.getText(), nombre.getText(), telefono.getText(),
                        correo.getText(), direccion.getText()));
                for (JTextField campo : List.of(rut, nombre, telefono, correo, direccion)) {
                    campo.setText("");
                }
                recargar.run();
            } catch (SQLException | IllegalArgumentException ex) {
                mostrarError(ex);
            }
        });
        btnEliminar.addActionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila < 0) {
                avisar("Selecciona un cliente de la tabla.");
                return;
            }
            try {
                servicio.eliminarCliente((String) modelo.getValueAt(fila, 0));
                recargar.run();
            } catch (SQLException ex) {
                mostrarError(ex);
            }
        });

        return armar(fila(new JLabel("RUT:"), rut, new JLabel("Nombre:"), nombre, new JLabel("Teléfono:"), telefono,
                new JLabel("Correo:"), correo, new JLabel("Dirección:"), direccion, btnGuardar, btnEliminar), tabla);
    }

    // ===================== Pestaña Vehículos =====================
    private JPanel panelVehiculos() {
        JComboBox<String> tipo = new JComboBox<>(new String[]{"Auto", "Moto"});
        JComboBox<Cliente> dueno = new JComboBox<>();
        JTextField patente = new JTextField(7), marca = new JTextField(8), modelo = new JTextField(8),
                anio = new JTextField(5), extra = new JTextField(5);
        JLabel lblExtra = new JLabel("Puertas:");
        DefaultTableModel tablaModelo = nuevoModelo("Patente", "Tipo", "Marca", "Modelo", "Año", "RUT dueño");
        JTable tabla = new JTable(tablaModelo);
        JButton btnGuardar = new JButton("Guardar"), btnEliminar = new JButton("Eliminar");

        tipo.addActionListener(e -> lblExtra.setText("Auto".equals(tipo.getSelectedItem()) ? "Puertas:" : "Cilindrada (cc):"));

        Runnable recargar = () -> {
            try {
                dueno.setModel(new DefaultComboBoxModel<>(servicio.listarClientes().toArray(new Cliente[0])));
                tablaModelo.setRowCount(0);
                for (Vehiculo v : servicio.listarVehiculos()) {
                    tablaModelo.addRow(new Object[]{v.getPatente(), v.getTipo(), v.getMarca(), v.getModelo(),
                            v.getAnio(), v.getRutDueno() == null ? "(sin dueño)" : v.getRutDueno()});
                }
            } catch (SQLException ex) {
                mostrarError(ex);
            }
        };
        recargas.add(recargar);

        btnGuardar.addActionListener(e -> {
            Cliente cliente = (Cliente) dueno.getSelectedItem();
            if (cliente == null) {
                avisar("Primero registra un cliente en la pestaña Clientes.");
                return;
            }
            try {
                int anioNum = Integer.parseInt(anio.getText().trim());
                int extraNum = Integer.parseInt(extra.getText().trim());
                Vehiculo v = "Auto".equals(tipo.getSelectedItem())
                        ? new Auto(patente.getText(), marca.getText(), modelo.getText(), anioNum, extraNum)
                        : new Moto(patente.getText(), marca.getText(), modelo.getText(), anioNum, extraNum);
                cliente.agregarVehiculo(v);
                servicio.guardarVehiculo(v);
                for (JTextField campo : List.of(patente, marca, modelo, anio, extra)) {
                    campo.setText("");
                }
                recargar.run();
            } catch (PatenteInvalidaException | SQLException | IllegalArgumentException ex) {
                mostrarError(ex); // NumberFormatException también es IllegalArgumentException
            }
        });
        btnEliminar.addActionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila < 0) {
                avisar("Selecciona un vehículo de la tabla.");
                return;
            }
            try {
                servicio.eliminarVehiculo((String) tablaModelo.getValueAt(fila, 0));
                recargar.run();
            } catch (SQLException ex) {
                mostrarError(ex);
            }
        });

        return armar(fila(new JLabel("Tipo:"), tipo, new JLabel("Dueño:"), dueno, new JLabel("Patente:"), patente,
                new JLabel("Marca:"), marca, new JLabel("Modelo:"), modelo, new JLabel("Año:"), anio, lblExtra, extra,
                btnGuardar, btnEliminar), tabla);
    }

    // ===================== Pestaña Órdenes =====================
    private JPanel panelOrdenes() {
        JComboBox<Vehiculo> vehiculo = new JComboBox<>();
        JTextField buscar = new JTextField(4), trabajo = new JTextField(14), precio = new JTextField(7);
        JLabel lblCaja = new JLabel(" "), lblDetalle = new JLabel("Selecciona una orden para ver su detalle.");
        DefaultTableModel modelo = nuevoModelo("N°", "Patente", "Estado", "Trabajos", "Total con IVA");
        JTable tabla = new JTable(modelo);
        List<OrdenReparacion> ordenes = new ArrayList<>();
        JButton btnCrear = new JButton("Crear orden"), btnBuscar = new JButton("Buscar N°"),
                btnAgregar = new JButton("Agregar trabajo"), btnProceso = new JButton("En proceso"),
                btnFinalizar = new JButton("Finalizar"), btnEliminar = new JButton("Eliminar orden");

        tabla.getSelectionModel().addListSelectionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila < 0 || fila >= ordenes.size()) {
                lblDetalle.setText("Selecciona una orden para ver su detalle.");
                return;
            }
            OrdenReparacion o = ordenes.get(fila);
            String trabajos = o.getDetalles().stream().map(DetalleServicio::getDescripcion)
                    .collect(Collectors.joining(", "));
            lblDetalle.setText(servicio.resumenOrden(o) + (trabajos.isEmpty() ? "" : "  |  " + trabajos));
        });

        Runnable recargar = () -> {
            try {
                int seleccion = tabla.getSelectedRow();
                vehiculo.setModel(new DefaultComboBoxModel<>(servicio.listarVehiculos().toArray(new Vehiculo[0])));
                ordenes.clear();
                ordenes.addAll(servicio.listarOrdenes());
                modelo.setRowCount(0);
                for (OrdenReparacion o : ordenes) {
                    modelo.addRow(new Object[]{o.getId(), o.getVehiculo().getPatente(), o.getEstado(),
                            o.getDetalles().size(), String.format("$%,.0f", o.calcularTotal())});
                }
                if (seleccion >= 0 && seleccion < ordenes.size()) {
                    tabla.setRowSelectionInterval(seleccion, seleccion);
                }
                lblCaja.setText(String.format("Ingresos (órdenes finalizadas): $%,.0f   |   Órdenes activas: %d",
                        servicio.calcularIngresos(ordenes), servicio.filtrarOrdenesActivas(ordenes).size()));
            } catch (SQLException ex) {
                mostrarError(ex);
            }
        };
        recargas.add(recargar);

        btnCrear.addActionListener(e -> {
            Vehiculo v = (Vehiculo) vehiculo.getSelectedItem();
            if (v == null) {
                avisar("Primero registra un vehículo en la pestaña Vehículos.");
                return;
            }
            try {
                servicio.crearOrden(v);
                recargar.run();
            } catch (SQLException ex) {
                mostrarError(ex);
            }
        });
        btnBuscar.addActionListener(e -> {
            try {
                OrdenReparacion o = servicio.buscarOrden(ordenes, Integer.parseInt(buscar.getText().trim()));
                int fila = ordenes.indexOf(o);
                tabla.setRowSelectionInterval(fila, fila);
            } catch (OrdenNoEncontradaException | NumberFormatException ex) {
                mostrarError(ex);
            }
        });
        btnAgregar.addActionListener(e -> {
            OrdenReparacion o = seleccionada(tabla, ordenes);
            if (o == null) {
                return;
            }
            try {
                o.agregarDetalle(new DetalleServicio(trabajo.getText(), Double.parseDouble(precio.getText().trim())));
                servicio.actualizarOrden(o);
                trabajo.setText("");
                precio.setText("");
                recargar.run();
            } catch (PresupuestoInvalidoException | SQLException | IllegalArgumentException | IllegalStateException ex) {
                mostrarError(ex);
            }
        });
        btnProceso.addActionListener(e -> cambiarEstado(tabla, ordenes, EstadoOrden.EN_PROCESO, recargar));
        btnFinalizar.addActionListener(e -> cambiarEstado(tabla, ordenes, EstadoOrden.FINALIZADO, recargar));
        btnEliminar.addActionListener(e -> {
            OrdenReparacion o = seleccionada(tabla, ordenes);
            if (o == null) {
                return;
            }
            try {
                servicio.eliminarOrden(o.getId());
                recargar.run();
            } catch (SQLException ex) {
                mostrarError(ex);
            }
        });

        JPanel arriba = new JPanel(new BorderLayout());
        arriba.add(fila(new JLabel("Vehículo:"), vehiculo, btnCrear, new JLabel("   N° orden:"), buscar, btnBuscar),
                BorderLayout.NORTH);
        arriba.add(fila(new JLabel("Trabajo/repuesto:"), trabajo, new JLabel("Precio:"), precio, btnAgregar,
                btnProceso, btnFinalizar, btnEliminar), BorderLayout.CENTER);
        JPanel abajo = new JPanel(new BorderLayout());
        abajo.add(lblDetalle, BorderLayout.NORTH);
        abajo.add(lblCaja, BorderLayout.SOUTH);
        JPanel panel = armar(arriba, tabla);
        panel.add(abajo, BorderLayout.SOUTH);
        return panel;
    }

    private void cambiarEstado(JTable tabla, List<OrdenReparacion> ordenes, EstadoOrden nuevo, Runnable recargar) {
        OrdenReparacion o = seleccionada(tabla, ordenes);
        if (o == null) {
            return;
        }
        try {
            o.cambiarEstado(nuevo);
            servicio.actualizarOrden(o);
            recargar.run();
        } catch (PresupuestoInvalidoException | SQLException ex) {
            mostrarError(ex);
        }
    }

    private OrdenReparacion seleccionada(JTable tabla, List<OrdenReparacion> ordenes) {
        int fila = tabla.getSelectedRow();
        if (fila < 0 || fila >= ordenes.size()) {
            avisar("Selecciona una orden de la tabla.");
            return null;
        }
        return ordenes.get(fila);
    }

    // ===================== Utilidades =====================
    private static DefaultTableModel nuevoModelo(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    private static JPanel fila(Component... componentes) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        for (Component c : componentes) {
            p.add(c);
        }
        return p;
    }

    private static JPanel armar(Component formulario, JTable tabla) {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.add(formulario, BorderLayout.NORTH);
        p.add(new JScrollPane(tabla), BorderLayout.CENTER);
        return p;
    }

    private void avisar(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Aviso", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Muestra el mensaje de nuestras excepciones personalizadas (y de los demás errores) en una ventana. */
    private void mostrarError(Exception e) {
        String titulo = "Datos inválidos";
        String mensaje = e.getMessage();
        if (e instanceof PatenteInvalidaException) {
            titulo = "Patente inválida";
        } else if (e instanceof OrdenNoEncontradaException) {
            titulo = "Orden no encontrada";
        } else if (e instanceof PresupuestoInvalidoException) {
            titulo = "Presupuesto inválido";
        } else if (e instanceof SQLException) {
            titulo = "Error de base de datos";
        } else if (e instanceof NumberFormatException) {
            mensaje = "Escribe un número válido en los campos numéricos.";
        }
        JOptionPane.showMessageDialog(this, mensaje, titulo, JOptionPane.ERROR_MESSAGE);
    }
}
