package cl.lunaypapel.productos.dto;

import cl.lunaypapel.productos.modelo.Producto;

public record ProductoRespuesta(String id, String nombre, String categoria, String descripcion, int precio) {
    public static ProductoRespuesta de(Producto p) {
        return new ProductoRespuesta(p.getId(), p.getNombre(), p.getCategoria().getNombre(),
                p.getDescripcion(), p.getPrecio());
    }
}
