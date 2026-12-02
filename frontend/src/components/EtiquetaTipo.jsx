import { NOME_TIPO } from '../utils/senhas'

// Cor + texto: o tipo nunca depende só da cor.
export default function EtiquetaTipo({ tipo }) {
  return (
    <span className={`tag tag-${tipo}`}>
      {tipo} - {NOME_TIPO[tipo] ?? tipo}
    </span>
  )
}
