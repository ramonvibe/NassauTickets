import { useEffect, useRef, useState } from 'react'

// Chama `buscar` agora e a cada `intervaloMs`. Em caso de falha mantém os
// últimos dados e expõe o erro; ao voltar a funcionar o erro some sozinho.
export function usePolling(buscar, intervaloMs) {
  const [dados, setDados] = useState(null)
  const [erro, setErro] = useState(null)
  const [carregando, setCarregando] = useState(true)
  const buscarRef = useRef(buscar)

  useEffect(() => {
    buscarRef.current = buscar
  })

  useEffect(() => {
    let ativo = true

    async function carregar() {
      try {
        const resultado = await buscarRef.current()
        if (ativo) {
          setDados(resultado)
          setErro(null)
        }
      } catch (e) {
        if (ativo) setErro(e)
      } finally {
        if (ativo) setCarregando(false)
      }
    }

    carregar()
    const id = window.setInterval(carregar, intervaloMs)
    return () => {
      ativo = false
      window.clearInterval(id)
    }
  }, [intervaloMs])

  return { dados, erro, carregando }
}
