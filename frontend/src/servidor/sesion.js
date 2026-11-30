import { cache } from "react";
import { cookies } from "next/headers";
import { redirect } from "next/navigation";
import { pedir } from "./backend";
import { cookieAcceso, cookieRefresco, opcionesCookie } from "../utils/cookies";

export async function guardarSesion(tokens) {
  const almacen = await cookies();
  almacen.set(cookieAcceso, tokens.tokenAcceso, opcionesCookie(tokens.expiraEnSegundos));
  almacen.set(cookieRefresco, tokens.tokenRefresco, opcionesCookie(tokens.refrescoExpiraEnSegundos));
}

export async function terminarSesion() {
  const almacen = await cookies();
  const refresco = almacen.get(cookieRefresco)?.value;
  if (refresco) {
    await pedir("auth", "/api/auth/logout", { metodo: "POST", cuerpo: { tokenRefresco: refresco } });
  }
  almacen.delete(cookieAcceso);
  almacen.delete(cookieRefresco);
}

// La sesión se confirma con auth-service, que verifica la firma y que la cuenta siga activa.
// cache() evita repetir la consulta dentro de una misma petición.
export const obtenerSesion = cache(async () => {
  const almacen = await cookies();
  const token = almacen.get(cookieAcceso)?.value;
  if (!token) {
    return null;
  }
  const { estado, datos } = await pedir("auth", "/api/auth/yo", { token });
  return estado === 200 ? { token, usuario: datos } : null;
});

export async function requerirRol(roles, volver = "/") {
  const sesion = await obtenerSesion();
  if (!sesion) {
    redirect("/ingresar?volver=" + encodeURIComponent(volver));
  }
  if (!roles.includes(sesion.usuario.rol)) {
    redirect("/sin-permiso");
  }
  return sesion;
}
