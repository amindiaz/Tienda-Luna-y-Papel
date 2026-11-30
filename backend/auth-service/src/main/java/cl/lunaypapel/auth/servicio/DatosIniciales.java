package cl.lunaypapel.auth.servicio;

import cl.lunaypapel.auth.modelo.Rol;
import cl.lunaypapel.auth.repositorio.UsuarioRepositorio;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

/** Crea las cuentas de prueba definidas en .env, una por rol, si todavía no existen. */
@Component
public class DatosIniciales implements CommandLineRunner {

    private final UsuarioRepositorio usuarios;
    private final UsuarioServicio servicio;
    private final Environment entorno;

    public DatosIniciales(UsuarioRepositorio usuarios, UsuarioServicio servicio, Environment entorno) {
        this.usuarios = usuarios;
        this.servicio = servicio;
        this.entorno = entorno;
    }

    @Override
    public void run(String... args) {
        crear("admin", "Administración Luna", Rol.ADMIN);
        crear("vendedor", "Vendedor Luna", Rol.VENDEDOR);
        crear("cliente", "Cliente de Prueba", Rol.CLIENTE);
    }

    private void crear(String prefijo, String nombre, Rol rol) {
        String correo = entorno.getProperty("app.usuarios-iniciales." + prefijo + "-correo", "");
        String clave = entorno.getProperty("app.usuarios-iniciales." + prefijo + "-clave", "");
        if (!correo.isBlank() && !clave.isBlank()
                && !usuarios.existsByCorreo(UsuarioServicio.normalizar(correo))) {
            servicio.crearUsuario(nombre, correo, clave, rol);
        }
    }
}
