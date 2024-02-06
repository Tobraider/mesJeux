package com.tobie.mesJeux.chakra.models;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@AllArgsConstructor
@Builder
public class PlateauCentrale implements java.io.Serializable {

    private final List<Integer> points;
    private final Integer[][] pions;

    public void setPions(int ligne, int i, Integer pion) {
        pions[ligne][i] = pion;
    }

}
