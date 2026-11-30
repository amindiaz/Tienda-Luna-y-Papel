"use server";

import { redirect } from "next/navigation";
import { pedir } from "../../servidor/backend";
import { requerirRol } from "../../servidor/sesion";
import { rolesDeAccion } from "../../utils/permisos";

const pagina = "/admin/usuarios";

function leerUsuario(formulario) {
  return {
    nombre: String(formulario.get("nombre") ?? ""),
    correo: String(formulario.get("correo") ?? ""),
    clave: String(formulario.get("clave") ?? ""),
    rol: String(formulario.get("rol") ?? ""),
    activo: formulario.get("activo") === "on",
  };
}

export async function crearUsuario(formulario) {
  const { token } = await requerirRol(rolesDeAccion("gestionarUsuarios"), pagina);
  const { estado } = await pedir("auth", "/api/usuarios", { metodo: "POST", token, cuerpo: leerUsuario(formulario) });
  redirect(pagina + (estado === 201 ? "?ok=creado" : "?error=" + estado));
}

export async function editarUsuario(formulario) {
  const { token } = await requerirRol(rolesDeAccion("gestionarUsuarios"), pagina);
  const id = Number(formulario.get("id"));
  const { estado } = await pedir("auth", "/api/usuarios/" + id, {
    metodo: "PUT",
    token,
    cuerpo: leerUsuario(formulario),
  });
  redirect(pagina + (estado === 200 ? "?ok=guardado" : "?error=" + estado));
}

export async function eliminarUsuario(formulario) {
  const { token } = await requerirRol(rolesDeAccion("gestionarUsuarios"), pagina);
  const id = Number(formulario.get("id"));
  const { estado } = await pedir("auth", "/api/usuarios/" + id, { metodo: "DELETE", token });
  redirect(pagina + (estado === 204 ? "?ok=eliminado" : "?error=" + estado));
}
