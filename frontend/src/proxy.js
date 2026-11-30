import { NextResponse } from "next/server";
import { pedir } from "./servidor/backend";
import { cookieAcceso, cookieRefresco, opcionesCookie } from "./utils/cookies";
import { rolesDeRuta } from "./utils/permisos";
import { leerToken, tokenPorVencer } from "./utils/token";

// Se ejecuta antes de cada página: renueva el token de acceso si está por vencer
// y corta el paso a las rutas que el rol no puede ver.
export async function proxy(request) {
  const ruta = request.nextUrl.pathname;
  let acceso = request.cookies.get(cookieAcceso)?.value;
  const refresco = request.cookies.get(cookieRefresco)?.value;
  let nuevos = null;
  let sesionTerminada = false;

  if (refresco && tokenPorVencer(acceso)) {
    const { estado, datos } = await pedir("auth", "/api/auth/refrescar", {
      metodo: "POST",
      cuerpo: { tokenRefresco: refresco },
    });
    if (estado === 200) {
      nuevos = datos;
      acceso = datos.tokenAcceso;
      request.cookies.set(cookieAcceso, datos.tokenAcceso);
      request.cookies.set(cookieRefresco, datos.tokenRefresco);
    } else if (estado === 401) {
      sesionTerminada = true;
      acceso = undefined;
      request.cookies.delete(cookieAcceso);
      request.cookies.delete(cookieRefresco);
    }
  }

  const respuesta = decidir(request, ruta, acceso);

  if (nuevos) {
    respuesta.cookies.set(cookieAcceso, nuevos.tokenAcceso, opcionesCookie(nuevos.expiraEnSegundos));
    respuesta.cookies.set(cookieRefresco, nuevos.tokenRefresco, opcionesCookie(nuevos.refrescoExpiraEnSegundos));
  }
  if (sesionTerminada) {
    respuesta.cookies.delete(cookieAcceso);
    respuesta.cookies.delete(cookieRefresco);
  }
  return respuesta;
}

function decidir(request, ruta, acceso) {
  const roles = rolesDeRuta(ruta);
  // Los envíos de formularios (POST) los revisa cada acción del servidor con requerirRol.
  if (roles && request.method === "GET") {
    if (tokenPorVencer(acceso, 0)) {
      const destino = new URL("/ingresar", request.url);
      destino.searchParams.set("volver", ruta);
      return NextResponse.redirect(destino);
    }
    if (!roles.includes(leerToken(acceso).rol)) {
      return NextResponse.redirect(new URL("/sin-permiso", request.url));
    }
  }
  return NextResponse.next({ request: { headers: request.headers } });
}

export const config = {
  matcher: ["/((?!_next/static|_next/image|favicon.ico|imagenes/).*)"],
};
