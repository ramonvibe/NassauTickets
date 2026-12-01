
import { useEffect, useRef, useState } from 'react'
import { buscarSenhas } from './services/api'

// Status recebidos do backend
const statusStyle = {
  AGUARDANDO: 'border-blue-300/25 bg-blue-300/10 text-blue-100',
  EM_ATENDIMENTO: 'border-amber-300/30 bg-amber-300/10 text-amber-100',
  ATENDIDO: 'border-emerald-300/25 bg-emerald-300/10 text-emerald-100',
  CANCELADO: 'border-red-300/25 bg-red-300/10 text-red-100',
  CHAMADO: 'border-emerald-300/25 bg-emerald-300/10 text-emerald-100',
  Próximo: 'border-amber-300/30 bg-amber-300/10 text-amber-100',
  Aguardando: 'border-blue-300/25 bg-blue-300/10 text-blue-100',
  Chamado: 'border-emerald-300/25 bg-emerald-300/10 text-emerald-100',
}

function Status({ value }) {
  return (
    <span
      className={`rounded-full border px-3 py-1 text-xs font-bold ${
        statusStyle[value] || 'border-white/20 bg-white/10 text-white'
      }`}
    >
      {value}
    </span>
  )
}

// Modal de login demonstrativo
export function LoginModal({ onClose, onLogin }) {
  const [user, setUser] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const dialogRef = useRef(null)

  useEffect(() => {
    const escape = (event) => {
      if (event.key === 'Escape') onClose()
    }

    window.addEventListener('keydown', escape)

    return () => window.removeEventListener('keydown', escape)
  }, [onClose])

  function submit(event) {
    event.preventDefault()

    const normalized = user.trim().toLowerCase()

    if (normalized === 'colaborador' && password === 'colaborador') {
      return onLogin('collaborator')
    }

    if (normalized === 'paciente' && password === 'paciente') {
      return onLogin('patient')
    }

    setError('Dados incorretos. Utilize uma das contas demonstrativas.')

    requestAnimationFrame(() => dialogRef.current?.focus())
  }

  return (
    <div
      className="fixed inset-0 z-[100] grid place-items-center overflow-y-auto bg-black/75 p-4 backdrop-blur-sm"
      onMouseDown={onClose}
    >
      <section
        ref={dialogRef}
        role="dialog"
        aria-modal="true"
        aria-labelledby="login-title"
        tabIndex="-1"
        className="glass-dark w-full max-w-md rounded-[2rem] p-6 text-white sm:p-8"
        onMouseDown={(event) => event.stopPropagation()}
      >
        <div className="flex items-start justify-between gap-5">
          <div>
            <p className="text-xs font-black uppercase tracking-[.2em] text-red-300">
              Acesso demonstrativo
            </p>

            <h2
              id="login-title"
              className="mt-3 text-3xl font-black tracking-[-.04em]"
            >
              Entrar no UniNassauCare
            </h2>
          </div>

          <button
            type="button"
            onClick={onClose}
            className="button-secondary min-h-11 rounded-full px-4 text-sm font-bold text-white/70"
          >
            Fechar
          </button>
        </div>

        <form onSubmit={submit} className="mt-8 space-y-5">
          {error && (
            <p
              role="alert"
              className="rounded-xl border border-red-400/20 bg-red-400/10 px-4 py-3 text-sm text-red-100"
            >
              {error}
            </p>
          )}

          <label htmlFor="login-user" className="block text-sm font-bold">
            Usuário
          </label>

          <input
            id="login-user"
            autoFocus
            autoComplete="username"
            value={user}
            onChange={(event) => {
              setUser(event.target.value)
              setError('')
            }}
            className="-mt-3 min-h-12 w-full rounded-xl border border-white/15 bg-black/30 px-4 outline-none focus:border-red-400"
            required
          />

          <label htmlFor="login-password" className="block text-sm font-bold">
            Senha
          </label>

          <input
            id="login-password"
            type="password"
            autoComplete="current-password"
            value={password}
            onChange={(event) => {
              setPassword(event.target.value)
              setError('')
            }}
            className="-mt-3 min-h-12 w-full rounded-xl border border-white/15 bg-black/30 px-4 outline-none focus:border-red-400"
            required
          />

          <button
            type="submit"
            className="button-primary min-h-12 w-full rounded-full bg-[#d71920] px-6 font-black"
          >
            Entrar
          </button>
        </form>

        <div className="mt-6 rounded-2xl border border-white/10 bg-white/5 p-4 text-sm leading-6 text-white/70">
          <p>
            <strong className="text-white">Paciente:</strong> paciente / paciente
          </p>
          <p>
            <strong className="text-white">Colaborador:</strong> colaborador / colaborador
          </p>
        </div>
      </section>
    </div>
  )
}

// Portal do paciente: ainda utiliza dados demonstrativos
function PatientPortal({ onLogout, theme, onToggleTheme }) {
  const patientTicket = {
    id: 'UNI-P011',
    patient: 'Ana Clara Lima',
    priority: 'Prioritária',
    service: 'Clínica médica',
    professional: 'Dra. Marina Alves',
    room: 'Consultório 03',
    status: 'Aguardando',
    arrival: '09:12',
    position: 2,
    estimate: '12 min',
    reason: 'Consulta de retorno',
  }

  return (
    <PortalShell
      subtitle="Portal do paciente"
      onLogout={onLogout}
      theme={theme}
      onToggleTheme={onToggleTheme}
    >
      <div className="grid gap-6 lg:grid-cols-[1.15fr_.85fr]">
        <section className="queue-card-3d glass-dark rounded-[2rem] p-6 sm:p-8">
          <div className="flex flex-wrap items-start justify-between gap-4">
            <div>
              <p className="text-xs font-black uppercase tracking-[.2em] text-red-300">
                Sua senha
              </p>

              <h1 className="mt-3 font-mono text-5xl font-black tracking-[-.06em] sm:text-7xl">
                {patientTicket.id}
              </h1>
            </div>

            <Status value={patientTicket.status} />
          </div>

          <div className="my-8 h-px bg-white/10" />

          <div className="grid gap-5 sm:grid-cols-3">
            <Metric label="Posição na fila" value={`${patientTicket.position}ª`} />
            <Metric label="Previsão" value={patientTicket.estimate} />
            <Metric label="Tipo" value={patientTicket.priority} />
          </div>

          <div className="mt-8 rounded-2xl border border-white/10 bg-black/20 p-5">
            <p className="font-black">Aguarde a chamada no painel</p>

            <p className="mt-2 leading-7 text-white/65">
              Dirija-se ao {patientTicket.room} quando sua senha for anunciada.
            </p>
          </div>
        </section>

        <section className="glass-dark rounded-[2rem] p-6 sm:p-8">
          <p className="text-xs font-black uppercase tracking-[.2em] text-red-300">
            Detalhes do atendimento
          </p>

          <dl className="mt-6 space-y-5">
            <Detail label="Paciente" value={patientTicket.patient} />
            <Detail label="Serviço" value={patientTicket.service} />
            <Detail label="Profissional" value={patientTicket.professional} />
            <Detail label="Motivo informado" value={patientTicket.reason} />
            <Detail label="Chegada" value={patientTicket.arrival} />
          </dl>
        </section>
      </div>
    </PortalShell>
  )
}

// Portal do colaborador: utiliza dados reais da API
function CollaboratorPortal({ onLogout, theme, onToggleTheme }) {
  const [queue, setQueue] = useState([])
  const [view, setView] = useState('queue')
  const [selectedId, setSelectedId] = useState(null)
  const [notice, setNotice] = useState('')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  // Busca as senhas no backend ao abrir o portal
  useEffect(() => {
    async function carregarSenhas() {
      try {
        const dados = await buscarSenhas()

        const senhasFormatadas = dados.map((senha) => ({
          id: senha.numeroSenha,
          patient: 'Não informado pela API',
          age: '—',

          priority:
            senha.tipo === 'SPRIORITARIA'
              ? 'Prioritária'
              : senha.tipo === 'SGERAL'
                ? 'Normal'
                : senha.tipo,

          service: senha.tipo,
          professional: 'Não informado',
          room: 'Não informado',
          status: senha.estado,

          arrival: senha.dataHoraEmissao
            ? new Date(senha.dataHoraEmissao).toLocaleTimeString('pt-BR', {
                hour: '2-digit',
                minute: '2-digit',
              })
            : '—',

          reason: 'Não informado pela API',
        }))

        setQueue(senhasFormatadas)

        if (senhasFormatadas.length > 0) {
          setSelectedId(senhasFormatadas[0].id)
        }
      } catch (erro) {
        console.error('Erro ao carregar fila:', erro)
        setError('Não foi possível carregar as senhas do banco de dados.')
      } finally {
        setLoading(false)
      }
    }

    carregarSenhas()
  }, [])

  const selected = queue.find((item) => item.id === selectedId) || queue[0]

  // Contadores baseados nos status reais do backend
  const waitingQueue = queue.filter(
    (item) => item.status === 'AGUARDANDO'
  )

  const priorityCount = waitingQueue.filter(
    (item) => item.priority === 'Prioritária'
  ).length

  const normalCount = waitingQueue.filter(
    (item) => item.priority === 'Normal'
  ).length

  const attendedCount = queue.filter(
    (item) => item.status === 'ATENDIDO'
  ).length

  if (loading) {
    return (
      <PortalShell
        subtitle="Área do colaborador"
        onLogout={onLogout}
        theme={theme}
        onToggleTheme={onToggleTheme}
      >
        <p className="text-white/70">
          Carregando senhas do banco de dados...
        </p>
      </PortalShell>
    )
  }

  if (error) {
    return (
      <PortalShell
        subtitle="Área do colaborador"
        onLogout={onLogout}
        theme={theme}
        onToggleTheme={onToggleTheme}
      >
        <div className="glass-dark rounded-3xl p-6">
          <p className="font-bold text-red-300">{error}</p>
          <p className="mt-2 text-sm text-white/60">
            Verifique se o backend está em execução e tente novamente.
          </p>
        </div>
      </PortalShell>
    )
  }

  if (queue.length === 0) {
    return (
      <PortalShell
        subtitle="Área do colaborador"
        onLogout={onLogout}
        theme={theme}
        onToggleTheme={onToggleTheme}
      >
        <div className="glass-dark rounded-3xl p-6">
          <h1 className="text-2xl font-black">Nenhuma senha encontrada</h1>
          <p className="mt-3 text-white/60">
            Não existem senhas retornadas pela API no momento.
          </p>
        </div>
      </PortalShell>
    )
  }

  // Cadastro ainda não possui integração com o backend
  function register() {
    setNotice(
      'O cadastro ainda não está integrado ao backend. Nenhuma senha foi criada.'
    )
    setView('queue')
  }

  if (view === 'display') {
    return (
      <TicketDisplay
        queue={queue}
        current={selected}
        onClose={() => setView('queue')}
        theme={theme}
        onToggleTheme={onToggleTheme}
      />
    )
  }

  return (
    <PortalShell
      subtitle="Área do colaborador"
      onLogout={onLogout}
      theme={theme}
      onToggleTheme={onToggleTheme}
    >
      <div className="flex flex-col justify-between gap-5 sm:flex-row sm:items-end">
        <div>
          <p className="text-xs font-black uppercase tracking-[.2em] text-red-300">
            Central de atendimento
          </p>

          <h1 className="mt-3 text-4xl font-black tracking-[-.05em] sm:text-5xl">
            Gestão da fila
          </h1>
        </div>

        <div
          className="flex flex-wrap rounded-3xl border border-white/10 bg-white/5 p-1"
          aria-label="Seções do portal"
        >
          <Tab active={view === 'queue'} onClick={() => setView('queue')}>
            Fila atual
          </Tab>

          <Tab active={view === 'register'} onClick={() => setView('register')}>
            Novo atendimento
          </Tab>

          <Tab active={false} onClick={() => setView('display')}>
            Exibição de senhas
          </Tab>
        </div>
      </div>

      {notice && (
        <p
          aria-live="polite"
          className="mt-6 rounded-2xl border border-amber-300/20 bg-amber-300/10 px-5 py-4 text-sm font-bold text-amber-100"
        >
          {notice}
        </p>
      )}

      {view === 'queue' ? (
        <>
          <div className="mt-7 grid gap-4 sm:grid-cols-3">
            <MetricCard
              label="Fila prioritária"
              value={priorityCount}
              helper="aguardando"
              accent="text-amber-200"
            />

            <MetricCard
              label="Fila normal"
              value={normalCount}
              helper="aguardando"
              accent="text-blue-200"
            />

            <MetricCard
              label="Senhas atendidas"
              value={attendedCount}
              helper="retornadas pela API"
              accent="text-emerald-200"
            />
          </div>

          <div className="mt-6 grid gap-6 lg:grid-cols-[.92fr_1.08fr]">
            <section
              className="glass-dark overflow-hidden rounded-[2rem]"
              aria-label="Fila de pacientes"
            >
              <div className="border-b border-white/10 px-5 py-4">
                <h2 className="font-black">Senhas retornadas pelo sistema</h2>
              </div>

              <div className="divide-y divide-white/10">
                {queue.map((item) => (
                  <button
                    key={item.id}
                    type="button"
                    aria-pressed={item.id === selected.id}
                    onClick={() => setSelectedId(item.id)}
                    className={`w-full px-5 py-5 text-left transition hover:bg-white/[.07] ${
                      item.id === selected.id ? 'bg-white/10' : ''
                    }`}
                  >
                    <div className="flex items-center justify-between gap-3">
                      <span className="font-mono text-sm font-black text-red-300">
                        {item.id}
                      </span>

                      <Status value={item.status} />
                    </div>

                    <p className="mt-3 font-bold">{item.patient}</p>

                    <div className="mt-2 flex flex-wrap justify-between gap-2 text-sm text-white/50">
                      <span>{item.service}</span>
                      <span>{item.priority}</span>
                    </div>
                  </button>
                ))}
              </div>
            </section>

            <section
              className="queue-card-3d glass-dark rounded-[2rem] p-6 sm:p-8"
              aria-label={`Detalhes da senha ${selected.id}`}
            >
              <div className="flex flex-wrap items-start justify-between gap-4">
                <div>
                  <p className="text-xs font-black uppercase tracking-[.2em] text-red-300">
                    Detalhes da senha
                  </p>

                  <h2 className="mt-3 font-mono text-4xl font-black sm:text-6xl">
                    {selected.id}
                  </h2>
                </div>

                <Status value={selected.status} />
              </div>

              <dl className="mt-8 grid gap-5 border-y border-white/10 py-7 sm:grid-cols-2">
                <Detail label="Paciente" value={selected.patient} />
                <Detail label="Classificação" value={selected.priority} />
                <Detail label="Atendimento" value={selected.service} />
                <Detail label="Profissional" value={selected.professional} />
                <Detail label="Destino" value={selected.room} />
                <Detail label="Chegada" value={selected.arrival} />
              </dl>

              <div className="mt-6">
                <p className="text-xs font-bold uppercase tracking-[.15em] text-white/45">
                  Motivo informado
                </p>

                <p className="mt-2 leading-7 text-white/75">
                  {selected.reason}
                </p>
              </div>

              <button
                type="button"
                disabled
                className="button-primary mt-7 min-h-12 w-full cursor-not-allowed rounded-full bg-[#d71920] px-6 font-black opacity-40"
              >
                Chamada ainda não integrada
              </button>

              <p className="mt-3 text-center text-xs text-white/45">
                A chamada precisa ser conectada ao endpoint do backend.
              </p>
            </section>
          </div>
        </>
      ) : (
        <section className="glass-dark mt-7 rounded-[2rem] p-6 sm:p-8">
          <p className="text-xs font-black uppercase tracking-[.2em] text-red-300">
            Cadastro de atendimento
          </p>

          <h2 className="mt-3 text-3xl font-black">
            Novo atendimento
          </h2>

          <p className="mt-4 leading-7 text-white/65">
            O formulário de cadastro ainda não está conectado ao backend.
            Precisamos identificar o endpoint e os campos exigidos pela API
            antes de implementar o envio dos dados.
          </p>

          <button
            type="button"
            onClick={register}
            className="button-secondary mt-6 min-h-12 rounded-full px-7 font-bold"
          >
            Voltar para a fila
          </button>
        </section>
      )}
    </PortalShell>
  )
}

// Painel de exibição
function TicketDisplay({ queue, current, onClose, theme, onToggleTheme }) {
  const [now, setNow] = useState(() => new Date())

  useEffect(() => {
    const interval = window.setInterval(() => {
      setNow(new Date())
    }, 1000)

    return () => window.clearInterval(interval)
  }, [])

  const upcoming = queue
    .filter(
      (item) =>
        item.id !== current.id &&
        item.status === 'AGUARDANDO'
    )
    .slice(0, 4)

  const time = new Intl.DateTimeFormat('pt-BR', {
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
  }).format(now)

  const date = new Intl.DateTimeFormat('pt-BR', {
    weekday: 'long',
    day: '2-digit',
    month: 'long',
  }).format(now)

  return (
    <main
      className={`tv-display theme-${theme} relative min-h-dvh overflow-hidden text-white`}
    >
      <div className="tv-orbit tv-orbit-one" aria-hidden="true">
        <span />
        <span />
        <span />
      </div>

      <div className="tv-orbit tv-orbit-two" aria-hidden="true">
        <span />
        <span />
      </div>

      <div className="relative z-10 mx-auto flex min-h-dvh max-w-[1600px] flex-col px-6 py-6 sm:px-10 lg:px-16 lg:py-10">
        <header className="flex flex-wrap items-center justify-between gap-5 border-b border-white/15 pb-6">
          <div className="flex items-center gap-4">
            <img
              src="/assets/uninassau-removebg-preview.png"
              alt=""
              className="size-14 object-contain sm:size-16"
            />

            <div>
              <p className="text-xl font-black sm:text-2xl">
                UniNassauCare
              </p>

              <p className="mt-1 text-sm text-white/60">
                Painel de senhas
              </p>
            </div>
          </div>

          <div className="flex items-center gap-3">
            <ThemeToggle theme={theme} onToggle={onToggleTheme} />

            <button
              type="button"
              onClick={onClose}
              className="button-secondary min-h-11 rounded-full px-5 text-sm font-bold"
            >
              Voltar à gestão
            </button>

            <div className="ml-2 text-right" aria-live="off">
              <time
                className="font-mono text-3xl font-black tabular-nums sm:text-5xl"
                dateTime={now.toISOString()}
              >
                {time}
              </time>

              <p className="mt-1 text-sm capitalize text-white/60">
                {date}
              </p>
            </div>
          </div>
        </header>

        <section className="grid flex-1 items-center gap-8 py-8 lg:grid-cols-[1.35fr_.65fr] lg:py-12">
          <article className="tv-current surface-glass queue-card-3d rounded-[2.5rem] p-8 text-center sm:p-12 lg:p-16">
            <p className="text-sm font-black uppercase tracking-[.32em] text-red-300 sm:text-base">
              Senha selecionada
            </p>

            <h1 className="mt-8 font-mono text-[clamp(4.5rem,12vw,11rem)] font-black leading-none tracking-[-.07em]">
              {current.id}
            </h1>

            <div className="mx-auto mt-10 max-w-2xl rounded-3xl bg-[#d71920] px-7 py-7 text-white shadow-[0_24px_70px_rgba(215,25,32,.35)]">
              <p className="text-lg font-bold uppercase tracking-[.15em] text-white/70">
                Destino
              </p>

              <p className="mt-3 text-3xl font-black sm:text-5xl">
                {current.room}
              </p>
            </div>

            <p className="mt-8 text-xl font-semibold text-white/70 sm:text-2xl">
              {current.service}
            </p>

            <div className="mt-5">
              <Status value={current.status} />
            </div>
          </article>

          <aside className="surface-glass rounded-[2rem] p-6 sm:p-8">
            <p className="text-sm font-black uppercase tracking-[.22em] text-white/55">
              Próximas senhas aguardando
            </p>

            <div className="mt-5 divide-y divide-white/10">
              {upcoming.length > 0 ? (
                upcoming.map((item) => (
                  <div
                    key={item.id}
                    className="flex items-center justify-between gap-4 py-5"
                  >
                    <div>
                      <p className="font-mono text-2xl font-black sm:text-3xl">
                        {item.id}
                      </p>

                      <p className="mt-1 text-sm text-white/55">
                        {item.service}
                      </p>
                    </div>

                    <span className="rounded-full border border-blue-300/25 bg-blue-300/10 px-3 py-1 text-xs font-bold text-blue-100">
                      {item.priority}
                    </span>
                  </div>
                ))
              ) : (
                <p className="py-5 text-sm text-white/55">
                  Não há outras senhas aguardando.
                </p>
              )}
            </div>

            <p className="mt-5 rounded-2xl border border-white/10 bg-white/5 px-5 py-4 text-sm leading-6 text-white/60">
              Observe o painel e aguarde sua senha. Em caso de dúvida,
              procure a recepção.
            </p>
          </aside>
        </section>
      </div>
    </main>
  )
}

// Estrutura principal do portal
function PortalShell({
  subtitle,
  onLogout,
  theme,
  onToggleTheme,
  children,
}) {
  return (
    <div className={`ticket-portal theme-${theme} min-h-screen text-white`}>
      <header className="sticky top-0 z-40 border-b border-white/10 bg-[#0d0d0f]/85 backdrop-blur-xl">
        <div className="mx-auto flex max-w-7xl items-center justify-between gap-3 px-5 py-4 lg:px-10">
          <div className="flex items-center gap-3">
            <img
              src="/assets/uninassau-removebg-preview.png"
              alt=""
              className="size-10 object-contain"
            />

            <div>
              <p className="font-black">UniNassauCare</p>
              <p className="text-xs text-white/50">{subtitle}</p>
            </div>
          </div>

          <div className="flex gap-2">
            <ThemeToggle theme={theme} onToggle={onToggleTheme} />

            <button
              type="button"
              onClick={onLogout}
              className="button-secondary min-h-11 rounded-full px-5 text-sm font-bold"
            >
              Sair
            </button>
          </div>
        </div>
      </header>

      <main className="mx-auto max-w-7xl px-5 py-10 lg:px-10 lg:py-14">
        {children}
      </main>
    </div>
  )
}

// Componentes auxiliares
function Metric({ label, value }) {
  return (
    <div>
      <p className="text-xs font-bold uppercase tracking-[.12em] text-white/45">
        {label}
      </p>

      <p className="mt-2 text-2xl font-black">{value}</p>
    </div>
  )
}

function MetricCard({ label, value, helper, accent }) {
  return (
    <article className="glass-dark rounded-3xl p-6">
      <p className="text-sm font-bold text-white/55">{label}</p>

      <p className={`mt-3 text-4xl font-black ${accent}`}>
        {value}
      </p>

      <p className="mt-1 text-xs text-white/40">{helper}</p>
    </article>
  )
}

function Detail({ label, value }) {
  return (
    <div>
      <dt className="text-xs font-bold uppercase tracking-[.12em] text-white/45">
        {label}
      </dt>

      <dd className="mt-2 font-semibold text-white/90">
        {value}
      </dd>
    </div>
  )
}

function Tab({ active, onClick, children }) {
  return (
    <button
      type="button"
      aria-pressed={active}
      onClick={onClick}
      className={`button-tab min-h-11 rounded-full px-5 text-sm font-bold ${
        active
          ? 'is-active bg-white text-neutral-950'
          : 'text-white/65 hover:text-white'
      }`}
    >
      {children}
    </button>
  )
}

function ThemeToggle({ theme, onToggle }) {
  return (
    <button
      type="button"
      aria-pressed={theme === 'light'}
      onClick={onToggle}
      className="theme-toggle button-secondary min-h-11 rounded-full px-4 text-sm font-bold"
    >
      {theme === 'dark' ? 'Modo claro' : 'Modo escuro'}
    </button>
  )
}

// Componente de entrada no portal
export function TicketPortal({ role, onLogout, theme, onToggleTheme }) {
  return role === 'collaborator' ? (
    <CollaboratorPortal
      onLogout={onLogout}
      theme={theme}
      onToggleTheme={onToggleTheme}
    />
  ) : (
    <PatientPortal
      onLogout={onLogout}
      theme={theme}
      onToggleTheme={onToggleTheme}
    />
  )
}
