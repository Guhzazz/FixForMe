// planos.js - tela prestador-planos.html. O Java devolve os planos e qual é o atual; aqui desenhamos os cartões.
// (Não há pagamento de verdade: escolher um plano apenas troca o plano da conta.)

import { enviar, pedir } from "./api.js";
import { iniciarPagina, mostrarErro, esconder } from "./comum.js";

await iniciarPagina({ prestador: true });

const grade = document.getElementById("planos");
const erro = document.getElementById("erro");

function cartao(plano) {
  const c = document.createElement("div");
  c.className = "card plano-card" + (plano.atual ? " atual" : "");
  if (plano.atual) {
    const faixa = document.createElement("span");
    faixa.className = "faixa";
    faixa.textContent = "Plano atual";
    c.append(faixa);
  }
  const nome = document.createElement("div");
  const selo = document.createElement("span");
  // mesmas classes do CSS: plano ouro | prata | bronze | free
  selo.className = "plano " + (plano.codigo === "GRATUITO" ? "free" : plano.codigo.toLowerCase());
  selo.textContent = plano.codigo === "GRATUITO" ? "Plano gratuito" : plano.rotulo;
  nome.append(selo);

  const preco = document.createElement("div");
  preco.className = "preco";
  preco.textContent = plano.preco;

  const itens = document.createElement("ul");
  itens.replaceChildren(...plano.beneficios.map((b) => {
    const li = document.createElement("li");
    li.textContent = b;
    return li;
  }));

  const botao = document.createElement("button");
  botao.type = "button";
  botao.className = "btn block " + (plano.atual || plano.codigo === "GRATUITO" ? "sec" : "verde");
  if (plano.atual) {
    botao.textContent = "Seu plano atual";
    botao.disabled = true;
  } else {
    botao.textContent = plano.codigo === "GRATUITO" ? "Voltar ao gratuito" : `Assinar plano ${plano.rotulo}`;
    botao.addEventListener("click", async () => {
      esconder(erro);
      try {
        await enviar("/api/prestador/plano", { plano: plano.codigo });
        await carregar();
      } catch (e) {
        mostrarErro(erro, e.message);
      }
    });
  }
  c.append(nome, preco, itens, botao);
  return c;
}

async function carregar() {
  const r = await pedir("/api/prestador/planos");
  grade.replaceChildren(...r.planos.map(cartao));
}

try {
  await carregar();
} catch (e) {
  mostrarErro(erro, e.message);
}
