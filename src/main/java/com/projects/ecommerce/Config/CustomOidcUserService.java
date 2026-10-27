package com.projects.ecommerce.Config;

import com.projects.ecommerce.cart.Cart;
import com.projects.ecommerce.cart.CartRepository;
import com.projects.ecommerce.user.model.*;
import com.projects.ecommerce.user.service.UserService;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class CustomOidcUserService extends OidcUserService {

    private final UserService userService;
    private final CartRepository cartRepository;

    public CustomOidcUserService(UserService userService, CartRepository cartRepository) {
        this.userService = userService;
        this.cartRepository = cartRepository;
    }

    @Override
    public OidcUser loadUser(OidcUserRequest request)
            throws OAuth2AuthenticationException {

        OidcUser oidcUser = super.loadUser(request);

        String email = oidcUser.getEmail();
        String firstName = oidcUser.getGivenName();
        String lastName = oidcUser.getFamilyName();
        String picture = oidcUser.getPicture();
        String providerId = oidcUser.getSubject();
        String gender = oidcUser.getClaim("gender");

        User user = userService.findByEmail(email);

        if (user == null) {
            user = new User();
            user.setEmail(email);
            user.setFirstname(firstName);
            user.setLastname(lastName);
            user.setImgUrl(picture);
            user.setGender(gender);

            user.setNeedsToSetPassword(true);
            user.setRole(Role.ADMIN);
            user.setAuthProvider(AuthProvider.GOOGLE);
            user.setProviderID(providerId);

            AccountStatus status = new AccountStatus();
            status.setAccountNonExpired(true);
            status.setAccountNonLocked(true);
            status.setCredentialsNonExpired(true);
            status.setUser(user);
            user.setAccountStatus(status);

            EmailVerification emailVerification = new EmailVerification();
            emailVerification.setEmailVerified(true);
            emailVerification.setUser(user);
            user.setEmailVerification(emailVerification);

            userService.save(user);
            Cart cart = Cart.builder()
                    .user(user)
                    .items(new ArrayList<>())
                    .build();
            cartRepository.save(cart);

        }

        return oidcUser;
    }
}
