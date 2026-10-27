package com.projects.ecommerce.Config;

import com.projects.ecommerce.Auth.token.Token;
import com.projects.ecommerce.Auth.token.TokenRepo;
import com.projects.ecommerce.Auth.token.TokenType;
import com.projects.ecommerce.user.model.User;
import com.projects.ecommerce.user.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class OAuth2SuccessHandler implements AuthenticationSuccessHandler {

    @Value("${frontend.url}")
    private String frontendUrl;

    private final JwtService jwtService;
    private final UserService userService;
    private final TokenRepo tokenRepo;


    public OAuth2SuccessHandler(JwtService jwtService, UserService userService, TokenRepo tokenRepo) {
        this.jwtService = jwtService;
        this.userService = userService;
        this.tokenRepo = tokenRepo;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication) throws IOException {

        OidcUser oidcUser = (OidcUser) authentication.getPrincipal();

        User user = userService.findByEmail(oidcUser.getEmail());
        int exp = getExpirationDay(true);

        String token = jwtService.generateToken(user, exp);


        savedUserToken(user, token, true);


        response.sendRedirect(
                frontendUrl +
                        "/auth/callback?token=" + token + "&role=" + user.getRole()+
                        "&newUser=" + user.isNeedsToSetPassword()
        );
    }

    private static int getExpirationDay(boolean request) {
        int expirationDay;
        if (request) {
            expirationDay = 1000 * 60 * 60 * 24 * 7;
        } else {
            expirationDay = 1000 * 60 * 60 * 24;
        }
        return expirationDay;
    }

    private void savedUserToken(User user, String jwtToken, boolean status) {
        LocalDateTime expirationDateTime = LocalDateTime.now().plusDays(getExpirationDay(true) / (24 * 60 * 60 * 1000));
        List<Token> notValidTokensByUser = tokenRepo.findAllNotValidTokensByUser(user.getId());
        tokenRepo.deleteAll(notValidTokensByUser);
        var myToken = Token.builder()
                .user(user)
                .token(jwtToken)
                .rememberMe(status)
                .tokenType(TokenType.BEARER)
                .expired(false)
                .revoked(false)
                .expirationDate(expirationDateTime)
                .build();
        tokenRepo.save(myToken);
    }
}
