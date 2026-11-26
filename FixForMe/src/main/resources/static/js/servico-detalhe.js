// servico-detalhe.js - telas cliente-servico-detalhe.html?id=... e prestador-servico-detalhe.html?id=...
// <body data-papel="contratante|prestador"> diz de que lado a tela está.
//
// As janelas (modais) de concluir / cancelar / recusar abrem por CSS (#concluir, #cancelar, #recusar);
// aqui só ligamos o envio de cada uma ao servidor.

import { enviar, pedir } from "./api.js";
import {
  campo, comBotaoTravado, esconder, estrelas, foto, formatarNota, iniciarPagina, lerFormulario, mostrarErro, parametro, selo,
} from "./comum.js";

const papel = document.body.dataset.papel;
await iniciarPagina({ prestador: papel === "prestador" });

const id = parametro("id");
const erro = document.getElementById("erro");
const conteudo = document.getElementById("conteudo");
const listaDeServicos = papel === "prestador" ? "prestador-pedidos.html" : "cliente-servicos.html";
const paginaChat = papel === "prestador" ? "mensagens-prestador.html" : "mensagens-cliente.html";
const paginaPerfilDoOutro = papel === "prestador" ? "prestador-ver-cliente.html" : "prestador-perfil-publico.html";
const paginaAvaliar = papel === "prestador" ? "avaliar-cliente.html" : "avaliar-prestador.html";

function botao(classe, texto) {
  const b = document.createElement("button");
  b.type = "button";
  b.className = classe;
  b.textContent = texto;
  return b;
}

function atalho(classe, texto, href) {
  const a = document.createElement("a");
  a.className = classe;
  a.href = href;
  a.textContent = texto;
  return a;
}

function desenharAcoes(s) {
  const botoes = [];
  for (const acao of s.acoes) {
    if (acao.id === "conversar") botoes.push(atalho("btn verde", "Conversar", `${paginaChat}?id=${s.conversaId}`));
    if (acao.id === "aceitar") {
      const b = botao("btn verde", "Aceitar pedido");
      b.addEventListener("click", () => executar(() => enviar(`/api/servicos/${id}/aceitar`)));
      botoes.push(b);
    }
    if (acao.id === "recusar") botoes.push(atalho("btn perigo", "Recusar pedido", "#recusar"));
    if (acao.id === "concluir") botoes.push(atalho("btn", "Marcar como concluído", "#concluir"));
    if (acao.id === "cancelar") botoes.push(atalho("btn perigo", "Cancelar serviço", "#cancelar"));
  }
  document.getElementById("acoes").replaceChildren(...botoes);
}

function desenharPassos(passos) {
  document.getElementById("passos").replaceChildren(
    ...passos.map((p) => {
      const li = document.createElement("li");
      if (p.estado) li.className = p.estado; // "ok" (feito) ou "now" (é a vez)
      const titulo = document.createElement("strong");
      titulo.textContent = p.titulo;
      const detalhe = document.createElement("span");
      detalhe.className = "small";
      detalhe.textContent = p.detalhe;
      li.append(titulo, detalhe);
      return li;
    })
  );
}

async function carregar() {
  const s = await pedir(`/api/servicos/${id}`);
  campo(document, "titulo", s.titulo);
  campo(document, "descricao", s.descricao);
  campo(document, "criado", `${papel === "prestador" ? "Pedido recebido" : "Pedido enviado"} em ${s.criadoEm}`);
  campo(document, "local", s.local);
  selo(document.getElementById("selo"), s.selo, s.seloTipo);
  desenharAcoes(s);
  desenharPassos(s.passos);

  // cartão da outra pessoa
  foto(document.getElementById("outro-foto"), s.outro.iniciais, s.outro.corFoto);
  campo(document, "outro-nome", s.outro.nome);
  campo(document, "outro-papel", s.outro.papel);
  campo(document, "outro-nota", formatarNota(s.notaOutro));
  estrelas(document.getElementById("outro-estrelas"), s.notaOutro);
  document.getElementById("outro-link").href = `${paginaPerfilDoOutro}?id=${s.outro.id}`;

  // avaliação
  campo(document, "avaliacao-texto", s.textoAvaliacao);
  const avaliar = document.getElementById("avaliar");
  avaliar.href = `${paginaAvaliar}?servico=${s.id}`;
  avaliar.setAttribute("aria-disabled", s.podeAvaliar ? "false" : "true");
}

/** Roda uma ação (aceitar, concluir...), mostra erro se falhar e recarrega a tela. */
async function executar(acao) {
  esconder(erro);
  try {
    await acao();
    location.hash = ""; // fecha o modal
    await carregar();
  } catch (e) {
    location.hash = "";
    mostrarErro(erro, e.message);
  }
}

// ---------------------------------------------------------------- modais
document.getElementById("confirmar-conclusao").addEventListener("click", (evento) => {
  executar(() => enviar(`/api/servicos/${id}/concluir`));
});

for (const [idDoForm, rota] of [["form-cancelar", "cancelar"], ["form-recusar", "recusar"]]) {
  const form = document.getElementById(idDoForm);
  if (!form) continue;
  form.addEventListener("submit", async (evento) => {
    evento.preventDefault();
    await comBotaoTravado(form.querySelector("button[type=submit]"), async () => {
      try {
        await enviar(`/api/servicos/${id}/${rota}`, lerFormulario(form));
        location.href = listaDeServicos; // cancelado/recusado sai do histórico
      } catch (e) {
        location.hash = "";
        mostrarErro(erro, e.message);
      }
    });
  });
}

try {
  await carregar();
} catch (e) {
  conteudo.hidden = true;
  mostrarErro(erro, e.message);
}
