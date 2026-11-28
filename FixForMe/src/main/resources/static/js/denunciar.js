// denunciar.js - telas denunciar.html e prestador-denunciar.html (o mesmo HTML) (?alvo=ID da pessoa denunciada).
// O lado (contratante ou prestador) vem do nome da página e define para onde voltar e quem aparece no cartão.

import { enviar, pedir } from "./api.js";
import { campo, comBotaoTravado, esconder, foto, iniciarPagina, ladoDaTela, lerFormulario, mostrarErro, parametro } from "./comum.js";

const papel = ladoDaTela("cliente-inicio.html", "prestador-pedidos.html") === "prestacao" ? "prestador" : "contratante";
await iniciarPagina({ prestador: papel === "prestador" });

const alvoId = parametro("alvo");
const voltar = papel === "prestador" ? `prestador-ver-cliente.html?id=${alvoId}` : `prestador-perfil-publico.html?id=${alvoId}`;
const destinoFinal = papel === "prestador" ? "prestador-pedidos.html" : "cliente-inicio.html";
const form = document.getElementById("form-denuncia");
const erro = document.getElementById("erro");

for (const link of document.querySelectorAll("[data-voltar]")) link.href = voltar;

try {
  const pessoa = await pedir(`/api/pessoas/${alvoId}`);
  foto(document.getElementById("foto"), pessoa.iniciais, pessoa.corFoto);
  campo(document, "alvo-nome", pessoa.nome);
  campo(document, "alvo-papel", pessoa.papel);
  document.getElementById("conteudo").hidden = false;
} catch (e) {
  mostrarErro(erro, e.message);
}

form.addEventListener("submit", async (evento) => {
  evento.preventDefault();
  esconder(erro);
  const dados = lerFormulario(form);
  dados.alvoId = Number(alvoId);
  await comBotaoTravado(form.querySelector("button[type=submit]"), async () => {
    try {
      await enviar("/api/denuncias", dados);
      form.hidden = true;
      const ok = document.getElementById("sucesso");
      ok.hidden = false; // "Denúncia enviada" + link para continuar
      document.getElementById("continuar").href = destinoFinal;
    } catch (e) {
      mostrarErro(erro, e.message);
    }
  });
});
