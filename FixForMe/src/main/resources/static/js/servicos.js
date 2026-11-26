// servicos.js - telas cliente-servicos.html (serviços que EU contratei) e prestador-pedidos.html (pedidos que RECEBI).
// A página diz qual é pelo atributo <body data-papel="contratante|prestador">.
//
// Os botões de cada linha (Aceitar, Concluir, Cancelar...) vêm do Java em item.acoes:
// quem decide quais botões existem em cada estado é o ServicoService; aqui só desenhamos e ligamos o clique.

import { enviar, pedir } from "./api.js";
import { campo, clonar, estrelas, foto, formatarNota, iniciarPagina, selo } from "./comum.js";

const papel = document.body.dataset.papel; // "contratante" ou "prestador"
await iniciarPagina({ prestador: papel === "prestador" });

const PAGINAS = papel === "prestador"
  ? { detalhe: "prestador-servico-detalhe.html", chat: "mensagens-prestador.html", avaliar: "avaliar-cliente.html" }
  : { detalhe: "cliente-servico-detalhe.html", chat: "mensagens-cliente.html", avaliar: "avaliar-prestador.html" };

const erro = document.getElementById("erro");

// ---------------------------------------------------------------- botões de cada linha
function botaoDeLink(href, texto) {
  const a = document.createElement("a");
  a.className = "btn sm";
  a.href = href;
  a.textContent = texto;
  return a;
}

function botaoDaAcao(item, acao) {
  const detalhe = `${PAGINAS.detalhe}?id=${item.id}`;
  switch (acao.id) {
    case "conversar": return botaoDeLink(`${PAGINAS.chat}?id=${item.conversaId}`, acao.rotulo);
    case "concluir": return botaoDeLink(`${detalhe}#concluir`, acao.rotulo);   // abre o modal na tela de detalhes
    case "cancelar": return botaoDeLink(`${detalhe}#cancelar`, acao.rotulo);
    case "recusar": return botaoDeLink(`${detalhe}#recusar`, acao.rotulo);
    case "avaliar": return botaoDeLink(`${PAGINAS.avaliar}?servico=${item.id}`, acao.rotulo);
    case "avaliado": {
      const marca = document.createElement("span");
      selo(marca, acao.rotulo, "off");
      return marca;
    }
    case "aceitar": {
      const botao = document.createElement("button");
      botao.type = "button";
      botao.className = "btn sm";
      botao.textContent = acao.rotulo;
      botao.addEventListener("click", async () => {
        botao.disabled = true;
        try {
          await enviar(`/api/servicos/${item.id}/aceitar`);
          await carregar();
        } catch (e) {
          erro.textContent = e.message;
          erro.hidden = false;
          botao.disabled = false;
        }
      });
      return botao;
    }
    default: return document.createComment(acao.id);
  }
}

function desenharLinha(item) {
  const linha = clonar("modelo-servico");
  foto(linha.querySelector(".photo"), item.iniciais, item.corFoto);
  campo(linha, "legenda", item.legenda);
  campo(linha, "titulo", item.titulo);
  selo(linha.querySelector(".badge"), item.selo, item.seloTipo);
  linha.querySelector(".ver").href = `${PAGINAS.detalhe}?id=${item.id}`;
  linha.querySelector(".acoes").append(...item.acoes.map((acao) => botaoDaAcao(item, acao)));
  return linha;
}

/** Troca o conteúdo de um painel (mantendo o título <h3>) pelas linhas recebidas. */
function preencherPainel(id, itens) {
  const painel = document.getElementById(id);
  painel.querySelectorAll(".srv, .vazio").forEach((no) => no.remove());
  if (itens.length === 0) {
    const vazio = document.createElement("p");
    vazio.className = "vazio";
    vazio.textContent = "Nada por aqui ainda.";
    painel.append(vazio);
    return;
  }
  painel.append(...itens.map(desenharLinha));
}

// ---------------------------------------------------------------- carregar
async function carregar() {
  erro.hidden = true;
  if (papel === "prestador") {
    const r = await pedir("/api/servicos/recebidos");
    campo(document, "nota", formatarNota(r.nota));
    estrelas(document.getElementById("estrelas"), r.nota);
    campo(document, "concluidos", r.servicosConcluidos);
    campo(document, "plano", r.plano);
    preencherPainel("painel-novos", r.novos);
    preencherPainel("painel-andamento", r.emAndamento);
    preencherPainel("painel-finalizados", r.finalizados);
  } else {
    const r = await pedir("/api/servicos/meus");
    preencherPainel("painel-andamento", r.emAndamento);
    preencherPainel("painel-finalizados", r.finalizados);
  }
}

try {
  await carregar();
} catch (e) {
  erro.textContent = e.message;
  erro.hidden = false;
}
setInterval(() => carregar().catch(() => {}), 10000); // atualiza sozinho: pode ter chegado pedido novo
