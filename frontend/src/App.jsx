import { useEffect, useState } from 'react'
import { useTema } from './hooks/useTema'
import Landing from './pages/Landing'
import Totem from './pages/Totem'
import Painel from './pages/Painel'
import Login from './pages/Login'
import Atendente from './pages/Atendente'
import Gestor from './pages/Gestor'
import './ops.css'

const PAGINAS = {
  '/': Landing,
  '/totem': Totem,
  '/painel': Painel,
  '/login': Login,
  '/atendente': Atendente,
  '/gestor': Gestor,
}

// Âncoras da landing (#como-funciona etc.) não são rotas e caem em "/".
function rotaDoHash() {
  const rota = window.location.hash.replace(/^#/, '')
  return rota in PAGINAS ? rota : '/'
}

export default function App() {
  const [rota, setRota] = useState(rotaDoHash)
  const [tema, alternarTema] = useTema()

  useEffect(() => {
    const aoMudar = () => setRota(rotaDoHash())
    window.addEventListener('hashchange', aoMudar)
    return () => window.removeEventListener('hashchange', aoMudar)
  }, [])

  useEffect(() => {
    window.scrollTo(0, 0)
  }, [rota])

  const Pagina = PAGINAS[rota]
  return <Pagina tema={tema} alternarTema={alternarTema} />
}
