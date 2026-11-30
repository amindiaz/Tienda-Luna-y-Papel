"use client";

import { useState } from "react";
import Link from "next/link";
import Menu from "./Menu";

function Encabezado({ rutaActual, usuario = null, cerrarSesion }) {
  const [menuAbierto, setMenuAbierto] = useState(false);

  return (
    <header className="bg-oliva text-white">
      <nav
        className="mx-auto flex max-w-[1100px] flex-wrap items-center justify-between px-5 py-3"
        aria-label="Navegación principal"
      >
        <Link
          className="px-2 text-2xl font-bold text-white no-underline"
          href="/"
          onClick={() => setMenuAbierto(false)}
        >
          Luna y Papel
        </Link>
        <button
          type="button"
          className="min-h-11 min-w-11 cursor-pointer rounded border border-white px-3 font-bold lg:hidden"
          aria-controls="menu-principal"
          aria-expanded={menuAbierto}
          aria-label="Mostrar u ocultar el menú"
          onClick={() => setMenuAbierto(!menuAbierto)}
        >
          Menú
        </button>
        <div id="menu-principal" className={menuAbierto ? "block w-full lg:w-auto" : "hidden w-full lg:block lg:w-auto"}>
          <Menu rutaActual={rutaActual} usuario={usuario} alElegir={() => setMenuAbierto(false)} />
        </div>
        {usuario && (
          <div className="flex w-full flex-wrap items-center justify-end gap-3 border-t border-white/40 pt-2">
            <span>
              Sesión de <strong>{usuario.nombre}</strong> ({usuario.rol})
            </span>
            <form action={cerrarSesion}>
              <button
                type="submit"
                className="min-h-11 cursor-pointer rounded border border-white px-3 font-bold hover:bg-dorado hover:text-black"
              >
                Cerrar sesión
              </button>
            </form>
          </div>
        )}
      </nav>
    </header>
  );
}

export default Encabezado;
