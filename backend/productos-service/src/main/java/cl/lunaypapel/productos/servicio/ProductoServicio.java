package cl.lunaypapel.productos.servicio;

import cl.lunaypapel.comun.errores.ConflictoException;
import cl.lunaypapel.comun.errores.NoEncontradoException;
import cl.lunaypapel.comun.errores.SolicitudInvalidaException;
import cl.lunaypapel.productos.dto.ProductoRespuesta;
import cl.lunaypapel.productos.dto.ProductoSolicitud;
import cl.lunaypapel.productos.modelo.Producto;
import cl.lunaypapel.productos.repositorio.ProductoRepositorio;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ProductoServicio {

    private final ProductoRepositorio productos;
    private final CategoriaServicio categorias;

    public ProductoServicio(ProductoRepositorio productos, CategoriaServicio categorias) {
        this.productos = productos;
        this.categorias = categorias;
    }

    public static String crearId(String nombre) {
        return Normalizer.normalize(nombre, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");
    }

    @Transactional(readOnly = true)
    public List<ProductoRespuesta> listar(String categoria) {
        List<Producto> lista = categoria == null || categoria.isBlank()
                ? productos.findAllByOrderByCreadoEnAscIdAsc()
                : productos.findByCategoriaNombreOrderByCreadoEnAscIdAsc(CategoriaServicio.normalizar(categoria));
        return lista.stream().map(ProductoRespuesta::de).toList();
    }

    @Transactional(readOnly = true)
    public ProductoRespuesta obtener(String id) {
        return ProductoRespuesta.de(buscar(id));
    }

    public ProductoRespuesta crear(ProductoSolicitud datos) {
        return crear(crearId(datos.nombre().trim()), datos);
    }

    /** Permite fijar el id: el catálogo original usa ids que no salen exactos del nombre. */
    public ProductoRespuesta crear(String id, ProductoSolicitud datos) {
        String nombre = datos.nombre().trim();
        if (id.isEmpty()) {
            throw new SolicitudInvalidaException("El nombre debe tener al menos una letra o número");
        }
        if (productos.existsById(id) || productos.existsByNombreIgnoreCase(nombre)) {
            throw new ConflictoException("Ya existe un producto con ese nombre");
        }
        Producto producto = new Producto();
        producto.setId(id);
        copiar(datos, producto);
        return ProductoRespuesta.de(productos.save(producto));
    }

    /** El id no cambia al editar: los pedidos y el inventario lo usan como referencia. */
    public ProductoRespuesta actualizar(String id, ProductoSolicitud datos) {
        Producto producto = buscar(id);
        if (productos.existsByNombreIgnoreCaseAndIdNot(datos.nombre().trim(), id)) {
            throw new ConflictoException("Ya existe un producto con ese nombre");
        }
        copiar(datos, producto);
        return ProductoRespuesta.de(producto);
    }

    public void eliminar(String id) {
        productos.delete(buscar(id));
    }

    private void copiar(ProductoSolicitud datos, Producto producto) {
        producto.setNombre(datos.nombre().trim());
        producto.setCategoria(categorias.obtenerOCrear(datos.categoria()));
        producto.setDescripcion(datos.descripcion().trim());
        producto.setPrecio(datos.precio());
    }

    private Producto buscar(String id) {
        return productos.findById(id).orElseThrow(() -> new NoEncontradoException("No existe ese producto"));
    }
}
