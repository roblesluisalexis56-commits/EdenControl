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
        comprobar("CP-01 Ubicacion valida", g.registrarUbicacion(new Ubicacion("T1", "Tienda 1", "Tienda")));
        comprobar("CP-02 Ubicacion duplicada rechazada", !g.registrarUbicacion(new Ubicacion("t1", "Repetida", "Tienda")));
        g.registrarUbicacion(new Ubicacion("T2", "Tienda 2", "Tienda"));
        g.registrarUbicacion(new Ubicacion("ALM", "Almacen", "Almacen"));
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
        try { g.buscarStock("ROP-001", "T1").setStockMinimo(-1); invalido = false; }
        catch (IllegalArgumentException e) { invalido = true; }
        comprobar("CP-15 Minimo negativo rechazado", invalido);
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
        System.out.println("TOTAL: " + (aprobadas + fallidas) + " | CUMPLE: " + aprobadas + " | FALLA: " + fallidas);
        if (fallidas > 0) System.exit(1);
    }
}
