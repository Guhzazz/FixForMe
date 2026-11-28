package br.fixforme.web;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Telas que são iguais para os dois lados existem em UM arquivo HTML só. Os dois nomes continuam
 * funcionando (links, notificações já gravadas no banco): o "forward" entrega o mesmo arquivo sem
 * mudar o endereço, e o JavaScript descobre o lado pelo nome da página (ladoDaTela, em comum.js).
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController("/mensagens-cliente.html").setViewName("forward:/mensagens.html");
        registry.addViewController("/mensagens-prestador.html").setViewName("forward:/mensagens.html");
        registry.addViewController("/notificacoes-cliente.html").setViewName("forward:/notificacoes.html");
        registry.addViewController("/notificacoes-prestador.html").setViewName("forward:/notificacoes.html");
        registry.addViewController("/prestador-denunciar.html").setViewName("forward:/denunciar.html");
    }
}
