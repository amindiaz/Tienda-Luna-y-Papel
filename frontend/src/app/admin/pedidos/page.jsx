import Link from "next/link";
import Avisos from "../../../components/Avisos";
import BotonConfirmar from "../../../components/BotonConfirmar";
import Mensaje from "../../../components/Mensaje";
import Titulo from "../../../components/Titulo";
import { leer } from "../../../servidor/backend";
import { requerirRol } from "../../../servidor/sesion";
import { formatearPesos } from "../../../utils/calcularTotal";
import { formatearFecha, nombresEstado } from "../../../utils/formatos";
import { puede, rolesDeAccion } from "../../../utils/permisos";
import { cambiarEstadoPedido, eliminarPedido } from "../../acciones/pedidos";

export default async function AdminPedidos({ searchParams }) {
  const { token, usuario } = await requerirRol(rolesDeAccion("gestionarPedidos"), "/admin/pedidos");
  const { ok, error } = await searchParams;
  const pedidos = await leer("pedidos", "/api/pedidos", token);

  return (
    <>
      <Titulo sobretitulo="Administración" titulo="Pedidos">
        <p>Avanza cada pedido hasta entregarlo. Al cancelarlo, las unidades vuelven al stock.</p>
      </Titulo>

      <section className="px-4 py-8 md:px-8 md:py-12">
        <Avisos ok={ok} error={error} />
        {pedidos === null && <Mensaje tipo="error">No se pudieron cargar los pedidos.</Mensaje>}
        {pedidos?.length === 0 && <p>Todavía no hay pedidos. <Link href="/pedido">Crear uno</Link></p>}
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
                {pedido.nombre} ({pedido.correo})
                {pedido.comentario && <><br />Comentario: {pedido.comentario}</>}
              </p>
              <p>
                Estado: <strong>{nombresEstado[pedido.estado]}</strong>
              </p>
              <div className="flex flex-wrap gap-2">
                {pedido.estadosSiguientes.map((estado) => (
                  <form action={cambiarEstadoPedido} key={estado}>
                    <input type="hidden" name="id" value={pedido.id} />
                    <input type="hidden" name="estado" value={estado} />
                    <button type="submit" className={estado === "CANCELADO" ? "boton boton-gris" : "boton"}>
                      {estado === "CANCELADO" ? "Cancelar pedido" : "Pasar a " + nombresEstado[estado].toLowerCase()}
                    </button>
                  </form>
                ))}
                {puede(usuario.rol, "eliminarRegistros") && (
                  <form action={eliminarPedido}>
                    <input type="hidden" name="id" value={pedido.id} />
                    <BotonConfirmar pregunta={`¿Eliminar el pedido N.º ${pedido.id}? No se puede deshacer.`}>
                      Eliminar
                    </BotonConfirmar>
                  </form>
                )}
              </div>
            </article>
          ))}
        </div>
      </section>
    </>
  );
}
