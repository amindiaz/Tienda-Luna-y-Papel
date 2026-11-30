"use server";

import { redirect } from "next/navigation";
import { pedir } from "../../servidor/backend";
import { requerirRol } from "../../servidor/sesion";
import { rolesDeAccion } from "../../utils/permisos";

export async function enviarMensaje(estadoPrevio, formulario) {
  const valores = Object.fromEntries(
    ["nombre", "correo", "asunto", "texto"].map((campo) => [campo, String(formulario.get(campo) ?? "")])
  );
  const { estado, datos } = await pedir("contacto", "/api/mensajes", { metodo: "POST", cuerpo: valores });
  if (estado === 201) {
    return { exito: "Recibimos tu mensaje. Te responderemos al correo indicado.", valores: {}, campos: {} };
  }
  return {
    valores,
    mensaje: datos?.mensaje ?? "No se pudo enviar el mensaje. Intenta más tarde.",
    campos: datos?.campos ?? {},
  };
}

export async function actualizarMensaje(formulario) {
  const { token } = await requerirRol(rolesDeAccion("gestionarMensajes"), "/admin/mensajes");
  const id = Number(formulario.get("id"));
  const { estado } = await pedir("contacto", "/api/mensajes/" + id, {
    metodo: "PUT",
    token,
    cuerpo: { estado: formulario.get("estado"), nota: String(formulario.get("nota") ?? "") },
  });
  redirect(estado === 200 ? "/admin/mensajes?ok=guardado" : "/admin/mensajes?error=" + estado);
}

export async function eliminarMensaje(formulario) {
  const { token } = await requerirRol(rolesDeAccion("eliminarRegistros"), "/admin/mensajes");
  const id = Number(formulario.get("id"));
  const { estado } = await pedir("contacto", "/api/mensajes/" + id, { metodo: "DELETE", token });
  redirect(estado === 204 ? "/admin/mensajes?ok=eliminado" : "/admin/mensajes?error=" + estado);
}
