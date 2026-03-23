package com.parqueadero;

import com.parqueadero.dao.*;
import com.parqueadero.model.*;
import com.parqueadero.util.DatabaseConnection;  // ← Esta línea DEBE estar
import java.sql.SQLException;
import java.util.Date;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;


/**
 * Clase principal para ejecutar la aplicación en modo consola
 * y también como punto de entrada para el servidor web
 */
public class Main {

    private static Scanner scanner = new Scanner(System.in);
    private static UsuarioDAO usuarioDAO = new UsuarioDAO();
    private static VehiculoDAO vehiculoDAO = new VehiculoDAO();
    private static CeldaDAO celdaDAO = new CeldaDAO();
    private static RegistroDAO registroDAO = new RegistroDAO();

    public static void main(String[] args) {
        System.out.println("=========================================");
        System.out.println("   PARQUEADERO AUTOS COLOMBIA");
        System.out.println("=========================================");
        System.out.println("Sistema de Gestión de Parqueadero");
        System.out.println("Versión 1.0");
        System.out.println("=========================================\n");

        // Verificar conexión a la base de datos
        try {
            DatabaseConnection.getConnection();
            System.out.println("✓ Conexión a la base de datos establecida\n");
        } catch (SQLException e) {
            System.err.println("✗ Error de conexión a la base de datos: " + e.getMessage());
            System.err.println("Por favor verifique que MySQL esté ejecutándose y las credenciales sean correctas");
            System.exit(1);
        }

        // Mostrar menú principal
        mostrarMenuPrincipal();
    }

    private static void mostrarMenuPrincipal() {
        while (true) {
            System.out.println("\n=== MENÚ PRINCIPAL ===");
            System.out.println("1. Gestión de Entradas/Salidas");
            System.out.println("2. Gestión de Usuarios");
            System.out.println("3. Gestión de Vehículos");
            System.out.println("4. Gestión de Celdas");
            System.out.println("5. Reportes");
            System.out.println("6. Salir");
            System.out.print("Seleccione una opción: ");

            int opcion = leerEntero();

            switch (opcion) {
                case 1:
                    menuEntradasSalidas();
                    break;
                case 2:
                    menuUsuarios();
                    break;
                case 3:
                    menuVehiculos();
                    break;
                case 4:
                    menuCeldas();
                    break;
                case 5:
                    menuReportes();
                    break;
                case 6:
                    System.out.println("¡Hasta luego!");
                    System.exit(0);
                    break;
                default:
                    System.out.println("Opción inválida");
            }
        }
    }

    private static void menuEntradasSalidas() {
        while (true) {
            System.out.println("\n=== GESTIÓN DE ENTRADAS/SALIDAS ===");
            System.out.println("1. Registrar entrada de vehículo");
            System.out.println("2. Registrar salida de vehículo");
            System.out.println("3. Ver vehículos activos");
            System.out.println("4. Volver al menú principal");
            System.out.print("Seleccione una opción: ");

            int opcion = leerEntero();

            switch (opcion) {
                case 1:
                    registrarEntrada();
                    break;
                case 2:
                    registrarSalida();
                    break;
                case 3:
                    verVehiculosActivos();
                    break;
                case 4:
                    return;
                default:
                    System.out.println("Opción inválida");
            }
        }
    }

    private static void registrarEntrada() {
        try {
            System.out.println("\n--- REGISTRO DE ENTRADA ---");
            System.out.print("Ingrese la placa del vehículo: ");
            String placa = scanner.nextLine().toUpperCase();

            Vehiculo vehiculo = vehiculoDAO.buscarPorPlaca(placa);
            if (vehiculo == null) {
                System.out.println("✗ Vehículo no registrado. Por favor registre el vehículo primero.");
                System.out.print("¿Desea registrar el vehículo ahora? (s/n): ");
                String respuesta = scanner.nextLine();
                if (respuesta.equalsIgnoreCase("s")) {
                    registrarVehiculo(placa);
                    vehiculo = vehiculoDAO.buscarPorPlaca(placa);
                } else {
                    return;
                }
            }

            // Verificar si ya está dentro
            Registro activo = registroDAO.buscarActivoPorVehiculo(vehiculo.getId());
            if (activo != null) {
                System.out.println("✗ El vehículo ya se encuentra en el parqueadero");
                return;
            }

            // Mostrar celdas disponibles
            List<Celda> celdasDisponibles = celdaDAO.listarDisponibles();
            if (celdasDisponibles.isEmpty()) {
                System.out.println("✗ No hay celdas disponibles en este momento");
                return;
            }

            System.out.println("\nCeldas disponibles:");
            System.out.println("ID\tCódigo\tTipo\tUbicación");
            for (Celda celda : celdasDisponibles) {
                System.out.println(celda.getId() + "\t" + celda.getCodigo() + "\t" +
                        celda.getTipo() + "\t" + celda.getUbicacion());
            }

            System.out.print("\nSeleccione el ID de la celda: ");
            int celdaId = leerEntero();

            Celda celda = celdaDAO.buscarPorId(celdaId);
            if (celda == null || !"disponible".equals(celda.getEstado())) {
                System.out.println("✗ Celda no válida o no disponible");
                return;
            }

            // Registrar entrada
            Registro registro = new Registro();
            registro.setVehiculoId(vehiculo.getId());
            registro.setCeldaId(celdaId);
            registro.setFechaEntrada(new Date());
            registro.setEstado("activo");

            registroDAO.registrarEntrada(registro);
            celdaDAO.actualizarEstado(celdaId, "ocupado");

            System.out.println("✓ Entrada registrada exitosamente");
            System.out.println("Hora de entrada: " + registro.getFechaEntrada());
            System.out.println("Celda asignada: " + celda.getCodigo());

        } catch (SQLException e) {
            System.err.println("Error al registrar entrada: " + e.getMessage());
        }
    }

    private static void registrarSalida() {
        try {
            System.out.println("\n--- REGISTRO DE SALIDA ---");
            System.out.print("Ingrese la placa del vehículo: ");
            String placa = scanner.nextLine().toUpperCase();

            Vehiculo vehiculo = vehiculoDAO.buscarPorPlaca(placa);
            if (vehiculo == null) {
                System.out.println("✗ Vehículo no encontrado");
                return;
            }

            Registro activo = registroDAO.buscarActivoPorVehiculo(vehiculo.getId());
            if (activo == null) {
                System.out.println("✗ No hay registro activo para este vehículo");
                return;
            }

            Celda celda = celdaDAO.buscarPorId(activo.getCeldaId());

            // Calcular horas y valor
            Date ahora = new Date();
            long diffMillis = ahora.getTime() - activo.getFechaEntrada().getTime();
            long horas = TimeUnit.MILLISECONDS.toHours(diffMillis);
            if (diffMillis % TimeUnit.HOURS.toMillis(1) > 0) {
                horas++;
            }

            double valorHora = "carro".equalsIgnoreCase(vehiculo.getTipo()) ? 3000 : 1500;
            double total = horas * valorHora;

            System.out.println("\n--- DETALLES DE LA SALIDA ---");
            System.out.println("Placa: " + vehiculo.getPlaca());
            System.out.println("Tipo: " + vehiculo.getTipo());
            System.out.println("Propietario: " + obtenerNombreUsuario(vehiculo.getUsuarioId()));
            System.out.println("Celda: " + celda.getCodigo() + " - " + celda.getUbicacion());
            System.out.println("Hora de entrada: " + activo.getFechaEntrada());
            System.out.println("Hora de salida: " + ahora);
            System.out.println("Horas estacionado: " + horas);
            System.out.println("Valor a pagar: $" + total);

            System.out.print("\nIngrese el valor recibido: $");
            double valorPagado = leerDouble();

            if (valorPagado < total) {
                System.out.println("✗ Valor insuficiente. Se requiere $" + total);
                return;
            }

            double cambio = valorPagado - total;
            if (cambio > 0) {
                System.out.println("Cambio: $" + cambio);
            }

            registroDAO.registrarSalida(activo.getId(), total);
            celdaDAO.actualizarEstado(activo.getCeldaId(), "disponible");

            System.out.println("\n✓ Salida registrada exitosamente");
            System.out.println("¡Gracias por usar el parqueadero Autos Colombia!");

        } catch (SQLException e) {
            System.err.println("Error al registrar salida: " + e.getMessage());
        }
    }

    private static void verVehiculosActivos() {
        try {
            List<Registro> activos = registroDAO.listarActivos();
            if (activos.isEmpty()) {
                System.out.println("\nNo hay vehículos activos en el parqueadero");
                return;
            }

            System.out.println("\n=== VEHÍCULOS ACTIVOS ===");
            System.out.println("Placa\tTipo\tPropietario\tCelda\tHora Entrada");
            System.out.println("------------------------------------------------");

            for (Registro registro : activos) {
                Vehiculo vehiculo = vehiculoDAO.buscarPorId(registro.getVehiculoId());
                Celda celda = celdaDAO.buscarPorId(registro.getCeldaId());
                String nombreUsuario = obtenerNombreUsuario(vehiculo.getUsuarioId());

                System.out.println(vehiculo.getPlaca() + "\t" +
                        vehiculo.getTipo() + "\t" +
                        nombreUsuario + "\t" +
                        celda.getCodigo() + "\t" +
                        registro.getFechaEntrada());
            }
            System.out.println("Total: " + activos.size() + " vehículos");

        } catch (SQLException e) {
            System.err.println("Error al consultar vehículos activos: " + e.getMessage());
        }
    }

    private static void menuUsuarios() {
        while (true) {
            System.out.println("\n=== GESTIÓN DE USUARIOS ===");
            System.out.println("1. Listar usuarios");
            System.out.println("2. Buscar usuario por documento");
            System.out.println("3. Registrar nuevo usuario");
            System.out.println("4. Actualizar usuario");
            System.out.println("5. Eliminar usuario");
            System.out.println("6. Volver al menú principal");
            System.out.print("Seleccione una opción: ");

            int opcion = leerEntero();

            switch (opcion) {
                case 1:
                    listarUsuarios();
                    break;
                case 2:
                    buscarUsuario();
                    break;
                case 3:
                    registrarUsuario();
                    break;
                case 4:
                    actualizarUsuario();
                    break;
                case 5:
                    eliminarUsuario();
                    break;
                case 6:
                    return;
                default:
                    System.out.println("Opción inválida");
            }
        }
    }

    private static void listarUsuarios() {
        try {
            List<Usuario> usuarios = usuarioDAO.listarTodos();
            if (usuarios.isEmpty()) {
                System.out.println("\nNo hay usuarios registrados");
                return;
            }

            System.out.println("\n=== LISTA DE USUARIOS ===");
            System.out.println("ID\tNombre\t\tDocumento\tTeléfono\tEmail");
            System.out.println("--------------------------------------------------------");
            for (Usuario u : usuarios) {
                System.out.printf("%d\t%-15s\t%s\t%s\t%s%n",
                        u.getId(), u.getNombre(), u.getDocumento(), u.getTelefono(), u.getEmail());
            }
        } catch (SQLException e) {
            System.err.println("Error al listar usuarios: " + e.getMessage());
        }
    }

    private static void buscarUsuario() {
        try {
            System.out.print("\nIngrese el número de documento: ");
            String documento = scanner.nextLine();

            Usuario usuario = usuarioDAO.buscarPorDocumento(documento);
            if (usuario == null) {
                System.out.println("Usuario no encontrado");
                return;
            }

            System.out.println("\n--- DATOS DEL USUARIO ---");
            System.out.println("ID: " + usuario.getId());
            System.out.println("Nombre: " + usuario.getNombre());
            System.out.println("Documento: " + usuario.getDocumento());
            System.out.println("Teléfono: " + usuario.getTelefono());
            System.out.println("Email: " + usuario.getEmail());

            // Mostrar vehículos asociados
            List<Vehiculo> vehiculos = vehiculoDAO.listarPorUsuario(usuario.getId());
            if (!vehiculos.isEmpty()) {
                System.out.println("\nVehículos registrados:");
                for (Vehiculo v : vehiculos) {
                    System.out.println("  - " + v.getPlaca() + " (" + v.getTipo() + ") " + v.getMarca() + " " + v.getModelo());
                }
            }

        } catch (SQLException e) {
            System.err.println("Error al buscar usuario: " + e.getMessage());
        }
    }

    private static void registrarUsuario() {
        try {
            System.out.println("\n--- REGISTRO DE USUARIO ---");
            System.out.print("Nombre: ");
            String nombre = scanner.nextLine();
            System.out.print("Documento: ");
            String documento = scanner.nextLine();
            System.out.print("Teléfono: ");
            String telefono = scanner.nextLine();
            System.out.print("Email: ");
            String email = scanner.nextLine();

            Usuario usuario = new Usuario();
            usuario.setNombre(nombre);
            usuario.setDocumento(documento);
            usuario.setTelefono(telefono);
            usuario.setEmail(email);

            usuarioDAO.insertar(usuario);
            System.out.println("✓ Usuario registrado exitosamente con ID: " + usuario.getId());

        } catch (SQLException e) {
            if (e.getMessage().contains("Duplicate entry")) {
                System.err.println("Error: Ya existe un usuario con ese documento");
            } else {
                System.err.println("Error al registrar usuario: " + e.getMessage());
            }
        }
    }

    private static void actualizarUsuario() {
        try {
            System.out.print("\nIngrese el ID del usuario a actualizar: ");
            int id = leerEntero();

            Usuario usuario = usuarioDAO.buscarPorId(id);
            if (usuario == null) {
                System.out.println("Usuario no encontrado");
                return;
            }

            System.out.println("\n--- DATOS ACTUALES ---");
            System.out.println("Nombre: " + usuario.getNombre());
            System.out.println("Documento: " + usuario.getDocumento());
            System.out.println("Teléfono: " + usuario.getTelefono());
            System.out.println("Email: " + usuario.getEmail());

            System.out.println("\n--- INGRESE NUEVOS DATOS (deje en blanco para mantener) ---");
            System.out.print("Nuevo nombre [" + usuario.getNombre() + "]: ");
            String nombre = scanner.nextLine();
            if (!nombre.isEmpty()) usuario.setNombre(nombre);

            System.out.print("Nuevo documento [" + usuario.getDocumento() + "]: ");
            String documento = scanner.nextLine();
            if (!documento.isEmpty()) usuario.setDocumento(documento);

            System.out.print("Nuevo teléfono [" + usuario.getTelefono() + "]: ");
            String telefono = scanner.nextLine();
            if (!telefono.isEmpty()) usuario.setTelefono(telefono);

            System.out.print("Nuevo email [" + usuario.getEmail() + "]: ");
            String email = scanner.nextLine();
            if (!email.isEmpty()) usuario.setEmail(email);

            usuarioDAO.actualizar(usuario);
            System.out.println("✓ Usuario actualizado exitosamente");

        } catch (SQLException e) {
            System.err.println("Error al actualizar usuario: " + e.getMessage());
        }
    }

    private static void eliminarUsuario() {
        try {
            System.out.print("\nIngrese el ID del usuario a eliminar: ");
            int id = leerEntero();

            Usuario usuario = usuarioDAO.buscarPorId(id);
            if (usuario == null) {
                System.out.println("Usuario no encontrado");
                return;
            }

            System.out.println("\n--- DATOS DEL USUARIO A ELIMINAR ---");
            System.out.println("Nombre: " + usuario.getNombre());
            System.out.println("Documento: " + usuario.getDocumento());

            List<Vehiculo> vehiculos = vehiculoDAO.listarPorUsuario(id);
            if (!vehiculos.isEmpty()) {
                System.out.println("\nATENCIÓN: Este usuario tiene " + vehiculos.size() + " vehículo(s) asociado(s)");
                System.out.println("Al eliminar el usuario, también se eliminarán sus vehículos y registros");
            }

            System.out.print("\n¿Está seguro de eliminar este usuario? (s/n): ");
            String confirmacion = scanner.nextLine();

            if (confirmacion.equalsIgnoreCase("s")) {
                usuarioDAO.eliminar(id);
                System.out.println("✓ Usuario eliminado exitosamente");
            } else {
                System.out.println("Operación cancelada");
            }

        } catch (SQLException e) {
            System.err.println("Error al eliminar usuario: " + e.getMessage());
        }
    }

    private static void menuVehiculos() {
        while (true) {
            System.out.println("\n=== GESTIÓN DE VEHÍCULOS ===");
            System.out.println("1. Listar vehículos");
            System.out.println("2. Buscar vehículo por placa");
            System.out.println("3. Registrar nuevo vehículo");
            System.out.println("4. Actualizar vehículo");
            System.out.println("5. Eliminar vehículo");
            System.out.println("6. Volver al menú principal");
            System.out.print("Seleccione una opción: ");

            int opcion = leerEntero();

            switch (opcion) {
                case 1:
                    listarVehiculos();
                    break;
                case 2:
                    buscarVehiculo();
                    break;
                case 3:
                    registrarVehiculo();
                    break;
                case 4:
                    actualizarVehiculo();
                    break;
                case 5:
                    eliminarVehiculo();
                    break;
                case 6:
                    return;
                default:
                    System.out.println("Opción inválida");
            }
        }
    }

    private static void listarVehiculos() {
        try {
            List<Vehiculo> vehiculos = vehiculoDAO.listarTodos();
            if (vehiculos.isEmpty()) {
                System.out.println("\nNo hay vehículos registrados");
                return;
            }

            System.out.println("\n=== LISTA DE VEHÍCULOS ===");
            System.out.println("ID\tPlaca\tTipo\tMarca\tModelo\tPropietario");
            System.out.println("------------------------------------------------");
            for (Vehiculo v : vehiculos) {
                String nombreUsuario = obtenerNombreUsuario(v.getUsuarioId());
                System.out.printf("%d\t%s\t%s\t%s\t%s\t%s%n",
                        v.getId(), v.getPlaca(), v.getTipo(), v.getMarca(), v.getModelo(), nombreUsuario);
            }
        } catch (SQLException e) {
            System.err.println("Error al listar vehículos: " + e.getMessage());
        }
    }

    private static void buscarVehiculo() {
        try {
            System.out.print("\nIngrese la placa del vehículo: ");
            String placa = scanner.nextLine().toUpperCase();

            Vehiculo vehiculo = vehiculoDAO.buscarPorPlaca(placa);
            if (vehiculo == null) {
                System.out.println("Vehículo no encontrado");
                return;
            }

            System.out.println("\n--- DATOS DEL VEHÍCULO ---");
            System.out.println("ID: " + vehiculo.getId());
            System.out.println("Placa: " + vehiculo.getPlaca());
            System.out.println("Tipo: " + vehiculo.getTipo());
            System.out.println("Marca: " + vehiculo.getMarca());
            System.out.println("Modelo: " + vehiculo.getModelo());
            System.out.println("Propietario: " + obtenerNombreUsuario(vehiculo.getUsuarioId()));

        } catch (SQLException e) {
            System.err.println("Error al buscar vehículo: " + e.getMessage());
        }
    }

    private static void registrarVehiculo() {
        registrarVehiculo(null);
    }

    private static void registrarVehiculo(String placaPredefinida) {
        try {
            System.out.println("\n--- REGISTRO DE VEHÍCULO ---");

            String placa;
            if (placaPredefinida != null) {
                placa = placaPredefinida;
                System.out.println("Placa: " + placa);
            } else {
                System.out.print("Placa: ");
                placa = scanner.nextLine().toUpperCase();
            }

            System.out.print("Tipo (carro/moto): ");
            String tipo = scanner.nextLine().toLowerCase();
            if (!tipo.equals("carro") && !tipo.equals("moto")) {
                System.out.println("Tipo inválido. Debe ser 'carro' o 'moto'");
                return;
            }

            System.out.print("Marca: ");
            String marca = scanner.nextLine();

            System.out.print("Modelo: ");
            String modelo = scanner.nextLine();

            // Mostrar usuarios para seleccionar propietario
            List<Usuario> usuarios = usuarioDAO.listarTodos();
            if (usuarios.isEmpty()) {
                System.out.println("Primero debe registrar un usuario propietario");
                return;
            }

            System.out.println("\nSeleccione el propietario:");
            for (Usuario u : usuarios) {
                System.out.println(u.getId() + " - " + u.getNombre() + " (" + u.getDocumento() + ")");
            }
            System.out.print("ID del propietario: ");
            int usuarioId = leerEntero();

            Usuario propietario = usuarioDAO.buscarPorId(usuarioId);
            if (propietario == null) {
                System.out.println("Propietario no encontrado");
                return;
            }

            Vehiculo vehiculo = new Vehiculo();
            vehiculo.setPlaca(placa);
            vehiculo.setTipo(tipo);
            vehiculo.setMarca(marca);
            vehiculo.setModelo(modelo);
            vehiculo.setUsuarioId(usuarioId);

            vehiculoDAO.insertar(vehiculo);
            System.out.println("✓ Vehículo registrado exitosamente con ID: " + vehiculo.getId());

        } catch (SQLException e) {
            if (e.getMessage().contains("Duplicate entry")) {
                System.err.println("Error: Ya existe un vehículo con esa placa");
            } else {
                System.err.println("Error al registrar vehículo: " + e.getMessage());
            }
        }
    }

    private static void actualizarVehiculo() {
        try {
            System.out.print("\nIngrese el ID del vehículo a actualizar: ");
            int id = leerEntero();

            Vehiculo vehiculo = vehiculoDAO.buscarPorId(id);
            if (vehiculo == null) {
                System.out.println("Vehículo no encontrado");
                return;
            }

            System.out.println("\n--- DATOS ACTUALES ---");
            System.out.println("Placa: " + vehiculo.getPlaca());
            System.out.println("Tipo: " + vehiculo.getTipo());
            System.out.println("Marca: " + vehiculo.getMarca());
            System.out.println("Modelo: " + vehiculo.getModelo());
            System.out.println("Propietario ID: " + vehiculo.getUsuarioId());

            System.out.println("\n--- INGRESE NUEVOS DATOS (deje en blanco para mantener) ---");
            System.out.print("Nueva placa [" + vehiculo.getPlaca() + "]: ");
            String placa = scanner.nextLine();
            if (!placa.isEmpty()) vehiculo.setPlaca(placa.toUpperCase());

            System.out.print("Nuevo tipo [" + vehiculo.getTipo() + "]: ");
            String tipo = scanner.nextLine();
            if (!tipo.isEmpty()) vehiculo.setTipo(tipo.toLowerCase());

            System.out.print("Nueva marca [" + vehiculo.getMarca() + "]: ");
            String marca = scanner.nextLine();
            if (!marca.isEmpty()) vehiculo.setMarca(marca);

            System.out.print("Nuevo modelo [" + vehiculo.getModelo() + "]: ");
            String modelo = scanner.nextLine();
            if (!modelo.isEmpty()) vehiculo.setModelo(modelo);

            System.out.print("Nuevo ID propietario [" + vehiculo.getUsuarioId() + "]: ");
            String propId = scanner.nextLine();
            if (!propId.isEmpty()) {
                int usuarioId = Integer.parseInt(propId);
                Usuario propietario = usuarioDAO.buscarPorId(usuarioId);
                if (propietario != null) {
                    vehiculo.setUsuarioId(usuarioId);
                } else {
                    System.out.println("Propietario no encontrado, manteniendo el actual");
                }
            }

            vehiculoDAO.actualizar(vehiculo);
            System.out.println("✓ Vehículo actualizado exitosamente");

        } catch (SQLException e) {
            System.err.println("Error al actualizar vehículo: " + e.getMessage());
        }
    }

    private static void eliminarVehiculo() {
        try {
            System.out.print("\nIngrese la placa del vehículo a eliminar: ");
            String placa = scanner.nextLine().toUpperCase();

            Vehiculo vehiculo = vehiculoDAO.buscarPorPlaca(placa);
            if (vehiculo == null) {
                System.out.println("Vehículo no encontrado");
                return;
            }

            Registro activo = registroDAO.buscarActivoPorVehiculo(vehiculo.getId());
            if (activo != null) {
                System.out.println("No se puede eliminar el vehículo porque está actualmente en el parqueadero");
                System.out.println("Primero registre su salida");
                return;
            }

            System.out.println("\n--- DATOS DEL VEHÍCULO A ELIMINAR ---");
            System.out.println("Placa: " + vehiculo.getPlaca());
            System.out.println("Tipo: " + vehiculo.getTipo());
            System.out.println("Propietario: " + obtenerNombreUsuario(vehiculo.getUsuarioId()));

            System.out.print("\n¿Está seguro de eliminar este vehículo? (s/n): ");
            String confirmacion = scanner.nextLine();

            if (confirmacion.equalsIgnoreCase("s")) {
                vehiculoDAO.eliminar(vehiculo.getId());
                System.out.println("✓ Vehículo eliminado exitosamente");
            } else {
                System.out.println("Operación cancelada");
            }

        } catch (SQLException e) {
            System.err.println("Error al eliminar vehículo: " + e.getMessage());
        }
    }

    private static void menuCeldas() {
        while (true) {
            System.out.println("\n=== GESTIÓN DE CELDAS ===");
            System.out.println("1. Listar celdas");
            System.out.println("2. Registrar nueva celda");
            System.out.println("3. Actualizar celda");
            System.out.println("4. Eliminar celda");
            System.out.println("5. Volver al menú principal");
            System.out.print("Seleccione una opción: ");

            int opcion = leerEntero();

            switch (opcion) {
                case 1:
                    listarCeldas();
                    break;
                case 2:
                    registrarCelda();
                    break;
                case 3:
                    actualizarCelda();
                    break;
                case 4:
                    eliminarCelda();
                    break;
                case 5:
                    return;
                default:
                    System.out.println("Opción inválida");
            }
        }
    }

    private static void listarCeldas() {
        try {
            List<Celda> celdas = celdaDAO.listarTodos();
            if (celdas.isEmpty()) {
                System.out.println("\nNo hay celdas registradas");
                return;
            }

            System.out.println("\n=== LISTA DE CELDAS ===");
            System.out.println("ID\tCódigo\tTipo\tEstado\t\tUbicación");
            System.out.println("------------------------------------------------");
            for (Celda c : celdas) {
                String estadoDisplay = c.getEstado().equals("disponible") ? "Disponible" : "Ocupado";
                System.out.printf("%d\t%s\t%s\t%-12s%s%n",
                        c.getId(), c.getCodigo(), c.getTipo(), estadoDisplay, c.getUbicacion());
            }

            // Estadísticas
            long disponibles = celdas.stream().filter(c -> "disponible".equals(c.getEstado())).count();
            long ocupadas = celdas.stream().filter(c -> "ocupado".equals(c.getEstado())).count();
            System.out.println("\n--- ESTADÍSTICAS ---");
            System.out.println("Total celdas: " + celdas.size());
            System.out.println("Disponibles: " + disponibles);
            System.out.println("Ocupadas: " + ocupadas);

        } catch (SQLException e) {
            System.err.println("Error al listar celdas: " + e.getMessage());
        }
    }

    private static void registrarCelda() {
        try {
            System.out.println("\n--- REGISTRO DE CELDA ---");
            System.out.print("Código (ej: C01, M01): ");
            String codigo = scanner.nextLine().toUpperCase();
            System.out.print("Tipo (carro/moto): ");
            String tipo = scanner.nextLine().toLowerCase();
            if (!tipo.equals("carro") && !tipo.equals("moto")) {
                System.out.println("Tipo inválido. Debe ser 'carro' o 'moto'");
                return;
            }
            System.out.print("Ubicación: ");
            String ubicacion = scanner.nextLine();

            Celda celda = new Celda();
            celda.setCodigo(codigo);
            celda.setTipo(tipo);
            celda.setUbicacion(ubicacion);
            celda.setEstado("disponible");

            celdaDAO.insertar(celda);
            System.out.println("✓ Celda registrada exitosamente con ID: " + celda.getId());

        } catch (SQLException e) {
            if (e.getMessage().contains("Duplicate entry")) {
                System.err.println("Error: Ya existe una celda con ese código");
            } else {
                System.err.println("Error al registrar celda: " + e.getMessage());
            }
        }
    }

    private static void actualizarCelda() {
        try {
            System.out.print("\nIngrese el ID de la celda a actualizar: ");
            int id = leerEntero();

            Celda celda = celdaDAO.buscarPorId(id);
            if (celda == null) {
                System.out.println("Celda no encontrada");
                return;
            }

            System.out.println("\n--- DATOS ACTUALES ---");
            System.out.println("Código: " + celda.getCodigo());
            System.out.println("Tipo: " + celda.getTipo());
            System.out.println("Estado: " + celda.getEstado());
            System.out.println("Ubicación: " + celda.getUbicacion());

            System.out.println("\n--- INGRESE NUEVOS DATOS (deje en blanco para mantener) ---");
            System.out.print("Nuevo código [" + celda.getCodigo() + "]: ");
            String codigo = scanner.nextLine();
            if (!codigo.isEmpty()) celda.setCodigo(codigo.toUpperCase());

            System.out.print("Nuevo tipo [" + celda.getTipo() + "]: ");
            String tipo = scanner.nextLine();
            if (!tipo.isEmpty()) celda.setTipo(tipo.toLowerCase());

            System.out.print("Nuevo estado [" + celda.getEstado() + "]: ");
            String estado = scanner.nextLine();
            if (!estado.isEmpty()) celda.setEstado(estado.toLowerCase());

            System.out.print("Nueva ubicación [" + celda.getUbicacion() + "]: ");
            String ubicacion = scanner.nextLine();
            if (!ubicacion.isEmpty()) celda.setUbicacion(ubicacion);

            celdaDAO.actualizar(celda);
            System.out.println("✓ Celda actualizada exitosamente");

        } catch (SQLException e) {
            System.err.println("Error al actualizar celda: " + e.getMessage());
        }
    }

    private static void eliminarCelda() {
        try {
            System.out.print("\nIngrese el ID de la celda a eliminar: ");
            int id = leerEntero();

            Celda celda = celdaDAO.buscarPorId(id);
            if (celda == null) {
                System.out.println("Celda no encontrada");
                return;
            }

            if ("ocupado".equals(celda.getEstado())) {
                System.out.println("No se puede eliminar la celda porque está ocupada");
                return;
            }

            System.out.println("\n--- DATOS DE LA CELDA A ELIMINAR ---");
            System.out.println("Código: " + celda.getCodigo());
            System.out.println("Tipo: " + celda.getTipo());
            System.out.println("Ubicación: " + celda.getUbicacion());

            System.out.print("\n¿Está seguro de eliminar esta celda? (s/n): ");
            String confirmacion = scanner.nextLine();

            if (confirmacion.equalsIgnoreCase("s")) {
                celdaDAO.eliminar(id);
                System.out.println("✓ Celda eliminada exitosamente");
            } else {
                System.out.println("Operación cancelada");
            }

        } catch (SQLException e) {
            System.err.println("Error al eliminar celda: " + e.getMessage());
        }
    }

    private static void menuReportes() {
        while (true) {
            System.out.println("\n=== REPORTES ===");
            System.out.println("1. Historial de entradas/salidas");
            System.out.println("2. Reporte de ocupación");
            System.out.println("3. Volver al menú principal");
            System.out.print("Seleccione una opción: ");

            int opcion = leerEntero();

            switch (opcion) {
                case 1:
                    verHistorial();
                    break;
                case 2:
                    reporteOcupacion();
                    break;
                case 3:
                    return;
                default:
                    System.out.println("Opción inválida");
            }
        }
    }

    private static void verHistorial() {
        try {
            List<Registro> historial = registroDAO.listarHistorial();
            if (historial.isEmpty()) {
                System.out.println("\nNo hay registros en el historial");
                return;
            }

            System.out.println("\n=== HISTORIAL DE MOVIMIENTOS ===");
            System.out.println("Vehículo\tEntrada\t\t\tSalida\t\t\tHoras\tValor");
            System.out.println("--------------------------------------------------------");

            for (Registro r : historial) {
                Vehiculo vehiculo = vehiculoDAO.buscarPorId(r.getVehiculoId());
                long horas = (r.getFechaSalida().getTime() - r.getFechaEntrada().getTime()) / (1000 * 60 * 60);
                if (horas == 0) horas = 1;

                System.out.printf("%s\t%td/%tm %tH:%tM\t%td/%tm %tH:%tM\t%d\t$%.0f%n",
                        vehiculo.getPlaca(),
                        r.getFechaEntrada(), r.getFechaEntrada(), r.getFechaEntrada(), r.getFechaEntrada(),
                        r.getFechaSalida(), r.getFechaSalida(), r.getFechaSalida(), r.getFechaSalida(),
                        horas, r.getValorPagado());
            }

        } catch (SQLException e) {
            System.err.println("Error al consultar historial: " + e.getMessage());
        }
    }

    private static void reporteOcupacion() {
        try {
            List<Celda> celdas = celdaDAO.listarTodos();
            if (celdas.isEmpty()) {
                System.out.println("\nNo hay celdas registradas");
                return;
            }

            long totalCarros = celdas.stream().filter(c -> "carro".equals(c.getTipo())).count();
            long totalMotos = celdas.stream().filter(c -> "moto".equals(c.getTipo())).count();
            long ocupadosCarros = celdas.stream().filter(c -> "carro".equals(c.getTipo()) && "ocupado".equals(c.getEstado())).count();
            long ocupadosMotos = celdas.stream().filter(c -> "moto".equals(c.getTipo()) && "ocupado".equals(c.getEstado())).count();

            System.out.println("\n=== REPORTE DE OCUPACIÓN ===");
            System.out.println("Carros:");
            System.out.println("  Total: " + totalCarros);
            System.out.println("  Ocupados: " + ocupadosCarros);
            System.out.println("  Disponibles: " + (totalCarros - ocupadosCarros));
            System.out.println("  Ocupación: " + (totalCarros > 0 ? (ocupadosCarros * 100 / totalCarros) : 0) + "%");

            System.out.println("\nMotos:");
            System.out.println("  Total: " + totalMotos);
            System.out.println("  Ocupados: " + ocupadosMotos);
            System.out.println("  Disponibles: " + (totalMotos - ocupadosMotos));
            System.out.println("  Ocupación: " + (totalMotos > 0 ? (ocupadosMotos * 100 / totalMotos) : 0) + "%");

            System.out.println("\nTOTAL GENERAL:");
            System.out.println("  Celdas totales: " + celdas.size());
            System.out.println("  Celdas ocupadas: " + (ocupadosCarros + ocupadosMotos));
            System.out.println("  Celdas disponibles: " + (celdas.size() - (ocupadosCarros + ocupadosMotos)));
            System.out.println("  Ocupación total: " + ((ocupadosCarros + ocupadosMotos) * 100 / celdas.size()) + "%");

        } catch (SQLException e) {
            System.err.println("Error al generar reporte: " + e.getMessage());
        }
    }

    // Métodos auxiliares
    private static int leerEntero() {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.print("Por favor ingrese un número válido: ");
            }
        }
    }

    private static double leerDouble() {
        while (true) {
            try {
                return Double.parseDouble(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.print("Por favor ingrese un valor válido: ");
            }
        }
    }

    private static String obtenerNombreUsuario(int usuarioId) {
        try {
            Usuario usuario = usuarioDAO.buscarPorId(usuarioId);
            return usuario != null ? usuario.getNombre() : "Desconocido";
        } catch (SQLException e) {
            return "Error";
        }
    }
}