package com.tobie.mesJeux.chakra.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@AllArgsConstructor
@Builder
public class PossibiliteBouge {
    private final InfoPossible possible;
    private final InfoPossible pionNoir;
}
