// prestador-cliente.js - tela prestador-ver-cliente.html?id=...
// O prestador vê a reputação de um contratante (nota e comentários deixados por outros prestadores).

import { pedir } from "./api.js";
import { campo, desenharAvaliacoes, estrelas, foto, formatarNota, iniciarPagina, mostrarErro, parametro } from "./comum.js";

await iniciarPagina({ prestador: true });

const id = parametro("id");
document.getElementById("denunciar").href = `prestador-denunciar.html?alvo=${id}`;

try {
  const c = await pedir(`/api/contratantes/${id}`);
  foto(document.getElementById("foto"), c.iniciais, c.corFoto);
  campo(document, "nome", c.nome);
  campo(document, "nota", formatarNota(c.nota));
  estrelas(document.getElementById("estrelas"), c.nota);
  campo(document, "contratados", c.servicosContratados);
  campo(document, "qtd-avaliacoes", `${c.qtdAvaliacoes} avaliações`);
  desenharAvaliacoes(document.getElementById("avaliacoes"), c.avaliacoes, "Nenhum prestador avaliou este cliente ainda.");
  document.getElementById("conteudo").hidden = false;
} catch (e) {
  mostrarErro(document.getElementById("erro"), e.message);
}
