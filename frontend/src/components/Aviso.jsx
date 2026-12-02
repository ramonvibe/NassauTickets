import Icone from './Icone'

const ICONES = { erro: 'aviso', alerta: 'aviso', ok: 'ok' }

// tipo: erro | alerta | ok | info. A área com aria-live fica na página que o usa.
export default function Aviso({ tipo = 'info', children }) {
  return (
    <div className={`aviso aviso-${tipo}`}>
      {ICONES[tipo] && <Icone nome={ICONES[tipo]} />}
      <span>{children}</span>
    </div>
  )
}
