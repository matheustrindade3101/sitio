package model.bean;

import java.time.LocalDate;

public record Animal(int id, String nome, LocalDate nascimento, String sexo,
                     Sitio sitio, Especie especie) {
}
