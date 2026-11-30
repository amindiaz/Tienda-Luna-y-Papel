# Luna y Papel

Aplicación web de una papelería ficticia de Ñuñoa: catálogo, pedidos, contacto y un panel de administración con roles. El frontend está hecho en Next.js y se conecta a cinco microservicios Spring Boot con PostgreSQL.

## Requisitos

- Windows con PowerShell.
- JDK 21 (sirve de 21 a 25).
- Docker Desktop abierto.
- Node.js 20 o superior.

## Iniciar la aplicación

1. Desde la raíz del repositorio, iniciar el backend:

```powershell
cd backend
```

```powershell
.\iniciar.ps1
```

2. En otra terminal, desde la raíz, iniciar la tienda:

```powershell
cd frontend
```

```powershell
npm ci
```

```powershell
npm run build
```

```powershell
npm start
```

3. Abrir http://localhost:3000.

## Probar en el navegador

Los correos y contraseñas de prueba están en [`backend/.env.example`](backend/.env.example). Son solo para uso local.

| Quién | Qué probar |
|---|---|
| Visitante | Ver el catálogo, enviar un mensaje en Contacto, calcular un pedido y crear una cuenta |
| Cliente | Iniciar sesión, confirmar un pedido y revisarlo, editarlo o cancelarlo en «Mis pedidos» |
| Vendedor | En `/admin`: cambiar el estado de pedidos, ajustar inventario y gestionar mensajes |
| Administrador | Lo anterior, además de crear, editar y eliminar productos y usuarios |

## Pruebas automáticas

Frontend (QUnit), desde `frontend`. Después, abrir http://localhost:3002:

```powershell
npm run test:web
```

Microservicios (JUnit), desde `backend`:

```powershell
.\mvnw.cmd verify
```

Integración, desde `backend` y con los servicios encendidos:

```powershell
node pruebas/integracion.mjs
```

## Apagar

En la tienda, `Ctrl+C`. En `backend`:

```powershell
.\detener.ps1
```
