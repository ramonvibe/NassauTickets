import { useEffect, useState } from 'react'
import {
  buscarAtual, buscarExpediente, buscarResumoFila, chamarNovamente, chamarProxima,
  finalizarAtendimento, iniciarAtendimento, lerSessao, limparSessao, listarGuiches, sair,
} from '../services/api'
import { usePolling } from '../hooks/usePolling'
import { useRecurso } from '../hooks/useRecurso'
import { NOME_ESTADO, formatarHora } from '../utils/senhas'
import { irPara } from '../utils/rotas'
import Shell from '../components/Shell'
import BotaoAcao from '../components/BotaoAcao'
import Aviso from '../components/Aviso'
import Campo from '../components/Campo'
import EtiquetaTipo from '../components/EtiquetaTipo'
import TabelaSimples from '../components/TabelaSimples'

const CHAVE_GUICHE = 'nassautickets-guiche'
const MSG_REDE = 'Servidor indisponível. Suas ações não foram registradas; tente novamente.'

function CartaoAtendimento({ atual, carregando }) {
  if (carregando) return <p className="vazio">Carregando atendimento…</p>
  if (!atual) return <p className="vazio">Nenhuma senha em atendimento. Chame a próxima da fila.</p>
  return (
    <div className="flex flex-col gap-3">
      <p className={`senha-num senha-atual cor-${atual.tipo}`}>{atual.numeroSenha}</p>
      <div><EtiquetaTipo tipo={atual.tipo} /></div>
      <dl className="lista-dados">
        <dt>Estado</dt><dd>{NOME_ESTADO[atual.estado] ?? atual.estado}</dd>
        <dt>Chamada</dt><dd>{atual.numeroChamada === 2 ? '2 de 2 (última chamada)' : '1 de 2'}</dd>
        <dt>Guichê</dt><dd>{atual.numeroGuiche}</dd>
        <dt>Chamada às</dt><dd>{formatarHora(atual.dataHoraChamada)}</dd>
      </dl>
    </div>
  )
}

function ResumoFila({ resumo }) {
  if (!resumo.dados) {
    return <p className="vazio">{resumo.erro ? 'Resumo da fila indisponível no momento.' : 'Carregando fila…'}</p>
  }
  const d = resumo.dados
  const linhas = [
    { nome: 'Prioritária (SP)', qtd: d.SP },
    { nome: 'Retirada de exames (SE)', qtd: d.SE },
    { nome: 'Geral (SG)', qtd: d.SG },
    { nome: 'Total aguardando', qtd: d.total },
  ]
  return (
    <TabelaSimples
      legenda="Senhas aguardando por tipo"
      colunas={[
        { chave: 'nome', titulo: 'Tipo' },
        { chave: 'qtd', titulo: 'Aguardando', numerica: true },
      ]}
      linhas={linhas}
      chaveLinha={(l) => l.nome}
    />
  )
}

function MesaAtendimento({ sessao, tema, alternarTema }) {
  const guiches = useRecurso(listarGuiches)
  const resumo = usePolling(buscarResumoFila, 5000)
  const expediente = usePolling(buscarExpediente, 30000)
  const [guiche, setGuiche] = useState(() => localStorage.getItem(CHAVE_GUICHE) || '')
  const [atual, setAtual] = useState(null)
  const [carregandoAtual, setCarregandoAtual] = useState(true)
  const [ocupado, setOcupado] = useState(false)
  const [mensagem, setMensagem] = useState(null) // { tipo, texto }

  function tratarErro(e) {
    if (e.status === 401) {
      limparSessao()
      irPara('/login')
    } else {
      setMensagem({ tipo: 'erro', texto: e.rede ? MSG_REDE : e.message })
    }
  }

  useEffect(() => {
    let ativo = true
    buscarAtual()
      .then((resultado) => {
        if (ativo) setAtual(resultado)
      })
      .catch((e) => {
        if (!ativo) return
        if (e.status === 401) {
          limparSessao()
          irPara('/login')
        } else {
          setMensagem({ tipo: 'erro', texto: e.rede ? MSG_REDE : e.message })
        }
      })
      .finally(() => {
        if (ativo) setCarregandoAtual(false)
      })
    return () => {
      ativo = false
    }
  }, [])

  async function executar(acao, aoConcluir) {
    setOcupado(true)
    setMensagem(null)
    try {
      await aoConcluir(await acao())
    } catch (e) {
      tratarErro(e)
    } finally {
      setOcupado(false)
    }
  }

  const aoChamarProxima = () =>
    executar(
      () => chamarProxima(Number(guicheValido)),
      async (resultado) => {
        if (resultado) {
          setAtual(resultado)
          setMensagem({ tipo: 'ok', texto: `Senha ${resultado.numeroSenha} chamada.` })
        } else {
          // 204: fila vazia; confere se a senha anterior foi encerrada como não compareceu
          setAtual(await buscarAtual().catch(() => null))
          setMensagem({ tipo: 'info', texto: 'Fila vazia. Não há senhas aguardando.' })
        }
      },
    )

  const aoChamarNovamente = () =>
    executar(chamarNovamente, (r) => {
      setAtual(r)
      setMensagem({ tipo: 'ok', texto: `Senha ${r.numeroSenha} chamada novamente (última chamada).` })
    })

  const aoIniciar = () =>
    executar(iniciarAtendimento, (r) => {
      setAtual(r)
      setMensagem({ tipo: 'ok', texto: `Atendimento da senha ${r.numeroSenha} iniciado.` })
    })

  const aoFinalizar = () =>
    executar(finalizarAtendimento, (r) => {
      setAtual(null)
      setMensagem({ tipo: 'ok', texto: `Atendimento da senha ${r.numeroSenha} finalizado.` })
    })

  async function aoSair() {
    try {
      await sair()
    } catch {
      // mesmo sem resposta do servidor, a sessão local é encerrada
    }
    limparSessao()
    irPara('/login')
  }

  function escolherGuiche(valor) {
    setGuiche(valor)
    localStorage.setItem(CHAVE_GUICHE, valor)
  }

  const listaGuiches = guiches.dados ?? []
  const guicheValido = listaGuiches.some((g) => String(g.numeroGuiche) === guiche) ? guiche : ''
  const estado = atual?.estado
  const podeChamarProxima = !atual || estado === 'CHAMADA_NOVAMENTE'
  const dica = !guicheValido
    ? 'Escolha o guichê para poder chamar senhas.'
    : estado === 'CHAMADA'
      ? 'Chame novamente ou inicie o atendimento antes de chamar a próxima.'
      : estado === 'EM_ATENDIMENTO'
        ? 'Finalize o atendimento atual para chamar a próxima.'
        : ''

  const acoes = (
    <>
      <span className="mudo">{sessao.nome} ({sessao.perfil === 'GESTOR' ? 'Gestor' : 'Atendente'})</span>
      {sessao.perfil === 'GESTOR' && <a href="#/gestor" className="btn btn-sec">Área do gestor</a>}
      <BotaoAcao variante="sec" icone="sair" onClick={aoSair}>Sair</BotaoAcao>
    </>
  )

  return (
    <Shell titulo="Atendimento" acoes={acoes} tema={tema} alternarTema={alternarTema}>
      <div className="grid gap-6 lg:grid-cols-[2fr_1fr]">
        <section className="painel-bloco flex flex-col gap-5" aria-labelledby="titulo-atendimento">
          <h2 id="titulo-atendimento">Atendimento atual</h2>

          {guiches.erro ? (
            <Aviso tipo="erro">Não foi possível carregar os guichês. Recarregue a página ou chame o gestor.</Aviso>
          ) : guiches.carregando && !guiches.dados ? (
            <p className="vazio">Carregando guichês…</p>
          ) : listaGuiches.length === 0 ? (
            <Aviso tipo="alerta">Nenhum guichê cadastrado. Peça ao gestor para cadastrar um guichê.</Aviso>
          ) : (
            <Campo rotulo="Seu guichê" id="guiche" value={guicheValido} onChange={(e) => escolherGuiche(e.target.value)}>
              <option value="">Selecione o guichê</option>
              {listaGuiches.map((g) => (
                <option key={g.numeroGuiche} value={g.numeroGuiche}>
                  {g.descricao || `Guichê ${g.numeroGuiche}`}
                </option>
              ))}
            </Campo>
          )}

          <CartaoAtendimento atual={atual} carregando={carregandoAtual} />

          <div aria-live="polite">{mensagem && <Aviso tipo={mensagem.tipo}>{mensagem.texto}</Aviso>}</div>

          <div className="flex flex-wrap gap-3">
            <BotaoAcao desabilitado={!podeChamarProxima || !guicheValido || carregandoAtual || ocupado} onClick={aoChamarProxima}>
              {estado === 'CHAMADA_NOVAMENTE' ? 'Não compareceu — chamar próxima' : 'Chamar próxima senha'}
            </BotaoAcao>
            <BotaoAcao variante="sec" desabilitado={estado !== 'CHAMADA' || ocupado} onClick={aoChamarNovamente}>
              Chamar novamente
            </BotaoAcao>
            <BotaoAcao desabilitado={(estado !== 'CHAMADA' && estado !== 'CHAMADA_NOVAMENTE') || ocupado} onClick={aoIniciar}>
              Iniciar atendimento
            </BotaoAcao>
            <BotaoAcao desabilitado={estado !== 'EM_ATENDIMENTO' || ocupado} onClick={aoFinalizar}>
              Finalizar atendimento
            </BotaoAcao>
          </div>
          {dica && <p className="ajuda">{dica}</p>}
        </section>

        <div className="flex flex-col gap-6">
          <section className="painel-bloco flex flex-col gap-3" aria-labelledby="titulo-fila">
            <h2 id="titulo-fila">Fila de espera</h2>
            <ResumoFila resumo={resumo} />
          </section>

          <section className="painel-bloco flex flex-col gap-3" aria-labelledby="titulo-expediente">
            <h2 id="titulo-expediente">Expediente</h2>
            {expediente.dados ? (
              <Aviso tipo={expediente.dados.aberto ? 'ok' : 'alerta'}>
                {expediente.dados.aberto ? 'Expediente aberto' : 'Expediente encerrado'}: atendimento das {expediente.dados.inicio} às {expediente.dados.fim}.
              </Aviso>
            ) : (
              <p className="vazio">{expediente.erro ? 'Expediente indisponível no momento.' : 'Carregando expediente…'}</p>
            )}
          </section>
        </div>
      </div>
    </Shell>
  )
}

export default function Atendente(props) {
  const sessao = lerSessao()
  const temSessao = Boolean(sessao)

  useEffect(() => {
    if (!temSessao) irPara('/login')
  }, [temSessao])

  if (!temSessao) return null
  return <MesaAtendimento sessao={sessao} {...props} />
}
