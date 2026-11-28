// notificacoes.js - telas notificacoes-cliente.html e notificacoes-prestador.html (o mesmo HTML: notificacoes.html).
// Clicar numa notificação marca como lida e leva para a tela do assunto.

import { enviar, pedir } from "./api.js";
import { clonar, campo, iniciarPagina, ladoDaTela, mostrarErro } from "./comum.js";

const area = ladoDaTela("notificacoes-cliente.html", "notificacoes-prestador.html");
await iniciarPagina({ prestador: area === "prestacao" });

const lista = document.getElementById("lista");
const erro = document.getElementById("erro");

function desenhar(n) {
  const item = clonar("modelo-notificacao");
  item.href = n.link;
  if (n.nova) item.classList.add("novo"); else item.querySelector(".pt").remove();
  item.querySelector(".ic").classList.add("i-" + n.icone);
  campo(item, "quem", n.quem);
  campo(item, "texto", " " + n.texto);
  campo(item, "quando", n.quando);
  item.addEventListener("click", async (evento) => {
    evento.preventDefault();
    try { await enviar(`/api/notificacoes/${n.id}/lida`); } catch (e) { /* segue para a tela mesmo assim */ }
    location.href = n.link;
  });
  return item;
}

try {
  const notificacoes = await pedir("/api/notificacoes", { area });
  if (notificacoes.length === 0) {
    const vazio = document.createElement("p");
    vazio.className = "vazio";
    vazio.textContent = "Você não tem notificações.";
    lista.replaceChildren(vazio);
  } else {
    lista.replaceChildren(...notificacoes.map(desenhar));
  }
} catch (e) {
  mostrarErro(erro, e.message);
}
