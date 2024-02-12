package com.tobie.mesJeux.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TokenByTwoTokenRequest {

    private String tokenUser;
    private String tokenSalon;

}
