package cl.lunaypapel.productos.servicio;

import cl.lunaypapel.comun.errores.ConflictoException;
import cl.lunaypapel.comun.errores.NoEncontradoException;
import cl.lunaypapel.productos.dto.CategoriaRespuesta;
import cl.lunaypapel.productos.modelo.Categoria;
import cl.lunaypapel.productos.repositorio.CategoriaRepositorio;
import cl.lunaypapel.productos.repositorio.ProductoRepositorio;
import java.util.List;
import java.util.Locale;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CategoriaServicio {

    private final CategoriaRepositorio categorias;
    private final ProductoRepositorio productos;

    public CategoriaServicio(CategoriaRepositorio categorias, ProductoRepositorio productos) {
        this.categorias = categorias;
        this.productos = productos;
    }

    /** Las categorías se guardan en mayúsculas para no duplicar "Escritura" y "ESCRITURA". */
    static String normalizar(String nombre) {
        return nombre.trim().toUpperCase(Locale.forLanguageTag("es-CL"));
    }

    @Transactional(readOnly = true)
    public List<CategoriaRespuesta> listar() {
        return categorias.findAll(Sort.by("nombre")).stream().map(CategoriaRespuesta::de).toList();
    }

    @Transactional(readOnly = true)
    public CategoriaRespuesta obtener(Long id) {
        return CategoriaRespuesta.de(buscar(id));
    }

    public CategoriaRespuesta crear(String nombre) {
        String normalizado = normalizar(nombre);
        if (categorias.existsByNombre(normalizado)) {
            throw new ConflictoException("Ya existe esa categoría");
        }
        return CategoriaRespuesta.de(categorias.save(new Categoria(normalizado)));
    }

    public CategoriaRespuesta actualizar(Long id, String nombre) {
        Categoria categoria = buscar(id);
        String normalizado = normalizar(nombre);
        if (!normalizado.equals(categoria.getNombre()) && categorias.existsByNombre(normalizado)) {
            throw new ConflictoException("Ya existe esa categoría");
        }
        categoria.setNombre(normalizado);
        return CategoriaRespuesta.de(categoria);
    }

    public void eliminar(Long id) {
        Categoria categoria = buscar(id);
        if (productos.existsByCategoriaId(id)) {
            throw new ConflictoException("La categoría tiene productos: muévelos o elimínalos primero");
        }
        categorias.delete(categoria);
    }

    public Categoria obtenerOCrear(String nombre) {
        String normalizado = normalizar(nombre);
        return categorias.findByNombre(normalizado)
                .orElseGet(() -> categorias.save(new Categoria(normalizado)));
    }

    private Categoria buscar(Long id) {
        return categorias.findById(id).orElseThrow(() -> new NoEncontradoException("No existe esa categoría"));
    }
}
