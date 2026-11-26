// cabecalho.js - monta o menu do topo de todas as telas logadas.
//
// O HTML de cada tela tem só <header class="topbar" id="cabecalho" data-area="..." data-ativo="...">.
//   data-area  = "contratar" ou "prestacao": a que "lado" a tela pertence
//   data-ativo = página do menu que fica destacada
//
// - Contratante (não é prestador): menu do contratante + botão "Tornar-se prestador".
// - Prestador: um só menu que alterna entre "Prestação" e "Contratar".
//   Ele abre no lado da tela atual; o botão do fim do menu troca de lado.

import { enviar, pedir } from "./api.js";

const MENU_CONTRATAR = [
  ["cliente-inicio.html", "search", "Buscar prestadores"],
  ["cliente-servicos.html", "list", "Meus serviços"],
  ["mensagens-cliente.html", "msg", "Mensagens"],
  ["cliente-perfil.html", "user", "Meu perfil"],
];

const MENU_PRESTACAO = [
  ["prestador-pedidos.html", "briefcase", "Pedidos recebidos"],
  ["mensagens-prestador.html", "msg", "Mensagens"],
  ["prestador-metricas.html", "chart", "Métricas"],
  ["prestador-planos.html", "award", "Planos"],
];

// ---------------------------------------------------------------- pequenos construtores de elementos
function elemento(tag, classe, texto) {
  const e = document.createElement(tag);
  if (classe) e.className = classe;
  if (texto !== undefined) e.textContent = texto;
  return e;
}

function icone(nome, tamanho) {
  const i = elemento("span", `ic i-${nome}` + (tamanho ? ` ic-${tamanho}` : ""));
  i.setAttribute("aria-hidden", "true");
  return i;
}

function link(href, classe) {
  const a = elemento("a", classe);
  a.href = href;
  return a;
}

function menu(itens, ativo, classeExtra) {
  const nav = elemento("nav", "nav " + classeExtra);
  for (const [href, nomeIcone, texto] of itens) {
    const a = link(href, href === ativo ? "on" : "");
    a.append(icone(nomeIcone, 18), elemento("span", "", texto));
    nav.append(a);
  }
  return nav;
}

// ---------------------------------------------------------------- cabeçalho
export function montarCabecalho(sessao) {
  const cab = document.getElementById("cabecalho");
  const areaDaTela = cab.dataset.area; // "contratar" ou "prestacao"
  const ativo = cab.dataset.ativo;

  const dentro = elemento("div", "topbar-in");

  // logo
  const logo = link("cliente-inicio.html", "logo");
  logo.setAttribute("aria-label", "FixForME");
  const imagem = elemento("img");
  imagem.src = "img/logo.svg";
  imagem.width = 40;
  imagem.height = 40;
  imagem.alt = "";
  logo.append(imagem, elemento("b", "", "FixForME"));

  // menu: um para o contratante e (só para prestador) outro para a prestação
  const navContratar = menu(MENU_CONTRATAR, ativo, "faixa-contratar");
  const navPrestacao = menu(MENU_PRESTACAO, ativo, "faixa-prestacao");

  if (sessao.ehPrestador) {
    const paraPrestacao = elemento("button", "btn sm verde", "Prestação");
    paraPrestacao.type = "button";
    paraPrestacao.addEventListener("click", () => trocarLado("prestacao"));
    navContratar.append(paraPrestacao);

    const paraContratar = elemento("button", "btn sm", "Contratar");
    paraContratar.type = "button";
    paraContratar.addEventListener("click", () => trocarLado("contratar"));
    navPrestacao.append(paraContratar);
  }

  // lado direito: botão de virar prestador, sino, foto e sair
  const direita = elemento("div", "top-right");
  if (!sessao.ehPrestador) {
    const virarPrestador = link("tornar-se-prestador.html", "btn sm verde");
    virarPrestador.textContent = "Tornar-se prestador";
    direita.append(virarPrestador);
  }
  const sino = link("notificacoes-cliente.html", "iconbtn");
  sino.setAttribute("aria-label", "Notificações");
  const ponto = elemento("span", "dot");
  sino.append(icone("bell"), ponto);

  const perfil = link("cliente-perfil.html", "");
  perfil.setAttribute("aria-label", "Meu perfil");
  const avatar = elemento("span", `avatar ${sessao.corFoto}`, sessao.iniciais);
  avatar.setAttribute("aria-hidden", "true");
  perfil.append(avatar);

  const sair = link("login.html", "sair");
  sair.textContent = "Sair";
  sair.addEventListener("click", async (evento) => {
    evento.preventDefault();
    await enviar("/api/sessao/sair");
    location.href = "login.html";
  });
  direita.append(sino, perfil, sair);

  dentro.append(logo, navContratar, navPrestacao, direita);
  cab.replaceChildren(dentro);

  // ---- troca de lado: muda o que aparece e para onde apontam o sino e a foto
  let contagens = sessao;
  function trocarLado(lado) {
    dentro.dataset.modo = lado;
    const prestacao = lado === "prestacao";
    sino.href = prestacao ? "notificacoes-prestador.html" : "notificacoes-cliente.html";
    perfil.href = prestacao ? "prestador-editar-perfil.html" : "cliente-perfil.html";
    perfil.setAttribute("aria-label", prestacao ? "Perfil público" : "Meu perfil");
    ponto.hidden = (prestacao ? contagens.notificacoesPrestacao : contagens.notificacoesContratar) === 0;
  }

  trocarLado(sessao.ehPrestador ? areaDaTela || "contratar" : "contratar");

  // a bolinha do sino se atualiza sozinha a cada 10 segundos
  setInterval(async () => {
    try {
      contagens = await pedir("/api/sessao");
      trocarLado(dentro.dataset.modo);
    } catch (e) {
      // ignora: tenta de novo no próximo ciclo
    }
  }, 10000);
}
