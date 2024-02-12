package com.tobie.mesJeux.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@AllArgsConstructor
@Builder
public class DisconnectRequest {

    private String username;
    private String token;

}
