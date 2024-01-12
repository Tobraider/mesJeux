package com.tobie.mesJeux.salon.models;

import java.util.ArrayList;

import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Builder
public class Chakra extends Jeu {

    public Chakra() {
        super("chakra", "/img/chakra/gameBox.png", 4, 1, 4, "30 minutes", new ArrayList<String>(){{add(null); add(null); add(null); add(null);}});
    }

}
