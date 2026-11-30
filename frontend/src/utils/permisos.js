export const ADMIN = "ADMIN";
export const VENDEDOR = "VENDEDOR";
export const CLIENTE = "CLIENTE";

const personal = [ADMIN, VENDEDOR];
const conCuenta = [ADMIN, VENDEDOR, CLIENTE];

// Las rutas más específicas van primero. Lo que no aparece aquí es público.
const rutasProtegidas = [
  { ruta: "/admin/productos", roles: [ADMIN] },
  { ruta: "/admin/usuarios", roles: [ADMIN] },
  { ruta: "/admin", roles: personal },
  { ruta: "/mis-pedidos", roles: conCuenta },
];

const acciones = {
  gestionarProductos: [ADMIN],
  gestionarUsuarios: [ADMIN],
  gestionarInventario: personal,
  gestionarPedidos: personal,
  gestionarMensajes: personal,
  eliminarRegistros: [ADMIN],
  verSusPedidos: conCuenta,
};

export function rolesDeRuta(ruta) {
  const regla = rutasProtegidas.find((r) => ruta === r.ruta || ruta.startsWith(r.ruta + "/"));
  return regla ? regla.roles : null;
}

export function puedeEntrar(rol, ruta) {
  const roles = rolesDeRuta(ruta);
  return roles === null || roles.includes(rol);
}

export function puede(rol, accion) {
  return Boolean(acciones[accion]?.includes(rol));
}

export function rolesDeAccion(accion) {
  return acciones[accion] ?? [];
}

export function esPersonal(rol) {
  return personal.includes(rol);
}

export function enlacesMenu(usuario) {
  const enlaces = [
    { ruta: "/", texto: "Inicio" },
    { ruta: "/productos", texto: "Productos" },
    { ruta: "/pedido", texto: "Pedido" },
    { ruta: "/contacto", texto: "Contacto" },
  ];
  if (!usuario) {
    return [...enlaces, { ruta: "/ingresar", texto: "Ingresar" }];
  }
  enlaces.push({ ruta: "/mis-pedidos", texto: "Mis pedidos" });
  if (esPersonal(usuario.rol)) {
    enlaces.push({ ruta: "/admin", texto: "Panel" });
  }
  return enlaces;
}

export function enlacesPanel(rol) {
  return [
    { ruta: "/admin", texto: "Resumen" },
    { ruta: "/admin/pedidos", texto: "Pedidos" },
    { ruta: "/admin/inventario", texto: "Inventario" },
    { ruta: "/admin/mensajes", texto: "Mensajes" },
    { ruta: "/admin/productos", texto: "Productos" },
    { ruta: "/admin/usuarios", texto: "Usuarios" },
  ].filter((enlace) => puedeEntrar(rol, enlace.ruta));
}
