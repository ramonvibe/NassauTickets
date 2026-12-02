export default function ThemeToggle({ tema, onAlternar, className = 'btn btn-sec' }) {
  return (
    <button type="button" aria-pressed={tema === 'light'} onClick={onAlternar} className={className}>
      {tema === 'dark' ? 'Modo claro' : 'Modo escuro'}
    </button>
  )
}
