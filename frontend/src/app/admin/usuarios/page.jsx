import Avisos from "../../../components/Avisos";
import Boton from "../../../components/Boton";
import BotonConfirmar from "../../../components/BotonConfirmar";
import Mensaje from "../../../components/Mensaje";
import Titulo from "../../../components/Titulo";
import { leer } from "../../../servidor/backend";
import { requerirRol } from "../../../servidor/sesion";
import { rolesDeAccion } from "../../../utils/permisos";
import { crearUsuario, editarUsuario, eliminarUsuario } from "../../acciones/usuarios";

function CamposUsuario({ usuario }) {
  return (
    <>
      <label className="etiqueta">
        Nombre
        <input name="nombre" type="text" minLength={3} maxLength={80} className="campo" defaultValue={usuario?.nombre} required />
      </label>
      <label className="etiqueta">
        Correo
        <input name="correo" type="email" maxLength={120} className="campo" defaultValue={usuario?.correo} required />
      </label>
      <label className="etiqueta">
        {usuario ? "Nueva contraseña (opcional)" : "Contraseña"}
        <input name="clave" type="password" minLength={8} maxLength={72} autoComplete="new-password" className="campo" required={!usuario} />
      </label>
      <label className="etiqueta">
        Rol
        <select name="rol" className="campo" defaultValue={usuario?.rol ?? "CLIENTE"}>
          <option value="CLIENTE">CLIENTE</option>
          <option value="VENDEDOR">VENDEDOR</option>
          <option value="ADMIN">ADMIN</option>
        </select>
      </label>
      <label className="flex min-h-11 items-center gap-2 font-bold">
        <input name="activo" type="checkbox" defaultChecked={usuario?.activo ?? true} /> Cuenta activa
      </label>
    </>
  );
}

export default async function Usuarios({ searchParams }) {
  const sesion = await requerirRol(rolesDeAccion("gestionarUsuarios"), "/admin/usuarios");
  const { ok, error } = await searchParams;
  const usuarios = await leer("auth", "/api/usuarios", sesion.token);

  return (
    <>
      <Titulo sobretitulo="Administración" titulo="Usuarios y roles">
        <p>Solo administradores. Cambiar el rol o desactivar una cuenta cierra sus sesiones.</p>
      </Titulo>

      <section className="px-4 py-8 md:px-8 md:py-12">
        <Avisos ok={ok} error={error} />
        {usuarios === null && <Mensaje tipo="error">No se pudieron cargar los usuarios.</Mensaje>}
        <div className="grid gap-6 md:grid-cols-2">
          {usuarios?.map((usuario) => (
            <article className="border border-[tan] bg-white p-5" key={usuario.id}>
              <h2 className="text-xl">{usuario.nombre}</h2>
              <p>
                {usuario.correo}
                <br />
                <strong>{usuario.rol}</strong> · {usuario.activo ? "Activa" : "Desactivada"}
              </p>
              <details>
                <summary className="min-h-11 cursor-pointer font-bold">Editar</summary>
                <form action={editarUsuario} className="mt-2 grid gap-3" key={JSON.stringify(usuario)}>
                  <input type="hidden" name="id" value={usuario.id} />
                  <CamposUsuario usuario={usuario} />
                  <div>
                    <Boton tipo="submit">Guardar cambios</Boton>
                  </div>
                </form>
              </details>
              {usuario.id !== sesion.usuario.id && (
                <form action={eliminarUsuario} className="mt-3">
                  <input type="hidden" name="id" value={usuario.id} />
                  <BotonConfirmar pregunta={`¿Eliminar la cuenta de ${usuario.nombre}?`}>Eliminar</BotonConfirmar>
                </form>
              )}
            </article>
          ))}
        </div>

        <h2 className="mb-3 mt-10">Crear usuario</h2>
        <form action={crearUsuario} className="grid gap-3 border-t-[6px] border-dorado bg-white p-6 md:grid-cols-2">
          <CamposUsuario />
          <div className="md:col-span-2">
            <Boton tipo="submit">Crear usuario</Boton>
          </div>
        </form>
      </section>
    </>
  );
}
