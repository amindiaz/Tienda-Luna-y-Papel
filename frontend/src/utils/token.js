// Lee los datos de un JWT sin comprobar la firma. Sirve para decidir qué mostrar o cuándo renovar;
// quien comprueba la firma es siempre el backend.
export function leerToken(token) {
  if (typeof token !== "string") {
    return null;
  }
  const partes = token.split(".");
  if (partes.length !== 3) {
    return null;
  }
  try {
    const base64 = partes[1].replace(/-/g, "+").replace(/_/g, "/");
    const bytes = Uint8Array.from(atob(base64), (letra) => letra.charCodeAt(0));
    return JSON.parse(new TextDecoder().decode(bytes));
  } catch (error) {
    return null;
  }
}

export function tokenPorVencer(token, margenSegundos = 30, ahora = Date.now() / 1000) {
  const datos = leerToken(token);
  return datos === null || typeof datos.exp !== "number" || datos.exp - ahora <= margenSegundos;
}
