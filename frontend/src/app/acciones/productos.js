"use server";

import { redirect } from "next/navigation";
import { pedir } from "../../servidor/backend";
import { requerirRol } from "../../servidor/sesion";
import { rolesDeAccion } from "../../utils/permisos";
import { validarProductoNuevo } from "../../utils/validacionesProducto";

const pagina = "/admin/productos";

function leerProducto(formulario) {
  const datos = Object.fromEntries(
    ["nombre", "categoria", "descripcion", "precio"].map((campo) => [campo, String(formulario.get(campo) ?? "")])
  );
  if (Object.keys(validarProductoNuevo(datos)).length > 0) {
    redirect(pagina + "?error=400");
  }
  return { ...datos, precio: Number(datos.precio) };
}

export async function crearProducto(formulario) {
  const { token } = await requerirRol(rolesDeAccion("gestionarProductos"), pagina);
  const producto = leerProducto(formulario);
  const creado = await pedir("productos", "/api/productos", { metodo: "POST", token, cuerpo: producto });
  if (creado.estado !== 201) {
    redirect(pagina + "?error=" + creado.estado);
  }
  const stock = await pedir("inventario", "/api/inventario", {
    metodo: "POST",
    token,
    cuerpo: { productoId: creado.datos.id, cantidad: Number(formulario.get("stock")), stockMinimo: 5 },
  });
  redirect(pagina + (stock.estado === 201 ? "?ok=creado" : "?error=sinstock"));
}

export async function editarProducto(formulario) {
  const { token } = await requerirRol(rolesDeAccion("gestionarProductos"), pagina);
  const id = encodeURIComponent(String(formulario.get("id") ?? ""));
  const producto = leerProducto(formulario);
  const { estado } = await pedir("productos", "/api/productos/" + id, { metodo: "PUT", token, cuerpo: producto });
  redirect(pagina + (estado === 200 ? "?ok=guardado" : "?error=" + estado));
}

export async function eliminarProducto(formulario) {
  const { token } = await requerirRol(rolesDeAccion("gestionarProductos"), pagina);
  const id = encodeURIComponent(String(formulario.get("id") ?? ""));
  const { estado } = await pedir("productos", "/api/productos/" + id, { metodo: "DELETE", token });
  redirect(pagina + (estado === 204 ? "?ok=eliminado" : "?error=" + estado));
}
