import { useEffect, useState } from 'react'
import { lerSessao, limparSessao, sair } from '../services/api'
import { irPara } from '../utils/rotas'
import Shell from '../components/Shell'
import BotaoAcao from '../components/BotaoAcao'
import AbaRelatorios from './gestor/AbaRelatorios'
import AbaCadastros from './gestor/AbaCadastros'

const ABAS = [
  { id: 'relatorios', titulo: 'Relatórios' },
  { id: 'cadastros', titulo: 'Cadastros' },
]

function PainelGestor({ sessao, tema, alternarTema }) {
  const [aba, setAba] = useState('relatorios')

  async function aoSair() {
    try {
      await sair()
    } catch {
      // a sessão local é encerrada mesmo sem resposta do servidor
    }
    limparSessao()
    irPara('/login')
  }

  const acoes = (
    <>
      <span className="mudo">{sessao.nome} (Gestor)</span>
      <a href="#/atendente" className="btn btn-sec">Atendimento</a>
      <BotaoAcao variante="sec" icone="sair" onClick={aoSair}>Sair</BotaoAcao>
    </>
  )

  return (
    <Shell titulo="Gestão" acoes={acoes} tema={tema} alternarTema={alternarTema}>
      <div role="tablist" aria-label="Seções da gestão" className="abas no-print">
        {ABAS.map((a) => (
          <button
            key={a.id}
            type="button"
            role="tab"
            id={`aba-${a.id}`}
            aria-selected={aba === a.id}
            aria-controls={`painel-${a.id}`}
            className="aba"
            onClick={() => setAba(a.id)}
          >
            {a.titulo}
          </button>
        ))}
      </div>
      <div role="tabpanel" id={`painel-${aba}`} aria-labelledby={`aba-${aba}`}>
        {aba === 'relatorios' ? <AbaRelatorios /> : <AbaCadastros />}
      </div>
    </Shell>
  )
}

export default function Gestor(props) {
  const sessao = lerSessao()
  const permitido = sessao?.perfil === 'GESTOR'

  useEffect(() => {
    if (!sessao) irPara('/login')
    else if (!permitido) irPara('/atendente')
  }, [sessao, permitido])

  if (!permitido) return null
  return <PainelGestor sessao={sessao} {...props} />
}
