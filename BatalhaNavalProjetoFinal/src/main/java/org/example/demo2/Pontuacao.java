package org.example.demo2;

public class Pontuacao implements Comparable<Pontuacao> {
    private String nome;
    private int tentativas;

    public Pontuacao(String nome, int tentativas) {
        this.nome = nome;
        this.tentativas = tentativas;
    }

    public String getNome() { return nome; }
    public int getTentativas() { return tentativas; }

    @Override
    public int compareTo(Pontuacao other) {
        return this.tentativas - other.getTentativas();
    }
}
