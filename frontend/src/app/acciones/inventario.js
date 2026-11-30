"use server";

import { redirect } from "next/navigation";
import { pedir } from "../../servidor/backend";
import { requerirRol } from "../../servidor/sesion";
import { rolesDeAccion } from "../../utils/permisos";

const pagina = "/admin/inventario";

export async function guardarStock(formulario) {
  const { token } = await requerirRol(rolesDeAccion("gestionarInventario"), pagina);
  const productoId = String(formulario.get("productoId") ?? "");
  const cuerpo = {
    cantidad: Number(formulario.get("cantidad")),
    stockMinimo: Number(formulario.get("stockMinimo")),
  };
  const nuevo = formulario.get("nuevo") === "si";
  const { estado } = nuevo
    ? await pedir("inventario", "/api/inventario", { metodo: "POST", token, cuerpo: { productoId, ...cuerpo } })
    : await pedir("inventario", "/api/inventario/" + encodeURIComponent(productoId), { metodo: "PUT", token, cuerpo });
  redirect(pagina + (estado === 200 || estado === 201 ? "?ok=guardado" : "?error=" + estado));
}

export async function eliminarStock(formulario) {
  const { token } = await requerirRol(rolesDeAccion("eliminarRegistros"), pagina);
  const productoId = encodeURIComponent(String(formulario.get("productoId") ?? ""));
  const { estado } = await pedir("inventario", "/api/inventario/" + productoId, { metodo: "DELETE", token });
  redirect(pagina + (estado === 204 ? "?ok=eliminado" : "?error=" + estado));
}
