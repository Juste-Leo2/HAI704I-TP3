package fr.umontpellier.hai704i.agence.client;

public record ProblemDetailDto(
    String type,
    String title,
    int status,
    String detail,
    String instance
){}
