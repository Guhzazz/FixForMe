// login.js - tela login.html

import { enviar, pedir } from "./api.js";
import { comBotaoTravado, esconder, lerFormulario, mostrarErro } from "./comum.js";

const formulario = document.getElementById("form-login");
const erro = document.getElementById("erro");

function irParaInicio(sessao) {
  location.href = sessao.ehPrestador ? "prestador-pedidos.html" : "cliente-inicio.html";
}

// quem já está logado não precisa ver o login de novo
const atual = await pedir("/api/sessao");
if (atual.logado) irParaInicio(atual);

formulario.addEventListener("submit", async (evento) => {
  evento.preventDefault(); // não deixa o navegador recarregar a página
  esconder(erro);
  const botao = formulario.querySelector("button[type=submit]");
  await comBotaoTravado(botao, async () => {
    try {
      const sessao = await enviar("/api/sessao/entrar", lerFormulario(formulario));
      irParaInicio(sessao);
    } catch (e) {
      mostrarErro(erro, e.message);
    }
  });
});
