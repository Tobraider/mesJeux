package com.tobie.mesJeux.chakra.models;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PlacePionsRequest {

    private int ligne;
    private List<Integer> pions;
    private int ici;
    
}
