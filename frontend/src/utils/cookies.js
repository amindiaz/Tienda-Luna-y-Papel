export const cookieAcceso = "lp_acceso";
export const cookieRefresco = "lp_refresco";

// httpOnly: el JavaScript de la página no puede leer los tokens.
export function opcionesCookie(segundos) {
  return {
    httpOnly: true,
    sameSite: "lax",
    secure: process.env.NODE_ENV === "production",
    path: "/",
    maxAge: segundos,
  };
}
