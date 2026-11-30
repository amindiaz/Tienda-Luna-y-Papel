"use client";

import { useActionState } from "react";
import Mensaje from "./Mensaje";

const estadoInicial = { valores: {}, campos: {} };

// Formulario que envía a una acción del servidor y muestra los errores que devuelve el backend.
function FormularioConEstado({ accion, campos, textoBoton, ocultos = {} }) {
  const [estado, enviar, enviando] = useActionState(accion, estadoInicial);

  return (
    <form action={enviar} className="border-t-[6px] border-dorado bg-white p-6">
      {Object.entries(ocultos).map(([nombre, valor]) => (
        <input key={nombre} type="hidden" name={nombre} value={valor} />
      ))}
      {campos.map(({ nombre, etiqueta, tipo = "text", ayuda, ...atributos }) => {
        const error = estado.campos[nombre];
        const Entrada = tipo === "area" ? "textarea" : "input";
        return (
          <div className="mb-4" key={nombre}>
            <label htmlFor={nombre} className="etiqueta">{etiqueta}</label>
            <Entrada
              id={nombre}
              name={nombre}
              type={tipo === "area" ? undefined : tipo}
              rows={tipo === "area" ? 5 : undefined}
              className={error ? "campo campo-invalido" : "campo"}
              defaultValue={estado.valores[nombre] ?? ""}
              aria-invalid={error ? "true" : "false"}
              aria-describedby={error ? "error-" + nombre : undefined}
              required
              {...atributos}
            />
            {ayuda && <p className="mb-0 text-sm">{ayuda}</p>}
            {error && <Mensaje tipo="campo" id={"error-" + nombre}>{error}</Mensaje>}
          </div>
        );
      })}
      <button type="submit" className="boton" disabled={enviando}>
        {enviando ? "Enviando..." : textoBoton}
      </button>
      <div aria-live="polite">
        {estado.mensaje && <Mensaje tipo="error">{estado.mensaje}</Mensaje>}
        {estado.exito && <Mensaje tipo="exito">{estado.exito}</Mensaje>}
      </div>
    </form>
  );
}

export default FormularioConEstado;
