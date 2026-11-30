// Pruebas de integración contra los microservicios encendidos (.\iniciar.ps1).
// Uso:  node pruebas/integracion.mjs
// Crea datos de prueba y los borra al terminar.
import { readFileSync, existsSync } from "node:fs";

const archivo = new URL(existsSync(new URL("../.env", import.meta.url)) ? "../.env" : "../.env.example", import.meta.url);
const env = Object.fromEntries(
  readFileSync(archivo, "utf8")
    .split(/\r?\n/)
    .filter((linea) => linea.includes("=") && !linea.startsWith("#"))
    .map((linea) => [linea.slice(0, linea.indexOf("=")).trim(), linea.slice(linea.indexOf("=") + 1).trim()])
);

const AUTH = "http://127.0.0.1:8081";
const PRODUCTOS = "http://127.0.0.1:8082";
const INVENTARIO = "http://127.0.0.1:8083";
const PEDIDOS = "http://127.0.0.1:8084";
const CONTACTO = "http://127.0.0.1:8085";

let correctas = 0;
let fallidas = 0;

function comprobar(nombre, condicion, detalle = "") {
  if (condicion) {
    correctas++;
    console.log("  OK    " + nombre);
  } else {
    fallidas++;
    console.log("  FALLA " + nombre + (detalle ? "  -> " + detalle : ""));
  }
}

async function pedir(url, { metodo = "GET", cuerpo, token, encabezados = {} } = {}) {
  const respuesta = await fetch(url, {
    method: metodo,
    headers: {
      ...(cuerpo ? { "Content-Type": "application/json" } : {}),
      ...(token ? { Authorization: "Bearer " + token } : {}),
      ...encabezados,
    },
    body: cuerpo ? JSON.stringify(cuerpo) : undefined,
  });
  const texto = await respuesta.text();
  let datos = null;
  try {
    datos = texto ? JSON.parse(texto) : null;
  } catch {
    datos = texto;
  }
  return { estado: respuesta.status, datos };
}

async function esperar(nombre, estado, url, opciones) {
  const respuesta = await pedir(url, opciones);
  comprobar(`${nombre} (${estado})`, respuesta.estado === estado,
    `respondió ${respuesta.estado} ${JSON.stringify(respuesta.datos)?.slice(0, 200)}`);
  return respuesta.datos;
}

const sello = Date.now().toString(36);
const entrar = (correo, clave) => pedir(AUTH + "/api/auth/login", { metodo: "POST", cuerpo: { correo, clave } });

console.log("\nDocumentación Swagger");
for (const [nombre, base] of Object.entries({ AUTH, PRODUCTOS, INVENTARIO, PEDIDOS, CONTACTO })) {
  const doc = await esperar(`${nombre}: /v3/api-docs`, 200, base + "/v3/api-docs");
  const operaciones = Object.values(doc?.paths ?? {}).reduce((n, ruta) => n + Object.keys(ruta).length, 0);
  console.log(`        ${operaciones} operaciones documentadas`);
  await esperar(`${nombre}: Swagger UI`, 200, base + "/swagger-ui/index.html");
}

console.log("\nAutenticación, roles y tokens");
const llaves = await esperar("llave pública publicada", 200, AUTH + "/.well-known/jwks.json");
comprobar("JWKS no expone la llave privada", llaves.keys[0].d === undefined && llaves.keys[0].p === undefined);

const admin = (await entrar(env.ADMIN_CORREO, env.ADMIN_CLAVE)).datos;
const vendedor = (await entrar(env.VENDEDOR_CORREO, env.VENDEDOR_CLAVE)).datos;
const cliente = (await entrar(env.CLIENTE_CORREO, env.CLIENTE_CLAVE)).datos;
comprobar("login de los tres roles", admin?.usuario?.rol === "ADMIN" && vendedor?.usuario?.rol === "VENDEDOR" && cliente?.usuario?.rol === "CLIENTE");
const A = admin.tokenAcceso;
const V = vendedor.tokenAcceso;
const C = cliente.tokenAcceso;

await esperar("clave incorrecta", 401, AUTH + "/api/auth/login", { metodo: "POST", cuerpo: { correo: env.CLIENTE_CORREO, clave: "Equivocada1" } });
const correoNuevo = `prueba-${sello}@correo.cl`;
const registro = { nombre: "Persona de Prueba", correo: correoNuevo, clave: "Prueba.2026" };
const nuevo = await esperar("registro", 201, AUTH + "/api/auth/registro", { metodo: "POST", cuerpo: { ...registro, rol: "ADMIN" } });
comprobar("el registro siempre crea CLIENTE", nuevo.usuario.rol === "CLIENTE");
await esperar("correo repetido", 409, AUTH + "/api/auth/registro", { metodo: "POST", cuerpo: registro });
await esperar("contraseña débil", 400, AUTH + "/api/auth/registro", { metodo: "POST", cuerpo: { ...registro, correo: "x" + correoNuevo, clave: "123" } });
await esperar("/yo con token", 200, AUTH + "/api/auth/yo", { token: C });
await esperar("/yo sin token", 401, AUTH + "/api/auth/yo");
const [cabecera, cuerpoToken, firma] = C.split(".");
const alterado = JSON.parse(Buffer.from(cuerpoToken, "base64url"));
alterado.rol = "ADMIN";
const falso = [cabecera, Buffer.from(JSON.stringify(alterado)).toString("base64url"), firma].join(".");
await esperar("token con el rol alterado", 401, AUTH + "/api/usuarios", { token: falso });

const r1 = await esperar("renovar token", 200, AUTH + "/api/auth/refrescar", { metodo: "POST", cuerpo: { tokenRefresco: nuevo.tokenRefresco } });
comprobar("la renovación entrega un token distinto", r1.tokenRefresco !== nuevo.tokenRefresco);
console.log("        (esperando 11 s para superar la gracia de la rotación)");
await new Promise((resolver) => setTimeout(resolver, 11000));
await esperar("reusar un token ya rotado", 401, AUTH + "/api/auth/refrescar", { metodo: "POST", cuerpo: { tokenRefresco: nuevo.tokenRefresco } });
await esperar("tras el reuso se cierran las demás sesiones", 401, AUTH + "/api/auth/refrescar", { metodo: "POST", cuerpo: { tokenRefresco: r1.tokenRefresco } });
const s2 = (await entrar(correoNuevo, registro.clave)).datos;
await esperar("cerrar sesión", 204, AUTH + "/api/auth/logout", { metodo: "POST", cuerpo: { tokenRefresco: s2.tokenRefresco } });
await esperar("no se puede renovar tras cerrar sesión", 401, AUTH + "/api/auth/refrescar", { metodo: "POST", cuerpo: { tokenRefresco: s2.tokenRefresco } });

console.log("\nUsuarios (CRUD)");
await esperar("vendedor no administra usuarios", 403, AUTH + "/api/usuarios", { token: V });
await esperar("listar", 200, AUTH + "/api/usuarios", { token: A });
const datosUsuario = { nombre: "Temporal", correo: `temporal-${sello}@correo.cl`, clave: "Temporal.2026", rol: "VENDEDOR", activo: true };
const usuario = await esperar("crear", 201, AUTH + "/api/usuarios", { metodo: "POST", token: A, cuerpo: datosUsuario });
await esperar("ver", 200, `${AUTH}/api/usuarios/${usuario.id}`, { token: A });
await esperar("editar y desactivar", 200, `${AUTH}/api/usuarios/${usuario.id}`, { metodo: "PUT", token: A, cuerpo: { ...datosUsuario, clave: "", activo: false } });
await esperar("cuenta desactivada no entra", 401, AUTH + "/api/auth/login", { metodo: "POST", cuerpo: { correo: datosUsuario.correo, clave: datosUsuario.clave } });
await esperar("no eliminarse a sí mismo", 409, `${AUTH}/api/usuarios/${admin.usuario.id}`, { metodo: "DELETE", token: A });
await esperar("eliminar", 204, `${AUTH}/api/usuarios/${usuario.id}`, { metodo: "DELETE", token: A });
await esperar("ya no existe", 404, `${AUTH}/api/usuarios/${usuario.id}`, { token: A });
for (let i = 0; i < 5; i++) {
  await entrar(correoNuevo, "Equivocada1");
}
await esperar("cuenta bloqueada tras 5 intentos", 401, AUTH + "/api/auth/login", { metodo: "POST", cuerpo: { correo: correoNuevo, clave: registro.clave } });

console.log("\nProductos y categorías (CRUD)");
const catalogo = await esperar("catálogo público", 200, PRODUCTOS + "/api/productos");
const existencias = (await pedir(INVENTARIO + "/api/inventario", { token: V })).datos;
comprobar("los cuatro productos originales tienen stock",
  ["cuaderno-punteado", "set-destacadores", "planificador-semanal", "estuche-tela"].every(
    (id) => catalogo.some((p) => p.id === id) && existencias.some((s) => s.productoId === id)));
const producto = { nombre: `Regla de Prueba ${sello}`, categoria: `Prueba ${sello}`, descripcion: "Regla creada por las pruebas.", precio: 1990 };
await esperar("crear sin token", 401, PRODUCTOS + "/api/productos", { metodo: "POST", cuerpo: producto });
await esperar("cliente no crea", 403, PRODUCTOS + "/api/productos", { metodo: "POST", token: C, cuerpo: producto });
await esperar("vendedor no crea", 403, PRODUCTOS + "/api/productos", { metodo: "POST", token: V, cuerpo: producto });
const creado = await esperar("crear", 201, PRODUCTOS + "/api/productos", { metodo: "POST", token: A, cuerpo: producto });
await esperar("nombre repetido", 409, PRODUCTOS + "/api/productos", { metodo: "POST", token: A, cuerpo: producto });
await esperar("precio no válido", 400, PRODUCTOS + "/api/productos", { metodo: "POST", token: A, cuerpo: { ...producto, precio: 0 } });
await esperar("ver", 200, `${PRODUCTOS}/api/productos/${creado.id}`);
const editado = await esperar("editar", 200, `${PRODUCTOS}/api/productos/${creado.id}`, { metodo: "PUT", token: A, cuerpo: { ...producto, precio: 2500 } });
comprobar("el precio cambió", editado.precio === 2500);
const categoria = await esperar("crear categoría", 201, PRODUCTOS + "/api/categorias", { metodo: "POST", token: A, cuerpo: { nombre: `Vacía ${sello}` } });
await esperar("ver categoría", 200, `${PRODUCTOS}/api/categorias/${categoria.id}`);
await esperar("renombrar categoría", 200, `${PRODUCTOS}/api/categorias/${categoria.id}`, { metodo: "PUT", token: A, cuerpo: { nombre: `Otra ${sello}` } });
const categorias = await esperar("listar categorías", 200, PRODUCTOS + "/api/categorias");
const usada = categorias.find((c) => c.nombre === creado.categoria);
await esperar("no borrar categoría con productos", 409, `${PRODUCTOS}/api/categorias/${usada.id}`, { metodo: "DELETE", token: A });
await esperar("borrar categoría vacía", 204, `${PRODUCTOS}/api/categorias/${categoria.id}`, { metodo: "DELETE", token: A });

console.log("\nInventario (CRUD y llamadas internas)");
await esperar("cliente no ve el inventario", 403, INVENTARIO + "/api/inventario", { token: C });
await esperar("vendedor lista", 200, INVENTARIO + "/api/inventario", { token: V });
await esperar("crear stock", 201, INVENTARIO + "/api/inventario", { metodo: "POST", token: A, cuerpo: { productoId: creado.id, cantidad: 8, stockMinimo: 2 } });
await esperar("stock repetido", 409, INVENTARIO + "/api/inventario", { metodo: "POST", token: A, cuerpo: { productoId: creado.id, cantidad: 8, stockMinimo: 2 } });
await esperar("ajustar", 200, `${INVENTARIO}/api/inventario/${creado.id}`, { metodo: "PUT", token: V, cuerpo: { cantidad: 12, stockMinimo: 2 } });
await esperar("cantidad negativa", 400, `${INVENTARIO}/api/inventario/${creado.id}`, { metodo: "PUT", token: V, cuerpo: { cantidad: -1, stockMinimo: 2 } });
await esperar("vendedor no elimina", 403, `${INVENTARIO}/api/inventario/${creado.id}`, { metodo: "DELETE", token: V });
const rutaReserva = `${INVENTARIO}/api/interno/reservas/${crypto.randomUUID()}`;
await esperar("interno sin clave", 401, rutaReserva, { metodo: "PUT", cuerpo: { productoId: creado.id, cantidad: 1 } });
await esperar("interno con clave falsa", 401, rutaReserva, { metodo: "PUT", cuerpo: { productoId: creado.id, cantidad: 1 }, encabezados: { "X-Clave-Interna": "falsa" } });
await esperar("un token de ADMIN no sirve en lo interno", 403, rutaReserva, { metodo: "PUT", token: A, cuerpo: { productoId: creado.id, cantidad: 1 } });

console.log("\nPedidos (CRUD, lógica de negocio e integración entre servicios)");
const stock = async () => (await pedir(`${INVENTARIO}/api/inventario/${creado.id}`, { token: A })).datos.cantidad;
const orden = { nombre: "Sofía Rojas", correo: "sofia@correo.cl", productoId: creado.id, cantidad: 3, comentario: "Azul" };
await esperar("pedir sin sesión", 401, PEDIDOS + "/api/pedidos", { metodo: "POST", cuerpo: orden });
const pedido = await esperar("crear", 201, PEDIDOS + "/api/pedidos", { metodo: "POST", token: C, cuerpo: { ...orden, total: 1, precioUnitario: 1 } });
comprobar("el total lo calcula el servidor (3 × 2500)", pedido.total === 7500, String(pedido.total));
comprobar("el stock baja de 12 a 9", (await stock()) === 9);
await esperar("producto inexistente", 400, PEDIDOS + "/api/pedidos", { metodo: "POST", token: C, cuerpo: { ...orden, productoId: "no-existe" } });
await esperar("cantidad fuera de rango", 400, PEDIDOS + "/api/pedidos", { metodo: "POST", token: C, cuerpo: { ...orden, cantidad: 11 } });
await esperar("mis pedidos", 200, PEDIDOS + "/api/pedidos/mios", { token: C });
await esperar("cliente no lista todos", 403, PEDIDOS + "/api/pedidos", { token: C });
await esperar("vendedor lista todos", 200, PEDIDOS + "/api/pedidos", { token: V });
await esperar("otro cliente no lo ve", 403, `${PEDIDOS}/api/pedidos/${pedido.id}`, { token: r1.tokenAcceso });
await esperar("editar cantidad", 200, `${PEDIDOS}/api/pedidos/${pedido.id}`, { metodo: "PUT", token: C, cuerpo: { nombre: orden.nombre, correo: orden.correo, cantidad: 5, comentario: "" } });
comprobar("el stock se ajusta a 7", (await stock()) === 7);
await esperar("cliente no cambia estados", 403, `${PEDIDOS}/api/pedidos/${pedido.id}/estado`, { metodo: "PATCH", token: C, cuerpo: { estado: "EN_PREPARACION" } });
await esperar("salto de estado no permitido", 409, `${PEDIDOS}/api/pedidos/${pedido.id}/estado`, { metodo: "PATCH", token: V, cuerpo: { estado: "ENTREGADO" } });
await esperar("pasar a preparación", 200, `${PEDIDOS}/api/pedidos/${pedido.id}/estado`, { metodo: "PATCH", token: V, cuerpo: { estado: "EN_PREPARACION" } });
await esperar("cliente ya no puede cancelar", 409, `${PEDIDOS}/api/pedidos/${pedido.id}/cancelar`, { metodo: "PATCH", token: C });
await esperar("vendedor cancela", 200, `${PEDIDOS}/api/pedidos/${pedido.id}/cancelar`, { metodo: "PATCH", token: V });
comprobar("al cancelar vuelve el stock a 12", (await stock()) === 12);
await esperar("ajustar a 2 unidades", 200, `${INVENTARIO}/api/inventario/${creado.id}`, { metodo: "PUT", token: V, cuerpo: { cantidad: 2, stockMinimo: 2 } });
await esperar("stock insuficiente", 409, PEDIDOS + "/api/pedidos", { metodo: "POST", token: C, cuerpo: orden });
const otro = await esperar("segundo pedido", 201, PEDIDOS + "/api/pedidos", { metodo: "POST", token: C, cuerpo: { ...orden, cantidad: 2 } });
await esperar("vendedor no elimina pedidos", 403, `${PEDIDOS}/api/pedidos/${otro.id}`, { metodo: "DELETE", token: V });
await esperar("admin elimina", 204, `${PEDIDOS}/api/pedidos/${otro.id}`, { metodo: "DELETE", token: A });
comprobar("al eliminar un pedido activo vuelve el stock", (await stock()) === 2);
await esperar("admin elimina el cancelado", 204, `${PEDIDOS}/api/pedidos/${pedido.id}`, { metodo: "DELETE", token: A });
await esperar("movimientos del producto", 200, `${INVENTARIO}/api/inventario/${creado.id}/movimientos`, { token: V });

await esperar("eliminar producto", 204, `${PRODUCTOS}/api/productos/${creado.id}`, { metodo: "DELETE", token: A });
await esperar("producto ya no existe", 404, `${PRODUCTOS}/api/productos/${creado.id}`);
await esperar("su stock también se borró", 404, `${INVENTARIO}/api/inventario/${creado.id}`, { token: A });
await esperar("borrar su categoría", 204, `${PRODUCTOS}/api/categorias/${usada.id}`, { metodo: "DELETE", token: A });

console.log("\nContacto (CRUD)");
const mensaje = { nombre: "Sofía Rojas", correo: "sofia@correo.cl", asunto: "Consulta de prueba", texto: "¿Tienen cuadernos rayados disponibles?" };
const acuse = await esperar("enviar sin sesión", 201, CONTACTO + "/api/mensajes", { metodo: "POST", cuerpo: mensaje });
await esperar("mensaje muy corto", 400, CONTACTO + "/api/mensajes", { metodo: "POST", cuerpo: { ...mensaje, texto: "Hola" } });
await esperar("anónimo no lee", 401, CONTACTO + "/api/mensajes");
await esperar("cliente no lee", 403, CONTACTO + "/api/mensajes", { token: C });
await esperar("vendedor lista", 200, CONTACTO + "/api/mensajes", { token: V });
await esperar("ver", 200, `${CONTACTO}/api/mensajes/${acuse.id}`, { token: V });
await esperar("marcar respondido", 200, `${CONTACTO}/api/mensajes/${acuse.id}`, { metodo: "PUT", token: V, cuerpo: { estado: "RESPONDIDO", nota: "Se respondió por correo" } });
await esperar("vendedor no elimina", 403, `${CONTACTO}/api/mensajes/${acuse.id}`, { metodo: "DELETE", token: V });
await esperar("admin elimina", 204, `${CONTACTO}/api/mensajes/${acuse.id}`, { metodo: "DELETE", token: A });

await pedir(`${AUTH}/api/usuarios/${nuevo.usuario.id}`, { metodo: "DELETE", token: A });

console.log(`\nResultado: ${correctas} correctas, ${fallidas} fallidas`);
process.exit(fallidas === 0 ? 0 : 1);
