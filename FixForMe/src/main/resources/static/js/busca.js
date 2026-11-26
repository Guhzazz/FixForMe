// busca.js - tela cliente-inicio.html (busca de prestadores).
//
// Fluxo:  usuário mexe nos filtros -> lerFiltros() -> pedir() ao Java -> desenharCard() para cada resultado.
// O JavaScript NÃO decide quem aparece nem em que ordem: isso é regra do PrestadorService (Java).

import { pedir } from "./api.js";
import {
  campo, carregarCidades, clonar, desenharCategorias, estrelas, foto, formatarNota, iniciarPagina,
} from "./comum.js";

await iniciarPagina();

const formulario = document.getElementById("form-filtros");
const grade = document.getElementById("resultados");
const contagem = document.getElementById("contagem");
const mensagemErro = document.getElementById("erro");
const mensagemVazio = document.getElementById("vazio");

const TEXTO_ORDEM = {
  "relevancia": "relevância (nota, plano e serviços concluídos)",
  "maior-nota": "maior nota",
  "mais-concluidos": "mais serviços concluídos",
};

function lerFiltros() {
  const params = new URLSearchParams();
  // FormData percorre todos os campos pelo atributo name="..." (iguais aos parâmetros do PrestadorController)
  for (const [nome, valor] of new FormData(formulario)) {
    if (String(valor).trim() !== "") params.append(nome, valor); // categoria marcada 2x vira ?categoria=A&categoria=B
  }
  return params;
}

function desenharCard(p) {
  const card = clonar("modelo-card");
  card.href = `prestador-perfil-publico.html?id=${p.id}`;
  foto(card.querySelector(".photo"), p.iniciais, p.corFoto);
  card.querySelector(".photo").setAttribute("aria-label", `Foto de ${p.nome} (provisória)`);

  const selo = card.querySelector(".plano");
  if (p.plano === "Gratuito") {
    selo.remove(); // plano gratuito não mostra selo
  } else {
    selo.textContent = p.plano;
    selo.classList.add(p.plano.toLowerCase()); // "Ouro" -> classe "ouro" (cor do selo no CSS)
  }

  // textContent (e não innerHTML) escreve o valor como texto puro: um nome com "<" não quebra a página
  campo(card, "nome", p.nome);
  campo(card, "detalhe", `${p.categoria} · ${p.servicosConcluidos} serviços concluídos`);
  campo(card, "cidade", p.cidade);
  estrelas(card.querySelector(".stars"), p.nota);
  card.querySelector(".nota").textContent = formatarNota(p.nota);
  return card;
}

function textoDaContagem(quantidade) {
  const filtros = lerFiltros();
  const nome = quantidade === 1 ? "prestador" : "prestadores";
  const cidade = filtros.get("cidade") ? ` em ${filtros.get("cidade")}` : "";
  const ordem = TEXTO_ORDEM[filtros.get("ordem")] || TEXTO_ORDEM["relevancia"];
  return `${quantidade} ${nome}${cidade} · ordenados por ${ordem}`;
}

let ultimaBusca = 0;

async function carregar() {
  const minhaVez = ++ultimaBusca; // se o usuário mexer de novo antes da resposta chegar, esta busca vira "velha"
  grade.setAttribute("aria-busy", "true");
  contagem.textContent = "Buscando…";
  mensagemErro.hidden = true;
  mensagemVazio.hidden = true;

  try {
    const lista = await pedir("/api/prestadores", lerFiltros());
    if (minhaVez !== ultimaBusca) return; // chegou uma resposta velha: ignora
    grade.replaceChildren(...lista.map(desenharCard)); // troca todos os cards de uma vez
    contagem.textContent = textoDaContagem(lista.length);
    mensagemVazio.hidden = lista.length > 0;
  } catch (erro) {
    if (minhaVez !== ultimaBusca) return;
    grade.replaceChildren();
    contagem.textContent = "";
    mensagemErro.textContent = erro.message;
    mensagemErro.hidden = false;
  } finally {
    if (minhaVez === ultimaBusca) grade.setAttribute("aria-busy", "false");
  }
}

formulario.addEventListener("submit", (evento) => {
  evento.preventDefault(); // impede o navegador de recarregar a página ao enviar o formulário
  carregar();
});
formulario.addEventListener("change", carregar);                    // mexeu em categoria, nota, ordem...
formulario.addEventListener("reset", () => setTimeout(carregar, 0)); // "Limpar filtros": espera o formulário limpar

await desenharCategorias(document.getElementById("categorias"), "categoria");
carregarCidades();
carregar();
