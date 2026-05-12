package com.ecommerce.app.security;

import lombok.AllArgsConstructor;
import lombok.Getter;
import java.security.Principal;

@Getter
@AllArgsConstructor
public class UserPrincipal implements Principal {
    private Long id;
    private String email;
    private String role;

    @Override
    public String getName() { return email; }
}
