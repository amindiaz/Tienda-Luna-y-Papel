# Especificación de Requisitos de Software (ERS)

**Proyecto:** Luna y Papel, tienda en línea de una papelería
**Asignatura:** DSY1104 Desarrollo Fullstack II, Evaluación Parcial N.º 3
**Versión:** 4.0 (integra backend en Spring Boot, base de datos, JWT y roles)
**Fecha:** noviembre de 2026
**Integrantes del equipo:** _(completar con los nombres reales)_

## 1. Propósito y alcance

Permite ver el catálogo, hacer pedidos con retiro en el local, contactar a la tienda y administrarla según el rol.

**Dentro del alcance:** catálogo, cuentas con roles, pedidos de un producto, control de stock, mensajes de contacto y panel de administración.

**Fuera del alcance:** pagos en línea, envío de correos, carrito con varios productos, cálculo de despacho y recuperación de contraseña.

## 2. Usuarios

| Rol | Descripción |
|---|---|
| Visitante | Sin cuenta: mira el catálogo, calcula un total y envía mensajes |
| CLIENTE | Confirma pedidos y administra los propios |
| VENDEDOR | Gestiona pedidos, inventario y mensajes |
| ADMIN | Todo lo anterior, más productos, usuarios y eliminaciones |

## 3. Requisitos funcionales

| Id | Requisito | Dónde | Prueba |
|---|---|---|---|
| RF-01 | Navegación según el rol, con menú adaptable a móvil | `Menu`, `Encabezado`, `permisos.js` | QUnit 3, 4, 15 |
| RF-02 | Catálogo desde la base de datos | `productos-service`, `/productos` | QUnit 1, 2; integración |
| RF-03 | Formulario de pedido con validaciones y total | `FormularioPedido` | QUnit 5 a 10 |
| RF-04 | Registro de cuentas de cliente | `/registro`, `auth-service` | Integración |
| RF-05 | Inicio y cierre de sesión | `/ingresar`, `auth-service` | JUnit, integración, navegador |
| RF-06 | La sesión persiste al recargar y se renueva sola | cookies, `proxy.js` | Navegador |
| RF-07 | Restricción de páginas y acciones por rol en frontend y backend | `permisos.js`, `requerirRol`, Spring Security | QUnit 12; JUnit; integración |
| RF-08 | Al confirmar un pedido, el servidor calcula el total y reserva stock | `pedidos-service` | JUnit, integración |
| RF-09 | No vender más unidades que las disponibles | `inventario-service` | JUnit, integración |
| RF-10 | El cliente edita o cancela sus pedidos pendientes | `/mis-pedidos` | Integración, navegador |
| RF-11 | Estados: Pendiente, En preparación, Listo, Entregado; cancelar antes de entregar devuelve stock | `pedidos-service` | JUnit, integración |
| RF-12 | CRUD de productos y categorías (categorías por API) | `/admin/productos`, `productos-service` | JUnit, integración |
| RF-13 | CRUD de inventario con historial (por API) y alerta de stock bajo | `/admin/inventario` | Integración, navegador |
| RF-14 | CRUD de mensajes de contacto | `/contacto`, `/admin/mensajes` | JUnit, integración |
| RF-15 | CRUD de usuarios y roles | `/admin/usuarios` | Integración, navegador |
| RF-16 | Resumen de la tienda en el panel | `/admin` | QUnit 11; navegador |

## 4. Reglas de negocio

- Cantidad por pedido: entero de 1 a 10. Precio: entero de 1 a 1.000.000.
- El precio y el total salen del catálogo en el servidor; el pedido guarda copia del nombre y del precio.
- Un pedido sin stock suficiente se rechaza.
- El registro público siempre crea el rol CLIENTE.
- Contraseña de 8 a 72 caracteres con letras y números. Cinco intentos fallidos bloquean la cuenta 5 minutos.
- Un ADMIN no puede eliminarse, desactivarse ni quitarse el rol a sí mismo.
- No se elimina una categoría con productos.

## 5. Requisitos no funcionales

| Id | Requisito | Estado |
|---|---|---|
| RNF-01 | Diseño adaptable | Revisado a 375 y 1280 px |
| RNF-02 | Contraseñas cifradas y tokens firmados | BCrypt, RS256 |
| RNF-03 | Tokens inaccesibles para JavaScript | Cookies `httpOnly` |
| RNF-04 | API documentada | Swagger en los 5 servicios |
| RNF-05 | Un servicio caído no deja colgada la tienda | Tiempos límite y avisos |
| RNF-06 | HTTPS | No incluido (demostración local) |
| RNF-07 | Contraste WCAG 2.1 AA | No verificado |

## 6. Arquitectura y tecnologías

- Frontend: Next.js 16, React 19, Tailwind CSS 4 y QUnit.
- Backend: Java 21, Spring Boot 3.5, Spring Security (JWT), Spring Data JPA y springdoc (Swagger).
- Datos: PostgreSQL 17 en Docker, una base por microservicio.
- Microservicios: auth (8081), productos (8082), inventario (8083), pedidos (8084) y contacto (8085).
