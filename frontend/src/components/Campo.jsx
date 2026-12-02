// Campo com rótulo sempre visível. Com `children` vira <select>.
export default function Campo({ rotulo, id, ajuda, children, ...props }) {
  const descricao = ajuda ? `${id}-ajuda` : undefined
  return (
    <div className="campo">
      <label htmlFor={id}>{rotulo}</label>
      {children ? (
        <select id={id} aria-describedby={descricao} {...props}>{children}</select>
      ) : (
        <input id={id} aria-describedby={descricao} {...props} />
      )}
      {ajuda && <p id={descricao} className="ajuda">{ajuda}</p>}
    </div>
  )
}
