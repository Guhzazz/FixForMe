// novo-pedido.js - tela novo-pedido.html?prestador=...
// O pedido tem só a descrição do problema e o LOCAL do serviço; data, tempo e valor ficam para o chat.

import { enviar, pedir } from "./api.js";
import {
  campo, carregarCidades, comBotaoTravado, esconder, estrelas, foto, formatarNota, iniciarPagina, lerFormulario,
  mostrarErro, parametro,
} from "./comum.js";

await iniciarPagina();
const prestadorId = parametro("prestador");
const formulario = document.getElementById("form-pedido");
const erro = document.getElementById("erro");

try {
  const p = await pedir(`/api/prestadores/${prestadorId}`);
  foto(document.getElementById("foto"), p.iniciais, p.corFoto);
  campo(document, "nome", p.nome);
  campo(document, "categorias", p.categorias.join(", "));
  campo(document, "nota", formatarNota(p.nota));
  campo(document, "concluidos", `${p.servicosConcluidos} serviços concluídos`);
  campo(document, "cidade", `Atende em ${p.cidade}`);
  estrelas(document.getElementById("estrelas"), p.nota);
  document.getElementById("voltar").href = `prestador-perfil-publico.html?id=${p.id}`;
  document.getElementById("cancelar").href = `prestador-perfil-publico.html?id=${p.id}`;
  formulario.elements.cidade.value = p.cidade; // sugestão: a cidade em que o prestador trabalha
} catch (e) {
  formulario.hidden = true;
  mostrarErro(erro, e.message);
}
carregarCidades();

formulario.addEventListener("submit", async (evento) => {
  evento.preventDefault();
  esconder(erro);
  await comBotaoTravado(formulario.querySelector("button[type=submit]"), async () => {
    try {
      const dados = lerFormulario(formulario);
      dados.prestadorId = Number(prestadorId);
      const criado = await enviar("/api/servicos", dados);
      location.href = `cliente-servico-detalhe.html?id=${criado.id}`;
    } catch (e) {
      mostrarErro(erro, e.message);
    }
  });
});
