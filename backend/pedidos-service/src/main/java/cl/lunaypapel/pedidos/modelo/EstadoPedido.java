package cl.lunaypapel.pedidos.modelo;

import java.util.Set;

/** PENDIENTE → EN_PREPARACION → LISTO → ENTREGADO. Se puede cancelar antes de entregar. */
public enum EstadoPedido {
    PENDIENTE, EN_PREPARACION, LISTO, ENTREGADO, CANCELADO;

    public Set<EstadoPedido> siguientes() {
        return switch (this) {
            case PENDIENTE -> Set.of(EN_PREPARACION, CANCELADO);
            case EN_PREPARACION -> Set.of(LISTO, CANCELADO);
            case LISTO -> Set.of(ENTREGADO, CANCELADO);
            case ENTREGADO, CANCELADO -> Set.of();
        };
    }
}
