package fr.umontpellier.hai704i.agence.client;

import java.util.List;

public record OffresHotelResponseDto(
    List<OffreHotelDto> offres
){}
