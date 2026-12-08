package com.example.login.security;

import com.example.login.config.OAuthProperties;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final OAuthProperties oauthProperties;
    private final TokenExchange tokenExchange;

    public OAuth2SuccessHandler(OAuthProperties oauthProperties, TokenExchange tokenExchange) {
        this.oauthProperties = oauthProperties;
        this.tokenExchange = tokenExchange;
    }

    @Override
    public void onAuthenticationSuccess(
            jakarta.servlet.http.HttpServletRequest request,
            jakarta.servlet.http.HttpServletResponse response,
            Authentication authentication) throws IOException {

        if (!(authentication.getPrincipal() instanceof OAuth2User oAuth2User)) {
            response.sendRedirect("http://localhost:4200/");
            return;
        }

        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");

        String strategy = oauthProperties.getSession().getStrategy();
        String redirectUrl;

        if ("jwt".equals(strategy)) {
            String exchangeCode = tokenExchange.generateExchangeCode(email, name);
            redirectUrl = "http://localhost:4200/auth/callback?code=" + exchangeCode;
        } else {
            redirectUrl = "http://localhost:4200/";
        }

        getRedirectStrategy().sendRedirect(request, response, redirectUrl);
    }
}
