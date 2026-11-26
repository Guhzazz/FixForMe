// prestador-perfil.js - tela prestador-editar-perfil.html ("Meu perfil público" do prestador).
// Mostra os dados editáveis e, mais abaixo, as DUAS reputações da pessoa (como prestador e como cliente).
// O botão "Salvar perfil" envia tudo com PUT /api/prestador/perfil.

import { salvar, pedir } from "./api.js";
import {
  campo, carregarCidades, desenharAvaliacoes, desenharCategorias, esconder, estrelas, foto, formatarNota,
  iniciarPagina, lerFormulario, mostrarErro, comBotaoTravado,
} from "./comum.js";

await iniciarPagina({ prestador: true });

const form = document.getElementById("form-perfil");
const erro = document.getElementById("erro");
const sucesso = document.getElementById("sucesso");
const descricao = document.getElementById("descricao"); // <div contenteditable>
carregarCidades();

function desenharCertificados(nomes) {
  const lista = document.getElementById("certificados");
  if (nomes.length === 0) {
    const vazio = document.createElement("p");
    vazio.className = "muted small";
    vazio.textContent = "Nenhum certificado cadastrado.";
    lista.replaceChildren(vazio);
    return;
  }
  lista.replaceChildren(...nomes.map((nome) => {
    const linha = document.createElement("div");
    linha.className = "arquivo";
    const icone = document.createElement("span");
    icone.className = "ic i-file";
    const texto = document.createElement("span");
    texto.textContent = nome;
    linha.append(icone, texto);
    return linha;
  }));
}

function mostrarStatus(ativo) {
  const selo = document.getElementById("selo-status");
  selo.textContent = ativo ? "Perfil ativo · aparece nas buscas" : "Perfil inativo · não aparece nas buscas";
  selo.className = "badge " + (ativo ? "ok" : "off");
}

async function carregar() {
  const p = await pedir("/api/prestador/perfil");
  form.elements.nome.value = p.nome;
  form.elements.email.value = p.email;
  form.elements.telefone.value = p.telefone;
  form.elements.cidade.value = p.cidade;
  form.elements.status.value = p.ativo ? "Ativo" : "Inativo"; // RadioNodeList: marca o rádio com esse valor
  descricao.textContent = p.descricao;
  await desenharCategorias(document.getElementById("categorias"), "categoria", p.categorias);
  foto(document.getElementById("foto"), p.iniciais, p.corFoto);
  desenharCertificados(p.certificados);
  mostrarStatus(p.ativo);

  // reputações
  campo(document, "nota-prestador", formatarNota(p.notaPrestador));
  estrelas(document.getElementById("estrelas-prestador"), p.notaPrestador);
  campo(document, "info-prestador", `${p.servicosConcluidos} serviços concluídos · avaliado por clientes`);
  campo(document, "nota-cliente", formatarNota(p.notaCliente));
  estrelas(document.getElementById("estrelas-cliente"), p.notaCliente);
  campo(document, "info-cliente", `${p.servicosContratados} serviços contratados · avaliado por prestadores`);
  desenharAvaliacoes(document.getElementById("avaliacoes-prestador"), p.avaliacoesPrestador, "Nenhuma avaliação como prestador ainda.");
  desenharAvaliacoes(document.getElementById("avaliacoes-cliente"), p.avaliacoesCliente, "Nenhuma avaliação como cliente ainda.");
}

// abas "Como prestador" / "Como cliente": mostra um painel e esconde o outro
for (const botao of document.querySelectorAll("[data-aba]")) {
  botao.addEventListener("click", () => {
    for (const outro of document.querySelectorAll("[data-aba]")) {
      outro.setAttribute("aria-selected", String(outro === botao));
      document.getElementById(outro.dataset.aba).hidden = outro !== botao;
    }
  });
}

form.addEventListener("submit", async (evento) => {
  evento.preventDefault();
  esconder(erro);
  esconder(sucesso);
  const dados = lerFormulario(form, ["categoria"]);
  dados.descricao = descricao.textContent.trim(); // o campo de texto rico é um <div>, não entra no FormData
  await comBotaoTravado(form.querySelector("button[type=submit]"), async () => {
    try {
      await salvar("/api/prestador/perfil", dados);
      sucesso.hidden = false;
      await carregar();
    } catch (e) {
      mostrarErro(erro, e.message);
    }
  });
});

try {
  await carregar();
} catch (e) {
  mostrarErro(erro, e.message);
}
