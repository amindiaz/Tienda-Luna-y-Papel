"use server";

import { redirect } from "next/navigation";
import { pedir } from "../../servidor/backend";
import { obtenerSesion, requerirRol } from "../../servidor/sesion";
import { rolesDeAccion } from "../../utils/permisos";

// Se llama desde el formulario de Pedido. No recibe precio ni total: los calcula pedidos-service.
export async function confirmarPedido(datos) {
  const sesion = await obtenerSesion();
  if (!sesion) {
    return { ok: false, mensaje: "Tu sesión venció. Ingresa de nuevo para confirmar el pedido." };
  }
  const { estado, datos: respuesta } = await pedir("pedidos", "/api/pedidos", {
    metodo: "POST",
    token: sesion.token,
    cuerpo: {
      nombre: String(datos.nombre),
      correo: String(datos.correo),
      productoId: String(datos.producto),
      cantidad: Number(datos.cantidad),
      comentario: String(datos.comentario ?? ""),
    },
  });
  if (estado === 201) {
    return { ok: true, numero: respuesta.id, total: respuesta.total };
  }
  return { ok: false, mensaje: respuesta?.mensaje ?? "No se pudo registrar el pedido. Intenta más tarde." };
}

export async function editarPedido(formulario) {
  const { token } = await requerirRol(rolesDeAccion("verSusPedidos"), "/mis-pedidos");
  const id = Number(formulario.get("id"));
  const { estado } = await pedir("pedidos", "/api/pedidos/" + id, {
    metodo: "PUT",
    token,
    cuerpo: {
      nombre: String(formulario.get("nombre") ?? ""),
      correo: String(formulario.get("correo") ?? ""),
      cantidad: Number(formulario.get("cantidad")),
      comentario: String(formulario.get("comentario") ?? ""),
    },
  });
  redirect(estado === 200 ? "/mis-pedidos?ok=guardado" : "/mis-pedidos?error=" + estado);
}

export async function cancelarPedido(formulario) {
  const { token } = await requerirRol(rolesDeAccion("verSusPedidos"), "/mis-pedidos");
  const id = Number(formulario.get("id"));
  const { estado } = await pedir("pedidos", `/api/pedidos/${id}/cancelar`, { metodo: "PATCH", token });
  redirect(estado === 200 ? "/mis-pedidos?ok=cancelado" : "/mis-pedidos?error=" + estado);
}

export async function cambiarEstadoPedido(formulario) {
  const { token } = await requerirRol(rolesDeAccion("gestionarPedidos"), "/admin/pedidos");
  const id = Number(formulario.get("id"));
  const { estado } = await pedir("pedidos", `/api/pedidos/${id}/estado`, {
    metodo: "PATCH",
    token,
    cuerpo: { estado: formulario.get("estado") },
  });
  redirect(estado === 200 ? "/admin/pedidos?ok=guardado" : "/admin/pedidos?error=" + estado);
}

export async function eliminarPedido(formulario) {
  const { token } = await requerirRol(rolesDeAccion("eliminarRegistros"), "/admin/pedidos");
  const id = Number(formulario.get("id"));
  const { estado } = await pedir("pedidos", "/api/pedidos/" + id, { metodo: "DELETE", token });
  redirect(estado === 204 ? "/admin/pedidos?ok=eliminado" : "/admin/pedidos?error=" + estado);
}
