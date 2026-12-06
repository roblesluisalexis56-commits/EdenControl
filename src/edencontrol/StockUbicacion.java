package edencontrol;

/** Estado de cantidades inalterables para un producto y una ubicacion. */
public final class StockUbicacion implements Reportable {
    public static final int STOCK_MINIMO_PREDETERMINADO = 1;
    private final ProductoMuebleria producto;
    private final Ubicacion ubicacion;
    private final int cantidadDisponible;
    private final int stockMinimo;

    StockUbicacion(ProductoMuebleria producto, Ubicacion ubicacion) {
        this(producto, ubicacion, 0, STOCK_MINIMO_PREDETERMINADO);
    }

    StockUbicacion(ProductoMuebleria producto, Ubicacion ubicacion,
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

    public boolean estaEnAlerta() { return cantidadDisponible <= stockMinimo; }
    @Override
    public String generarReporte() {
        return producto.getCodigo() + " | " + ubicacion.getCodigo()
                + " | Disponible: " + cantidadDisponible + " | Minimo: " + stockMinimo
                + (estaEnAlerta() ? " | ALERTA" : " | NORMAL");
    }
}
