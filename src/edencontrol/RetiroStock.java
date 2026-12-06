package edencontrol;

import java.time.LocalDateTime;

/** Movimiento que disminuye las existencias. */
public class RetiroStock extends MovimientoInventario {
    private final String destino;

    RetiroStock(long numero, LocalDateTime fechaHora, ProductoMuebleria producto,
            Ubicacion ubicacion, int cantidad, int stockAnterior, int stockPosterior) {
        this(numero, fechaHora, producto, ubicacion, cantidad, stockAnterior, stockPosterior,
                "No especificado");
    }

    RetiroStock(long numero, LocalDateTime fechaHora, ProductoMuebleria producto,
            Ubicacion ubicacion, int cantidad, int stockAnterior, int stockPosterior, String destino) {
        super(numero, fechaHora, producto, ubicacion, cantidad, stockAnterior, stockPosterior);
        if ((long) stockAnterior - cantidad != stockPosterior) {
            throw new IllegalArgumentException("El retiro debe disminuir el stock.");
        }
        this.destino = validarReferencia(destino, "destino");
    }

    public String getDestino() { return destino; }

    @Override
    public int variacionStock() { return -getCantidad(); }

    @Override
    public String getTipo() { return "RETIRO"; }

    @Override
    public String detalle() { return super.detalle() + " | Destino: " + destino + " | Salida"; }
}
