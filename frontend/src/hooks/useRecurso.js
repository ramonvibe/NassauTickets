import { useEffect, useRef, useState } from 'react'

// Carrega um recurso uma vez e permite recarregar. `carregando` é verdadeiro
// até a resposta da versão atual chegar (os dados antigos continuam visíveis).
export function useRecurso(buscar) {
  const [versao, setVersao] = useState(0)
  const [resposta, setResposta] = useState({ versao: -1, dados: null, erro: null })
  const buscarRef = useRef(buscar)

  useEffect(() => {
    buscarRef.current = buscar
  })

  useEffect(() => {
    let ativo = true
    buscarRef.current()
      .then((dados) => {
        if (ativo) setResposta({ versao, dados, erro: null })
      })
      .catch((erro) => {
        if (ativo) setResposta({ versao, dados: null, erro })
      })
    return () => {
      ativo = false
    }
  }, [versao])

  return {
    dados: resposta.dados,
    erro: resposta.erro,
    carregando: resposta.versao !== versao,
    recarregar: () => setVersao((v) => v + 1),
  }
}
