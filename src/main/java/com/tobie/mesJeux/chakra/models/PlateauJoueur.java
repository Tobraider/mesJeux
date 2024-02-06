package com.tobie.mesJeux.chakra.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@AllArgsConstructor
@Builder
public class PlateauJoueur implements java.io.Serializable {

    private final Integer[][] champs;
    private final boolean[] champsLock;
    private int champNoir;
    private final boolean[] pionsChamps;
    private final boolean[] actions;
    private final int color;
    private final int[] nbPeutPrendre;

}
