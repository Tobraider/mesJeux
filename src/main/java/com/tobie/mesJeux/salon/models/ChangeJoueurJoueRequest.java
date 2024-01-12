package com.tobie.mesJeux.salon.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChangeJoueurJoueRequest {

    private int position;
    private String username;

}
