package edencontrol;

import java.time.LocalDateTime;

/** Movimiento que incrementa las existencias. */
public class IngresoStock extends MovimientoInventario {
    IngresoStock(long numero, LocalDateTime fechaHora, ProductoMuebleria producto,
            Ubicacion ubicacion, int cantidad, int stockAnterior, int stockPosterior) {
        super(numero, fechaHora, producto, ubicacion, cantidad, stockAnterior, stockPosterior);
        if ((long) stockAnterior + cantidad != stockPosterior) {
            throw new IllegalArgumentException("El ingreso debe incrementar el stock.");
        }
    }

    @Override
    public String getTipo() { return "INGRESO"; }

    @Override
    public String detalle() { return super.detalle() + " | Entrada"; }
}
