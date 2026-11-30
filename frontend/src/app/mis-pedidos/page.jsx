import Link from "next/link";
import Avisos from "../../components/Avisos";
import Boton from "../../components/Boton";
import BotonConfirmar from "../../components/BotonConfirmar";
import Mensaje from "../../components/Mensaje";
import Titulo from "../../components/Titulo";
import { leer } from "../../servidor/backend";
import { requerirRol } from "../../servidor/sesion";
import { formatearPesos } from "../../utils/calcularTotal";
import { formatearFecha, nombresEstado } from "../../utils/formatos";
import { rolesDeAccion } from "../../utils/permisos";
import { cancelarPedido, editarPedido } from "../acciones/pedidos";

export default async function MisPedidos({ searchParams }) {
  const { token } = await requerirRol(rolesDeAccion("verSusPedidos"), "/mis-pedidos");
  const { ok, error } = await searchParams;
  const pedidos = await leer("pedidos", "/api/pedidos/mios", token);

  return (
    <>
      <Titulo sobretitulo="Tu cuenta" titulo="Mis pedidos">
        <p>Puedes editar o cancelar un pedido mientras esté pendiente.</p>
      </Titulo>
      <section className="px-4 py-8 md:px-8 md:py-12">
        <Avisos ok={ok} error={error} />
        {pedidos === null && <Mensaje tipo="error">No se pudieron cargar tus pedidos.</Mensaje>}
        {pedidos?.length === 0 && (
          <p>
            Todavía no tienes pedidos. <Link href="/productos">Ver productos</Link>
          </p>
        )}
        <div className="grid gap-6 md:grid-cols-2">
          {pedidos?.map((pedido) => (
            <article className="border border-[tan] bg-white p-5" key={pedido.id}>
              <p className="texto-pequeno">
                Pedido N.º {pedido.id} · {formatearFecha(pedido.creadoEn)}
              </p>
              <h2 className="text-xl">{pedido.nombreProducto}</h2>
              <p>
                {pedido.cantidad} × {formatearPesos(pedido.precioUnitario)} ={" "}
                <strong>{formatearPesos(pedido.total)}</strong>
              </p>
              <p>
                Estado: <strong>{nombresEstado[pedido.estado]}</strong>
              </p>
              {pedido.estado === "PENDIENTE" && (
                <>
                  <details className="mb-3">
                    <summary className="min-h-11 cursor-pointer font-bold">Editar</summary>
                    <form action={editarPedido} className="mt-2 grid gap-3">
                      <input type="hidden" name="id" value={pedido.id} />
                      <input type="hidden" name="nombre" value={pedido.nombre} />
                      <input type="hidden" name="correo" value={pedido.correo} />
                      <label className="etiqueta">
                        Cantidad (de 1 a 10)
                        <input name="cantidad" type="number" min="1" max="10" className="campo" defaultValue={pedido.cantidad} required />
                      </label>
                      <label className="etiqueta">
                        Comentario
                        <input name="comentario" type="text" maxLength={300} className="campo" defaultValue={pedido.comentario ?? ""} />
                      </label>
                      <div>
                        <Boton tipo="submit">Guardar cambios</Boton>
                      </div>
                    </form>
                  </details>
                  <form action={cancelarPedido}>
                    <input type="hidden" name="id" value={pedido.id} />
                    <BotonConfirmar pregunta={`¿Cancelar el pedido N.º ${pedido.id}?`}>Cancelar pedido</BotonConfirmar>
                  </form>
                </>
              )}
            </article>
          ))}
        </div>
      </section>
    </>
  );
}
