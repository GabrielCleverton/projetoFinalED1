package org.example.demo2;

public class MinhaLista<T> {
    private No<T> cabeca;
    private No<T> cauda;

    // Adiciona no final
    public void adicionar(T dado) {
        No<T> novoNo = new No<>(dado);
        if (cabeca == null) {
            cabeca = novoNo;
            cauda = novoNo;
        } else {
            cauda.proximo = novoNo;
            cauda = novoNo;
        }
    }

    // Remove o último elemento
    public void removerUltimo() {
        if (cabeca == null) return;

        if (cabeca == cauda) { // Só tem um elemento
            cabeca = null;
            cauda = null;
        } else {
            // Percorre até o penúltimo
            No<T> atual = cabeca;
            while (atual.proximo != cauda) {
                atual = atual.proximo;
            }
            cauda = atual;
            cauda.proximo = null;
        }
    }

    public boolean isVazia() {
        return cabeca == null;
    }

    public void limpar() {
        cabeca = null;
        cauda = null;
    }

    @Override
    public String toString() {
        if (cabeca == null) return "[]";

        StringBuilder sb = new StringBuilder();
        sb.append("[");
        No<T> atual = cabeca;
        while (atual != null) {
            sb.append(atual.dado);
            if (atual.proximo != null) {
                sb.append(", ");
            }
            atual = atual.proximo;
        }
        sb.append("]");
        return sb.toString();
    }
}