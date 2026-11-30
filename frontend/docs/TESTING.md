# Documento de testing y cobertura

Proyecto Luna y Papel, DSY1104 Evaluación Parcial N.º 3. Los resultados salen de ejecuciones del 26-11-2026 en Windows 11, Node.js 24.21.0, JDK 21 y Chromium / Edge.

## 1. Niveles de prueba

| Nivel | Herramienta | Comando | Resultado |
|---|---|---|---|
| Frontend: componentes y reglas | QUnit 3 + Testing Library | `npm run test:web` | 19 de 19 |
| Backend: integración por microservicio | JUnit 5 + MockMvc + H2 | `.\mvnw.cmd verify` (backend) | 19 de 19 |
| Integración entre los 5 microservicios y PostgreSQL | Script de Node | `node pruebas/integracion.mjs` (backend) | 103 de 103 comprobaciones |
| Frontend y backend en el navegador | Recorrido automatizado con Edge | script de apoyo, no incluido en el repositorio | 60 de 60 comprobaciones |

## 2. Pruebas web (QUnit)

`tests/servidor.js` compila las pruebas con esbuild y sirve una página; QUnit las ejecuta en el navegador y `tests/cobertura.js` muestra la cobertura. No necesitan el backend: reciben los productos desde `tests/datos/productos.json`. El frontend no usa mocks ni espías (decisión del equipo).

| N.º | Archivo | Objetivo |
|---|---|---|
| 1 | `productos.spec.jsx` | La lista muestra los cuatro productos con sus precios |
| 2 | `productos.spec.jsx` | Una tarjeta muestra sus propiedades y arma el enlace «Pedir» |
| 3 | `encabezado.spec.jsx` | El botón abre y cierra el menú |
| 4 | `encabezado.spec.jsx` | El menú marca la ruta actual |
| 5 | `formularioPedido.spec.jsx` | Campo controlado, sin errores antes de enviar |
| 6 | `formularioPedido.spec.jsx` | Un formulario inválido muestra errores que se pueden corregir |
| 7 | `validaciones.spec.js` | Cantidad entera de 1 a 10 |
| 8 | `validaciones.spec.js` | Total y formato en pesos |
| 9 | `formularioPedido.spec.jsx` | Un formulario válido muestra total y aviso |
| 10 | `formularioPedido.spec.jsx` | «Limpiar» restablece todo |
| 11 | `validaciones.spec.js` | Resumen del catálogo para el panel |
| 12 | `sesion.spec.jsx` | Cada rol entra solo a sus rutas y acciones |
| 13 | `validaciones.spec.js` | Validación de producto nuevo |
| 14 | `validaciones.spec.js` | Id del producto a partir del nombre |
| 15 | `sesion.spec.jsx` | El menú cambia según el usuario |
| 16 | `sesion.spec.jsx` | Solo se redirige a rutas propias y permitidas |
| 17 | `sesion.spec.jsx` | Lectura del token y detección de vencimiento |
| 18 | `sesion.spec.jsx` | Sin sesión se pide ingresar; con sesión se puede confirmar |
| 19 | `sesion.spec.jsx` | Mensajes para cada código de error |

Cobertura de `src/components` y `src/utils`: sentencias 86,29 %, ramas 74,46 %, funciones 77,42 %.

Sin cobertura web: `Avisos`, `BotonConfirmar`, `PiePagina`, `Titulo`, el envío de `FormularioConEstado`, la confirmación del pedido contra el backend, `src/app`, `src/servidor` y `src/proxy.js`. Esos flujos se comprobaron con el recorrido en el navegador (sección 4).

## 3. Integración del backend

Pruebas `*IT.java`:

| Servicio | Pruebas | Qué verifican |
|---|---|---|
| auth | 5 | Perfil con token real, roles, rotación y reuso, cierre de sesión, bloqueo por intentos |
| productos | 5 | Catálogo público, ids originales, permisos, ciclo CRUD, validación |
| inventario | 4 | Reserva idempotente, sin sobreventa, clave interna, permisos |
| pedidos | 4 | Total del servidor, sin stock no se guarda, dueño del pedido, estados (con dobles de Mockito para los otros servicios) |
| contacto | 1 | Envío público y gestión por rol |

`pruebas/integracion.mjs` usa los servicios reales: Swagger, token alterado, rotación, CRUD de los cinco, códigos 400, 401, 403, 404 y 409, y el flujo pedido, catálogo e inventario.

## 4. Recorrido en el navegador

Con la tienda (`npm start`) y los cinco servicios encendidos:

- Visitante: catálogo, contacto, cálculo del total, rutas protegidas que redirigen a `/ingresar`, registro.
- Cliente: error de login, cookies `httpOnly` invisibles para JavaScript, pedido, edición y cancelación, sesión tras recargar, `/admin` redirige a `/sin-permiso`, renovación automática al faltar el token de acceso, rotación y cierre de sesión.
- Vendedor: panel, estado de pedidos, inventario y mensajes; sin acceso a productos ni usuarios.
- Administrador: crear, editar y eliminar productos y usuarios.
- Ancho de 375 px sin desplazamiento horizontal en 11 rutas.
- Swagger de los cinco servicios. Sin errores de JavaScript en las páginas.

El recorrido encontró que dos productos de partida no tenían stock porque su id no coincidía; se corrigió y quedó una prueba.

## 5. No comprobado

Firefox y Safari, dispositivos físicos, lectores de pantalla, contraste, carga con muchos usuarios y el arranque en Linux o macOS.
