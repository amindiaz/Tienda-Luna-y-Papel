import MenuPanel from "../../components/MenuPanel";
import { requerirRol } from "../../servidor/sesion";
import { rolesDeRuta } from "../../utils/permisos";

export default async function LayoutPanel({ children }) {
  const { usuario } = await requerirRol(rolesDeRuta("/admin"), "/admin");
  return (
    <>
      <MenuPanel rol={usuario.rol} />
      {children}
    </>
  );
}
