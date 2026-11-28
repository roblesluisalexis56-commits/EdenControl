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
            if (p.getCodigo().equalsIgnoreCase(codigo.trim())) return p;
        }
        return null;
    }

    public Ubicacion buscarUbicacion(String codigo) {
        if (codigo == null) return null;
        for (Ubicacion u : ubicaciones) {
            if (u.getCodigo().equalsIgnoreCase(codigo.trim())) return u;
        }
        return null;
    }

    public StockUbicacion buscarStock(String codigoProducto, String codigoUbicacion) {
        for (StockUbicacion s : existencias) {
            if (s.getProducto().getCodigo().equalsIgnoreCase(codigoProducto == null ? "" : codigoProducto.trim())
                    && s.getUbicacion().getCodigo().equalsIgnoreCase(codigoUbicacion == null ? "" : codigoUbicacion.trim())) {
                return s;
            }
        }
        return null;
    }

    public boolean ingresar(String producto, String ubicacion, int cantidad) {
        StockUbicacion s = buscarStock(producto, ubicacion);
        if (s == null || cantidad <= 0 || cantidad > Integer.MAX_VALUE - s.getCantidadDisponible()) {
            return false;
        }
        int antes = s.getCantidadDisponible();
        IngresoStock movimiento = new IngresoStock(movimientos.size() + 1L, LocalDateTime.now(),
                s.getProducto(), s.getUbicacion(), cantidad, antes, antes + cantidad);
        if (!s.ingresar(cantidad)) return false;
        movimientos.add(movimiento);
        return true;
    }

    public boolean retirar(String producto, String ubicacion, int cantidad) {
        StockUbicacion s = buscarStock(producto, ubicacion);
        if (s == null || cantidad <= 0 || cantidad > s.getCantidadDisponible()) return false;
        int antes = s.getCantidadDisponible();
        RetiroStock movimiento = new RetiroStock(movimientos.size() + 1L, LocalDateTime.now(),
                s.getProducto(), s.getUbicacion(), cantidad, antes, antes - cantidad);
        if (!s.retirar(cantidad)) return false;
        movimientos.add(movimiento);
        return true;
    }

    public long totalDisponible(String codigoProducto) {
        long total = 0;
        for (StockUbicacion s : existencias) {
            if (codigoProducto != null && s.getProducto().getCodigo().equalsIgnoreCase(codigoProducto.trim())) {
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
                if (m.getProducto().getCodigo().equalsIgnoreCase(codigoProducto.trim())) {
                    resultado.add(m);
                }
            }
        }
        return resultado;
    }

    public List<ProductoMuebleria> listarProductos() { return new ArrayList<>(productos); }
    public List<Ubicacion> listarUbicaciones() { return new ArrayList<>(ubicaciones); }
    public List<StockUbicacion> listarExistencias() { return new ArrayList<>(existencias); }
}
