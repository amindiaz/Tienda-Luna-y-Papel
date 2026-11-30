import Mensaje from "./Mensaje";
import { textoError, textoExito } from "../utils/avisos";

function Avisos({ ok, error }) {
  return (
    <div aria-live="polite">
      {textoExito(ok) && <Mensaje tipo="exito">{textoExito(ok)}</Mensaje>}
      {textoError(error) && <Mensaje tipo="error">{textoError(error)}</Mensaje>}
    </div>
  );
}

export default Avisos;
