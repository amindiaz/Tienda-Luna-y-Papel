// Único punto por donde Next.js habla con los microservicios. Se ejecuta solo en el servidor.
const servicios = {
  auth: process.env.URL_AUTH || "http://127.0.0.1:8081",
  productos: process.env.URL_PRODUCTOS || "http://127.0.0.1:8082",
  inventario: process.env.URL_INVENTARIO || "http://127.0.0.1:8083",
  pedidos: process.env.URL_PEDIDOS || "http://127.0.0.1:8084",
  contacto: process.env.URL_CONTACTO || "http://127.0.0.1:8085",
};

// Devuelve { estado, datos }. El estado 0 significa que el servicio no respondió.
export async function pedir(servicio, ruta, { metodo = "GET", cuerpo, token } = {}) {
  const encabezados = {};
  if (cuerpo !== undefined) {
    encabezados["Content-Type"] = "application/json";
  }
  if (token) {
    encabezados.Authorization = "Bearer " + token;
  }
  try {
    const respuesta = await fetch(servicios[servicio] + ruta, {
      method: metodo,
      headers: encabezados,
      body: cuerpo === undefined ? undefined : JSON.stringify(cuerpo),
      cache: "no-store",
      signal: AbortSignal.timeout(8000),
    });
    const texto = await respuesta.text();
    return { estado: respuesta.status, datos: texto ? JSON.parse(texto) : null };
  } catch (error) {
    return { estado: 0, datos: null };
  }
}

// Atajo para las lecturas: los datos, o null si algo falló.
export async function leer(servicio, ruta, token) {
  const { estado, datos } = await pedir(servicio, ruta, { token });
  return estado === 200 ? datos : null;
}

export function obtenerProductos() {
  return leer("productos", "/api/productos");
}
