package com.tobie.mesJeux.chakra.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@AllArgsConstructor
@Builder
public class SwitchChakra implements java.io.Serializable {

    private boolean possible;
    private boolean[] quoi;

}
