export const TIPOS = ['SP', 'SE', 'SG']

export const NOME_TIPO = {
  SP: 'Prioritária',
  SG: 'Geral',
  SE: 'Retirada de exames',
}

export const NOME_ESTADO = {
  EMITIDA: 'Emitida',
  AGUARDANDO: 'Aguardando',
  CHAMADA: 'Chamada',
  CHAMADA_NOVAMENTE: 'Chamada novamente',
  EM_ATENDIMENTO: 'Em atendimento',
  ATENDIDA: 'Atendida',
  NAO_COMPARECEU: 'Não compareceu',
  DESCARTADA: 'Descartada',
}

// Metas de tempo de atendimento (minutos). Para SE a meta é 1 a 2 min; o limite é 2.
export const META_MINUTOS = { SP: 15, SG: 5, SE: 2 }
export const META_TEXTO = { SP: '15 min', SG: '5 min', SE: '1 a 2 min' }

const DOIS = (n) => String(n).padStart(2, '0')

export function dataHoje() {
  const d = new Date()
  return `${d.getFullYear()}-${DOIS(d.getMonth() + 1)}-${DOIS(d.getDate())}`
}

export function mesAtual() {
  return dataHoje().slice(0, 7)
}

export function formatarHora(iso) {
  if (!iso) return ''
  return new Date(iso).toLocaleTimeString('pt-BR', { hour: '2-digit', minute: '2-digit' })
}

export function formatarDataHora(iso) {
  if (!iso) return ''
  return new Date(iso).toLocaleString('pt-BR', {
    day: '2-digit',
    month: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
  })
}

export function formatarMinutos(valor) {
  if (valor === null || valor === undefined) return ''
  return `${Number(valor).toFixed(1).replace('.', ',')} min`
}
