"use client";

import { useState } from "react";
import Link from "next/link";
import Boton from "./Boton";
import Mensaje from "./Mensaje";
import { validarPedido } from "../utils/validacionesPedido";
import { calcularTotal, formatearPesos } from "../utils/calcularTotal";

const datosVacios = {
  nombre: "",
  correo: "",
  producto: "",
  cantidad: "1",
  comentario: "",
};

function FormularioPedido({ productos, productoInicial = "", usuario = null, confirmarPedido }) {
  const datosIniciales = { ...datosVacios, nombre: usuario?.nombre ?? "", correo: usuario?.correo ?? "" };
  const [datos, setDatos] = useState({ ...datosIniciales, producto: productoInicial });
  const [intentoEnvio, setIntentoEnvio] = useState(false);
  const [total, setTotal] = useState(null);
  const [resultado, setResultado] = useState(null);
  const [confirmando, setConfirmando] = useState(false);

  const errores = intentoEnvio ? validarPedido(datos, productos) : {};
  const hayErrores = Object.keys(errores).length > 0;

  function olvidarResultado() {
    setTotal(null);
    setResultado(null);
  }

  function cambiarCampo(evento) {
    const { name, value } = evento.target;
    setDatos({ ...datos, [name]: value });
    olvidarResultado();
  }

  function enviar(evento) {
    evento.preventDefault();
    setIntentoEnvio(true);
    olvidarResultado();
    if (Object.keys(validarPedido(datos, productos)).length > 0) {
      return;
    }
    setTotal(calcularTotal(productos, datos.producto, datos.cantidad));
  }

  async function confirmar() {
    setConfirmando(true);
    const respuesta = await confirmarPedido(datos);
    setConfirmando(false);
    setResultado(respuesta);
    if (respuesta.ok) {
      setTotal(null);
    }
  }

  function limpiar() {
    setDatos(datosIniciales);
    setIntentoEnvio(false);
    olvidarResultado();
  }

  function claseCampo(nombreCampo) {
    if (errores[nombreCampo]) {
      return "campo campo-invalido";
    }
    return intentoEnvio ? "campo campo-valido" : "campo";
  }

  return (
    <form className="border-t-[6px] border-dorado bg-white p-6" onSubmit={enviar} noValidate>
      <div className="mb-4">
        <label htmlFor="nombre" className="etiqueta">Nombre completo</label>
        <input
          type="text"
          id="nombre"
          name="nombre"
          maxLength={80}
          className={claseCampo("nombre")}
          value={datos.nombre}
          onChange={cambiarCampo}
          autoComplete="name"
          placeholder="Ejemplo: Sofía Rojas"
          aria-invalid={errores.nombre ? "true" : "false"}
          aria-describedby={errores.nombre ? "error-nombre" : undefined}
        />
        {errores.nombre && <Mensaje tipo="campo" id="error-nombre">{errores.nombre}</Mensaje>}
      </div>

      <div className="mb-4">
        <label htmlFor="correo" className="etiqueta">Correo electrónico</label>
        <input
          type="email"
          id="correo"
          name="correo"
          maxLength={120}
          className={claseCampo("correo")}
          value={datos.correo}
          onChange={cambiarCampo}
          autoComplete="email"
          placeholder="nombre@correo.cl"
          aria-invalid={errores.correo ? "true" : "false"}
          aria-describedby={errores.correo ? "error-correo" : undefined}
        />
        {errores.correo && <Mensaje tipo="campo" id="error-correo">{errores.correo}</Mensaje>}
      </div>

      <div className="mb-4">
        <label htmlFor="producto" className="etiqueta">Producto</label>
        <select
          id="producto"
          name="producto"
          className={claseCampo("producto")}
          value={datos.producto}
          onChange={cambiarCampo}
          aria-invalid={errores.producto ? "true" : "false"}
          aria-describedby={errores.producto ? "error-producto" : undefined}
        >
          <option value="">Selecciona una opción</option>
          {productos.map((producto) => (
            <option key={producto.id} value={producto.id}>
              {producto.nombre} - {formatearPesos(producto.precio)}
            </option>
          ))}
        </select>
        {errores.producto && <Mensaje tipo="campo" id="error-producto">{errores.producto}</Mensaje>}
      </div>

      <div className="mb-4">
        <label htmlFor="cantidad" className="etiqueta">Cantidad (de 1 a 10)</label>
        <input
          type="number"
          id="cantidad"
          name="cantidad"
          className={claseCampo("cantidad")}
          value={datos.cantidad}
          onChange={cambiarCampo}
          min="1"
          max="10"
          step="1"
          aria-invalid={errores.cantidad ? "true" : "false"}
          aria-describedby={errores.cantidad ? "error-cantidad" : undefined}
        />
        {errores.cantidad && <Mensaje tipo="campo" id="error-cantidad">{errores.cantidad}</Mensaje>}
      </div>

      <div className="mb-4">
        <label htmlFor="comentario" className="etiqueta">Comentario opcional</label>
        <textarea
          id="comentario"
          name="comentario"
          maxLength={300}
          className="campo"
          rows="3"
          value={datos.comentario}
          onChange={cambiarCampo}
          placeholder="Color o indicación para el pedido"
        ></textarea>
      </div>

      <div className="mb-4 flex flex-wrap gap-2">
        <Boton tipo="submit">Calcular total</Boton>
        <Boton variante="secundario" onClick={limpiar}>Limpiar</Boton>
      </div>

      <div aria-live="polite">
        {hayErrores && <Mensaje tipo="error">Revisa los campos marcados.</Mensaje>}
        {total !== null && (
          <Mensaje tipo="exito">
            Total: <strong>{formatearPesos(total)}</strong>. En línea no se cobra nada y el pedido queda
            registrado solo cuando lo confirmas.
          </Mensaje>
        )}
        {total !== null && usuario && (
          <button type="button" className="boton" onClick={confirmar} disabled={confirmando}>
            {confirmando ? "Registrando..." : "Confirmar pedido"}
          </button>
        )}
        {total !== null && !usuario && (
          <p>
            Para registrar el pedido,{" "}
            <Link href={"/ingresar?volver=" + encodeURIComponent("/pedido?producto=" + datos.producto)}>
              ingresa con tu cuenta
            </Link>
            .
          </p>
        )}
        {resultado?.ok && (
          <Mensaje tipo="exito">
            Pedido N.º {resultado.numero} registrado por <strong>{formatearPesos(resultado.total)}</strong>.{" "}
            <Link href="/mis-pedidos">Ver mis pedidos</Link>
          </Mensaje>
        )}
        {resultado && !resultado.ok && <Mensaje tipo="error">{resultado.mensaje}</Mensaje>}
      </div>
    </form>
  );
}

export default FormularioPedido;
