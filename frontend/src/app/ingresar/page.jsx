import Link from "next/link";
import { redirect } from "next/navigation";
import FormularioConEstado from "../../components/FormularioConEstado";
import Titulo from "../../components/Titulo";
import { obtenerSesion } from "../../servidor/sesion";
import { destinoTrasIngresar, rutaSegura } from "../../utils/rutas";
import { iniciarSesion } from "../acciones/sesion";

const campos = [
  { nombre: "correo", etiqueta: "Correo electrónico", tipo: "email", autoComplete: "username", maxLength: 120 },
  { nombre: "clave", etiqueta: "Contraseña", tipo: "password", autoComplete: "current-password", maxLength: 72 },
];

export default async function Ingresar({ searchParams }) {
  const { volver } = await searchParams;
  const sesion = await obtenerSesion();
  if (sesion) {
    redirect(destinoTrasIngresar(sesion.usuario.rol, volver));
  }

  return (
    <>
      <Titulo sobretitulo="Tu cuenta" titulo="Iniciar sesión">
        <p>Para confirmar pedidos y revisar su estado.</p>
      </Titulo>
      <section className="mx-auto max-w-md px-4 py-8 md:py-12">
        <FormularioConEstado
          accion={iniciarSesion}
          campos={campos}
          ocultos={{ volver: rutaSegura(volver) }}
          textoBoton="Entrar"
        />
        <p className="mt-4">
          ¿No tienes cuenta? <Link href="/registro">Crea una</Link>.
        </p>
      </section>
    </>
  );
}
