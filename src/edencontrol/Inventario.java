package edencontrol;

import java.util.ArrayList;
import java.util.List;

/** Coordinador de aplicacion; no es una entidad comercial adicional. */
public class Inventario {
    private final List<ProductoMuebleria> productos = new ArrayList<>();
    private final List<Ubicacion> ubicaciones = new ArrayList<>();
    private final List<StockUbicacion> existencias = new ArrayList<>();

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
        return s != null && s.ingresar(cantidad);
    }

    public boolean retirar(String producto, String ubicacion, int cantidad) {
        StockUbicacion s = buscarStock(producto, ubicacion);
        return s != null && s.retirar(cantidad);
    }

    public int totalDisponible(String codigoProducto) {
        int total = 0;
        for (StockUbicacion s : existencias) {
            if (codigoProducto != null && s.getProducto().getCodigo().equalsIgnoreCase(codigoProducto.trim())) {
                total += s.getCantidadDisponible();
            }
        }
        return total;
    }

    public List<ProductoMuebleria> listarProductos() { return new ArrayList<>(productos); }
    public List<Ubicacion> listarUbicaciones() { return new ArrayList<>(ubicaciones); }
    public List<StockUbicacion> listarExistencias() { return new ArrayList<>(existencias); }
}
