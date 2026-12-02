const DIGITOS = ['zero', 'um', 'dois', 'três', 'quatro', 'cinco', 'seis', 'sete', 'oito', 'nove']
const TIPO_FALADO = { SP: 'prioritária', SG: 'geral', SE: 'retirada de exames' }

export const vozDisponivel = () => typeof window !== 'undefined' && 'speechSynthesis' in window

// "261202-SP001" + SP + guichê 2 -> "Senha prioritária, S P zero zero um, guichê 2"
export function textoDaChamada(chamada) {
  const sufixo = String(chamada.numeroSenha).split('-').pop() || ''
  const letras = sufixo.slice(0, 2).split('').join(' ')
  const digitos = sufixo
    .slice(2)
    .split('')
    .map((d) => DIGITOS[Number(d)] ?? d)
    .join(' ')
  const inicio = chamada.numeroChamada === 2 ? 'Última chamada. ' : ''
  return `${inicio}Senha ${TIPO_FALADO[chamada.tipo] ?? ''}, ${letras} ${digitos}, guichê ${chamada.numeroGuiche}`
}

export function falar(texto) {
  if (!vozDisponivel()) return
  const fala = new SpeechSynthesisUtterance(texto)
  fala.lang = 'pt-BR'
  fala.rate = 0.9
  window.speechSynthesis.speak(fala)
}
