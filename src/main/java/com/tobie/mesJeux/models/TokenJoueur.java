package com.tobie.mesJeux.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@AllArgsConstructor
@Builder
public class TokenJoueur {

    private String tokenUser;
    private String tokenSalon;

}
