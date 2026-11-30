import FormularioPedido from "../../components/FormularioPedido";
import Mensaje from "../../components/Mensaje";
import Titulo from "../../components/Titulo";
import { obtenerProductos } from "../../servidor/backend";
import { obtenerSesion } from "../../servidor/sesion";
import { buscarProducto } from "../../utils/productos";
import { confirmarPedido } from "../acciones/pedidos";

export default async function Pedido({ searchParams }) {
  const { producto } = await searchParams;
  const productos = await obtenerProductos();
  const sesion = await obtenerSesion();
  const usuario = sesion ? { nombre: sesion.usuario.nombre, correo: sesion.usuario.correo } : null;
  const hayProductos = productos !== null && productos.length > 0;
  const productoInicial = hayProductos && buscarProducto(productos, producto) ? producto : "";

  return (
    <>
      <Titulo sobretitulo="Pedidos" titulo="Solicita tu pedido">
        <p>Completa los datos, revisa el total y confírmalo.</p>
      </Titulo>

      <section className="px-4 py-8 md:px-8 md:py-12">
        <div className="grid gap-6 lg:grid-cols-3">
          <div className="lg:col-span-2">
            {productos === null && (
              <Mensaje tipo="error">
                No se pudieron cargar los productos. Revisa que los microservicios estén encendidos.
              </Mensaje>
            )}
            {productos !== null && productos.length === 0 && <p>Por ahora no hay productos disponibles.</p>}
            {hayProductos && (
              <FormularioPedido
                productos={productos}
                productoInicial={productoInicial}
                usuario={usuario}
                confirmarPedido={confirmarPedido}
              />
            )}
          </div>
          <aside className="bg-durazno p-6">
            <h2 className="text-xl">Información de compra</h2>
            <p>El total se calcula con el precio del catálogo y la cantidad.</p>
            <p>Retiro: Avenida Irarrázaval 1800, Ñuñoa.</p>
            <p className="mb-0">Horario: lunes a sábado, de 10:00 a 18:00.</p>
          </aside>
        </div>
      </section>
    </>
  );
}
