const errores = {
  400: "Revisa los datos ingresados.",
  401: "Tu sesión venció. Ingresa de nuevo.",
  403: "Tu rol no permite esa acción.",
  404: "Ese registro ya no existe.",
  409: "No se pudo: el dato ya existe o el estado actual no lo permite.",
  sinstock: "El producto se creó, pero no se pudo guardar su stock. Hazlo en Inventario.",
};

const exitos = {
  creado: "Registro creado.",
  guardado: "Cambios guardados.",
  eliminado: "Registro eliminado.",
  cancelado: "Pedido cancelado.",
};

export function textoError(codigo) {
  if (!codigo) {
    return "";
  }
  return errores[codigo] ?? "El servicio no está disponible. Revisa que los microservicios estén encendidos.";
}

export function textoExito(codigo) {
  return exitos[codigo] ?? "";
}
