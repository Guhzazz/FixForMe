// comum.js - pequenas funções usadas por várias telas.

import { pedir } from "./api.js";
import { montarCabecalho } from "./cabecalho.js";

// ---------------------------------------------------------------- página
/** Lê um parâmetro da URL: em "servico.html?id=12", parametro("id") devolve "12". */
export function parametro(nome) {
  return new URLSearchParams(location.search).get(nome);
}

/**
 * Telas usadas pelos dois lados (mensagens, notificações, denúncia): um só HTML, servido com dois nomes
 * (ver WebConfig.java). O nome com "prestador" é o lado da prestação. Preenche o cabeçalho e devolve
 * "contratar" ou "prestacao". Chame ANTES de iniciarPagina (que monta o cabeçalho).
 * @param {string} ativoContratar  item do menu destacado no lado contratar
 * @param {string} ativoPrestacao  item do menu destacado no lado prestação
 */
export function ladoDaTela(ativoContratar, ativoPrestacao) {
  const area = location.pathname.includes("prestador") ? "prestacao" : "contratar";
  const cab = document.getElementById("cabecalho");
  cab.dataset.area = area;
  cab.dataset.ativo = area === "prestacao" ? ativoPrestacao : ativoContratar;
  return area;
}

/**
 * Chamada no começo de TODA tela logada: descobre quem está logado, monta o cabeçalho
 * e leva ao login se não houver sessão. Devolve os dados da sessão.
 * @param {object} [opcoes]  { prestador: true } -> só prestadores podem ver a tela
 */
export async function iniciarPagina(opcoes = {}) {
  const sessao = await pedir("/api/sessao");
  if (!sessao.logado) {
    location.href = "login.html";
    return new Promise(() => {}); // fica parado enquanto o navegador troca de página
  }
  if (opcoes.prestador && !sessao.ehPrestador) {
    location.href = "cliente-inicio.html";
    return new Promise(() => {});
  }
  montarCabecalho(sessao);
  return sessao;
}

// ---------------------------------------------------------------- preencher elementos
/** Clona o <template id="..."> e devolve o elemento de dentro, pronto para ser preenchido. */
export function clonar(idDoTemplate) {
  return document.getElementById(idDoTemplate).content.firstElementChild.cloneNode(true);
}

/** Escreve um texto no elemento marcado com data-campo="nome" dentro de "raiz". */
export function campo(raiz, nome, valor) {
  const alvo = raiz.querySelector(`[data-campo="${nome}"]`);
  if (alvo) alvo.textContent = valor;
}

/** Foto provisória: iniciais com a cor da pessoa (classe ph1..ph6 do CSS). */
export function foto(no, iniciais, cor) {
  no.className = no.className.replace(/\bph\d\b/g, "").trim();
  no.classList.add(cor);
  no.textContent = iniciais;
}

export function formatarNota(nota) {
  return nota > 0 ? nota.toFixed(1).replace(".", ",") : "—";
}

/** Pinta as estrelas: o CSS usa a variável --v (de 0 a 5). */
export function estrelas(no, nota) {
  no.style.setProperty("--v", nota);
  no.setAttribute("aria-label", nota > 0 ? `Nota ${formatarNota(nota)} de 5` : "Sem avaliações");
}

/** Selo colorido de estado ("Em andamento", "Finalizado"...). tipo: "", "wait", "ok" ou "off". */
export function selo(no, texto, tipo) {
  no.textContent = texto;
  no.className = "badge" + (tipo ? " " + tipo : "");
}

/** Preenche uma <ul> com as avaliações recebidas (usa o <template id="modelo-avaliacao">). */
export function desenharAvaliacoes(lista, avaliacoes, textoVazio) {
  if (avaliacoes.length === 0) {
    const vazio = document.createElement("li");
    vazio.className = "muted";
    vazio.textContent = textoVazio;
    lista.replaceChildren(vazio);
    return;
  }
  lista.replaceChildren(
    ...avaliacoes.map((a) => {
      const li = clonar("modelo-avaliacao");
      foto(li.querySelector(".avatar"), a.iniciais, a.corFoto);
      campo(li, "autor", a.autor);
      campo(li, "data", a.data);
      campo(li, "comentario", a.comentario || "(sem comentário)");
      estrelas(li.querySelector(".stars"), a.nota);
      return li;
    })
  );
}

/** Preenche a lista de categorias (caixas de marcar) com o que vem do servidor. */
export async function desenharCategorias(container, nomeDoCampo, marcadas = []) {
  const categorias = await pedir("/api/categorias");
  const rotulos = categorias.map((categoria) => {
    const rotulo = document.createElement("label");
    rotulo.className = "chip";
    const caixa = document.createElement("input");
    caixa.type = "checkbox";
    caixa.name = nomeDoCampo;
    caixa.value = categoria;
    caixa.checked = marcadas.includes(categoria);
    const texto = document.createElement("span");
    texto.textContent = categoria;
    rotulo.append(caixa, texto);
    return rotulo;
  });
  container.replaceChildren(...rotulos);
}

/** Preenche o <datalist id="cidades"> (sugestões de cidade). */
export async function carregarCidades() {
  try {
    const cidades = await pedir("/api/cidades");
    document.getElementById("cidades").replaceChildren(
      ...cidades.map((cidade) => {
        const opcao = document.createElement("option");
        opcao.value = cidade;
        return opcao;
      })
    );
  } catch (e) {
    // sem sugestões o campo continua funcionando
  }
}

// ---------------------------------------------------------------- formulários e mensagens
/**
 * Lê os campos de um formulário e devolve um objeto {nome: valor}.
 * Os "name" dos campos são iguais aos campos dos DTOs "Req" do Java.
 * @param {string[]} listas nomes de grupos de caixas de marcar que viram lista (ex.: ["categoria"])
 */
export function lerFormulario(form, listas = []) {
  const dados = {};
  for (const nome of listas) dados[nome] = [];
  for (const [nome, valor] of new FormData(form)) {
    if (listas.includes(nome)) dados[nome].push(valor);
    else dados[nome] = valor;
  }
  return dados;
}

export function mostrarErro(elemento, mensagem) {
  elemento.textContent = mensagem;
  elemento.hidden = false;
  elemento.scrollIntoView({ block: "nearest" });
}

export function esconder(elemento) {
  elemento.hidden = true;
}

/** Trava o botão enquanto a requisição está em andamento (evita clique duplo). */
export async function comBotaoTravado(botao, tarefa) {
  botao.disabled = true;
  try {
    return await tarefa();
  } finally {
    botao.disabled = false;
  }
}
