import { useEffect, useState } from 'react'

const CHAVE_TEMA = 'uninassaucare-theme'

export function useTema() {
  const [tema, setTema] = useState(() => localStorage.getItem(CHAVE_TEMA) || 'dark')

  useEffect(() => {
    document.documentElement.dataset.theme = tema
    localStorage.setItem(CHAVE_TEMA, tema)
  }, [tema])

  return [tema, () => setTema((atual) => (atual === 'dark' ? 'light' : 'dark'))]
}
