package org.example.demo2;

public class JogadaAnterior {
    private int row;
    private int col;
    private char simboloAntigo;

    public JogadaAnterior(int row, int col, char simboloAntigo) {
        this.row = row;
        this.col = col;
        this.simboloAntigo = simboloAntigo;
    }

    public int getRow() { return row; }
    public int getCol() { return col; }
    public char getSimboloAntigo() { return simboloAntigo; }
}
