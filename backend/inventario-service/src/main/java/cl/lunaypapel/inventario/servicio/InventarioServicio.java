package cl.lunaypapel.inventario.servicio;

import cl.lunaypapel.comun.errores.ConflictoException;
import cl.lunaypapel.comun.errores.NoEncontradoException;
import cl.lunaypapel.comun.errores.SolicitudInvalidaException;
import cl.lunaypapel.inventario.dto.MovimientoRespuesta;
import cl.lunaypapel.inventario.dto.StockRespuesta;
import cl.lunaypapel.inventario.modelo.Movimiento;
import cl.lunaypapel.inventario.modelo.Reserva;
import cl.lunaypapel.inventario.modelo.Stock;
import cl.lunaypapel.inventario.modelo.TipoMovimiento;
import cl.lunaypapel.inventario.repositorio.MovimientoRepositorio;
import cl.lunaypapel.inventario.repositorio.ReservaRepositorio;
import cl.lunaypapel.inventario.repositorio.StockRepositorio;
import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class InventarioServicio {

    private final StockRepositorio stocks;
    private final ReservaRepositorio reservas;
    private final MovimientoRepositorio movimientos;

    public InventarioServicio(StockRepositorio stocks, ReservaRepositorio reservas,
                              MovimientoRepositorio movimientos) {
        this.stocks = stocks;
        this.reservas = reservas;
        this.movimientos = movimientos;
    }

    @Transactional(readOnly = true)
    public List<StockRespuesta> listar() {
        return stocks.findAll(Sort.by("productoId")).stream().map(StockRespuesta::de).toList();
    }

    @Transactional(readOnly = true)
    public StockRespuesta obtener(String productoId) {
        return StockRespuesta.de(stocks.findById(productoId).orElseThrow(this::sinStock));
    }

    @Transactional(readOnly = true)
    public List<MovimientoRespuesta> historial(String productoId) {
        return movimientos.findTop50ByProductoIdOrderByIdDesc(productoId).stream()
                .map(MovimientoRespuesta::de).toList();
    }

    public StockRespuesta crear(String productoId, int cantidad, int stockMinimo, String origen) {
        if (stocks.existsById(productoId)) {
            throw new ConflictoException("Ese producto ya tiene un registro de stock");
        }
        Stock stock = new Stock();
        stock.setProductoId(productoId);
        stock.setCantidad(cantidad);
        stock.setStockMinimo(stockMinimo);
        Stock guardado = stocks.save(stock);
        anotar(productoId, TipoMovimiento.ALTA, cantidad, cantidad, origen);
        return StockRespuesta.de(guardado);
    }

    public StockRespuesta ajustar(String productoId, int cantidad, int stockMinimo, String origen) {
        Stock stock = stocks.bloquear(productoId).orElseThrow(this::sinStock);
        int cambio = cantidad - stock.getCantidad();
        stock.setCantidad(cantidad);
        stock.setStockMinimo(stockMinimo);
        stock.setActualizadoEn(Instant.now());
        if (cambio != 0) {
            anotar(productoId, TipoMovimiento.AJUSTE, cambio, cantidad, origen);
        }
        return StockRespuesta.de(stock);
    }

    public void eliminar(String productoId) {
        stocks.delete(stocks.bloquear(productoId).orElseThrow(this::sinStock));
    }

    public void eliminarSiExiste(String productoId) {
        stocks.bloquear(productoId).ifPresent(stocks::delete);
    }

    /**
     * Deja apartadas exactamente "cantidad" unidades para la referencia. Repetir la misma llamada
     * no descuenta dos veces, así que pedidos-service puede reintentar sin riesgo.
     */
    public void reservar(String referencia, String productoId, int cantidad) {
        Stock stock = stocks.bloquear(productoId)
                .orElseThrow(() -> new ConflictoException("El producto no tiene stock disponible"));
        Reserva reserva = reservas.findById(referencia).orElse(null);
        if (reserva != null && !reserva.getProductoId().equals(productoId)) {
            throw new SolicitudInvalidaException("La reserva pertenece a otro producto");
        }
        int apartado = reserva == null ? 0 : reserva.getCantidad();
        int diferencia = cantidad - apartado;
        if (diferencia == 0) {
            return;
        }
        if (diferencia > stock.getCantidad()) {
            throw new ConflictoException("Stock insuficiente: quedan " + stock.getCantidad() + " unidades");
        }
        if (reserva == null) {
            reserva = new Reserva();
            reserva.setReferencia(referencia);
            reserva.setProductoId(productoId);
        }
        reserva.setCantidad(cantidad);
        reserva.setActualizadaEn(Instant.now());
        reservas.save(reserva);
        mover(stock, diferencia > 0 ? TipoMovimiento.RESERVA : TipoMovimiento.LIBERACION, -diferencia, referencia);
    }

    /** Devuelve al stock lo apartado. Si la referencia no existe, no hace nada. */
    public void liberar(String referencia) {
        reservas.findById(referencia).ifPresent(reserva -> {
            stocks.bloquear(reserva.getProductoId()).ifPresent(stock ->
                    mover(stock, TipoMovimiento.LIBERACION, reserva.getCantidad(), referencia));
            reservas.delete(reserva);
        });
    }

    private void mover(Stock stock, TipoMovimiento tipo, int cambio, String origen) {
        stock.setCantidad(stock.getCantidad() + cambio);
        stock.setActualizadoEn(Instant.now());
        anotar(stock.getProductoId(), tipo, cambio, stock.getCantidad(), origen);
    }

    private void anotar(String productoId, TipoMovimiento tipo, int cambio, int resultante, String origen) {
        Movimiento movimiento = new Movimiento();
        movimiento.setProductoId(productoId);
        movimiento.setTipo(tipo);
        movimiento.setCambio(cambio);
        movimiento.setCantidadResultante(resultante);
        movimiento.setOrigen(origen);
        movimientos.save(movimiento);
    }

    private NoEncontradoException sinStock() {
        return new NoEncontradoException("Ese producto no tiene registro de stock");
    }
}
