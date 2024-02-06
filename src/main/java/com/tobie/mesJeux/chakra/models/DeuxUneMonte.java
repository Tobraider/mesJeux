package com.tobie.mesJeux.chakra.models;

import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@AllArgsConstructor
@Builder
public class DeuxUneMonte implements java.io.Serializable {

    private boolean possible;
    private final Map<List<Integer>, List<Integer>> possibilite;

}
