import { useEffect, useState } from 'react'
import { buscarRelatorio, gerarSimulacao } from '../../services/api'
import {
  META_MINUTOS, META_TEXTO, NOME_ESTADO, TIPOS,
  dataHoje, formatarDataHora, formatarMinutos, mesAtual,
} from '../../utils/senhas'
import BotaoAcao from '../../components/BotaoAcao'
import Aviso from '../../components/Aviso'
import Campo from '../../components/Campo'
import EtiquetaTipo from '../../components/EtiquetaTipo'
import TabelaSimples from '../../components/TabelaSimples'

function situacao(tipo, atendidas, tempo) {
  if (!atendidas) return 'Sem atendimentos'
  return tempo <= META_MINUTOS[tipo] ? 'Dentro da meta' : 'Acima da meta'
}

function ResumoPorTipo({ r }) {
  const linhas = TIPOS.map((tipo) => ({
    tipo,
    emitidas: r.emitidasPorTipo?.[tipo] ?? 0,
    atendidas: r.atendidasPorTipo?.[tipo] ?? 0,
    tempo: r.tempoMedioMinutos?.[tipo] ?? 0,
  }))
  linhas.push({ tipo: 'GERAL', emitidas: r.emitidas, atendidas: r.atendidas, tempo: r.tempoMedioMinutos?.geral ?? 0 })

  return (
    <TabelaSimples
      legenda="Totais e tempo médio de atendimento por tipo de senha"
      chaveLinha={(l) => l.tipo}
      colunas={[
        { chave: 'tipo', titulo: 'Tipo', render: (l) => (l.tipo === 'GERAL' ? 'Total geral' : <EtiquetaTipo tipo={l.tipo} />) },
        { chave: 'emitidas', titulo: 'Emitidas', numerica: true },
        { chave: 'atendidas', titulo: 'Atendidas', numerica: true },
        { chave: 'tempo', titulo: 'Tempo médio', numerica: true, render: (l) => (l.atendidas ? formatarMinutos(l.tempo) : '-') },
        { chave: 'meta', titulo: 'Meta', numerica: true, render: (l) => META_TEXTO[l.tipo] ?? '-' },
        { chave: 'situacao', titulo: 'Situação', render: (l) => (l.tipo === 'GERAL' ? '' : situacao(l.tipo, l.atendidas, l.tempo)) },
      ]}
      linhas={linhas}
    />
  )
}

function Relatorio({ r }) {
  return (
    <div className="flex flex-col gap-6">
      <p className="mudo">Período: {r.inicio === r.fim ? r.inicio : `${r.inicio} a ${r.fim}`}</p>

      <section aria-labelledby="rel-totais" className="flex flex-col gap-2">
        <h2 id="rel-totais">Totais e tempo médio</h2>
        <ResumoPorTipo r={r} />
      </section>

      <section aria-labelledby="rel-atendentes" className="flex flex-col gap-2">
        <h2 id="rel-atendentes">Desempenho por atendente</h2>
        <TabelaSimples
          legenda="Desempenho por atendente"
          vazio="Nenhum atendimento realizado no período."
          chaveLinha={(l) => l.login}
          colunas={[
            { chave: 'nome', titulo: 'Atendente' },
            { chave: 'login', titulo: 'Login' },
            { chave: 'atendidas', titulo: 'Atendidas', numerica: true },
            { chave: 'tempo', titulo: 'Tempo médio', numerica: true, render: (l) => formatarMinutos(l.tempoMedioMinutos) },
          ]}
          linhas={r.porAtendente ?? []}
        />
      </section>

      <section aria-labelledby="rel-detalhe" className="flex flex-col gap-2">
        <h2 id="rel-detalhe">Relatório detalhado</h2>
        <TabelaSimples
          legenda="Senhas emitidas no período"
          vazio="Nenhuma senha emitida no período."
          chaveLinha={(l) => l.numeroSenha}
          colunas={[
            { chave: 'numeroSenha', titulo: 'Senha', render: (l) => <span className="senha-num">{l.numeroSenha}</span> },
            { chave: 'tipo', titulo: 'Tipo', render: (l) => <EtiquetaTipo tipo={l.tipo} /> },
            { chave: 'estado', titulo: 'Estado', render: (l) => NOME_ESTADO[l.estado] ?? l.estado },
            { chave: 'dataHoraEmissao', titulo: 'Emissão', render: (l) => formatarDataHora(l.dataHoraEmissao) },
            { chave: 'dataHoraAtendimento', titulo: 'Atendimento', render: (l) => formatarDataHora(l.dataHoraAtendimento) },
            { chave: 'numeroGuiche', titulo: 'Guichê', numerica: true },
          ]}
          linhas={r.detalhado ?? []}
        />
      </section>

      <section aria-labelledby="rel-auditoria" className="flex flex-col gap-2">
        <h2 id="rel-auditoria">Auditoria das chamadas</h2>
        <TabelaSimples
          legenda="Auditoria das chamadas e atendimentos"
          vazio="Nenhuma chamada registrada no período."
          chaveLinha={(l) => `${l.numeroSenha}-${l.primeiraChamada}`}
          colunas={[
            { chave: 'atendente', titulo: 'Atendente' },
            { chave: 'numeroGuiche', titulo: 'Guichê', numerica: true },
            { chave: 'numeroSenha', titulo: 'Senha', render: (l) => <span className="senha-num">{l.numeroSenha}</span> },
            { chave: 'primeiraChamada', titulo: '1ª chamada', render: (l) => formatarDataHora(l.primeiraChamada) },
            { chave: 'segundaChamada', titulo: '2ª chamada', render: (l) => formatarDataHora(l.segundaChamada) },
            { chave: 'inicioAtendimento', titulo: 'Início', render: (l) => formatarDataHora(l.inicioAtendimento) },
            { chave: 'fimAtendimento', titulo: 'Fim', render: (l) => formatarDataHora(l.fimAtendimento) },
          ]}
          linhas={r.auditoria ?? []}
        />
      </section>
    </div>
  )
}

export default function AbaRelatorios() {
  const [periodo, setPeriodo] = useState('dia')
  const [dia, setDia] = useState(dataHoje)
  const [mes, setMes] = useState(mesAtual)
  const [versao, setVersao] = useState(0)
  const [resposta, setResposta] = useState({ chave: '', dados: null, erro: null })
  const [simulando, setSimulando] = useState(false)
  const [aviso, setAviso] = useState(null)

  const valor = periodo === 'dia' ? dia : mes
  const chave = `${periodo}|${valor}|${versao}`
  const carregando = Boolean(valor) && resposta.chave !== chave

  useEffect(() => {
    if (!valor) return undefined
    let ativo = true
    buscarRelatorio(periodo, valor)
      .then((dados) => {
        if (ativo) setResposta({ chave, dados, erro: null })
      })
      .catch((erro) => {
        if (ativo) setResposta({ chave, dados: null, erro })
      })
    return () => {
      ativo = false
    }
  }, [periodo, valor, chave])

  async function simular() {
    setSimulando(true)
    setAviso(null)
    try {
      const resultado = await gerarSimulacao(dia, 120)
      setAviso({ tipo: 'ok', texto: `Dia simulado gerado: ${resultado?.geradas ?? 120} senhas em ${dia}.` })
      setVersao((v) => v + 1)
    } catch (e) {
      setAviso({ tipo: 'erro', texto: e.rede ? 'Servidor indisponível. Tente novamente em instantes.' : e.message })
    } finally {
      setSimulando(false)
    }
  }

  const erroMsg = resposta.chave === chave && resposta.erro
    ? (resposta.erro.rede ? 'Servidor indisponível. Verifique a conexão e tente novamente.' : resposta.erro.message)
    : ''

  return (
    <div className="flex flex-col gap-6">
      <div className="no-print flex flex-wrap items-end gap-4">
        <Campo rotulo="Período" id="periodo" value={periodo} onChange={(e) => setPeriodo(e.target.value)}>
          <option value="dia">Diário</option>
          <option value="mes">Mensal</option>
        </Campo>
        {periodo === 'dia' ? (
          <Campo rotulo="Dia" id="dia" type="date" value={dia} onChange={(e) => setDia(e.target.value)} />
        ) : (
          <Campo rotulo="Mês" id="mes" type="month" value={mes} onChange={(e) => setMes(e.target.value)} />
        )}
        <BotaoAcao variante="sec" desabilitado={carregando} onClick={() => setVersao((v) => v + 1)}>Atualizar</BotaoAcao>
        <BotaoAcao variante="sec" icone="imprimir" onClick={() => window.print()}>Imprimir</BotaoAcao>
        <BotaoAcao variante="sec" carregando={simulando} desabilitado={periodo !== 'dia' || !dia} onClick={simular}>
          Gerar dia simulado
        </BotaoAcao>
      </div>
      {periodo !== 'dia' && <p className="ajuda no-print">O dia simulado é gerado para o dia escolhido; troque para Diário para usá-lo.</p>}

      <div aria-live="polite" className="no-print">{aviso && <Aviso tipo={aviso.tipo}>{aviso.texto}</Aviso>}</div>

      {!valor && <Aviso tipo="alerta">Escolha {periodo === 'dia' ? 'um dia' : 'um mês'} para ver o relatório.</Aviso>}
      {carregando && !resposta.dados && <p className="vazio">Carregando relatório…</p>}
      {erroMsg && <Aviso tipo="erro">{erroMsg}</Aviso>}
      {valor && resposta.dados && resposta.chave !== '' && !erroMsg && (
        <div aria-busy={carregando}>
          <Relatorio r={resposta.dados} />
        </div>
      )}
    </div>
  )
}
