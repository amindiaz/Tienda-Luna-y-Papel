"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import { enlacesPanel } from "../utils/permisos";

function MenuPanel({ rol }) {
  const rutaActual = usePathname();
  return (
    <nav className="px-4 pt-4 md:px-8" aria-label="Secciones del panel">
      <ul className="flex flex-wrap gap-2">
        {enlacesPanel(rol).map((enlace) => (
          <li key={enlace.ruta}>
            <Link
              className={
                "flex min-h-11 items-center border border-oliva px-4 font-bold " +
                (enlace.ruta === rutaActual ? "bg-dorado" : "bg-white")
              }
              aria-current={enlace.ruta === rutaActual ? "page" : undefined}
              href={enlace.ruta}
            >
              {enlace.texto}
            </Link>
          </li>
        ))}
      </ul>
    </nav>
  );
}

export default MenuPanel;
