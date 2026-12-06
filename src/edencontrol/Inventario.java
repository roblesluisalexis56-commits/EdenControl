package edencontrol;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Coordinador de aplicacion; no es una entidad comercial adicional. */
public class Inventario {
    private final List<ProductoMuebleria> productos = new ArrayList<>();
    private final List<Ubicacion> ubicaciones = new ArrayList<>();
    private final List<StockUbicacion> existencias = new ArrayList<>();

    private final List<MovimientoInventario> movimientos = new ArrayList<>();

    public boolean registrarUbicacion(Ubicacion ubicacion) {
        if (ubicacion == null || buscarUbicacion(ubicacion.getCodigo()) != null) return false;
        ubicaciones.add(ubicacion);
        for (ProductoMuebleria producto : productos) {
            existencias.add(new StockUbicacion(producto, ubicacion));
        }
        return true;
    }

    public boolean registrarProducto(ProductoMuebleria producto) {
        if (producto == null || buscarProducto(producto.getCodigo()) != null) return false;
        productos.add(producto);
        for (Ubicacion ubicacion : ubicaciones) {
            existencias.add(new StockUbicacion(producto, ubicacion));
        }
        return true;
    }

    public ProductoMuebleria buscarProducto(String codigo) {
        if (codigo == null) return null;
        for (ProductoMuebleria p : productos) {
            if (p.getCodigo().equalsIgnoreCase(codigo.strip())) return p;
        }
        return null;
    }

    public Ubicacion buscarUbicacion(String codigo) {
        if (codigo == null) return null;
        for (Ubicacion u : ubicaciones) {
            if (u.getCodigo().equalsIgnoreCase(codigo.strip())) return u;
        }
        return null;
    }

    public StockUbicacion buscarStock(String codigoProducto, String codigoUbicacion) {
        if (codigoProducto == null || codigoUbicacion == null) return null;
        String producto = codigoProducto.strip();
        String ubicacion = codigoUbicacion.strip();
        for (StockUbicacion s : existencias) {
            if (s.getProducto().getCodigo().equalsIgnoreCase(producto)
                    && s.getUbicacion().getCodigo().equalsIgnoreCase(ubicacion)) {
                return s;
            }
        }
        return null;
    }

    public boolean ingresar(String producto, String ubicacion, int cantidad) {
        return ingresar(producto, ubicacion, cantidad, "No especificado");
    }

    public boolean ingresar(String producto, String ubicacion, int cantidad, String origen) {
        try { origen = MovimientoInventario.validarReferencia(origen, "origen"); }
        catch (IllegalArgumentException e) { return false; }
        StockUbicacion s = buscarStock(producto, ubicacion);
        if (s == null || cantidad <= 0 || cantidad > Integer.MAX_VALUE - s.getCantidadDisponible()) {
            return false;
        }
        int antes = s.getCantidadDisponible();
        IngresoStock movimiento = new IngresoStock(movimientos.size() + 1L, LocalDateTime.now(),
                s.getProducto(), s.getUbicacion(), cantidad, antes, antes + cantidad, origen);
        actualizarExistencia(s, antes + cantidad, movimiento);
        return true;
    }

    public boolean retirar(String producto, String ubicacion, int cantidad) {
        return retirar(producto, ubicacion, cantidad, "No especificado");
    }

    public boolean retirar(String producto, String ubicacion, int cantidad, String destino) {
        try { destino = MovimientoInventario.validarReferencia(destino, "destino"); }
        catch (IllegalArgumentException e) { return false; }
        StockUbicacion s = buscarStock(producto, ubicacion);
        if (s == null || cantidad <= 0 || cantidad > s.getCantidadDisponible()) return false;
        int antes = s.getCantidadDisponible();
        RetiroStock movimiento = new RetiroStock(movimientos.size() + 1L, LocalDateTime.now(),
                s.getProducto(), s.getUbicacion(), cantidad, antes, antes - cantidad, destino);
        actualizarExistencia(s, antes - cantidad, movimiento);
        return true;
    }

    /** Construye el estado nuevo antes de modificar las colecciones internas. */
    private void actualizarExistencia(StockUbicacion anterior, int cantidad,
            MovimientoInventario movimiento) {
        int indice = existencias.indexOf(anterior);
        StockUbicacion nuevo = new StockUbicacion(anterior.getProducto(),
                anterior.getUbicacion(), cantidad, anterior.getStockMinimo());
        movimientos.add(movimiento);
        existencias.set(indice, nuevo);
    }

    /** Cambiar el umbral no cambia unidades ni genera un movimiento. */
    public boolean configurarStockMinimo(String producto, String ubicacion, int minimo) {
        if (minimo < 0) return false;
        StockUbicacion anterior = buscarStock(producto, ubicacion);
        if (anterior == null) return false;
        StockUbicacion nuevo = new StockUbicacion(anterior.getProducto(),
                anterior.getUbicacion(), anterior.getCantidadDisponible(), minimo);
        existencias.set(existencias.indexOf(anterior), nuevo);
        return true;
    }

    public long totalDisponible(String codigoProducto) {
        long total = 0;
        for (StockUbicacion s : existencias) {
            if (codigoProducto != null && s.getProducto().getCodigo().equalsIgnoreCase(codigoProducto.strip())) {
                total += s.getCantidadDisponible();
            }
        }
        return total;
    }

    public List<MovimientoInventario> listarMovimientos() {
        return new ArrayList<>(movimientos);
    }

    public List<MovimientoInventario> buscarMovimientosPorProducto(String codigoProducto) {
        List<MovimientoInventario> resultado = new ArrayList<>();
        if (codigoProducto != null) {
            for (MovimientoInventario m : movimientos) {
                if (m.getProducto().getCodigo().equalsIgnoreCase(codigoProducto.strip())) {
                    resultado.add(m);
                }
            }
        }
        return resultado;
    }

    /** Coleccion heterogenea por contrato: no expone las listas internas. */
    public List<Reportable> listarReportables() {
        List<Reportable> resultado = new ArrayList<>();
        resultado.addAll(productos);
        resultado.addAll(ubicaciones);
        resultado.addAll(existencias);
        resultado.addAll(movimientos);
        return resultado;
    }

    /** Vista de los movimientos mediante el contrato especializado. */
    public List<MovimientoReportable> listarMovimientosReportables() {
        return new ArrayList<>(movimientos);
    }

    /** Busca una operacion por su identificador auditable. */
    public Auditable buscarOperacion(long numero) {
        for (Auditable operacion : movimientos) {
            if (operacion.getNumero() == numero) return operacion;
        }
        return null;
    }

    /** Downcasting solo si la ubicacion pertenece al subtipo solicitado. */
    public Tienda buscarTienda(String codigo) {
        Ubicacion ubicacion = buscarUbicacion(codigo);
        if (ubicacion instanceof Tienda) return (Tienda) ubicacion;
        return null;
    }

    public Almacen buscarAlmacen(String codigo) {
        Ubicacion ubicacion = buscarUbicacion(codigo);
        if (ubicacion instanceof Almacen) return (Almacen) ubicacion;
        return null;
    }

    public List<ProductoMuebleria> listarProductos() { return new ArrayList<>(productos); }
    public List<Ubicacion> listarUbicaciones() { return new ArrayList<>(ubicaciones); }
    public List<StockUbicacion> listarExistencias() { return new ArrayList<>(existencias); }
}
