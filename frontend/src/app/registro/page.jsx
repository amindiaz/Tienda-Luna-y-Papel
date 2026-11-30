import Link from "next/link";
import { redirect } from "next/navigation";
import FormularioConEstado from "../../components/FormularioConEstado";
import Titulo from "../../components/Titulo";
import { obtenerSesion } from "../../servidor/sesion";
import { registrarse } from "../acciones/sesion";

const campos = [
  { nombre: "nombre", etiqueta: "Nombre completo", autoComplete: "name", minLength: 3, maxLength: 80 },
  { nombre: "correo", etiqueta: "Correo electrónico", tipo: "email", autoComplete: "email", maxLength: 120 },
  {
    nombre: "clave",
    etiqueta: "Contraseña",
    tipo: "password",
    autoComplete: "new-password",
    minLength: 8,
    maxLength: 72,
    ayuda: "Al menos 8 caracteres, con letras y números.",
  },
];

export default async function Registro() {
  if (await obtenerSesion()) {
    redirect("/");
  }
  return (
    <>
      <Titulo sobretitulo="Tu cuenta" titulo="Crear cuenta">
        <p>Las cuentas nuevas son de cliente.</p>
      </Titulo>
      <section className="mx-auto max-w-md px-4 py-8 md:py-12">
        <FormularioConEstado accion={registrarse} campos={campos} textoBoton="Crear cuenta" />
        <p className="mt-4">
          ¿Ya tienes cuenta? <Link href="/ingresar">Inicia sesión</Link>.
        </p>
      </section>
    </>
  );
}
