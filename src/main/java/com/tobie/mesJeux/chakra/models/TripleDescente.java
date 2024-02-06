package com.tobie.mesJeux.chakra.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@AllArgsConstructor
@Builder
public class TripleDescente implements java.io.Serializable {

    private boolean possible;
    private boolean pionNoir;
    private final Integer[] actions;        //pos dit quel champs je suis mdrr donc j'enregistre juste l'arriver
    private final Integer[] actionNoir;     //pos dit quel champs je suis mdrr donc j'enregistre juste l'arriver

}
