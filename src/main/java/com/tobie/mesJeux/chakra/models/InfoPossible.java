package com.tobie.mesJeux.chakra.models;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@AllArgsConstructor
@Builder
public class InfoPossible {

    private final List<Integer> qui;
    private final List<Integer> arriveLa;

}
