import "./estilos.css";
import EncabezadoConRuta from "../components/EncabezadoConRuta";
import PiePagina from "../components/PiePagina";
import { obtenerSesion } from "../servidor/sesion";
import { cerrarSesion } from "./acciones/sesion";

export const metadata = {
  title: "Luna y Papel",
  description: "Papelería para estudiar y crear",
};

export default async function LayoutPrincipal({ children }) {
  const sesion = await obtenerSesion();
  // Al navegador solo viajan el nombre y el rol, nunca los tokens.
  const usuario = sesion ? { nombre: sesion.usuario.nombre, rol: sesion.usuario.rol } : null;

  return (
    <html lang="es">
      <body>
        <EncabezadoConRuta usuario={usuario} cerrarSesion={cerrarSesion} />
        <main className="mx-auto max-w-[1100px]">{children}</main>
        <PiePagina />
      </body>
    </html>
  );
}
