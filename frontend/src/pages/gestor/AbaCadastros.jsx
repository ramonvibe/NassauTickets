import { useState } from 'react'
import {
  criarAtendente, criarGuiche, excluirAtendente, excluirGuiche, listarAtendentes, listarGuiches,
} from '../../services/api'
import { useRecurso } from '../../hooks/useRecurso'
import BotaoAcao from '../../components/BotaoAcao'
import Aviso from '../../components/Aviso'
import Campo from '../../components/Campo'
import TabelaSimples from '../../components/TabelaSimples'
import ExcluirComConfirmacao from '../../components/ExcluirComConfirmacao'

const msgErro = (e) => (e.rede ? 'Servidor indisponível. Tente novamente em instantes.' : e.message)

function Guiches({ aoMensagem }) {
  const { dados, erro, carregando, recarregar } = useRecurso(listarGuiches)
  const [numero, setNumero] = useState('')
  const [descricao, setDescricao] = useState('')
  const [salvando, setSalvando] = useState(false)

  async function criar(evento) {
    evento.preventDefault()
    setSalvando(true)
    try {
      await criarGuiche({ numeroGuiche: Number(numero), descricao: descricao.trim() })
      aoMensagem({ tipo: 'ok', texto: `Guichê ${numero} criado.` })
      setNumero('')
      setDescricao('')
      recarregar()
    } catch (e) {
      aoMensagem({ tipo: 'erro', texto: msgErro(e) })
    } finally {
      setSalvando(false)
    }
  }

  async function excluir(g) {
    try {
      await excluirGuiche(g.numeroGuiche)
      aoMensagem({ tipo: 'ok', texto: `Guichê ${g.numeroGuiche} excluído.` })
      recarregar()
    } catch (e) {
      aoMensagem({ tipo: 'erro', texto: msgErro(e) })
    }
  }

  return (
    <section className="painel-bloco flex flex-col gap-4" aria-labelledby="cad-guiches">
      <h2 id="cad-guiches">Guichês</h2>
      {erro && <Aviso tipo="erro">Não foi possível carregar os guichês. {msgErro(erro)}</Aviso>}
      {carregando && !dados && <p className="vazio">Carregando guichês…</p>}
      {dados && (
        <TabelaSimples
          legenda="Guichês cadastrados"
          vazio="Nenhum guichê cadastrado."
          chaveLinha={(g) => g.numeroGuiche}
          colunas={[
            { chave: 'numeroGuiche', titulo: 'Número', numerica: true },
            { chave: 'descricao', titulo: 'Descrição' },
            { chave: 'acao', titulo: 'Ação', render: (g) => <ExcluirComConfirmacao item={`guichê ${g.numeroGuiche}`} aoConfirmar={() => excluir(g)} /> },
          ]}
          linhas={dados}
        />
      )}
      <form onSubmit={criar} className="form-linha">
        <Campo rotulo="Número do guichê" id="g-numero" type="number" min="1" value={numero} onChange={(e) => setNumero(e.target.value)} required />
        <Campo rotulo="Descrição" id="g-descricao" value={descricao} onChange={(e) => setDescricao(e.target.value)} />
        <BotaoAcao tipo="submit" carregando={salvando} desabilitado={!numero}>Criar guichê</BotaoAcao>
      </form>
    </section>
  )
}

function Atendentes({ aoMensagem }) {
  const { dados, erro, carregando, recarregar } = useRecurso(listarAtendentes)
  const [form, setForm] = useState({ login: '', nome: '', perfil: 'ATENDENTE', senha: '' })
  const [salvando, setSalvando] = useState(false)

  const alterar = (campo) => (e) => setForm({ ...form, [campo]: e.target.value })

  async function criar(evento) {
    evento.preventDefault()
    setSalvando(true)
    try {
      await criarAtendente({ ...form, login: form.login.trim(), nome: form.nome.trim() })
      aoMensagem({ tipo: 'ok', texto: `Atendente ${form.login.trim()} criado.` })
      setForm({ login: '', nome: '', perfil: 'ATENDENTE', senha: '' })
      recarregar()
    } catch (e) {
      aoMensagem({ tipo: 'erro', texto: msgErro(e) })
    } finally {
      setSalvando(false)
    }
  }

  async function excluir(a) {
    try {
      await excluirAtendente(a.login)
      aoMensagem({ tipo: 'ok', texto: `Atendente ${a.login} excluído.` })
      recarregar()
    } catch (e) {
      aoMensagem({ tipo: 'erro', texto: msgErro(e) })
    }
  }

  return (
    <section className="painel-bloco flex flex-col gap-4" aria-labelledby="cad-atendentes">
      <h2 id="cad-atendentes">Atendentes</h2>
      {erro && <Aviso tipo="erro">Não foi possível carregar os atendentes. {msgErro(erro)}</Aviso>}
      {carregando && !dados && <p className="vazio">Carregando atendentes…</p>}
      {dados && (
        <TabelaSimples
          legenda="Atendentes cadastrados"
          vazio="Nenhum atendente cadastrado."
          chaveLinha={(a) => a.login}
          colunas={[
            { chave: 'login', titulo: 'Login' },
            { chave: 'nome', titulo: 'Nome' },
            { chave: 'perfil', titulo: 'Perfil', render: (a) => (a.perfil === 'GESTOR' ? 'Gestor' : 'Atendente') },
            { chave: 'acao', titulo: 'Ação', render: (a) => <ExcluirComConfirmacao item={a.login} aoConfirmar={() => excluir(a)} /> },
          ]}
          linhas={dados}
        />
      )}
      <form onSubmit={criar} className="form-linha">
        <Campo rotulo="Login" id="a-login" value={form.login} onChange={alterar('login')} required autoCapitalize="none" />
        <Campo rotulo="Nome" id="a-nome" value={form.nome} onChange={alterar('nome')} required />
        <Campo rotulo="Perfil" id="a-perfil" value={form.perfil} onChange={alterar('perfil')}>
          <option value="ATENDENTE">Atendente</option>
          <option value="GESTOR">Gestor</option>
        </Campo>
        <Campo rotulo="Senha" id="a-senha" type="password" value={form.senha} onChange={alterar('senha')} required autoComplete="new-password" />
        <BotaoAcao tipo="submit" carregando={salvando} desabilitado={!form.login || !form.nome || !form.senha}>Criar atendente</BotaoAcao>
      </form>
    </section>
  )
}

export default function AbaCadastros() {
  const [mensagem, setMensagem] = useState(null)

  return (
    <div className="flex flex-col gap-6">
      <div aria-live="polite">{mensagem && <Aviso tipo={mensagem.tipo}>{mensagem.texto}</Aviso>}</div>
      <Guiches aoMensagem={setMensagem} />
      <Atendentes aoMensagem={setMensagem} />
    </div>
  )
}
