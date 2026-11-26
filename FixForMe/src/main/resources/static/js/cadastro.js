// cadastro.js - telas cadastro-cliente, cadastro-prestador e tornar-se-prestador.
// O formulário diz para onde enviar (data-endpoint) e para onde ir depois (data-destino).

import { enviar } from "./api.js";
import {
  carregarCidades, comBotaoTravado, desenharCategorias, esconder, iniciarPagina, lerFormulario, mostrarErro,
} from "./comum.js";

const formulario = document.getElementById("form-cadastro");
const erro = document.getElementById("erro");

// "Tornar-se prestador" é para quem já está logado: precisa do cabeçalho
if (formulario.dataset.logado) await iniciarPagina();

// as categorias e as sugestões de cidade vêm do servidor
const blocoCategorias = document.getElementById("categorias");
if (blocoCategorias) {
  await desenharCategorias(blocoCategorias, "categoria");
  carregarCidades();
}

formulario.addEventListener("submit", async (evento) => {
  evento.preventDefault();
  esconder(erro);
  const botao = formulario.querySelector("button[type=submit]");
  await comBotaoTravado(botao, async () => {
    try {
      await enviar(formulario.dataset.endpoint, lerFormulario(formulario, ["categoria"]));
      location.href = formulario.dataset.destino;
    } catch (e) {
      mostrarErro(erro, e.message);
    }
  });
});
