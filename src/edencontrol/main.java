package edencontrol;

import java.util.Locale;
import java.util.Scanner;

/** Menus de consola y entradas del usuario: primer avance, Unidad I. */
public class main {
    private static final Scanner TECLADO = new Scanner(System.in);
    private static final Inventario INVENTARIO = new Inventario();

    public static void main(String[] args) {
        cargarDatosDemostracion();
        System.out.println("EDEN CONTROL - UNIDAD I - DATOS FICTICIOS EN MEMORIA");
        System.out.println("Este prototipo no registra ventas ni conserva datos al cerrar.");
        int opcion;
        do {
            mostrarMenu();
            opcion = leerEntero("Seleccione una opcion: ");
            switch (opcion) {
                case 1 -> registrarProducto();
                case 2 -> mostrarCatalogo();
                case 3 -> buscarProducto();
                case 4 -> consultarStock();
                case 5 -> modificarExistencias(true);
                case 6 -> modificarExistencias(false);
                case 7 -> mostrarAlertas();
                case 0 -> System.out.println("Fin de EDEN CONTROL.");
                default -> System.out.println("Opcion fuera del menu. Intente nuevamente.");
            }
        } while (opcion != 0);
    }

    private static void cargarDatosDemostracion() {
        INVENTARIO.registrarUbicacion(new Ubicacion("T1", "Tienda 1", "Tienda"));
        INVENTARIO.registrarUbicacion(new Ubicacion("T2", "Tienda 2", "Tienda"));
        INVENTARIO.registrarUbicacion(new Ubicacion("ALM", "Almacen - segundo piso", "Almacen"));
        INVENTARIO.registrarProducto(new ProductoMuebleria("ROP-001", "Ropero dos puertas", "Almacenamiento", "Nogal", "Melamina", 380, 550));
        INVENTARIO.registrarProducto(new ProductoMuebleria("COM-001", "Juego de comedor", "Comedor", "Marron", 800, 1090));
        INVENTARIO.registrarProducto(new ProductoMuebleria("COL-001", "Colchon 2 plazas", "Descanso", "Blanco", "Espuma", 250, 390));
        INVENTARIO.ingresar("ROP-001", "T1", 2);
        INVENTARIO.ingresar("ROP-001", "ALM", 3);
        INVENTARIO.ingresar("COM-001", "T2", 1);
        INVENTARIO.ingresar("COL-001", "ALM", 4);
    }

    private static void mostrarMenu() {
        System.out.println("\n==================================================");
        System.out.println("             EDEN CONTROL - UNIDAD I");
        System.out.println("==================================================");
        System.out.println("  1. Registrar un mueble");
        System.out.println("  2. Consultar catalogo");
        System.out.println("  3. Buscar mueble por codigo");
        System.out.println("  4. Consultar stock por ubicacion");
        System.out.println("  5. Registrar ingreso de unidades");
        System.out.println("  6. Registrar retiro de unidades");
        System.out.println("  7. Reporte de stock bajo");
        System.out.println("  0. Salir");
        System.out.println("--------------------------------------------------");
    }

    private static String leerTexto(String pregunta) {
        System.out.print(pregunta);
        return TECLADO.nextLine().trim();
    }

    private static int leerEntero(String pregunta) {
        while (true) {
            try {
                return Integer.parseInt(leerTexto(pregunta));
            } catch (NumberFormatException e) {
                System.out.println("Entrada invalida. Debe ingresar un numero entero.");
            }
        }
    }

    private static double leerDecimal(String pregunta) {
        while (true) {
            try {
                return Double.parseDouble(leerTexto(pregunta).replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.println("Entrada invalida. Debe ingresar un numero decimal.");
            }
        }
    }

    private static void registrarProducto() {
        System.out.println("\n-- REGISTRO DE MUEBLE --");
        String codigo = leerTexto("Codigo: ");
        if (INVENTARIO.buscarProducto(codigo) != null) {
            System.out.println("Registro rechazado: ya existe un mueble con ese codigo.");
            return;
        }
        String nombre = leerTexto("Nombre/modelo: ");
        String categoria = leerTexto("Categoria: ");
        String color = leerTexto("Color: ");
        String material = leerTexto("Material: ");
        double precioCompra = leerDecimal("Precio compra (S/): ");
        double precioVenta = leerDecimal("Precio venta (S/): ");
        try {
            ProductoMuebleria nuevo = new ProductoMuebleria(codigo, nombre, categoria,
                    color, material, precioCompra, precioVenta);
            if (INVENTARIO.registrarProducto(nuevo)) {
                System.out.println("Producto registrado correctamente: " + nuevo.getCodigo());
            } else {
                System.out.println("Registro rechazado: codigo repetido.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Registro rechazado: " + e.getMessage());
        }
    }

    private static void mostrarCatalogo() {
        System.out.println("\n-- CATALOGO DE MUEBLES --");
        if (INVENTARIO.listarProductos().isEmpty()) {
            System.out.println("No hay productos registrados.");
            return;
        }
        for (ProductoMuebleria producto : INVENTARIO.listarProductos()) {
            System.out.println(producto.ficha());
        }
        System.out.println("Total de productos en catalogo: " + INVENTARIO.listarProductos().size());
    }

    private static void buscarProducto() {
        System.out.println("\n-- BUSQUEDA POR CODIGO --");
        String codigo = leerTexto("Codigo a buscar: ");
        ProductoMuebleria producto = INVENTARIO.buscarProducto(codigo);
        if (producto == null) {
            System.out.println("No se encontro un producto con ese codigo.");
            return;
        }
        System.out.println(producto.ficha());
        System.out.printf(Locale.US, "Compra: S/ %.2f | Venta: S/ %.2f%n",
                producto.getPrecioCompra(), producto.getPrecioVenta());
    }

    private static void consultarStock() {
        System.out.println("\n-- STOCK POR UBICACION --");
        String codigo = leerTexto("Codigo del producto: ");
        ProductoMuebleria producto = INVENTARIO.buscarProducto(codigo);
        if (producto == null) {
            System.out.println("Producto inexistente.");
            return;
        }
        System.out.println("Producto: " + producto.getNombre() + " (" + producto.getColor() + ")");
        for (Ubicacion ubicacion : INVENTARIO.listarUbicaciones()) {
            StockUbicacion registro = INVENTARIO.buscarStock(producto.getCodigo(), ubicacion.getCodigo());
            System.out.printf("%-26s | %3d unidades%n", ubicacion.getNombre(), registro.getCantidadDisponible());
        }
        System.out.println("TOTAL DISPONIBLE: " + INVENTARIO.totalDisponible(producto.getCodigo()));
    }

    private static void modificarExistencias(boolean ingreso) {
        System.out.println(ingreso ? "\n-- INGRESO DE UNIDADES --" : "\n-- RETIRO DE UNIDADES --");
        String codigo = leerTexto("Codigo del producto: ");
        String ubicacion = leerTexto("Ubicacion (T1 / T2 / ALM): ");
        StockUbicacion registro = INVENTARIO.buscarStock(codigo, ubicacion);
        if (registro == null) {
            System.out.println("Operacion rechazada: producto o ubicacion inexistente.");
            return;
        }
        int cantidad = leerEntero("Cantidad: ");
        int antes = registro.getCantidadDisponible();
        boolean aceptado = ingreso ? INVENTARIO.ingresar(codigo, ubicacion, cantidad)
                                   : INVENTARIO.retirar(codigo, ubicacion, cantidad);
        if (!aceptado) {
            System.out.println("Operacion rechazada: cantidad invalida o stock insuficiente.");
            System.out.println("Stock sin cambios: " + antes + " unidades.");
            return;
        }
        System.out.println("Operacion realizada correctamente.");
        System.out.println("Stock anterior: " + antes + " | Stock actual: " + registro.getCantidadDisponible());
    }

    private static void mostrarAlertas() {
        System.out.println("\n-- ALERTAS: CANTIDAD <= MINIMO --");
        boolean hayAlertas = false;
        for (StockUbicacion registro : INVENTARIO.listarExistencias()) {
            if (registro.estaEnAlerta()) {
                hayAlertas = true;
                System.out.printf("%-8s | %-24s | disponible: %d | minimo: %d%n",
                        registro.getProducto().getCodigo(), registro.getUbicacion().getNombre(),
                        registro.getCantidadDisponible(), registro.getStockMinimo());
            }
        }
        if (!hayAlertas) {
            System.out.println("No se encontraron alertas.");
        }
    }
}
