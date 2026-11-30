package cl.lunaypapel.pedidos.dto;

import cl.lunaypapel.pedidos.modelo.EstadoPedido;
import jakarta.validation.constraints.NotNull;

public record EstadoSolicitud(@NotNull(message = "Indica el estado") EstadoPedido estado) {
}
