function Titulo({ sobretitulo, titulo, children }) {
  return (
    <section className="titulo">
      <p className="texto-pequeno">{sobretitulo}</p>
      <h1>{titulo}</h1>
      {children}
    </section>
  );
}

export default Titulo;
