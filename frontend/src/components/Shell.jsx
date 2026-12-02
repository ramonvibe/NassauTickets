import ThemeToggle from './ThemeToggle'

// Moldura das telas operacionais: cabeçalho com marca, título, ações e tema.
export default function Shell({ titulo, acoes, tema, alternarTema, estreita = false, children }) {
  return (
    <div className="ops min-h-screen">
      <header className="ops-header">
        <div className="flex items-center gap-3">
          <img src="/assets/uninassau-removebg-preview.png" alt="" className="size-9 object-contain" />
          <a href="#/" className="ops-marca">UniNassauCare</a>
          <h1 className="ops-titulo">{titulo}</h1>
        </div>
        <div className="no-print flex flex-wrap items-center gap-2">
          {acoes}
          <ThemeToggle tema={tema} onAlternar={alternarTema} />
        </div>
      </header>
      <main className={`ops-main ${estreita ? 'ops-main-estreita' : ''}`}>{children}</main>
    </div>
  )
}
