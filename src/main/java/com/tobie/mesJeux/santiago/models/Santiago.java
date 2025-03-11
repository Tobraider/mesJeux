package com.tobie.mesJeux.santiago.models;

import java.util.ArrayList;
import java.util.List;

import com.tobie.mesJeux.salon.models.Jeu;

import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Builder
public class Santiago extends Jeu{

    public Santiago(){
        super("santiago", "/img/santiago/gameBox.png", 5, 1, 5, "60 minutes", new ArrayList<String>(){{add(null); add(null); add(null); add(null); add(null);}});
        // TODO vrai para
        // super("santiago", "/img/santiago/gameBox.png", 5, 3, 5, "60 minutes", new ArrayList<String>(){{add(null); add(null); add(null); add(null); add(null);}});
    }

    public Santiago(int nombreJoueur, List<String> listJoueurJoue){
        super("santiago", "/img/santiago/gameBox.png", nombreJoueur, 1, 5, "60 minutes", listJoueurJoue);
        // TODO vrai para
        // super("santiago", "/img/santiago/gameBox.png", nombreJoueur, 3, 5, "60 minutes", listJoueurJoue);
    }

}
