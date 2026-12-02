import { useEffect, useRef, useState } from 'react'
import { buscarPainel } from '../services/api'
import { usePolling } from '../hooks/usePolling'
import { NOME_TIPO } from '../utils/senhas'
import { falar, textoDaChamada, vozDisponivel } from '../utils/voz'
import BotaoAcao from '../components/BotaoAcao'
import ThemeToggle from '../components/ThemeToggle'

function Relogio() {
  const [agora, setAgora] = useState(() => new Date())

  useEffect(() => {
    const id = window.setInterval(() => setAgora(new Date()), 1000)
    return () => window.clearInterval(id)
  }, [])

  return (
    <div>
      <p className="painel-relogio">{agora.toLocaleTimeString('pt-BR')}</p>
      <p className="painel-data">{agora.toLocaleDateString('pt-BR', { weekday: 'long', day: '2-digit', month: 'long' })}</p>
    </div>
  )
}

function ChamadaAtual({ chamada }) {
  const ultima = chamada.numeroChamada === 2
  return (
    <div className="painel-atual">
      {/* key reinicia a animação curta de entrada a cada chamada nova */}
      <div key={chamada.idChamada} className="painel-entra">
        <div className={`painel-linha-tipo cor-${chamada.tipo}`}>
          <span>{NOME_TIPO[chamada.tipo]}</span>
          {ultima && <span className="painel-selo">Última chamada</span>}
        </div>
        <p className={`senha-num painel-numero cor-${chamada.tipo}`}>{chamada.numeroSenha}</p>
        <p className="painel-guiche">Guichê {chamada.numeroGuiche}</p>
      </div>
    </div>
  )
}

function ChamadasAnteriores({ chamadas }) {
  return (
    <section className="painel-anteriores" aria-label="Chamadas anteriores">
      <h2>Chamadas anteriores</h2>
      {chamadas.length === 0 ? (
        <p className="vazio">Ainda não há chamadas anteriores.</p>
      ) : (
        <ol>
          {chamadas.map((c) => (
            <li key={c.idChamada}>
              <span className={`senha-num cor-${c.tipo}`}>{c.numeroSenha}</span>
              <span>{NOME_TIPO[c.tipo]}{c.numeroChamada === 2 ? ' (última chamada)' : ''}</span>
              <span className="tabular">Guichê {c.numeroGuiche}</span>
            </li>
          ))}
        </ol>
      )}
    </section>
  )
}

export default function Painel({ tema, alternarTema }) {
  const { dados, erro, carregando } = usePolling(buscarPainel, 2000)
  const [somAtivo, setSomAtivo] = useState(false)
  const vistos = useRef(new Set())
  const iniciado = useRef(false)
  const somLiberado = useRef(false)
  const suportaVoz = vozDisponivel()

  // Navegadores só liberam áudio após uma interação: qualquer clique ativa o som.
  useEffect(() => {
    if (somAtivo || !suportaVoz) return undefined
    function ativar() {
      if (somLiberado.current) return
      somLiberado.current = true
      setSomAtivo(true)
      falar('Som ativado.')
    }
    window.addEventListener('click', ativar, { once: true })
    window.addEventListener('keydown', ativar, { once: true })
    return () => {
      window.removeEventListener('click', ativar)
      window.removeEventListener('keydown', ativar)
    }
  }, [somAtivo, suportaVoz])

  // Primeira carga só registra os ids; depois fala cada chamada nova (da mais antiga para a mais nova).
  useEffect(() => {
    if (!dados) return
    if (!iniciado.current) {
      dados.forEach((c) => vistos.current.add(c.idChamada))
      iniciado.current = true
      return
    }
    const novas = dados.filter((c) => !vistos.current.has(c.idChamada)).reverse()
    novas.forEach((c) => {
      vistos.current.add(c.idChamada)
      if (somAtivo) falar(textoDaChamada(c))
    })
  }, [dados, somAtivo])

  useEffect(() => () => {
    if (vozDisponivel()) window.speechSynthesis.cancel()
  }, [])

  const chamadas = dados ?? []
  const atual = chamadas[0]

  return (
    <div className="ops painel">
      <header className="painel-topo">
        <div className="flex items-center gap-3">
          <img src="/assets/uninassau-removebg-preview.png" alt="" className="size-10 object-contain" />
          <h1 className="ops-marca">UniNassauCare - Painel de chamadas</h1>
        </div>
        <div className="flex items-center gap-4">
          {suportaVoz && !somAtivo && (
            <BotaoAcao icone="som">Ativar som</BotaoAcao>
          )}
          {!suportaVoz && <span className="mudo">Áudio indisponível neste navegador</span>}
          <ThemeToggle tema={tema} onAlternar={alternarTema} />
          <Relogio />
        </div>
      </header>

      <div className="painel-faixa" role="status" aria-live="polite">
        {erro && dados && 'Sem conexão com o servidor — exibindo últimas chamadas'}
      </div>

      <main className="painel-corpo" aria-live="polite" aria-atomic="true">
        {carregando && !dados && <p className="painel-msg">Carregando chamadas…</p>}
        {!dados && erro && <p className="painel-msg">Sem conexão com o servidor. Tentando novamente automaticamente.</p>}
        {dados && !atual && <p className="painel-msg">Nenhuma senha chamada ainda.</p>}
        {atual && (
          <>
            <ChamadaAtual chamada={atual} />
            <ChamadasAnteriores chamadas={chamadas.slice(1, 5)} />
          </>
        )}
      </main>
    </div>
  )
}
