package com.gacha.exception;

/**
 * Lançada quando há tentativa de adicionar ao inventário
 * um personagem que já existe. Protege a regra de negócio
 * que proíbe duplicação de objetos: a duplicata deve apenas
 * incrementar o nível de constelação do personagem existente.
 */
public class PersonagemDuplicadoException extends InventarioException {

    public PersonagemDuplicadoException(String mensagem) {
        super(mensagem);
    }
}
