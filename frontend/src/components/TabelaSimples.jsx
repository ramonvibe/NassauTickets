// colunas: [{ chave, titulo, numerica?, render?(linha) }]
export default function TabelaSimples({ legenda, colunas, linhas, chaveLinha, vazio = 'Nenhum registro.' }) {
  if (linhas.length === 0) return <p className="vazio">{vazio}</p>

  return (
    <div className="tabela-rolagem" role="region" aria-label={legenda} tabIndex={0}>
      <table className="tabela">
        <caption className="sr-only">{legenda}</caption>
        <thead>
          <tr>
            {colunas.map((c) => (
              <th key={c.chave} scope="col" className={c.numerica ? 'num' : ''}>{c.titulo}</th>
            ))}
          </tr>
        </thead>
        <tbody>
          {linhas.map((linha, i) => (
            <tr key={chaveLinha ? chaveLinha(linha) : i}>
              {colunas.map((c) => (
                <td key={c.chave} className={c.numerica ? 'num' : ''}>
                  {c.render ? c.render(linha) : (linha[c.chave] ?? '')}
                </td>
              ))}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}
