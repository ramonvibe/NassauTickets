import { useEffect, useState } from 'react'
import { emitirSenha } from '../services/api'
import { NOME_TIPO, formatarHora } from '../utils/senhas'
import Aviso from '../components/Aviso'
import ThemeToggle from '../components/ThemeToggle'

const OPCOES = [
  { tipo: 'SP', frase: 'Idosos, gestantes, lactantes e pessoas com deficiência.' },
  { tipo: 'SG', frase: 'Coleta e demais atendimentos, sem prioridade.' },
  { tipo: 'SE', frase: 'Quem só vai buscar o resultado de exames.' },
]

const SEGUNDOS_NA_TELA = 8

function TelaSenha({ senha, aoVoltar }) {
  return (
    <>
      <p className="totem-sub">Sua senha é</p>
      <p className={`senha-num totem-numero cor-${senha.tipo}`}>{senha.numeroSenha}</p>
      <p className="totem-titulo">
        {NOME_TIPO[senha.tipo]} <span className="totem-sub">emitida às {formatarHora(senha.dataHoraEmissao)}</span>
      </p>
      <p className="totem-sub">Aguarde ser chamado no painel.</p>
      <button type="button" className="btn btn-primario totem-botao" onClick={aoVoltar}>Nova senha</button>
    </>
  )
}

export default function Totem({ tema, alternarTema }) {
  const [emitindo, setEmitindo] = useState(null) // tipo em emissão
  const [senha, setSenha] = useState(null)
  const [erro, setErro] = useState('')

  useEffect(() => {
    if (!senha) return undefined
    const id = window.setTimeout(() => setSenha(null), SEGUNDOS_NA_TELA * 1000)
    return () => window.clearTimeout(id)
  }, [senha])

  async function emitir(tipo) {
    setEmitindo(tipo)
    setErro('')
    try {
      setSenha(await emitirSenha(tipo))
    } catch (e) {
      setErro(e.rede ? 'Totem sem conexão. Procure a recepção.' : e.message)
    } finally {
      setEmitindo(null)
    }
  }

  return (
    <div className="ops totem">
      <div className="totem-topo no-print">
        <span className="ops-marca">UniNassauCare</span>
        <ThemeToggle tema={tema} onAlternar={alternarTema} />
      </div>

      <main className="totem-conteudo" aria-live="polite">
        {senha ? (
          <TelaSenha senha={senha} aoVoltar={() => setSenha(null)} />
        ) : (
          <>
            <h1 className="totem-titulo">Retire sua senha</h1>
            <p className="totem-sub">Toque no tipo de atendimento que você precisa.</p>
            {erro && <Aviso tipo="erro">{erro}</Aviso>}
            {OPCOES.map(({ tipo, frase }) => (
              <button
                key={tipo}
                type="button"
                className={`totem-opcao totem-opcao-${tipo}`}
                disabled={emitindo !== null}
                aria-busy={emitindo === tipo}
                onClick={() => emitir(tipo)}
              >
                <span className="totem-codigo" aria-hidden="true">{tipo}</span>
                <span>
                  <span className="totem-opcao-titulo">
                    {emitindo === tipo ? 'Emitindo sua senha…' : NOME_TIPO[tipo]}
                  </span>
                  <span className="totem-opcao-frase">{frase}</span>
                </span>
              </button>
            ))}
          </>
        )}
      </main>
    </div>
  )
}
