import Avisos from "../../../components/Avisos";
import Boton from "../../../components/Boton";
import BotonConfirmar from "../../../components/BotonConfirmar";
import Mensaje from "../../../components/Mensaje";
import Titulo from "../../../components/Titulo";
import { leer } from "../../../servidor/backend";
import { requerirRol } from "../../../servidor/sesion";
import { formatearFecha, nombresEstado } from "../../../utils/formatos";
import { puede, rolesDeAccion } from "../../../utils/permisos";
import { actualizarMensaje, eliminarMensaje } from "../../acciones/contacto";

export default async function Mensajes({ searchParams }) {
  const { token, usuario } = await requerirRol(rolesDeAccion("gestionarMensajes"), "/admin/mensajes");
  const { ok, error } = await searchParams;
  const mensajes = await leer("contacto", "/api/mensajes", token);

  return (
    <>
      <Titulo sobretitulo="Administración" titulo="Mensajes de contacto">
        <p>Marca el avance de cada consulta. La nota es interna.</p>
      </Titulo>

      <section className="px-4 py-8 md:px-8 md:py-12">
        <Avisos ok={ok} error={error} />
        {mensajes === null && <Mensaje tipo="error">No se pudieron cargar los mensajes.</Mensaje>}
        {mensajes?.length === 0 && <p>No hay mensajes.</p>}
        <div className="grid gap-6">
          {mensajes?.map((mensaje) => (
            <article className="border border-[tan] bg-white p-5" key={mensaje.id}>
              <p className="texto-pequeno">
                {formatearFecha(mensaje.creadoEn)} · {nombresEstado[mensaje.estado]}
              </p>
              <h2 className="text-xl">{mensaje.asunto}</h2>
              <p>{mensaje.nombre} ({mensaje.correo})</p>
              <p className="whitespace-pre-wrap break-words">{mensaje.texto}</p>
              <form action={actualizarMensaje} className="grid gap-3 md:grid-cols-[12rem_1fr_auto] md:items-end" key={mensaje.estado + mensaje.nota}>
                <input type="hidden" name="id" value={mensaje.id} />
                <label className="etiqueta">
                  Estado
                  <select name="estado" className="campo" defaultValue={mensaje.estado}>
                    <option value="NUEVO">Nuevo</option>
                    <option value="LEIDO">Leído</option>
                    <option value="RESPONDIDO">Respondido</option>
                  </select>
                </label>
                <label className="etiqueta">
                  Nota interna
                  <input name="nota" type="text" maxLength={500} className="campo" defaultValue={mensaje.nota ?? ""} />
                </label>
                <Boton tipo="submit">Guardar</Boton>
              </form>
              {puede(usuario.rol, "eliminarRegistros") && (
                <form action={eliminarMensaje} className="mt-3">
                  <input type="hidden" name="id" value={mensaje.id} />
                  <BotonConfirmar pregunta="¿Eliminar este mensaje? No se puede deshacer.">Eliminar</BotonConfirmar>
                </form>
              )}
            </article>
          ))}
        </div>
      </section>
    </>
  );
}
