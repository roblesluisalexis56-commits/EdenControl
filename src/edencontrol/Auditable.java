package edencontrol;

import java.time.LocalDateTime;

/** Contrato de identificacion temporal y numerica de una operacion. */
public interface Auditable {
    long getNumero();
    LocalDateTime getFechaHora();
}
