package com.stageflow.service.impl;

import com.stageflow.exception.BusinessException;

public final class ValidationMetier {

    private ValidationMetier() {
    }

    public static void obligatoire(String valeur, String champ) {

        if (valeur == null || valeur.isBlank()) {

            throw new BusinessException(
                    champ + " est obligatoire.");
        }
    }

    public static boolean estVide(String valeur) {

        return valeur == null || valeur.isBlank();
    }
}
