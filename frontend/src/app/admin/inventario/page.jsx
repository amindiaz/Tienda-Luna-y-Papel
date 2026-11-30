import Avisos from "../../../components/Avisos";
import Boton from "../../../components/Boton";
import BotonConfirmar from "../../../components/BotonConfirmar";
import Mensaje from "../../../components/Mensaje";
import Titulo from "../../../components/Titulo";
import { leer, obtenerProductos } from "../../../servidor/backend";
import { requerirRol } from "../../../servidor/sesion";
import { puede, rolesDeAccion } from "../../../utils/permisos";
import { eliminarStock, guardarStock } from "../../acciones/inventario";

export default async function Inventario({ searchParams }) {
  const { token, usuario } = await requerirRol(rolesDeAccion("gestionarInventario"), "/admin/inventario");
  const { ok, error } = await searchParams;
  const [productos, stock] = await Promise.all([obtenerProductos(), leer("inventario", "/api/inventario", token)]);
  const listo = productos !== null && stock !== null;

  return (
    <>
      <Titulo sobretitulo="Administración" titulo="Inventario">
        <p>Unidades disponibles. Las reservadas por pedidos ya están descontadas.</p>
      </Titulo>

      <section className="px-4 py-8 md:px-8 md:py-12">
        <Avisos ok={ok} error={error} />
        {!listo && <Mensaje tipo="error">No se pudo cargar el inventario.</Mensaje>}
        <div className="grid gap-6 md:grid-cols-2">
          {listo &&
            productos.map((producto) => {
              const registro = stock.find((s) => s.productoId === producto.id);
              return (
                <article className="border border-[tan] bg-white p-5" key={producto.id}>
                  <h2 className="text-xl">{producto.nombre}</h2>
                  <p>
                    {!registro && <strong>Sin registro de stock: no se puede pedir.</strong>}
                    {registro && (registro.bajoMinimo ? <strong className="text-error">Stock bajo</strong> : "Stock suficiente")}
                  </p>
                  <form action={guardarStock} className="grid grid-cols-2 gap-3" key={JSON.stringify(registro)}>
                    <input type="hidden" name="productoId" value={producto.id} />
                    <input type="hidden" name="nuevo" value={registro ? "no" : "si"} />
                    <label className="etiqueta">
                      Cantidad
                      <input name="cantidad" type="number" min="0" max="100000" className="campo" defaultValue={registro?.cantidad ?? 0} required />
                    </label>
                    <label className="etiqueta">
                      Stock mínimo
                      <input name="stockMinimo" type="number" min="0" max="100000" className="campo" defaultValue={registro?.stockMinimo ?? 5} required />
                    </label>
                    <div>
                      <Boton tipo="submit">{registro ? "Guardar" : "Crear stock"}</Boton>
                    </div>
                  </form>
                  {registro && puede(usuario.rol, "eliminarRegistros") && (
                    <form action={eliminarStock} className="mt-3">
                      <input type="hidden" name="productoId" value={producto.id} />
                      <BotonConfirmar pregunta={`¿Eliminar el registro de stock de ${producto.nombre}?`}>
                        Eliminar registro
                      </BotonConfirmar>
                    </form>
                  )}
                </article>
              );
            })}
        </div>
      </section>
    </>
  );
}
