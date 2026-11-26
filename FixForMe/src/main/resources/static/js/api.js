// api.js - a ÚNICA parte do JavaScript que fala com o servidor Java.
// Todas as telas usam estas funções, então o tratamento de erros fica em um lugar só.

/**
 * Faz uma requisição HTTP e devolve o JSON já convertido em objeto/lista JavaScript.
 * Se algo der errado, lança um Error cuja mensagem já pode ser mostrada ao usuário.
 *
 * @param {string} metodo  "GET", "POST" ou "PUT"
 * @param {string} caminho ex.: "/api/servicos/meus"
 * @param {object} [corpo] dados a enviar (viram JSON); só em POST/PUT
 */
async function requisitar(metodo, caminho, corpo) {
  const opcoes = { method: metodo, headers: {} };
  if (corpo !== undefined) {
    opcoes.headers["Content-Type"] = "application/json";
    opcoes.body = JSON.stringify(corpo);
  }

  let resposta;
  try {
    resposta = await fetch(caminho, opcoes); // dispara a requisição e espera a resposta
  } catch (e) {
    // servidor desligado, sem internet etc.
    throw new Error("Não foi possível falar com o servidor. Tente de novo.");
  }

  // 401 = não está logado (a sessão acabou ou nunca existiu): volta para o login
  if (resposta.status === 401 && !location.pathname.endsWith("login.html")) {
    location.href = "login.html";
    throw new Error("Faça login para continuar.");
  }

  // algumas respostas vêm sem corpo (ex.: "salvou"); outras trazem JSON
  const texto = await resposta.text();
  let dados = null;
  if (texto) {
    try {
      dados = JSON.parse(texto);
    } catch (e) {
      dados = null;
    }
  }

  if (!resposta.ok) {
    // o Java devolve {"mensagem": "..."} quando recusa algo (ver TratadorDeErros)
    throw new Error((dados && dados.mensagem) || "Algo deu errado. Tente de novo.");
  }
  return dados;
}

/** GET com parâmetros opcionais na URL (?cidade=...&ordem=...). */
export function pedir(caminho, params) {
  // aceita um objeto simples ({area: "prestacao"}) ou um URLSearchParams (vários valores para o mesmo nome)
  const consulta = params ? new URLSearchParams(params).toString() : "";
  return requisitar("GET", consulta ? `${caminho}?${consulta}` : caminho);
}

export function enviar(caminho, corpo) {
  return requisitar("POST", caminho, corpo === undefined ? {} : corpo);
}

export function salvar(caminho, corpo) {
  return requisitar("PUT", caminho, corpo);
}
