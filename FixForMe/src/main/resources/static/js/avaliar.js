// avaliar.js - telas avaliar-prestador.html e avaliar-cliente.html (?servico=ID). <body data-papel="contratante|prestador">.
// O Java diz quem será avaliado, o texto de aviso e se a avaliação já está liberada (os dois concluíram).

import { enviar, pedir } from "./api.js";
import { campo, comBotaoTravado, esconder, foto, iniciarPagina, lerFormulario, mostrarErro, parametro } from "./comum.js";

const papel = document.body.dataset.papel;
await iniciarPagina({ prestador: papel === "prestador" });

const idDoServico = parametro("servico");
const voltar = papel === "prestador" ? "prestador-pedidos.html" : "cliente-servicos.html";
const form = document.getElementById("form-avaliacao");
const erro = document.getElementById("erro");

for (const link of document.querySelectorAll("[data-voltar]")) link.href = voltar;

try {
  const p = await pedir(`/api/servicos/${idDoServico}/avaliacao`);
  foto(document.getElementById("foto"), p.alvo.iniciais, p.alvo.corFoto);
  campo(document, "alvo-nome", p.alvo.nome);
  campo(document, "alvo-papel", `${p.alvo.papel} · Serviço: ${p.servico}`);
  campo(document, "aviso", p.aviso);
  document.getElementById("conteudo").hidden = false;
  if (!p.pode) {
    // ainda não liberada (ou já avaliada): esconde o formulário e mostra o motivo vindo do Java
    form.hidden = true;
    const bloqueio = document.getElementById("bloqueio");
    bloqueio.textContent = p.bloqueio;
    bloqueio.hidden = false;
  }
} catch (e) {
  mostrarErro(erro, e.message);
}

form.addEventListener("submit", async (evento) => {
  evento.preventDefault();
  esconder(erro);
  const dados = lerFormulario(form);
  dados.nota = Number(dados.nota); // o rádio devolve texto; o Java espera número
  await comBotaoTravado(form.querySelector("button[type=submit]"), async () => {
    try {
      await enviar(`/api/servicos/${idDoServico}/avaliacao`, dados);
      location.href = voltar;
    } catch (e) {
      mostrarErro(erro, e.message);
    }
  });
});
