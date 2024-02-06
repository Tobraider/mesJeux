package com.tobie.mesJeux.chakra.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class ChakraSend {

    private final String id;
    private final ChakraSendAll chakraSendAll;
    private final Joueur joueur;

}
