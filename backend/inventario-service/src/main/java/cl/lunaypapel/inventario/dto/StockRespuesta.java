package cl.lunaypapel.inventario.dto;

import cl.lunaypapel.inventario.modelo.Stock;
import java.time.Instant;

public record StockRespuesta(String productoId, int cantidad, int stockMinimo, boolean bajoMinimo,
                             Instant actualizadoEn) {
    public static StockRespuesta de(Stock s) {
        return new StockRespuesta(s.getProductoId(), s.getCantidad(), s.getStockMinimo(),
                s.getCantidad() <= s.getStockMinimo(), s.getActualizadoEn());
    }
}
