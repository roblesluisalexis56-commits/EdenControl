package edencontrol;

/** Bateria reproducible sin dependencias externas. */
public class PruebasInventario {
    private static int aprobadas = 0;
    private static int fallidas = 0;

    private static void comprobar(String id, boolean condicion) {
        if (condicion) { aprobadas++; System.out.println(id + " | CUMPLE"); }
        else { fallidas++; System.out.println(id + " | NO CUMPLE"); }
    }

    public static void main(String[] args) {
        Inventario g = new Inventario();
        comprobar("CP-01 Ubicacion valida", g.registrarUbicacion(new Tienda("T1", "Tienda 1", "09:00 - 18:00")));
        comprobar("CP-02 Ubicacion duplicada rechazada", !g.registrarUbicacion(new Tienda("t1", "Repetida", "09:00 - 18:00")));
        g.registrarUbicacion(new Tienda("T2", "Tienda 2", "09:00 - 18:00"));
        g.registrarUbicacion(new Almacen("ALM", "Almacen", "Zona A"));
        ProductoMuebleria p = new ProductoMuebleria("ROP-001", "Ropero", "Almacenamiento", "Nogal", "Melamina", 300, 500);
        comprobar("CP-03 Registro de producto", g.registrarProducto(p));
        ProductoMuebleria duplicado = new ProductoMuebleria("rop-001", "Otro", "Almacenamiento", "Blanco", 250, 400);
        comprobar("CP-04 Codigo duplicado rechazado", !g.registrarProducto(duplicado));
        boolean invalido;
        try { new ProductoMuebleria("INV", "Ropero", "Almacenamiento", "Negro", -1, 400); invalido = false; }
        catch (IllegalArgumentException e) { invalido = true; }
        comprobar("CP-05 Precio negativo rechazado", invalido);
        try { new ProductoMuebleria("", "Ropero", "Almacenamiento", "Negro", 100, 400); invalido = false; }
        catch (IllegalArgumentException e) { invalido = true; }
        comprobar("CP-06 Codigo vacio rechazado", invalido);
        comprobar("CP-07 Consulta inicial cero", g.totalDisponible("ROP-001") == 0);
        comprobar("CP-08 Ingreso valido", g.ingresar("ROP-001", "T1", 2) && g.ingresar("ROP-001", "ALM", 3));
        comprobar("CP-09 Total por ubicaciones", g.totalDisponible("ROP-001") == 5);
        comprobar("CP-10 Retiro valido", g.retirar("ROP-001", "T1", 1) && g.totalDisponible("ROP-001") == 4);
        comprobar("CP-11 Retiro excesivo rechazado", !g.retirar("ROP-001", "T1", 8) && g.totalDisponible("ROP-001") == 4);
        comprobar("CP-12 Ingreso negativo rechazado", !g.ingresar("ROP-001", "T1", -2) && g.totalDisponible("ROP-001") == 4);
        comprobar("CP-13 Producto inexistente", g.buscarProducto("SIN-999") == null);
        comprobar("CP-14 Alerta por minimo", g.buscarStock("ROP-001", "T1").estaEnAlerta());
        comprobar("CP-15 Minimo negativo rechazado", !g.configurarStockMinimo("ROP-001", "T1", -1));
        comprobar("CP-16 Stock constante en retiro fallido", g.buscarStock("ROP-001", "T1").getCantidadDisponible() == 1);
        // Unidad II: especializacion, movimientos, relaciones y limites.
        Tienda tienda = new Tienda("T3", "Tienda 3", "09:00 - 18:00");
        Almacen almacen = new Almacen("AL2", "Almacen auxiliar", "Zona B");
        comprobar("CP-17 Creacion de tienda", tienda.getTipo().equals("Tienda"));
        comprobar("CP-18 Creacion de almacen", almacen.getTipo().equals("Almacen"));
        try { tienda.setHorarioAtencion(" "); invalido = false; }
        catch (IllegalArgumentException e) { invalido = true; }
        comprobar("CP-19 Validacion de horario", invalido && tienda.getHorarioAtencion().equals("09:00 - 18:00"));
        try { almacen.setZonaAlmacenamiento(null); invalido = false; }
        catch (IllegalArgumentException e) { invalido = true; }
        comprobar("CP-20 Validacion de zona", invalido && almacen.getZonaAlmacenamiento().equals("Zona B"));
        comprobar("CP-21 Atributos heredados", tienda.getCodigo().equals("T3") && almacen.getNombre().equals("Almacen auxiliar"));
        comprobar("CP-22 Descripcion de tienda", tienda.descripcion().contains("Horario: 09:00 - 18:00"));
        comprobar("CP-23 Descripcion de almacen", almacen.descripcion().contains("Zona: Zona B"));

        // Las pruebas originales realizaron dos ingresos y un retiro exitosos.
        MovimientoInventario entrada = g.listarMovimientos().get(0);
        MovimientoInventario salida = g.listarMovimientos().get(2);
        comprobar("CP-24 Movimiento de ingreso", entrada instanceof IngresoStock && entrada.getTipo().equals("INGRESO"));
        comprobar("CP-25 Movimiento de retiro", salida instanceof RetiroStock && salida.getTipo().equals("RETIRO"));
        comprobar("CP-26 Stock anterior", entrada.getStockAnterior() == 0 && salida.getStockAnterior() == 2);
        comprobar("CP-27 Stock posterior", entrada.getStockPosterior() == 2 && salida.getStockPosterior() == 1);
        int n = g.listarMovimientos().size();
        comprobar("CP-28 Rechazos sin historial", n == 3 && !g.ingresar("SIN", "T1", 1)
                && !g.retirar("ROP-001", "T1", 0) && g.listarMovimientos().size() == n
                && g.buscarStock("ROP-001", "T1").getCantidadDisponible() == 1);
        ProductoMuebleria otro = new ProductoMuebleria("MES-001", "Mesa", "Comedor", "Blanco", 100, 200);
        boolean otroRegistrado = g.registrarProducto(otro) && g.ingresar("MES-001", "T2", 4);
        comprobar("CP-29 Filtro por producto", otroRegistrado && g.buscarMovimientosPorProducto(" rop-001 ").size() == 3
                && g.buscarMovimientosPorProducto("MES-001").size() == 1);
        boolean consecutivos = true;
        long esperado = 1;
        for (MovimientoInventario m : g.listarMovimientos()) {
            if (m.getNumero() != esperado++) consecutivos = false;
        }
        comprobar("CP-30 Numeracion consecutiva", consecutivos && esperado == 5);
        comprobar("CP-31 Fecha y hora registrada", entrada.getFechaHora() != null && salida.getFechaHora() != null);
        comprobar("CP-32 Detalle de ingreso", entrada.detalle().endsWith("Entrada"));
        comprobar("CP-33 Detalle de retiro", salida.detalle().endsWith("Salida"));
        StockUbicacion stock = g.buscarStock("ROP-001", "T1");
        comprobar("CP-34 Asociacion producto-stock", stock.getProducto() == p);
        comprobar("CP-35 Asociacion ubicacion-stock", stock.getUbicacion() == g.buscarUbicacion("T1"));
        comprobar("CP-36 Agregacion de producto externo", otroRegistrado && g.buscarProducto("MES-001") == otro);
        int registros = g.listarExistencias().size();
        g.listarExistencias().clear();
        comprobar("CP-37 Existencias creadas y administradas internamente", registros == 6
                && g.listarExistencias().size() == registros && g.buscarStock("ROP-001", "T1") == stock);
        comprobar("CP-38 Nueva ubicacion genera existencias", g.registrarUbicacion(tienda)
                && g.listarExistencias().size() == registros + 2
                && g.buscarStock("ROP-001", "T3").getCantidadDisponible() == 0
                && g.buscarStock("MES-001", "T3").getCantidadDisponible() == 0);
        Inventario limite = new Inventario();
        limite.registrarProducto(p);
        limite.registrarUbicacion(tienda);
        limite.registrarUbicacion(almacen);
        comprobar("CP-39 Total sin desbordamiento", limite.ingresar("ROP-001", "T3", Integer.MAX_VALUE)
                && limite.ingresar("ROP-001", "AL2", 2)
                && limite.totalDisponible("ROP-001") == (long) Integer.MAX_VALUE + 2);
        comprobar("CP-40 Ingreso que desborda rechazado", !limite.ingresar("ROP-001", "T3", 1)
                && limite.buscarStock("ROP-001", "T3").getCantidadDisponible() == Integer.MAX_VALUE
                && limite.listarMovimientos().size() == 2);
        System.out.println("--------------------------------");
        System.out.println("REGRESION I-II: " + aprobadas + "/40 | FALLA: " + fallidas);
        if (args.length == 0 || !args[0].equals("--regresion")) {
            probarUnidadIII();
            if (args.length == 0 || !args[0].equals("--fase4")) {
                probarInterfacesYCasting();
                if (args.length == 0 || !args[0].equals("--fase5")) {
                    probarIntegracion();
                    if (args.length == 0 || !args[0].equals("--fase6")) probarAuditoria();
                }
            }
        }
        System.out.println("--------------------------------");
        System.out.println("TOTAL: " + (aprobadas + fallidas) + " | CUMPLE: " + aprobadas + " | FALLA: " + fallidas);
        if (fallidas > 0) System.exit(1);
    }

    private static void probarUnidadIII() {
        System.out.println("FASE 4: ABSTRACCION Y POLIMORFISMO");
        comprobar("CP-41 Ubicacion abstracta", java.lang.reflect.Modifier.isAbstract(Ubicacion.class.getModifiers()));
        comprobar("CP-42 Movimiento abstracto", java.lang.reflect.Modifier.isAbstract(MovimientoInventario.class.getModifiers()));
        try {
            comprobar("CP-43 Tipo de ubicacion abstracto", java.lang.reflect.Modifier.isAbstract(
                    Ubicacion.class.getDeclaredMethod("getTipo").getModifiers()));
            comprobar("CP-44 Tipo de movimiento abstracto", java.lang.reflect.Modifier.isAbstract(
                    MovimientoInventario.class.getDeclaredMethod("getTipo").getModifiers()));
            comprobar("CP-45 Variacion abstracta", java.lang.reflect.Modifier.isAbstract(
                    MovimientoInventario.class.getDeclaredMethod("variacionStock").getModifiers()));
        } catch (NoSuchMethodException e) {
            throw new AssertionError(e);
        }
        Inventario g = new Inventario();
        Ubicacion tienda = new Tienda("T1", "Tienda", "09:00 - 18:00");
        Ubicacion almacen = new Almacen("A1", "Almacen", "Zona B");
        comprobar("CP-46 Tipo dinamico de ubicaciones", tienda.getTipo().equals("Tienda")
                && almacen.getTipo().equals("Almacen"));
        comprobar("CP-47 Descripciones polimorficas", tienda.descripcion().contains("Horario: ")
                && almacen.descripcion().contains("Zona: Zona B"));
        ProductoMuebleria p = new ProductoMuebleria("P1", "Mesa", "Comedor", "Roble", 100, 200);
        comprobar("CP-48 Registro de subtipos", g.registrarUbicacion(tienda)
                && g.registrarUbicacion(almacen) && g.registrarProducto(p));
        comprobar("CP-49 Ingreso con origen", g.ingresar("P1", "T1", 10, "  Reposicion  "));
        comprobar("CP-50 Retiro con destino", g.retirar("P1", "T1", 4, "  Entrega  "));
        comprobar("CP-51 Sobrecarga compatible", g.ingresar("P1", "A1", 5));
        java.util.List<MovimientoInventario> lista = g.listarMovimientos();
        comprobar("CP-52 Variaciones con signo", lista.get(0).variacionStock() == 10
                && lista.get(1).variacionStock() == -4 && lista.get(2).variacionStock() == 5);
        long neto = 0;
        long ingresos = 0;
        long retiros = 0;
        for (MovimientoInventario movimiento : lista) {
            int variacion = movimiento.variacionStock();
            neto += variacion;
            if (variacion > 0) ingresos += variacion;
            else retiros -= (long) variacion;
            System.out.println("  " + movimiento.getTipo() + " | variacion: " + variacion
                    + " | " + movimiento.detalle());
        }
        comprobar("CP-53 Suma polimorfica", neto == 11 && ingresos == 15 && retiros == 4
                && g.totalDisponible("P1") == neto);
        comprobar("CP-54 Origen normalizado", lista.get(0) instanceof IngresoStock ingreso && ingreso.getOrigen().equals("Reposicion")
                && lista.get(0).detalle().contains("Origen: Reposicion"));
        comprobar("CP-55 Destino normalizado", lista.get(1) instanceof RetiroStock retiro && retiro.getDestino().equals("Entrega")
                && lista.get(1).detalle().contains("Destino: Entrega"));
        comprobar("CP-56 Origen predeterminado", lista.get(2) instanceof IngresoStock previo && previo.getOrigen().equals("No especificado"));
        comprobar("CP-57 Rechazo de origen vacio", !g.ingresar("P1", "T1", 1, "  "));
        comprobar("CP-58 Rechazo de destino nulo", !g.retirar("P1", "T1", 1, null));
        comprobar("CP-59 Rechazos sin efectos", g.totalDisponible("P1") == 11
                && g.listarMovimientos().size() == 3);
        comprobar("CP-60 Retiro compatible", g.retirar("P1", "A1", 2)
                && g.listarMovimientos().get(3).detalle().contains("Destino: No especificado"));
        comprobar("CP-61 Consulta de ubicacion no modifica stock", g.listarUbicaciones().size() == 2
                && g.totalDisponible("P1") == 9);
        boolean invalido;
        try { new Tienda(" ", "Tienda", "9-18"); invalido = false; }
        catch (IllegalArgumentException e) { invalido = true; }
        comprobar("CP-62 Codigo de ubicacion vacio", invalido);
        try { new Almacen("A2", "Almacen", null); invalido = false; }
        catch (IllegalArgumentException e) { invalido = true; }
        comprobar("CP-63 Zona nula en constructor", invalido);
        try { new Tienda("T2", "Tienda", " "); invalido = false; }
        catch (IllegalArgumentException e) { invalido = true; }
        comprobar("CP-64 Horario vacio en constructor", invalido);
    }

    private static void probarInterfacesYCasting() {
        System.out.println("FASE 5: INTERFACES Y CASTING");
        comprobar("CP-65 Reportable es interfaz", Reportable.class.isInterface());
        comprobar("CP-66 Auditable es interfaz", Auditable.class.isInterface());
        comprobar("CP-67 MovimientoReportable extiende Reportable",
                MovimientoReportable.class.isInterface()
                && Reportable.class.isAssignableFrom(MovimientoReportable.class));
        comprobar("CP-68 Realizaciones directas Reportable",
                Reportable.class.isAssignableFrom(ProductoMuebleria.class)
                && Reportable.class.isAssignableFrom(Ubicacion.class)
                && Reportable.class.isAssignableFrom(StockUbicacion.class));
        comprobar("CP-69 Implementacion multiple MovimientoInventario",
                Auditable.class.isAssignableFrom(MovimientoInventario.class)
                && MovimientoReportable.class.isAssignableFrom(MovimientoInventario.class));
        Inventario g = new Inventario();
        ProductoMuebleria p = new ProductoMuebleria("P1", "Mesa", "Comedor", "Roble", 100, 200);
        Tienda t = new Tienda("T1", "Tienda", "09:00 - 18:00");
        Almacen a = new Almacen("A1", "Almacen", "Zona B");
        Ubicacion general = t; // Upcasting implicito.
        comprobar("CP-70 Upcasting conserva identidad", general == t && general.getTipo().equals("Tienda"));
        comprobar("CP-71 Preparacion de escenario", g.registrarProducto(p)
                && g.registrarUbicacion(general) && g.registrarUbicacion(a)
                && g.ingresar("P1", "T1", 10, "Reposicion")
                && g.retirar("P1", "T1", 4, "Entrega"));
        Reportable rp = p;
        Reportable rt = t;
        Reportable ra = a;
        Reportable rs = g.buscarStock("P1", "T1");
        comprobar("CP-72 Reporte producto", rp.generarReporte().equals(p.ficha()));
        comprobar("CP-73 Reporte tienda", rt.generarReporte().contains("Horario: 09:00 - 18:00"));
        comprobar("CP-74 Reporte almacen", ra.generarReporte().contains("Zona: Zona B"));
        comprobar("CP-75 Reporte existencia normal", rs.generarReporte().contains("Disponible: 6")
                && rs.generarReporte().contains("NORMAL"));
        comprobar("CP-76 Reporte existencia alerta", g.buscarStock("P1", "A1").generarReporte().contains("ALERTA"));
        java.util.List<MovimientoReportable> operaciones = g.listarMovimientosReportables();
        comprobar("CP-77 Coleccion por interfaz especializada", operaciones.size() == 2
                && operaciones.get(0).variacionStock() == 10 && operaciones.get(1).variacionStock() == -4);
        comprobar("CP-78 Contrato heredado reporte ingreso", operaciones.get(0).generarReporte().contains("Origen: Reposicion"));
        comprobar("CP-79 Contrato heredado reporte retiro", operaciones.get(1).generarReporte().contains("Destino: Entrega"));
        long saldo = 0;
        for (MovimientoReportable m : operaciones) saldo += m.variacionStock();
        comprobar("CP-80 Suma mediante interfaz", saldo == 6 && g.totalDisponible("P1") == saldo);
        Auditable auditoria = g.buscarOperacion(1);
        comprobar("CP-81 Busqueda mediante Auditable", auditoria != null && auditoria.getNumero() == 1
                && auditoria.getFechaHora() != null);
        comprobar("CP-82 Dos contratos sobre el mismo objeto", auditoria == operaciones.get(0));
        comprobar("CP-83 Operacion inexistente", g.buscarOperacion(999) == null && g.buscarOperacion(0) == null);
        comprobar("CP-84 Downcasting tienda valido", g.buscarTienda(" t1 ") == t
                && g.buscarTienda("T1").getHorarioAtencion().equals("09:00 - 18:00"));
        comprobar("CP-85 Downcasting almacen valido", g.buscarAlmacen("a1") == a
                && g.buscarAlmacen("A1").getZonaAlmacenamiento().equals("Zona B"));
        comprobar("CP-86 Tipos incompatibles controlados", g.buscarTienda("A1") == null && g.buscarAlmacen("T1") == null);
        comprobar("CP-87 Ubicaciones inexistentes controladas", g.buscarTienda(null) == null
                && g.buscarAlmacen("NO EXISTE") == null && g.buscarTienda(" ") == null);
        java.util.List<Reportable> reportes = g.listarReportables();
        comprobar("CP-88 Coleccion heterogenea completa", reportes.size() == 7
                && reportes.contains(p) && reportes.contains(t) && reportes.contains(a)
                && reportes.contains(rs) && reportes.containsAll(operaciones));
        boolean validos = true;
        for (Reportable objeto : reportes) {
            String reporte = objeto.generarReporte();
            validos &= reporte != null && !reporte.isBlank();
            System.out.println("  REPORTE | " + reporte);
        }
        comprobar("CP-89 Ligadura dinamica de reportes", validos);
        reportes.clear();
        operaciones.clear();
        comprobar("CP-90 Copias de colecciones", g.listarReportables().size() == 7
                && g.listarMovimientosReportables().size() == 2);
        comprobar("CP-91 Consultas sin efectos secundarios", g.totalDisponible("P1") == 6
                && g.listarMovimientos().size() == 2 && g.buscarStock("P1", "A1").getCantidadDisponible() == 0);
        Inventario vacio = new Inventario();
        comprobar("CP-92 Inventario vacio", vacio.listarReportables().isEmpty()
                && vacio.listarMovimientosReportables().isEmpty() && vacio.buscarOperacion(1) == null);
    }


    private static void probarIntegracion() {
        System.out.println("FASE 6: INTEGRACION E INTEGRIDAD");
        Inventario g = new Inventario();
        ProductoMuebleria p = new ProductoMuebleria("P1", "Mesa", "Comedor", "Roble", 100, 200);
        comprobar("CP-93 Preparacion", g.registrarProducto(p)
                && g.registrarUbicacion(new Tienda("T1", "Tienda", "9-18"))
                && g.registrarUbicacion(new Almacen("A1", "Almacen", "Zona B")));
        StockUbicacion inicial = g.buscarStock("P1", "T1");
        comprobar("CP-94 Estado inicial", inicial.getCantidadDisponible() == 0 && inicial.getStockMinimo() == 1);
        comprobar("CP-95 Ingreso integrado", g.ingresar("P1", "T1", 10, "Reposicion"));
        StockUbicacion entrada = g.buscarStock("P1", "T1");
        comprobar("CP-96 Estado anterior inalterado", inicial != entrada && inicial.getCantidadDisponible() == 0
                && entrada.getCantidadDisponible() == 10);
        comprobar("CP-97 Retiro integrado", g.retirar("P1", "T1", 4, "Entrega"));
        StockUbicacion salida = g.buscarStock("P1", "T1");
        comprobar("CP-98 Estado despues del retiro", salida != entrada && entrada.getCantidadDisponible() == 10
                && salida.getCantidadDisponible() == 6);
        comprobar("CP-99 Rechazos preservan identidad e historial", !g.retirar("P1", "T1", 7, "Entrega")
                && !g.ingresar("P1", "T1", 1, " ") && g.buscarStock("P1", "T1") == salida
                && g.listarMovimientos().size() == 2);
        comprobar("CP-100 Configuracion minimo", g.configurarStockMinimo(" p1 ", "t1", 6));
        StockUbicacion umbral = g.buscarStock("P1", "T1");
        comprobar("CP-101 Umbral anterior preservado", salida.getStockMinimo() == 1 && umbral.getStockMinimo() == 6
                && umbral.getCantidadDisponible() == 6 && umbral.estaEnAlerta());
        comprobar("CP-102 Configurar minimo no genera movimiento", g.listarMovimientos().size() == 2);
        comprobar("CP-103 Minimo negativo e inexistentes rechazados", !g.configurarStockMinimo("P1", "T1", -1)
                && !g.configurarStockMinimo("X", "T1", 2) && !g.configurarStockMinimo("P1", "X", 2)
                && g.buscarStock("P1", "T1") == umbral);
        comprobar("CP-104 Minimo cero permitido", g.configurarStockMinimo("P1", "T1", 0)
                && !g.buscarStock("P1", "T1").estaEnAlerta());
        comprobar("CP-105 Ingreso en otra ubicacion", g.ingresar("P1", "A1", 5, "Proveedor"));
        long neto = 0, entradas = 0, salidas = 0;
        for (MovimientoReportable m : g.listarMovimientosReportables()) {
            int v = m.variacionStock(); neto += v;
            if (v > 0) entradas += v; else salidas -= (long) v;
        }
        comprobar("CP-106 Totales polimorficos integrados", entradas == 15 && salidas == 4 && neto == 11
                && g.totalDisponible("P1") == neto);
        comprobar("CP-107 Reportes muestran estado vigente", g.listarReportables().contains(g.buscarStock("P1", "T1"))
                && !g.listarReportables().contains(inicial) && !g.listarReportables().contains(umbral));
        comprobar("CP-108 Historial consistente", g.listarMovimientos().get(0).getStockPosterior() == 10
                && g.listarMovimientos().get(1).getStockAnterior() == 10
                && g.listarMovimientos().get(1).getStockPosterior() == 6
                && g.listarMovimientos().get(2).getStockPosterior() == 5);
        comprobar("CP-109 Clase final y campos finales", java.lang.reflect.Modifier.isFinal(StockUbicacion.class.getModifiers())
                && java.util.Arrays.stream(StockUbicacion.class.getDeclaredFields())
                    .allMatch(f -> java.lang.reflect.Modifier.isFinal(f.getModifiers())));
        comprobar("CP-110 Sin mutadores de existencias", java.util.Arrays.stream(StockUbicacion.class.getDeclaredMethods())
                .noneMatch(m -> java.util.Set.of("ingresar", "retirar", "setStockMinimo").contains(m.getName())));
    }

    private static boolean rechaza(Runnable accion) {
        try { accion.run(); return false; }
        catch (IllegalArgumentException e) { return true; }
    }

    private static void probarAuditoria() {
        System.out.println("FASE 7: AUDITORIA DE ENTRADAS Y CONSISTENCIA");
        Inventario g = new Inventario();
        comprobar("CP-111 Codigo de producto de control rechazado", rechaza(() ->
                new ProductoMuebleria("\0", "Mesa", "Comedor", "Roble", 100, 200)));
        comprobar("CP-112 Codigo de ubicacion de control rechazado", rechaza(() ->
                new Tienda("\0", "Tienda", "9-18")));
        comprobar("CP-113 Texto de control interno rechazado", rechaza(() ->
                new ProductoMuebleria("P0", "Me\nsa", "Comedor", "Roble", 100, 200)));
        ProductoMuebleria p = new ProductoMuebleria("\u2003P1\u2003", "Mesa", "Comedor", "Roble", 100, 200);
        Tienda t = new Tienda("\u2003T1\u2003", "Tienda", "9-18");
        comprobar("CP-114 Normalizacion Unicode al registrar y consultar", g.registrarProducto(p)
                && g.registrarUbicacion(t) && g.buscarProducto("p1") == p && g.buscarTienda("t1") == t
                && g.buscarStock("\u2003p1\u2003", "\u2003t1\u2003") != null);
        comprobar("CP-115 Duplicados tras normalizacion", !g.registrarProducto(
                new ProductoMuebleria(" p1 ", "Otra", "Comedor", "Roble", 100, 200))
                && !g.registrarUbicacion(new Almacen("t1", "Otro", "Zona B")));
        comprobar("CP-116 Referencias nulas y vacias no identifican existencias", g.buscarStock(null, "T1") == null
                && g.buscarStock("P1", null) == null && g.buscarStock("", "T1") == null
                && !g.ingresar(null, "T1", 1) && !g.retirar("P1", null, 1));
        comprobar("CP-117 Ingreso con espacios Unicode", g.ingresar("\u2003P1", "T1\u2003", 5, "\u2003Reposicion\u2003")
                && ((IngresoStock) g.listarMovimientos().get(0)).getOrigen().equals("Reposicion"));
        StockUbicacion antes = g.buscarStock("P1", "T1");
        comprobar("CP-118 Origen y destino invalidos no modifican estado", !g.ingresar("P1", "T1", 1, "\0")
                && !g.retirar("P1", "T1", 1, "Ent\nrega") && !g.retirar("P1", "T1", 1, "\u2028")
                && g.buscarStock("P1", "T1") == antes && g.listarMovimientos().size() == 1);
        comprobar("CP-119 Rechazo de precios no finitos", rechaza(() -> p.setPrecioVenta(Double.NaN))
                && rechaza(() -> p.setPrecioVenta(Double.POSITIVE_INFINITY)) && p.getPrecioVenta() == 200);
        comprobar("CP-120 Rechazo de horario de control preserva valor", rechaza(() -> t.setHorarioAtencion("\0"))
                && t.getHorarioAtencion().equals("9-18"));
        comprobar("CP-121 Cantidades extremas invalidas sin efectos", !g.ingresar("P1", "T1", Integer.MIN_VALUE)
                && !g.ingresar("P1", "T1", Integer.MAX_VALUE) && !g.retirar("P1", "T1", Integer.MAX_VALUE)
                && g.buscarStock("P1", "T1") == antes && g.listarMovimientos().size() == 1);
        comprobar("CP-122 Umbral maximo y retiro exacto", g.configurarStockMinimo("P1", "T1", Integer.MAX_VALUE)
                && g.retirar("P1", "T1", 5, "Entrega") && g.buscarStock("P1", "T1").getCantidadDisponible() == 0
                && g.buscarStock("P1", "T1").estaEnAlerta() && g.listarMovimientos().size() == 2);
        comprobar("CP-123 Filtro y total normalizan codigos", g.buscarMovimientosPorProducto("\u2003p1\u2003").size() == 2
                && g.totalDisponible("\u2003p1\u2003") == 0 && g.buscarOperacion(0) == null);
        comprobar("CP-124 Listas de consulta independientes", g.listarProductos().remove(p)
                && g.listarUbicaciones().remove(t) && g.listarExistencias().size() == 1
                && g.listarProductos().size() == 1 && g.listarUbicaciones().size() == 1);
        comprobar("CP-125 Constructor rechaza movimiento incoherente", rechaza(() -> new IngresoStock(1,
                java.time.LocalDateTime.now(), p, t, 2, 5, 3, "Origen"))
                && rechaza(() -> new RetiroStock(1, java.time.LocalDateTime.now(), p, t, 2, 5, 7, "Destino")));
        comprobar("CP-126 Secuencia reproducible de 1200 operaciones", probarSecuencia());
    }

    /** Oraculo independiente de cantidades, minimos y movimientos; semilla fija. */
    private static boolean probarSecuencia() {
        Inventario g = new Inventario();
        int[][] cantidades = new int[3][3], minimos = new int[3][3];
        for (int i = 0; i < 3; i++) {
            g.registrarProducto(new ProductoMuebleria("P" + i, "Mesa", "Comedor", "Roble", 100, 200));
            g.registrarUbicacion(new Tienda("T" + i, "Tienda", "9-18"));
            java.util.Arrays.fill(minimos[i], 1);
        }
        java.util.Random azar = new java.util.Random(20261205L);
        int movimientos = 0, aceptadas = 0, rechazadas = 0;
        long neto = 0;
        for (int paso = 0; paso < 1200; paso++) {
            int p = azar.nextInt(3), u = azar.nextInt(3), operacion = azar.nextInt(3);
            int cantidad = azar.nextInt(36) - 5, saldo = cantidades[p][u];
            String producto = "P" + p, ubicacion = "T" + u;
            StockUbicacion estado = g.buscarStock(producto, ubicacion);
            int minimoAnterior = minimos[p][u];
            boolean esperada = operacion == 0 ? cantidad > 0 : operacion == 1
                    ? cantidad > 0 && cantidad <= saldo : cantidad >= 0;
            boolean real = switch (operacion) {
                case 0 -> g.ingresar(producto, ubicacion, cantidad, "Prueba");
                case 1 -> g.retirar(producto, ubicacion, cantidad, "Prueba");
                default -> g.configurarStockMinimo(producto, ubicacion, cantidad);
            };
            if (real != esperada) return false;
            if (real) {
                aceptadas++;
                if (operacion == 2) minimos[p][u] = cantidad;
                else {
                    int variacion = operacion == 0 ? cantidad : -cantidad;
                    cantidades[p][u] += variacion; neto += variacion; movimientos++;
                    MovimientoInventario ultimo = g.listarMovimientos().get(movimientos - 1);
                    if (ultimo.getNumero() != movimientos || ultimo.getStockAnterior() != saldo
                            || ultimo.getStockPosterior() != cantidades[p][u] || ultimo.variacionStock() != variacion
                            || !ultimo.getProducto().getCodigo().equals(producto)
                            || !ultimo.getUbicacion().getCodigo().equals(ubicacion)) return false;
                }
            } else {
                rechazadas++;
                if (g.buscarStock(producto, ubicacion) != estado) return false;
            }
            if (estado.getCantidadDisponible() != saldo || estado.getStockMinimo() != minimoAnterior
                    || g.listarMovimientos().size() != movimientos || g.listarExistencias().size() != 9) return false;
            long total = 0;
            for (int a = 0; a < 3; a++) {
                long subtotal = 0;
                for (int b = 0; b < 3; b++) {
                    StockUbicacion s = g.buscarStock("P" + a, "T" + b);
                    if (s.getCantidadDisponible() != cantidades[a][b] || s.getStockMinimo() != minimos[a][b]
                            || s.estaEnAlerta() != (cantidades[a][b] <= minimos[a][b])) return false;
                    subtotal += cantidades[a][b];
                }
                if (g.totalDisponible("P" + a) != subtotal) return false;
                total += subtotal;
            }
            if (total != neto) return false;
        }
        long suma = 0;
        for (MovimientoReportable m : g.listarMovimientosReportables()) suma += m.variacionStock();
        System.out.println("SECUENCIA | semilla=20261205 | pasos=1200 | aceptadas=" + aceptadas
                + " | rechazadas=" + rechazadas + " | movimientos=" + movimientos + " | saldo=" + neto);
        return suma == neto;
    }
}
