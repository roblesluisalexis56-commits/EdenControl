package edencontrol;

import java.util.Locale;
import java.util.List;
import java.util.Scanner;

/** Menus de consola y entradas del usuario: producto integrado, Unidad III. */
public class main {
    private static final Scanner TECLADO = new Scanner(System.in);
    private static final Inventario INVENTARIO = new Inventario();

    public static void main(String[] args) {
        cargarDatosDemostracion();
        System.out.println("EDEN CONTROL - UNIDAD III - DATOS FICTICIOS EN MEMORIA");
        System.out.println("Esta aplicacion no registra ventas ni conserva datos al cerrar.");
        int opcion;
        do {
            mostrarMenu();
            try {
                opcion = leerEntero("Seleccione una opcion: ");
                switch (opcion) {
                    case 1 -> registrarProducto();
                    case 2 -> mostrarCatalogo();
                    case 3 -> buscarProducto();
                    case 4 -> consultarStock();
                    case 5 -> modificarExistencias(true);
                    case 6 -> modificarExistencias(false);
                    case 7 -> mostrarAlertas();
                    case 8 -> registrarUbicacion();
                    case 9 -> mostrarMovimientos(INVENTARIO.listarMovimientos());
                    case 10 -> consultarMovimientosPorProducto();
                    case 11 -> resumirMovimientos();
                    case 12 -> consultarUbicacionEspecializada();
                    case 13 -> mostrarReporteGeneral();
                    case 14 -> consultarOperacion();
                    case 15 -> configurarMinimo();
                    case 0 -> System.out.println("Fin de EDEN CONTROL.");
                    default -> System.out.println("Opcion fuera del menu. Intente nuevamente.");
                }
            } catch (java.util.NoSuchElementException e) {
                System.out.println("Fin de la entrada.");
                return;
            }
        } while (opcion != 0);
    }

    private static void cargarDatosDemostracion() {
        INVENTARIO.registrarUbicacion(new Tienda("T1", "Tienda 1", "09:00 - 18:00"));
        INVENTARIO.registrarUbicacion(new Tienda("T2", "Tienda 2", "09:00 - 18:00"));
        INVENTARIO.registrarUbicacion(new Almacen("ALM", "Almacen - segundo piso", "Segundo piso"));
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
        System.out.println("                  EDEN CONTROL");
        System.out.println("           SISTEMA DE INVENTARIO v3.0");
        System.out.println("==================================================");
        System.out.println("  CATALOGO DE PRODUCTOS");
        System.out.println("  [01] Registrar mueble");
        System.out.println("  [02] Consultar catalogo");
        System.out.println("  [03] Buscar mueble por codigo");
        System.out.println("\n  GESTION DE EXISTENCIAS");
        System.out.println("  [04] Consultar stock por ubicacion");
        System.out.println("  [05] Registrar ingreso de unidades");
        System.out.println("  [06] Registrar retiro de unidades");
        System.out.println("  [07] Reporte de stock bajo");
        System.out.println("  [15] Configurar stock minimo");
        System.out.println("\n  UBICACIONES Y MOVIMIENTOS");
        System.out.println("  [08] Registrar ubicacion");
        System.out.println("  [09] Historial de movimientos");
        System.out.println("  [10] Movimientos por producto");
        System.out.println("  [12] Consultar ubicacion especializada");
        System.out.println("  [14] Consultar operacion por numero");
        System.out.println("\n  REPORTES INTEGRADOS");
        System.out.println("  [11] Resumen de entradas y salidas");
        System.out.println("  [13] Reporte general del inventario");
        System.out.println("\n  [00] Salir");
        System.out.println("--------------------------------------------------");
    }

    private static String leerTexto(String pregunta) {
        System.out.print(pregunta);
        return TECLADO.nextLine().strip();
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
            System.out.println("  " + ubicacion.descripcion());
        }
        System.out.println("TOTAL DISPONIBLE: " + INVENTARIO.totalDisponible(producto.getCodigo()));
    }

    private static void modificarExistencias(boolean ingreso) {
        System.out.println(ingreso ? "\n-- INGRESO DE UNIDADES --" : "\n-- RETIRO DE UNIDADES --");
        String codigo = leerTexto("Codigo del producto: ");
        for (Ubicacion u : INVENTARIO.listarUbicaciones()) {
            System.out.println("  " + u.descripcion());
        }
        String ubicacion = leerTexto("Codigo de ubicacion: ");
        StockUbicacion registro = INVENTARIO.buscarStock(codigo, ubicacion);
        if (registro == null) {
            System.out.println("Operacion rechazada: producto o ubicacion inexistente.");
            return;
        }
        int cantidad = leerEntero("Cantidad: ");
        int antes = registro.getCantidadDisponible();
        String referencia = leerTexto(ingreso ? "Origen: " : "Destino: ");
        boolean aceptado = ingreso ? INVENTARIO.ingresar(codigo, ubicacion, cantidad, referencia)
                                   : INVENTARIO.retirar(codigo, ubicacion, cantidad, referencia);
        if (!aceptado) {
            System.out.println("Operacion rechazada: cantidad o referencia invalida, stock insuficiente o limite excedido.");
            System.out.println("Stock sin cambios: " + antes + " unidades.");
            return;
        }
        System.out.println("Operacion realizada correctamente.");
        int actual = INVENTARIO.buscarStock(codigo, ubicacion).getCantidadDisponible();
        System.out.println("Stock anterior: " + antes + " | Stock actual: " + actual);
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

    private static void registrarUbicacion() {
        System.out.println("\n-- REGISTRO DE UBICACION --");
        String codigo = leerTexto("Codigo: ");
        if (INVENTARIO.buscarUbicacion(codigo) != null) {
            System.out.println("Registro rechazado: codigo repetido.");
            return;
        }
        String nombre = leerTexto("Nombre: ");
        int tipo = leerEntero("Tipo (1 = Tienda / 2 = Almacen): ");
        try {
            Ubicacion nueva;
            if (tipo == 1) {
                nueva = new Tienda(codigo, nombre, leerTexto("Horario de atencion: "));
            } else if (tipo == 2) {
                nueva = new Almacen(codigo, nombre, leerTexto("Zona de almacenamiento: "));
            } else {
                System.out.println("Registro rechazado: tipo invalido.");
                return;
            }
            if (INVENTARIO.registrarUbicacion(nueva)) {
                System.out.println("Ubicacion registrada correctamente.");
                System.out.println(nueva.descripcion());
            } else {
                System.out.println("Registro rechazado: codigo repetido.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Registro rechazado: " + e.getMessage());
        }
    }

    private static void mostrarMovimientos(List<MovimientoInventario> movimientos) {
        System.out.println("\n-- HISTORIAL DE MOVIMIENTOS --");
        if (movimientos.isEmpty()) {
            System.out.println("No hay movimientos registrados.");
            return;
        }
        System.out.println("Nro  | Fecha y hora         | Tipo     | Producto | Lugar  | Cant. | Antes -> Despues | Detalle");
        for (MovimientoInventario movimiento : movimientos) {
            System.out.println(movimiento.detalle());
        }
        System.out.println("Total de movimientos: " + movimientos.size());
    }

    private static void consultarMovimientosPorProducto() {
        System.out.println("\n-- MOVIMIENTOS POR PRODUCTO --");
        String codigo = leerTexto("Codigo del producto: ");
        if (INVENTARIO.buscarProducto(codigo) == null) {
            System.out.println("Producto inexistente.");
            return;
        }
        mostrarMovimientos(INVENTARIO.buscarMovimientosPorProducto(codigo));
    }

    private static void resumirMovimientos() {
        System.out.println("\n-- RESUMEN DE ENTRADAS Y SALIDAS --");
        long entradas = 0, salidas = 0;
        List<MovimientoReportable> operaciones = INVENTARIO.listarMovimientosReportables();
        for (MovimientoReportable movimiento : operaciones) {
            int variacion = movimiento.variacionStock();
            if (variacion > 0) entradas += variacion;
            else salidas -= (long) variacion;
        }
        System.out.println("Movimientos: " + operaciones.size());
        System.out.println("Entradas: " + entradas + " | Salidas: " + salidas
                + " | Variacion neta: " + (entradas - salidas));
    }

    private static void consultarUbicacionEspecializada() {
        System.out.println("\n-- CONSULTA ESPECIALIZADA DE UBICACION --");
        String codigo = leerTexto("Codigo de ubicacion: ");
        Ubicacion general = INVENTARIO.buscarUbicacion(codigo);
        if (general == null) {
            System.out.println("Ubicacion inexistente.");
            return;
        }
        int tipo = leerEntero("Tipo a consultar (1 = Tienda / 2 = Almacen): ");
        if (tipo == 1) {
            Tienda tienda = INVENTARIO.buscarTienda(codigo);
            if (tienda == null) System.out.println("La ubicacion no es una tienda.");
            else System.out.println(tienda.getNombre() + " | Horario: " + tienda.getHorarioAtencion());
        } else if (tipo == 2) {
            Almacen almacen = INVENTARIO.buscarAlmacen(codigo);
            if (almacen == null) System.out.println("La ubicacion no es un almacen.");
            else System.out.println(almacen.getNombre() + " | Zona: " + almacen.getZonaAlmacenamiento());
        } else System.out.println("Tipo de consulta invalido.");
    }

    private static void mostrarReporteGeneral() {
        System.out.println("\n-- REPORTE GENERAL DEL INVENTARIO --");
        List<Reportable> objetos = INVENTARIO.listarReportables();
        for (Reportable objeto : objetos) {
            System.out.println(objeto.generarReporte());
        }
        System.out.println("Total de registros reportados: " + objetos.size());
    }

    private static void consultarOperacion() {
        System.out.println("\n-- CONSULTA DE OPERACION POR NUMERO --");
        long numero;
        try { numero = Long.parseLong(leerTexto("Numero de operacion: ")); }
        catch (NumberFormatException e) {
            System.out.println("Numero de operacion invalido.");
            return;
        }
        Auditable operacion = INVENTARIO.buscarOperacion(numero);
        if (operacion == null) {
            System.out.println("Operacion inexistente.");
            return;
        }
        System.out.println("Operacion: " + operacion.getNumero() + " | Fecha: " + operacion.getFechaHora());
        if (operacion instanceof Reportable reporte) System.out.println(reporte.generarReporte());
    }

    private static void configurarMinimo() {
        System.out.println("\n-- CONFIGURAR STOCK MINIMO --");
        String producto = leerTexto("Codigo del producto: ");
        String ubicacion = leerTexto("Codigo de ubicacion: ");
        StockUbicacion anterior = INVENTARIO.buscarStock(producto, ubicacion);
        if (anterior == null) {
            System.out.println("Producto o ubicacion inexistente.");
            return;
        }
        int minimo = leerEntero("Nuevo stock minimo: ");
        if (!INVENTARIO.configurarStockMinimo(producto, ubicacion, minimo)) {
            System.out.println("Cambio rechazado: minimo negativo.");
            return;
        }
        StockUbicacion actual = INVENTARIO.buscarStock(producto, ubicacion);
        System.out.println("Minimo anterior: " + anterior.getStockMinimo()
                + " | Minimo actual: " + actual.getStockMinimo());
        System.out.println(actual.generarReporte());
    }
}
