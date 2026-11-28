package edencontrol;

/** Existencia de una variante especifica en un lugar determinado. */
public class StockUbicacion {
    public static final int STOCK_MINIMO_PREDETERMINADO = 1;
    private final ProductoMuebleria producto;
    private final Ubicacion ubicacion;
    private int cantidadDisponible;
    private int stockMinimo;

    public StockUbicacion(ProductoMuebleria producto, Ubicacion ubicacion) {
        this(producto, ubicacion, 0, STOCK_MINIMO_PREDETERMINADO);
    }

    public StockUbicacion(ProductoMuebleria producto, Ubicacion ubicacion,
                          int cantidadInicial, int stockMinimo) {
        if (producto == null || ubicacion == null) {
            throw new IllegalArgumentException("Producto y ubicacion son obligatorios.");
        }
        if (cantidadInicial < 0 || stockMinimo < 0) {
            throw new IllegalArgumentException("El stock inicial y minimo no pueden ser negativos.");
        }
        this.producto = producto;
        this.ubicacion = ubicacion;
        this.cantidadDisponible = cantidadInicial;
        this.stockMinimo = stockMinimo;
    }

    public ProductoMuebleria getProducto() { return producto; }
    public Ubicacion getUbicacion() { return ubicacion; }
    public int getCantidadDisponible() { return cantidadDisponible; }
    public int getStockMinimo() { return stockMinimo; }

    public void setStockMinimo(int minimo) {
        if (minimo < 0) throw new IllegalArgumentException("El minimo no puede ser negativo.");
        this.stockMinimo = minimo;
    }

    public boolean ingresar(int cantidad) {
        if (cantidad <= 0 || cantidad > Integer.MAX_VALUE - cantidadDisponible) return false;
        cantidadDisponible += cantidad;
        return true;
    }

    public boolean retirar(int cantidad) {
        if (cantidad <= 0 || cantidad > cantidadDisponible) return false;
        cantidadDisponible -= cantidad;
        return true;
    }

    public boolean estaEnAlerta() { return cantidadDisponible <= stockMinimo; }
}
