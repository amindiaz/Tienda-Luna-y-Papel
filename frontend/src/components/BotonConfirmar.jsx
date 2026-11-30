"use client";

// Botón de envío que pide confirmación antes de una acción que no se puede deshacer.
function BotonConfirmar({ pregunta, etiqueta, formulario, children }) {
  return (
    <button
      type="submit"
      form={formulario}
      className="min-h-11 cursor-pointer bg-red-100 px-3 py-2 font-bold text-red-900 hover:bg-red-200"
      aria-label={etiqueta}
      onClick={(evento) => {
        if (!window.confirm(pregunta)) {
          evento.preventDefault();
        }
      }}
    >
      {children}
    </button>
  );
}

export default BotonConfirmar;
