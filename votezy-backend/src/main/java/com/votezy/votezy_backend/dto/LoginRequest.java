
package com.votezy.votezy_backend.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequest {

    private String username;
    private String email;
    private String password;
    private String role = "ADMIN";
}
