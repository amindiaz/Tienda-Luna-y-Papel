export const nombresEstado = {
  PENDIENTE: "Pendiente",
  EN_PREPARACION: "En preparación",
  LISTO: "Listo",
  ENTREGADO: "Entregado",
  CANCELADO: "Cancelado",
  NUEVO: "Nuevo",
  LEIDO: "Leído",
  RESPONDIDO: "Respondido",
};

export function formatearFecha(iso) {
  return new Intl.DateTimeFormat("es-CL", {
    dateStyle: "short",
    timeStyle: "short",
    timeZone: "America/Santiago",
  }).format(new Date(iso));
}
