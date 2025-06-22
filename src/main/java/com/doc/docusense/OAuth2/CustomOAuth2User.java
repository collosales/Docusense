package com.doc.docusense.OAuth2;


import com.doc.docusense.commons.User;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;

public class CustomOAuth2User implements OAuth2User {

    private final OAuth2User oAuth2User;
    @Getter
    private final User user;

    // Default constructor with oAuth2User and normal user
    public CustomOAuth2User(OAuth2User oAuth2User, User user) {
        this.oAuth2User = oAuth2User;
        this.user = user;
    }

    /**
     * getter method for the attributes
     * @return map of string and the associated attribute as object class
     */
    @Override
    public Map<String, Object> getAttributes() {
        return oAuth2User.getAttributes();
    }

    /**
     * getter method of the authorities
     * @return collections with authorities ROLE_USER
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"));
    }

    /**
     * getter method of name
     * @return name as string
     */
    @Override
    public String getName() {
        return user.getEmail();
    }

}