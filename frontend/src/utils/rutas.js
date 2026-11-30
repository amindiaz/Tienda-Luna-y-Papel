import { esPersonal, puedeEntrar } from "./permisos";

// Solo se acepta volver a una ruta del propio sitio (evita redirecciones a otras páginas).
export function rutaSegura(destino) {
  if (typeof destino !== "string" || !/^\/(?![/\\])[^\\\s]*$/.test(destino)) {
    return "";
  }
  return destino;
}

export function destinoTrasIngresar(rol, volver) {
  const ruta = rutaSegura(volver);
  if (ruta && puedeEntrar(rol, ruta.split("?")[0])) {
    return ruta;
  }
  return esPersonal(rol) ? "/admin" : "/";
}
