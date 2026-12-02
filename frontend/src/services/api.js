const API_URL = '/api'
const CHAVE_SESSAO = 'nassautickets-sessao'

// ---------- sessão (localStorage) ----------

export function lerSessao() {
  try {
    const texto = localStorage.getItem(CHAVE_SESSAO)
    return texto ? JSON.parse(texto) : null
  } catch {
    return null
  }
}

export function salvarSessao(sessao) {
  localStorage.setItem(CHAVE_SESSAO, JSON.stringify(sessao))
}

export function limparSessao() {
  localStorage.removeItem(CHAVE_SESSAO)
}

// ---------- requisição base ----------

// Erros lançados têm: message (do corpo da API quando existir), status (HTTP) e
// rede (true quando o servidor não respondeu: sem conexão, proxy 502/503/504).
async function requisitar(metodo, caminho, corpo) {
  const cabecalhos = { Accept: 'application/json' }
  if (corpo !== undefined) cabecalhos['Content-Type'] = 'application/json'
  const sessao = lerSessao()
  if (sessao?.token) cabecalhos.Authorization = `Bearer ${sessao.token}`

  let resposta
  try {
    resposta = await fetch(`${API_URL}${caminho}`, {
      method: metodo,
      headers: cabecalhos,
      body: corpo === undefined ? undefined : JSON.stringify(corpo),
    })
  } catch {
    const erro = new Error('Servidor indisponível.')
    erro.rede = true
    erro.status = 0
    throw erro
  }

  if (resposta.status === 204) return null

  const texto = await resposta.text()
  let dados = null
  if (texto) {
    try {
      dados = JSON.parse(texto)
    } catch {
      dados = texto
    }
  }

  if (!resposta.ok) {
    const mensagem = typeof dados === 'object' && dados ? dados.message : ''
    const erro = new Error(mensagem || `Erro ${resposta.status} ao falar com o servidor.`)
    erro.status = resposta.status
    erro.rede = [502, 503, 504].includes(resposta.status) || (resposta.status === 500 && !mensagem)
    throw erro
  }

  return dados
}

// ---------- autenticação ----------

export const entrar = (login, senha) => requisitar('POST', '/auth/login', { login, senha })
export const sair = () => requisitar('POST', '/auth/logout')

// ---------- totem, painel e fila (públicos) ----------

export const emitirSenha = (tipo) => requisitar('POST', '/totem/senhas', { tipo })
export const buscarPainel = () => requisitar('GET', '/painel')
export const buscarResumoFila = () => requisitar('GET', '/fila/resumo')
export const buscarExpediente = () => requisitar('GET', '/expediente')

// ---------- atendimento ----------

export const buscarAtual = () => requisitar('GET', '/atendimento/atual')
export const chamarProxima = (numeroGuiche) => requisitar('POST', '/atendimento/chamar-proxima', { numeroGuiche })
export const chamarNovamente = () => requisitar('POST', '/atendimento/chamar-novamente')
export const iniciarAtendimento = () => requisitar('POST', '/atendimento/iniciar')
export const finalizarAtendimento = () => requisitar('POST', '/atendimento/finalizar')

// ---------- gestor ----------

export const listarGuiches = () => requisitar('GET', '/guiches')
export const criarGuiche = (guiche) => requisitar('POST', '/guiches', guiche)
export const excluirGuiche = (numero) => requisitar('DELETE', `/guiches/${encodeURIComponent(numero)}`)

export const listarAtendentes = () => requisitar('GET', '/atendentes')
export const criarAtendente = (atendente) => requisitar('POST', '/atendentes', atendente)
export const excluirAtendente = (login) => requisitar('DELETE', `/atendentes/${encodeURIComponent(login)}`)

export function buscarRelatorio(periodo, valor) {
  const parametro = periodo === 'mes' ? `mes=${encodeURIComponent(valor)}` : `data=${encodeURIComponent(valor)}`
  return requisitar('GET', `/relatorios?periodo=${periodo}&${parametro}`)
}

export const gerarSimulacao = (data, quantidade = 120) =>
  requisitar('POST', `/simulacao?data=${encodeURIComponent(data)}&quantidade=${quantidade}`)
