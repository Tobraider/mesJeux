package com.tobie.mesJeux.chakra.models;

import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@AllArgsConstructor
@Builder
public class FuturePossibilite {

    private final int depart;
    private final int pas;
    private final Integer[][] champs;
    private final boolean[] champsLock;
    private final List<PossibiliteBouge> pos;
    private final Map<List<Integer>, FuturePossibilite> pasApres;
    private final List<List<Integer>> dejaBouger;

}
