package br.edu.cs.poo.ac.seguro.excecoes;

import java.util.List;

public class ExcecaoValidacaoDados extends Exception{
    private List<String> mensagens;

    public ExcecaoValidacaoDados(List<String> mensagens) {
        this.mensagens = mensagens;
    }

    public List<String> getMensagens(){
        return mensagens;
    }
}