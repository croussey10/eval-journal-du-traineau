package fr.traineau;

import java.util.Optional;

public record LigneParsee(Optional<Livraison> livraison, Optional<Erreur> erreur) {}
