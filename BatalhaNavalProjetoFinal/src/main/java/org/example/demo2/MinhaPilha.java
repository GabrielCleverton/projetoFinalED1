package org.example.demo2;

public class MinhaPilha<T> {
    private No<T> topo;

    public void empilhar(T dado) {
        No<T> novoNo = new No<>(dado);
        novoNo.proximo = topo;
        topo = novoNo;
    }

    public T desempilhar() {
        if (isVazia()) return null;
        T dado = topo.dado;
        topo = topo.proximo;
        return dado;
    }

    public boolean isVazia() {
        return topo == null;
    }

    public void limpar() {
        topo = null;
    }
}
