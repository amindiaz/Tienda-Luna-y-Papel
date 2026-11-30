import FormularioConEstado from "../../components/FormularioConEstado";
import Titulo from "../../components/Titulo";
import { enviarMensaje } from "../acciones/contacto";

const campos = [
  { nombre: "nombre", etiqueta: "Nombre completo", autoComplete: "name", minLength: 3, maxLength: 80 },
  { nombre: "correo", etiqueta: "Correo electrónico", tipo: "email", autoComplete: "email", maxLength: 120 },
  { nombre: "asunto", etiqueta: "Asunto", minLength: 3, maxLength: 100 },
  { nombre: "texto", etiqueta: "Mensaje", tipo: "area", minLength: 10, maxLength: 1000 },
];

export default function Contacto() {
  return (
    <>
      <Titulo sobretitulo="Contacto" titulo="Escríbenos">
        <p>Consultas sobre productos, envíos y retiro en el local.</p>
      </Titulo>
      <section className="mx-auto max-w-xl px-4 py-8 md:py-12">
        <FormularioConEstado accion={enviarMensaje} campos={campos} textoBoton="Enviar mensaje" />
      </section>
    </>
  );
}
