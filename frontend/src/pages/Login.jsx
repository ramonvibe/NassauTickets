import { useState } from 'react'
import { entrar, salvarSessao } from '../services/api'
import { irPara } from '../utils/rotas'
import Shell from '../components/Shell'
import Campo from '../components/Campo'
import BotaoAcao from '../components/BotaoAcao'
import Aviso from '../components/Aviso'

export default function Login({ tema, alternarTema }) {
  const [login, setLogin] = useState('')
  const [senha, setSenha] = useState('')
  const [enviando, setEnviando] = useState(false)
  const [erro, setErro] = useState('')

  async function enviar(evento) {
    evento.preventDefault()
    setEnviando(true)
    setErro('')
    try {
      const sessao = await entrar(login.trim(), senha)
      salvarSessao({ token: sessao.token, login: sessao.login, nome: sessao.nome, perfil: sessao.perfil })
      irPara('/atendente')
    } catch (e) {
      if (e.status === 401) setErro('Login ou senha inválidos')
      else if (e.rede) setErro('Servidor indisponível. Verifique a conexão e tente novamente.')
      else setErro(e.message)
      setEnviando(false)
    }
  }

  return (
    <Shell titulo="Entrar" tema={tema} alternarTema={alternarTema} estreita>
      <form onSubmit={enviar} className="painel-bloco flex flex-col gap-4">
        <h2>Acesso da equipe</h2>
        <Campo rotulo="Login" id="login" value={login} onChange={(e) => setLogin(e.target.value)} required autoComplete="username" autoCapitalize="none" />
        <Campo rotulo="Senha" id="senha" type="password" value={senha} onChange={(e) => setSenha(e.target.value)} required autoComplete="current-password" />
        <div aria-live="polite">{erro && <Aviso tipo="erro">{erro}</Aviso>}</div>
        <BotaoAcao tipo="submit" carregando={enviando} desabilitado={!login || !senha}>Entrar</BotaoAcao>
      </form>

      <section className="mt-6" aria-labelledby="demo-titulo">
        <h2 id="demo-titulo">Usuários de demonstração</h2>
        <ul className="mudo m-0 list-none p-0">
          <li>Gestor: <span className="tabular">gestor</span> / <span className="tabular">gestor123</span></li>
          <li>Atendente: <span className="tabular">atendente</span> / <span className="tabular">atendente123</span></li>
        </ul>
      </section>

      <p className="mt-6"><a href="#/">Voltar ao início</a></p>
    </Shell>
  )
}
