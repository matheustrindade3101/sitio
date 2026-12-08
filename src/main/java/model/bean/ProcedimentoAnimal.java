package model.bean;

import java.time.LocalDate;
import java.util.List;

public record ProcedimentoAnimal(int id, TipoProcedimento tipo, LocalDate realizacao,
                                 LocalDate proximaData, String observacao, String status,
                                 List<Animal> animais) {
    public ProcedimentoAnimal {
        animais = List.copyOf(animais);
    }
}
