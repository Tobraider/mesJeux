package com.tobie.mesJeux.chakra.models;

import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@AllArgsConstructor
@Builder
public class DoubleEtUneDescente implements java.io.Serializable {

    private boolean possible;
    private Map<List<Integer>, List<Integer>> unePuisDeuxDescente;
    private Map<List<Integer>, List<Integer>> deuxPuisUneDescente;

}
