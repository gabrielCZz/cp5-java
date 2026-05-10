package br.com.fiap.produtosms.controller;

import br.com.fiap.produtosms.utils.GitHubUserUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ModelAttribute;

public abstract class CommonController {

    @ModelAttribute
    public void preProcessor(Model model,
                             OAuth2AuthenticationToken authentication,
                             HttpServletRequest request) {
        model.addAttribute("username", GitHubUserUtils.getUsername(authentication));
        model.addAttribute("urlAvatar", GitHubUserUtils.getAvatar(authentication));
        model.addAttribute("currentPath", request.getRequestURI());
    }
}
