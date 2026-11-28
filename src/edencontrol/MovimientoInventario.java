package edencontrol;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Registro no editable de una operacion de inventario. */
public class MovimientoInventario {
    private final long numero;
    private final LocalDateTime fechaHora;
    private final ProductoMuebleria producto;
    private final Ubicacion ubicacion;
    private final int cantidad;
    private final int stockAnterior;
    private final int stockPosterior;

    protected MovimientoInventario(long numero, LocalDateTime fechaHora,
            ProductoMuebleria producto, Ubicacion ubicacion, int cantidad,
            int stockAnterior, int stockPosterior) {
        if (numero <= 0 || fechaHora == null || producto == null || ubicacion == null
                || cantidad <= 0 || stockAnterior < 0 || stockPosterior < 0
                || Math.abs((long) stockPosterior - stockAnterior) != cantidad) {
            throw new IllegalArgumentException("Datos de movimiento invalidos.");
        }
        this.numero = numero;
        this.fechaHora = fechaHora;
        this.producto = producto;
        this.ubicacion = ubicacion;
        this.cantidad = cantidad;
        this.stockAnterior = stockAnterior;
        this.stockPosterior = stockPosterior;
    }

    public long getNumero() { return numero; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public ProductoMuebleria getProducto() { return producto; }
    public Ubicacion getUbicacion() { return ubicacion; }
    public int getCantidad() { return cantidad; }
    public int getStockAnterior() { return stockAnterior; }
    public int getStockPosterior() { return stockPosterior; }
    public String getTipo() { return "MOVIMIENTO"; }

    protected String datosBase() {
        return String.format("%04d | %s | %-8s | %-8s | %-6s | %d | %d -> %d",
                numero, fechaHora.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")),
                getTipo(), producto.getCodigo(), ubicacion.getCodigo(), cantidad,
                stockAnterior, stockPosterior);
    }

    public String detalle() { return datosBase(); }
}
