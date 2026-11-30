package cl.lunaypapel.productos.dto;

import cl.lunaypapel.productos.modelo.Categoria;

public record CategoriaRespuesta(Long id, String nombre) {
    public static CategoriaRespuesta de(Categoria c) {
        return new CategoriaRespuesta(c.getId(), c.getNombre());
    }
}
