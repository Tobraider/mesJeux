package com.tobie.mesJeux.chakra.models;

import com.tobie.mesJeux.salon.models.Salon;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@AllArgsConstructor
@Builder
public class SalonChakra{

    private final Salon salon;
    private final Chakra chakra;

}
