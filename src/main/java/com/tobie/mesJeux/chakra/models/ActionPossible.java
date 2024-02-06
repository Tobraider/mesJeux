package com.tobie.mesJeux.chakra.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@AllArgsConstructor
@Builder
public class ActionPossible implements java.io.Serializable {

    private TripleDescente tripleDescente;
    private TripleUneDescente tripleUneDescente;
    private DoubleEtUneDescente doubleEtUneDescente;
    private DoubleMonte doubleMonte;
    private DeuxUneMonte deuxUneMonte;
    private MonteDescend monteDescend;
    private MonteOuDescend monteOuDescend;
    private SwitchChakra switchChakra;

}
