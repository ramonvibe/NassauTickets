
const API_URL = '/api'

export async function buscarSenhas() {
  const response = await fetch(`${API_URL}/senhas`)

  if (!response.ok) {
    throw new Error(`Erro HTTP: ${response.status}`)
  }

  return await response.json()
}

export async function loginAtendente(login, senhaAcesso) {
  const response = await fetch(`${API_URL}/atendentes/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      login,
      senhaAcesso: Number(senhaAcesso),
    }),
  })

  if (!response.ok) {
    if (response.status === 401) {
      throw new Error('Login ou senha incorretos.')
    }

    throw new Error(`Erro ao realizar login: HTTP ${response.status}`)
  }

  return await response.json()
}

export async function emitirSenha(tipo) {
  const response = await fetch(`${API_URL}/senhas/emitir`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ tipo }),
  })

  if (!response.ok) {
    throw new Error(`Erro ao emitir senha: HTTP ${response.status}`)
  }

  return await response.json()
}

export async function chamarProximaSenha(login, numeroGuiche) {
  const response = await fetch(`${API_URL}/chamadas`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ login, numeroGuiche }),
  })

  if (!response.ok) {
    const erro = await response.json().catch(() => null)
    throw new Error(
      erro?.message || `Erro ao chamar próxima senha: HTTP ${response.status}`
    )
  }

  return await response.json()
}
