import Icone from './Icone'

export default function BotaoAcao({
  children,
  onClick,
  desabilitado = false,
  carregando = false,
  variante = 'primario',
  tipo = 'button',
  icone,
  className = '',
}) {
  return (
    <button
      type={tipo}
      onClick={onClick}
      disabled={desabilitado || carregando}
      aria-busy={carregando}
      className={`btn btn-${variante} ${className}`}
    >
      {icone && <Icone nome={icone} />}
      {carregando ? 'Aguarde…' : children}
    </button>
  )
}
