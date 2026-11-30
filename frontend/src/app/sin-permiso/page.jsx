import Link from "next/link";
import Titulo from "../../components/Titulo";

export default function SinPermiso() {
  return (
    <>
      <Titulo sobretitulo="Acceso restringido" titulo="No tienes permiso">
        <p>Tu rol no permite abrir esa página.</p>
        <Link className="boton" href="/">Volver al inicio</Link>
      </Titulo>
    </>
  );
}
