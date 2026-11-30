import Mensaje from "../../components/Mensaje";
import Titulo from "../../components/Titulo";
import { leer, obtenerProductos } from "../../servidor/backend";
import { requerirRol } from "../../servidor/sesion";
import { formatearPesos } from "../../utils/calcularTotal";
import { rolesDeRuta } from "../../utils/permisos";
import { resumirProductos } from "../../utils/resumenProductos";

function Cifra({ titulo, valor, detalle }) {
  return (
    <article className="border-l-4 border-dorado bg-white p-5">
      <p className="texto-pequeno">{titulo}</p>
      <p className="mb-0 text-2xl font-bold text-oliva">{valor ?? "Sin datos"}</p>
      {detalle && <p className="mb-0">{detalle}</p>}
    </article>
  );
}

export default async function Panel() {
  const { token } = await requerirRol(rolesDeRuta("/admin"), "/admin");
  const [productos, pedidos, stock, mensajes] = await Promise.all([
    obtenerProductos(),
    leer("pedidos", "/api/pedidos?estado=PENDIENTE", token),
    leer("inventario", "/api/inventario", token),
    leer("contacto", "/api/mensajes?estado=NUEVO", token),
  ]);
  const resumen = productos === null ? null : resumirProductos(productos);
  const faltaAlgo = [productos, pedidos, stock, mensajes].includes(null);

  return (
    <>
      <Titulo sobretitulo="Administración" titulo="Panel de la tienda">
        <p>Resumen de lo que entregan los microservicios.</p>
      </Titulo>

      <section className="px-4 py-8 md:px-8 md:py-12">
        {faltaAlgo && (
          <Mensaje tipo="error">Algún servicio no respondió. Revisa que los cinco estén encendidos.</Mensaje>
        )}
        <div className="grid grid-cols-1 gap-6 sm:grid-cols-2 lg:grid-cols-3">
          <Cifra titulo="Pedidos pendientes" valor={pedidos?.length} />
          <Cifra titulo="Productos con stock bajo" valor={stock?.filter((s) => s.bajoMinimo).length} />
          <Cifra titulo="Mensajes nuevos" valor={mensajes?.length} />
          <Cifra titulo="Productos" valor={productos?.length} detalle={resumen && "Precio promedio " + formatearPesos(resumen.promedio)} />
          <Cifra titulo="Más caro" valor={resumen?.masCaro.nombre} detalle={resumen && formatearPesos(resumen.masCaro.precio)} />
          <Cifra titulo="Más barato" valor={resumen?.masBarato.nombre} detalle={resumen && formatearPesos(resumen.masBarato.precio)} />
        </div>

        {resumen && (
          <>
            <h2 className="mb-3 mt-10">Productos por categoría</h2>
            <ul className="flex flex-wrap gap-3">
              {resumen.categorias.map((categoria) => (
                <li className="bg-durazno px-4 py-2" key={categoria.nombre}>
                  {categoria.nombre}: <strong>{categoria.cantidad}</strong>
                </li>
              ))}
            </ul>
          </>
        )}
      </section>
    </>
  );
}
