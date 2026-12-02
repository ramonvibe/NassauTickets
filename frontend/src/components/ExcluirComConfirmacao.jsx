import { useState } from 'react'
import BotaoAcao from './BotaoAcao'

// Exclusão em dois passos na própria linha (sem modal).
export default function ExcluirComConfirmacao({ item, aoConfirmar, desabilitado = false }) {
  const [confirmando, setConfirmando] = useState(false)

  if (!confirmando) {
    return (
      <BotaoAcao variante="perigo" icone="lixeira" desabilitado={desabilitado} onClick={() => setConfirmando(true)}>
        Excluir {item}
      </BotaoAcao>
    )
  }

  return (
    <span className="flex flex-wrap gap-2">
      <BotaoAcao
        variante="perigo"
        desabilitado={desabilitado}
        onClick={() => {
          setConfirmando(false)
          aoConfirmar()
        }}
      >
        Confirmar exclusão
      </BotaoAcao>
      <BotaoAcao variante="sec" onClick={() => setConfirmando(false)}>Cancelar</BotaoAcao>
    </span>
  )
}
