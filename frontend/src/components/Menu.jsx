import Link from "next/link";
import { enlacesMenu } from "../utils/permisos";

const claseBase = "flex min-h-11 items-center px-4 py-2 font-bold no-underline";

// El menú muestra solo lo que el rol del usuario puede abrir.
function Menu({ rutaActual, usuario = null, alElegir }) {
  return (
    <ul className="flex flex-col lg:flex-row">
      {enlacesMenu(usuario).map((enlace) => {
        const activo = enlace.ruta === rutaActual;
        return (
          <li key={enlace.ruta}>
            <Link
              className={
                activo
                  ? claseBase + " bg-dorado text-black"
                  : claseBase + " text-white hover:bg-dorado hover:text-black"
              }
              aria-current={activo ? "page" : undefined}
              href={enlace.ruta}
              onClick={alElegir}
            >
              {enlace.texto}
            </Link>
          </li>
        );
      })}
    </ul>
  );
}

export default Menu;
