package com.tobie.mesJeux.chakra.models;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class ChakraSendAll {

    private final Integer[][] pionsCentral;
    private final List<JoueurSend> listJoueurs;
    private final boolean fini;
    private final List<JoueurScore> resultat;

}
