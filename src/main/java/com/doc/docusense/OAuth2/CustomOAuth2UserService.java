package com.doc.docusense.OAuth2;


import com.doc.docusense.commons.User;
import com.doc.docusense.repos.UserRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(userRequest);

        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");
        String providerId = oAuth2User.getAttribute("sub");
        String provider = userRequest.getClientRegistration().getRegistrationId();

        User user = processOAuth2User(email, name, providerId, provider, oAuth2User);
        userRepository.save(user);
        return new CustomOAuth2User(oAuth2User, user);
    }

    private User processOAuth2User(String email, String name, String providerId, String provider, OAuth2User oAuth2User) {
        Optional<User> userOptional = userRepository.findByEmail(email);

        User user = new User();
        if(userOptional.isPresent()) {
            user = userOptional.get();
            userRepository.save(user);
        }
        return user;
    }
}
