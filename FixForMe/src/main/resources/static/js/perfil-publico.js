// perfil-publico.js - tela prestador-perfil-publico.html?id=...  (o contratante vê um prestador)

import { enviar, pedir } from "./api.js";
import { campo, clonar, desenharAvaliacoes, estrelas, foto, formatarNota, iniciarPagina, parametro } from "./comum.js";

const sessao = await iniciarPagina();
const id = parametro("id");
const conteudo = document.getElementById("conteudo");
const mensagemErro = document.getElementById("erro");

try {
  const p = await pedir(`/api/prestadores/${id}`);

  foto(document.getElementById("foto"), p.iniciais, p.corFoto);
  campo(document, "nome", p.nome);
  campo(document, "categorias", p.categorias.join(", "));
  campo(document, "cidade", `Atende em ${p.cidade}`);
  campo(document, "nota", formatarNota(p.nota));
  campo(document, "concluidos", p.servicosConcluidos);
  campo(document, "descricao", p.descricao || "Este prestador ainda não escreveu uma descrição.");
  estrelas(document.getElementById("estrelas"), p.nota);

  const selo = document.getElementById("plano");
  if (p.plano === "Gratuito") {
    selo.remove();
  } else {
    selo.textContent = p.plano;
    selo.classList.add(p.plano.toLowerCase());
  }

  document.getElementById("tags").replaceChildren(
    ...p.categorias.map((categoria) => {
      const tag = document.createElement("span");
      tag.className = "tag";
      tag.textContent = categoria;
      return tag;
    })
  );

  document.getElementById("certificados").replaceChildren(
    ...p.certificados.map((nome) => {
      const linha = clonar("modelo-certificado");
      campo(linha, "nome", nome);
      return linha;
    })
  );
  if (p.certificados.length === 0) document.getElementById("certificados").textContent = "Nenhum certificado enviado.";

  desenharAvaliacoes(document.getElementById("avaliacoes"), p.avaliacoes, "Este prestador ainda não recebeu comentários.");

  if (p.id === sessao.id) {
    // é o próprio perfil do prestador: não faz sentido pedir serviço, conversar ou denunciar a si mesmo
    for (const nome of ["fazer-pedido", "enviar-mensagem", "denunciar"]) document.getElementById(nome).hidden = true;
  }
  document.getElementById("fazer-pedido").href = `novo-pedido.html?prestador=${p.id}`;
  document.getElementById("denunciar").href = `denunciar.html?alvo=${p.id}`;
  document.getElementById("enviar-mensagem").addEventListener("click", async () => {
    // abre (ou cria) a conversa com este prestador e vai para o chat
    const conversa = await enviar("/api/conversas", { prestadorId: p.id });
    location.href = `mensagens-cliente.html?id=${conversa.id}`;
  });
} catch (e) {
  conteudo.hidden = true;
  mensagemErro.textContent = e.message;
  mensagemErro.hidden = false;
}
