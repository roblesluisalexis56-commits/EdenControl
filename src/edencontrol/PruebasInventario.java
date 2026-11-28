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
        System.out.println("--------------------------------");
        System.out.println("TOTAL: " + (aprobadas + fallidas) + " | CUMPLE: " + aprobadas + " | FALLA: " + fallidas);
        if (fallidas > 0) System.exit(1);
    }
}
