package edencontrol;

import java.time.LocalDateTime;

/** Movimiento que incrementa las existencias. */
public class IngresoStock extends MovimientoInventario {
    private final String origen;

    IngresoStock(long numero, LocalDateTime fechaHora, ProductoMuebleria producto,
            Ubicacion ubicacion, int cantidad, int stockAnterior, int stockPosterior) {
        this(numero, fechaHora, producto, ubicacion, cantidad, stockAnterior, stockPosterior,
                "No especificado");
    }

    IngresoStock(long numero, LocalDateTime fechaHora, ProductoMuebleria producto,
            Ubicacion ubicacion, int cantidad, int stockAnterior, int stockPosterior, String origen) {
        super(numero, fechaHora, producto, ubicacion, cantidad, stockAnterior, stockPosterior);
        if ((long) stockAnterior + cantidad != stockPosterior) {
            throw new IllegalArgumentException("El ingreso debe incrementar el stock.");
        }
        this.origen = validarReferencia(origen, "origen");
    }

    public String getOrigen() { return origen; }

    @Override
    public int variacionStock() { return getCantidad(); }

    @Override
    public String getTipo() { return "INGRESO"; }

    @Override
    public String detalle() { return super.detalle() + " | Origen: " + origen + " | Entrada"; }
}
