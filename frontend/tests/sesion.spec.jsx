import { render, screen, fireEvent, cleanup } from "@testing-library/react";
import Menu from "../src/components/Menu";
import FormularioPedido from "../src/components/FormularioPedido";
import { puedeEntrar, puede, enlacesPanel } from "../src/utils/permisos";
import { rutaSegura, destinoTrasIngresar } from "../src/utils/rutas";
import { leerToken, tokenPorVencer } from "../src/utils/token";
import { textoError } from "../src/utils/avisos";
import productos from "./datos/productos.json";

function tokenDePrueba(datos) {
  const codificar = (objeto) =>
    btoa(String.fromCharCode(...new TextEncoder().encode(JSON.stringify(objeto))))
      .replace(/\+/g, "-").replace(/\//g, "_").replace(/=+$/, "");
  return codificar({ alg: "RS256" }) + "." + codificar(datos) + ".firma";
}

QUnit.module("Sesión y permisos por rol", (hooks) => {
  hooks.afterEach(cleanup);

  QUnit.test("12. cada rol entra solo a sus rutas", (assert) => {
    assert.true(puedeEntrar(undefined, "/productos"));
    assert.false(puedeEntrar(undefined, "/mis-pedidos"));
    assert.false(puedeEntrar("CLIENTE", "/admin"));
    assert.false(puedeEntrar("CLIENTE", "/admin/pedidos"));
    assert.true(puedeEntrar("VENDEDOR", "/admin/inventario"));
    assert.false(puedeEntrar("VENDEDOR", "/admin/usuarios"));
    assert.false(puedeEntrar("VENDEDOR", "/admin/productos"));
    assert.true(puedeEntrar("ADMIN", "/admin/usuarios"));
    assert.false(puede("VENDEDOR", "eliminarRegistros"));
    assert.false(puede("ADMIN", "accion-inventada"));
    assert.equal(enlacesPanel("VENDEDOR").length, 4);
    assert.equal(enlacesPanel("ADMIN").length, 6);
  });

  QUnit.test("15. el menú muestra enlaces distintos según el usuario", (assert) => {
    render(<Menu rutaActual="/" />);
    assert.ok(screen.getByRole("link", { name: "Ingresar" }));
    assert.equal(screen.queryByRole("link", { name: "Panel" }), null);
    cleanup();

    render(<Menu rutaActual="/" usuario={{ nombre: "Ana", rol: "CLIENTE" }} />);
    assert.ok(screen.getByRole("link", { name: "Mis pedidos" }));
    assert.equal(screen.queryByRole("link", { name: "Panel" }), null);
    assert.equal(screen.queryByRole("link", { name: "Ingresar" }), null);
    cleanup();

    render(<Menu rutaActual="/" usuario={{ nombre: "Leo", rol: "VENDEDOR" }} />);
    assert.equal(screen.getByRole("link", { name: "Panel" }).getAttribute("href"), "/admin");
  });

  QUnit.test("16. solo se vuelve a rutas del propio sitio y permitidas para el rol", (assert) => {
    assert.equal(rutaSegura("/pedido?producto=estuche-tela"), "/pedido?producto=estuche-tela");
    ["//otro.sitio", "/\\otro.sitio", "https://otro.sitio", "javascript:alert(1)", "", undefined].forEach((destino) => {
      assert.equal(rutaSegura(destino), "", String(destino));
    });
    assert.equal(destinoTrasIngresar("CLIENTE", "/admin"), "/");
    assert.equal(destinoTrasIngresar("ADMIN", ""), "/admin");
    assert.equal(destinoTrasIngresar("CLIENTE", "/mis-pedidos"), "/mis-pedidos");
  });

  QUnit.test("17. se lee el rol del token y se detecta cuándo hay que renovarlo", (assert) => {
    const token = tokenDePrueba({ rol: "CLIENTE", nombre: "Sofía", exp: 1000 });
    assert.equal(leerToken(token).rol, "CLIENTE");
    assert.equal(leerToken(token).nombre, "Sofía");
    assert.strictEqual(leerToken("no-es-un-token"), null);
    assert.strictEqual(leerToken("a.%%%.c"), null);
    assert.strictEqual(leerToken(undefined), null);
    assert.false(tokenPorVencer(token, 30, 900));
    assert.true(tokenPorVencer(token, 30, 980));
    assert.true(tokenPorVencer(undefined));
  });

  QUnit.test("18. sin sesión se invita a ingresar; con sesión se puede confirmar el pedido", (assert) => {
    const completar = () => {
      fireEvent.change(screen.getByLabelText("Producto"), { target: { value: "estuche-tela" } });
      fireEvent.click(screen.getByRole("button", { name: "Calcular total" }));
    };

    render(<FormularioPedido productos={productos} />);
    fireEvent.change(screen.getByLabelText("Nombre completo"), { target: { value: "Sofía Rojas" } });
    fireEvent.change(screen.getByLabelText("Correo electrónico"), { target: { value: "sofia@correo.cl" } });
    completar();
    assert.ok(screen.getByRole("link", { name: "ingresa con tu cuenta" }));
    assert.equal(screen.queryByRole("button", { name: "Confirmar pedido" }), null);
    cleanup();

    render(<FormularioPedido productos={productos} usuario={{ nombre: "Ana Soto", correo: "ana@correo.cl" }} />);
    assert.equal(screen.getByLabelText("Nombre completo").value, "Ana Soto");
    completar();
    assert.ok(screen.getByRole("button", { name: "Confirmar pedido" }));
  });

  QUnit.test("19. los códigos de error del backend se traducen para el usuario", (assert) => {
    assert.equal(textoError(undefined), "");
    assert.equal(textoError("403"), "Tu rol no permite esa acción.");
    assert.ok(textoError("0").includes("no está disponible"));
  });
});
