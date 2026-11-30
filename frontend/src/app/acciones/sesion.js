"use server";

import { redirect } from "next/navigation";
import { pedir } from "../../servidor/backend";
import { guardarSesion, terminarSesion } from "../../servidor/sesion";
import { destinoTrasIngresar } from "../../utils/rutas";

function fallo(valores, estado, datos, mensajeSinPermiso) {
  const mensaje = estado === 0
    ? "El servicio de autenticación no responde. Revisa que los microservicios estén encendidos."
    : estado === 401 ? mensajeSinPermiso : datos?.mensaje;
  return { valores, mensaje, campos: datos?.campos ?? {} };
}

export async function iniciarSesion(estadoPrevio, formulario) {
  const correo = String(formulario.get("correo") ?? "");
  const clave = String(formulario.get("clave") ?? "");
  const { estado, datos } = await pedir("auth", "/api/auth/login", { metodo: "POST", cuerpo: { correo, clave } });
  if (estado !== 200) {
    return fallo({ correo }, estado, datos, "Correo o contraseña incorrectos, o cuenta bloqueada temporalmente.");
  }
  await guardarSesion(datos);
  redirect(destinoTrasIngresar(datos.usuario.rol, formulario.get("volver")));
}

export async function registrarse(estadoPrevio, formulario) {
  const nombre = String(formulario.get("nombre") ?? "");
  const correo = String(formulario.get("correo") ?? "");
  const clave = String(formulario.get("clave") ?? "");
  const { estado, datos } = await pedir("auth", "/api/auth/registro", {
    metodo: "POST",
    cuerpo: { nombre, correo, clave },
  });
  if (estado !== 201) {
    return fallo({ nombre, correo }, estado, datos, "No se pudo crear la cuenta.");
  }
  await guardarSesion(datos);
  redirect("/");
}

export async function cerrarSesion() {
  await terminarSesion();
  redirect("/ingresar");
}
