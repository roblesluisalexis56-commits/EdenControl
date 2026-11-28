package edencontrol;

import java.time.LocalDateTime;

/** Movimiento que disminuye las existencias. */
public class RetiroStock extends MovimientoInventario {
    RetiroStock(long numero, LocalDateTime fechaHora, ProductoMuebleria producto,
            Ubicacion ubicacion, int cantidad, int stockAnterior, int stockPosterior) {
        super(numero, fechaHora, producto, ubicacion, cantidad, stockAnterior, stockPosterior);
        if ((long) stockAnterior - cantidad != stockPosterior) {
            throw new IllegalArgumentException("El retiro debe disminuir el stock.");
        }
    }

    @Override
    public String getTipo() { return "RETIRO"; }

    @Override
    public String detalle() { return super.detalle() + " | Salida"; }
}
