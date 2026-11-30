"use client";

import { usePathname } from "next/navigation";
import Encabezado from "./Encabezado";

function EncabezadoConRuta({ usuario, cerrarSesion }) {
  const rutaActual = usePathname();
  return <Encabezado rutaActual={rutaActual} usuario={usuario} cerrarSesion={cerrarSesion} />;
}

export default EncabezadoConRuta;
