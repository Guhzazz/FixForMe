// mensagens.js - telas mensagens-cliente.html e mensagens-prestador.html (o mesmo HTML: mensagens.html).
// Esquerda: lista de conversas. Direita: a conversa aberta (?id=...).
// Não existe "tempo real" simples sem WebSocket, então a tela PERGUNTA ao servidor de 3 em 3 segundos (polling)
// e só redesenha as mensagens se algo mudou.

import { enviar, pedir } from "./api.js";
import { clonar, campo, foto, iniciarPagina, ladoDaTela, mostrarErro, esconder, parametro } from "./comum.js";

const area = ladoDaTela("mensagens-cliente.html", "mensagens-prestador.html");
await iniciarPagina({ prestador: area === "prestacao" });

let idAberto = parametro("id"); // sem ?id= a primeira conversa da lista é aberta sozinha
const erro = document.getElementById("erro");
const listaDeConversas = document.getElementById("lista-conversas");
const areaDoChat = document.getElementById("conversa");
const semConversa = document.getElementById("vazio-conversa");
const caixaDeMensagens = document.getElementById("mensagens");
const form = document.getElementById("form-mensagem");

let ultimaAssinatura = ""; // texto que resume as mensagens já desenhadas

// ---------------------------------------------------------------- lista da esquerda
async function carregarLista() {
  const conversas = await pedir("/api/conversas", { area });
  if (conversas.length === 0) {
    const vazio = document.createElement("p");
    vazio.className = "vazio";
    vazio.textContent = "Nenhuma conversa ainda. Envie uma mensagem a partir do perfil de um prestador.";
    listaDeConversas.replaceChildren(vazio);
    return;
  }
  listaDeConversas.replaceChildren(
    ...conversas.map((c) => {
      const item = clonar("modelo-conversa");
      // a conversa pode ser de outra "área" (ex.: prestador conversando como cliente): a página vem do Java
      item.href = `${c.pagina}?id=${c.id}`;
      if (String(c.id) === idAberto) item.classList.add("on");
      foto(item.querySelector(".avatar"), c.iniciais, c.corFoto);
      campo(item, "nome", c.nome);
      campo(item, "ultima", c.ultima);
      const etiqueta = item.querySelector('[data-campo="etiqueta"]');
      if (c.etiqueta) etiqueta.textContent = c.etiqueta; else etiqueta.remove();
      const bolinha = item.querySelector(".n");
      if (c.naoLidas > 0) bolinha.textContent = c.naoLidas; else bolinha.remove();
      return item;
    })
  );
}

// ---------------------------------------------------------------- conversa aberta
function desenharMensagem(m) {
  const caixa = document.createElement("div");
  if (m.tipo === "sistema") {
    caixa.className = "sys";
    caixa.textContent = m.texto;
    return caixa;
  }
  caixa.className = m.tipo === "minha" ? "msg me" : "msg";
  caixa.append(m.texto);
  const hora = document.createElement("time");
  hora.textContent = m.hora;
  caixa.append(hora);
  return caixa;
}

async function carregarConversa(primeiraVez) {
  const c = await pedir(`/api/conversas/${idAberto}`);
  const assinatura = c.mensagens.map((m) => m.id).join(",");
  if (primeiraVez) {
    foto(document.getElementById("chat-foto"), c.outro.iniciais, c.outro.corFoto);
    campo(document, "chat-nome", c.outro.nome);
    campo(document, "chat-papel", c.outro.papel);
  }
  if (assinatura === ultimaAssinatura) return; // nada novo: não mexe na tela
  // só rola para o fim se a pessoa já estava lendo o fim (não atrapalha quem subiu para ler o histórico)
  const noFim = caixaDeMensagens.scrollTop + caixaDeMensagens.clientHeight >= caixaDeMensagens.scrollHeight - 40;
  caixaDeMensagens.replaceChildren(...c.mensagens.map(desenharMensagem));
  ultimaAssinatura = assinatura;
  if (primeiraVez || noFim) caixaDeMensagens.scrollTop = caixaDeMensagens.scrollHeight;
}

form.addEventListener("submit", async (evento) => {
  evento.preventDefault();
  const campoTexto = form.elements.texto;
  const texto = campoTexto.value.trim();
  if (!texto) return;
  esconder(erro);
  try {
    await enviar(`/api/conversas/${idAberto}/mensagens`, { texto });
    campoTexto.value = "";
    await carregarConversa(false);
    caixaDeMensagens.scrollTop = caixaDeMensagens.scrollHeight;
    carregarLista();
  } catch (e) {
    mostrarErro(erro, e.message);
  }
});

// ---------------------------------------------------------------- início
try {
  if (!idAberto) {
    const todas = await pedir("/api/conversas", { area });
    if (todas.length > 0) {
      idAberto = String(todas[0].id);
      history.replaceState(null, "", `?id=${idAberto}`);
    }
  }
  await carregarLista();
  if (idAberto) {
    areaDoChat.hidden = false;
    semConversa.hidden = true;
    await carregarConversa(true);
    setInterval(() => carregarConversa(false).catch(() => {}), 3000);
  } else {
    areaDoChat.hidden = true;
    semConversa.hidden = false;
  }
  setInterval(() => carregarLista().catch(() => {}), 5000);
} catch (e) {
  mostrarErro(erro, e.message);
}
