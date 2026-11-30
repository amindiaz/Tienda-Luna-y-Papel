package cl.lunaypapel.inventario.dto;

import cl.lunaypapel.inventario.modelo.Movimiento;
import cl.lunaypapel.inventario.modelo.TipoMovimiento;
import java.time.Instant;

public record MovimientoRespuesta(TipoMovimiento tipo, int cambio, int cantidadResultante, String origen,
                                  Instant fecha) {
    public static MovimientoRespuesta de(Movimiento m) {
        return new MovimientoRespuesta(m.getTipo(), m.getCambio(), m.getCantidadResultante(), m.getOrigen(),
                m.getFecha());
    }
}
