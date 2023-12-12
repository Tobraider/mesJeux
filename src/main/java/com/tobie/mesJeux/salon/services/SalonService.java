package com.tobie.mesJeux.salon.services;

import java.util.Set;

import org.springframework.stereotype.Service;

import com.tobie.mesJeux.salon.models.ResponseId;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SalonService {

    private final Set<Integer> salonsEnCours;

    public ResponseId createSalon(){
        boolean nok = true;
        int randomValue = 0;
        while (nok) {
            randomValue = (int) (Math.random()*900000) + 100000;
            if (!salonsEnCours.contains(randomValue)){
                // TODO faire un someone here
                nok = false;
            }
        }
        return ResponseId.builder().id(Integer.toString(randomValue)).build();
    }

}
