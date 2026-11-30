import Link from "next/link";
import Avisos from "../../../components/Avisos";
import Boton from "../../../components/Boton";
import BotonConfirmar from "../../../components/BotonConfirmar";
import Mensaje from "../../../components/Mensaje";
import Titulo from "../../../components/Titulo";
import { obtenerProductos } from "../../../servidor/backend";
import { requerirRol } from "../../../servidor/sesion";
import { formatearPesos } from "../../../utils/calcularTotal";
import { rolesDeAccion } from "../../../utils/permisos";
import { buscarProducto } from "../../../utils/productos";
import { crearProducto, editarProducto, eliminarProducto } from "../../acciones/productos";

export default async function AdminProductos({ searchParams }) {
  await requerirRol(rolesDeAccion("gestionarProductos"), "/admin/productos");
  const { ok, error, editar } = await searchParams;
  const productos = await obtenerProductos();
  const enEdicion = productos && editar ? buscarProducto(productos, editar) : undefined;

  return (
    <>
      <Titulo sobretitulo="Administración" titulo="Productos">
        <p>Crear, editar y eliminar productos del catálogo. Solo administradores.</p>
      </Titulo>

      <section className="px-4 py-8 md:px-8 md:py-12">
        <Avisos ok={ok} error={error} />
        {productos === null && <Mensaje tipo="error">No se pudo cargar el catálogo.</Mensaje>}

        {productos && (
          <>
            <div className="overflow-x-auto bg-white">
              <table className="w-full text-left">
                <thead className="bg-oliva text-white">
                  <tr>
                    <th className="px-4 py-3">Producto</th>
                    <th className="px-4 py-3">Categoría</th>
                    <th className="px-4 py-3 text-right">Precio</th>
                    <th className="px-4 py-3 text-right">Acciones</th>
                  </tr>
                </thead>
                <tbody>
                  {productos.map((producto) => (
                    <tr className="border-t border-[tan]" key={producto.id}>
                      <td className="px-4 py-3">{producto.nombre}</td>
                      <td className="px-4 py-3">{producto.categoria}</td>
                      <td className="px-4 py-3 text-right">{formatearPesos(producto.precio)}</td>
                      <td className="px-4 py-3">
                        <div className="flex justify-end gap-3">
                          <Link
                            className="flex min-h-11 items-center font-bold"
                            href={"/admin/productos?editar=" + producto.id + "#formulario"}
                            aria-label={"Editar " + producto.nombre}
                          >
                            Editar
                          </Link>
                          <form action={eliminarProducto}>
                            <input type="hidden" name="id" value={producto.id} />
                            <BotonConfirmar
                              pregunta={`¿Eliminar ${producto.nombre}? No se puede deshacer.`}
                              etiqueta={"Eliminar " + producto.nombre}
                            >
                              Eliminar
                            </BotonConfirmar>
                          </form>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            <h2 id="formulario" className="mb-3 mt-10">
              {enEdicion ? "Editar " + enEdicion.nombre : "Agregar producto"}
            </h2>
            <form
              key={enEdicion?.id ?? "nuevo"}
              action={enEdicion ? editarProducto : crearProducto}
              className="border-t-[6px] border-dorado bg-white p-6"
            >
              {enEdicion && <input type="hidden" name="id" value={enEdicion.id} />}
              <div className="grid gap-4 md:grid-cols-2">
                <div>
                  <label htmlFor="nombre" className="etiqueta">Nombre</label>
                  <input id="nombre" name="nombre" type="text" className="campo" minLength={3} maxLength={60} defaultValue={enEdicion?.nombre} required />
                </div>
                <div>
                  <label htmlFor="categoria" className="etiqueta">Categoría</label>
                  <input id="categoria" name="categoria" type="text" className="campo" minLength={3} maxLength={30} defaultValue={enEdicion?.categoria} required />
                </div>
                <div className="md:col-span-2">
                  <label htmlFor="descripcion" className="etiqueta">Descripción</label>
                  <input id="descripcion" name="descripcion" type="text" className="campo" minLength={5} maxLength={120} defaultValue={enEdicion?.descripcion} required />
                </div>
                <div>
                  <label htmlFor="precio" className="etiqueta">Precio (pesos, número entero)</label>
                  <input id="precio" name="precio" type="number" min="1" max="1000000" step="1" className="campo" defaultValue={enEdicion?.precio} required />
                </div>
                {!enEdicion && (
                  <div>
                    <label htmlFor="stock" className="etiqueta">Stock inicial</label>
                    <input id="stock" name="stock" type="number" min="0" max="100000" step="1" className="campo" defaultValue={10} required />
                  </div>
                )}
              </div>
              <div className="mt-4 flex flex-wrap items-center gap-4">
                <Boton tipo="submit">{enEdicion ? "Guardar cambios" : "Agregar producto"}</Boton>
                {enEdicion && <Link href="/admin/productos">Dejar de editar</Link>}
              </div>
            </form>
          </>
        )}
      </section>
    </>
  );
}
