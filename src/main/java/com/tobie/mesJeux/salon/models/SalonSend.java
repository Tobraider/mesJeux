package com.tobie.mesJeux.salon.models;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class SalonSend {

    private String id;
    private List<String> listeJoueur;
    private List<String> connect;
    private List<String> connected;
    private Jeu jeu;
    private String chefUsername;
    private boolean start;

}
