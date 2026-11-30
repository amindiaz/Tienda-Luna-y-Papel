package cl.lunaypapel.productos.servicio;

import cl.lunaypapel.productos.dto.ProductoSolicitud;
import cl.lunaypapel.productos.repositorio.CategoriaRepositorio;
import cl.lunaypapel.productos.repositorio.ProductoRepositorio;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Catálogo original de Luna y Papel, solo si la base de datos está vacía. */
@Component
public class DatosIniciales implements CommandLineRunner {

    private final ProductoRepositorio productos;
    private final CategoriaRepositorio categorias;
    private final ProductoServicio servicio;

    public DatosIniciales(ProductoRepositorio productos, CategoriaRepositorio categorias,
                          ProductoServicio servicio) {
        this.productos = productos;
        this.categorias = categorias;
        this.servicio = servicio;
    }

    @Override
    public void run(String... args) {
        if (productos.count() > 0 || categorias.count() > 0) {
            return;
        }
        servicio.crear("cuaderno-punteado", new ProductoSolicitud("Cuaderno Punteado", "CUADERNOS",
                "80 hojas, tapa dura y elástico de cierre.", 6990));
        servicio.crear("set-destacadores", new ProductoSolicitud("Set de Destacadores", "ESCRITURA",
                "Seis colores suaves con punta biselada.", 4500));
        servicio.crear("planificador-semanal", new ProductoSolicitud("Planificador Semanal", "ORGANIZACIÓN",
                "50 hojas desprendibles para organizar cada semana.", 5990));
        servicio.crear("estuche-tela", new ProductoSolicitud("Estuche de Tela", "ACCESORIOS",
                "Estuche liviano con cierre y dos compartimentos.", 7500));
    }
}
