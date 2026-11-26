// metricas.js - tela prestador-metricas.html: dois gráficos de barras dos últimos 30 dias.
// Cada barra é um <i> cuja altura (variável CSS --h) é proporcional ao maior valor da série.

import { pedir } from "./api.js";
import { campo, iniciarPagina, mostrarErro } from "./comum.js";

await iniciarPagina({ prestador: true });

function desenharBarras(container, valores) {
  const maior = Math.max(...valores, 1);
  container.replaceChildren(
    ...valores.map((v) => {
      const barra = document.createElement("i");
      barra.style.setProperty("--h", Math.round((v / maior) * 100) + "%");
      barra.title = v;
      return barra;
    })
  );
}

try {
  const m = await pedir("/api/prestador/metricas");
  campo(document, "total-acessos", m.totalAcessos);
  campo(document, "total-aparicoes", m.totalAparicoes);
  desenharBarras(document.getElementById("barras-acessos"), m.acessos);
  desenharBarras(document.getElementById("barras-aparicoes"), m.aparicoes);
  // quem não tem plano com métricas detalhadas vê o aviso de bloqueio
  document.getElementById("bloqueio").hidden = m.detalhadas;
  document.getElementById("detalhadas").hidden = !m.detalhadas;
} catch (e) {
  mostrarErro(document.getElementById("erro"), e.message);
}
