// cliente-perfil.js - tela cliente-perfil.html ("Meu perfil" do contratante).
// Mostra os dados da conta (editáveis), a nota como cliente e os comentários que prestadores deixaram.

import { salvar, pedir } from "./api.js";
import {
  campo, comBotaoTravado, desenharAvaliacoes, esconder, estrelas, foto, formatarNota, iniciarPagina, lerFormulario,
  mostrarErro,
} from "./comum.js";

await iniciarPagina();

const form = document.getElementById("form-conta");
const erro = document.getElementById("erro");
const sucesso = document.getElementById("sucesso");

async function carregar() {
  const c = await pedir("/api/conta");
  form.elements.nome.value = c.nome;
  form.elements.email.value = c.email;
  form.elements.telefone.value = c.telefone;
  form.elements.novaSenha.value = "";
  foto(document.getElementById("foto"), c.iniciais, c.corFoto);
  campo(document, "nota", formatarNota(c.nota));
  estrelas(document.getElementById("estrelas"), c.nota);
  campo(document, "qtd-avaliacoes", `${c.qtdAvaliacoes} avaliações`);
  campo(document, "contratados", c.servicosContratados);
  campo(document, "finalizados", c.servicosFinalizados);
  desenharAvaliacoes(document.getElementById("avaliacoes"), c.avaliacoes, "Nenhum prestador avaliou você ainda.");
}

form.addEventListener("submit", async (evento) => {
  evento.preventDefault();
  esconder(erro);
  esconder(sucesso);
  await comBotaoTravado(form.querySelector("button[type=submit]"), async () => {
    try {
      await salvar("/api/conta", lerFormulario(form));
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
