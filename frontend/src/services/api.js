const API_URL = '/api'

export async function buscarSenhas() {
  const response = await fetch(`${API_URL}/senhas`)

  if (!response.ok) {
    throw new Error(`Erro HTTP: ${response.status}`)
  }

  return await response.json()
}
