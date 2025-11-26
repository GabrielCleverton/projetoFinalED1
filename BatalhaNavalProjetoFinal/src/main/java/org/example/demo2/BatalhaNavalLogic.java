package org.example.demo2;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Scanner;

public class BatalhaNavalLogic {

    public final int BOARD_SIZE = 5;
    public final int SHIP_SIZE = 3;
    public final int MAX_SHIPS = 3;

    private final String HIGHSCORE_FILE = "highscores.txt";

    private char[][] boardJ1;
    private char[][] boardJ2;
    private char[][] currentAttackingBoard;

    private int jogadorAtual;
    private int roundsJ1;
    private int roundsJ2;
    private int partShipsSunkJ1;
    private int partShipsSunkJ2;

    private MinhaPilha<JogadaAnterior> pilhaUndoJ1 = new MinhaPilha<>();
    private MinhaPilha<JogadaAnterior> pilhaUndoJ2 = new MinhaPilha<>();
    private MinhaPilha<JogadaAnterior> currentUndoPilha;

    private MinhaLista<String> historicoJogadasJ1 = new MinhaLista<>();
    private MinhaLista<String> historicoJogadasJ2 = new MinhaLista<>();
    private MinhaLista<String> currentHistorico;

    public BatalhaNavalLogic() {
        boardJ1 = new char[BOARD_SIZE][BOARD_SIZE];
        boardJ2 = new char[BOARD_SIZE][BOARD_SIZE];
        setupBoard(1);
        setupBoard(2);
    }

    // --- Métodos de Inicialização e Estado ---

    public void iniciarNovoJogo() {
        setupBoard(1);
        setupBoard(2);
        jogadorAtual = 1;
        roundsJ1 = 0;
        roundsJ2 = 0;
        partShipsSunkJ1 = 0;
        partShipsSunkJ2 = 0;
        pilhaUndoJ1.limpar();
        historicoJogadasJ1.limpar();
        pilhaUndoJ2.limpar();
        historicoJogadasJ2.limpar();

        currentAttackingBoard = boardJ2;
        currentUndoPilha = pilhaUndoJ1;
        currentHistorico = historicoJogadasJ1;
    }

    public void setupBoard(int jogador) {
        char[][] board;
        if (jogador == 1) {
            board = boardJ1;
        } else {
            board = boardJ2;
        }
        for(int i=0; i<BOARD_SIZE; i++)
            Arrays.fill(board[i], '-');
    }

    public char[][] getBoardJ1() { return boardJ1; }
    public char[][] getBoardJ2() { return boardJ2; }
    public char[][] getCurrentAttackingBoard() { return currentAttackingBoard; }
    public int getJogadorAtual() { return jogadorAtual; }
    public int getRoundsJ1() { return roundsJ1; }
    public int getRoundsJ2() { return roundsJ2; }
    public int getPartsSunkJ1() { return partShipsSunkJ1; }
    public int getPartsSunkJ2() { return partShipsSunkJ2; }

    // --- Lógica de Posicionamento de Navios ---

    public boolean insertShipManual(int i, int j, boolean isRow, int jogador) {
        char[][] board = (jogador == 1) ? boardJ1 : boardJ2;

        if (isRow) {
            if(j + SHIP_SIZE <= BOARD_SIZE) {
                if(!hasShipInRow(i, j, board)) {
                    putShip(j, i, true, board);
                    return true;
                }
            }
        } else {
            if(i + SHIP_SIZE <= BOARD_SIZE) {
                if(!hasShipInColumn(i, j, board)) {
                    putShip(i, j, false, board);
                    return true;
                }
            }
        }
        return false;
    }

    private boolean hasShipInColumn(int i, int j, char[][] board) {
        for(int k=i; k<(i+SHIP_SIZE); k++) {
            if(board[k][j] == '#') return true;
        }
        return false;
    }

    private boolean hasShipInRow(int i, int j, char[][] board) {
        for(int k=j; k<(j+SHIP_SIZE); k++) {
            if(board[i][k] == '#') return true;
        }
        return false;
    }

    private void putShip(int i, int j, boolean isRow, char[][] board) {
        for(int k=i; k<(i+SHIP_SIZE); k++) {
            if(isRow)
                board[j][k] = '#';
            else
                board[k][j] = '#';
        }
    }

    // --- Lógica de Jogo (Tiro) ---

    public boolean isCoordinatesValid(int row, int col) {
        if(row < 0 || row >= BOARD_SIZE || col < 0 || col >= BOARD_SIZE) {
            return false;
        }
        if(currentAttackingBoard[row][col] == '~' || currentAttackingBoard[row][col] == 'x') {
            return false;
        }
        return true;
    }

    public boolean throwBomb(int row, int col) {
        if (jogadorAtual == 1) roundsJ1++; else roundsJ2++;

        char simboloAntigo = currentAttackingBoard[row][col];
        currentUndoPilha.empilhar(new JogadaAnterior(row, col, simboloAntigo));

        if (currentAttackingBoard[row][col] == '#') {
            currentAttackingBoard[row][col] = 'x';
            if (jogadorAtual == 1) partShipsSunkJ2++; else partShipsSunkJ1++;
        } else {
            currentAttackingBoard[row][col] = '~';
        }

        String jogadaFeita = "" + (char)(row+65) + (col+1);
        currentHistorico.adicionar(jogadaFeita);

        return !(currentAttackingBoard[row][col] == 'x' && simboloAntigo == '#');
    }

    public void trocarJogador() {
        jogadorAtual = (jogadorAtual == 1) ? 2 : 1;

        if (jogadorAtual == 1) {
            currentAttackingBoard = boardJ2;
            currentUndoPilha = pilhaUndoJ1;
            currentHistorico = historicoJogadasJ1;
        } else {
            currentAttackingBoard = boardJ1;
            currentUndoPilha = pilhaUndoJ2;
            currentHistorico = historicoJogadasJ2;
        }
    }

    public boolean isGameOver() {
        return partShipsSunkJ1 == MAX_SHIPS * SHIP_SIZE || partShipsSunkJ2 == MAX_SHIPS * SHIP_SIZE;
    }

    public int getVencedor() {
        if (partShipsSunkJ1 == MAX_SHIPS * SHIP_SIZE) return 2;
        if (partShipsSunkJ2 == MAX_SHIPS * SHIP_SIZE) return 1;
        return 0;
    }

    // --- Lógica de Desfazer (Undo) ---

    public boolean canUndo() {
        return !currentUndoPilha.isVazia();
    }

    public void desfazerJogada() {
        //Verificação se tem jogadas na pilha pra desfazer
        if (!canUndo()) return;

        JogadaAnterior jogada = currentUndoPilha.desempilhar();
        char simboloRestaurado = jogada.getSimboloAntigo();

        if (jogadorAtual == 1) roundsJ1--; else roundsJ2--;

        char[][] boardToUndo = (jogadorAtual == 1) ? boardJ2 : boardJ1;

        if (boardToUndo[jogada.getRow()][jogada.getCol()] == 'x' && simboloRestaurado == '#') {
            if (jogadorAtual == 1) partShipsSunkJ2--; else partShipsSunkJ1--;
        }

        boardToUndo[jogada.getRow()][jogada.getCol()] = simboloRestaurado;

        if (!currentHistorico.isVazia()) {
            currentHistorico.removerUltimo();
        }
    }

    // --- Lógica de High Scores (Corrigida para nomes com espaços) ---

    public int getRoundsVencedor() {
        int vencedor = getVencedor();
        if (vencedor == 1) return roundsJ1;
        if (vencedor == 2) return roundsJ2;
        return 0;
    }

    public String getHistoricoVencedor() {
        int vencedor = getVencedor();
        if (vencedor == 1) return historicoJogadasJ1.toString();
        if (vencedor == 2) return historicoJogadasJ2.toString();
        return "";
    }

    // Método robusto para ler High Scores
    public ArrayList<Pontuacao> carregarHighScores() {
        ArrayList<Pontuacao> scores = new ArrayList<>();
        File file = new File(HIGHSCORE_FILE);

        try (Scanner fileScanner = new Scanner(file)) {
            while (fileScanner.hasNextLine()) {
                String linha = fileScanner.nextLine();
                if (linha.trim().isEmpty()) continue;

                int lastSpaceIndex = linha.lastIndexOf(' ');

                if (lastSpaceIndex > 0) {
                    String nome = linha.substring(0, lastSpaceIndex).trim();
                    String tentativasStr = linha.substring(lastSpaceIndex + 1).trim();

                    try {
                        int tentativas = Integer.parseInt(tentativasStr);
                        scores.add(new Pontuacao(nome, tentativas));
                    } catch (NumberFormatException e) {
                        System.err.println("Erro ao converter score para número na linha: " + linha);
                    }
                } else {
                    System.err.println("Linha de high score mal formatada: " + linha);
                }
            }
        } catch (FileNotFoundException e) {
        }
        return scores;
    }

    public void salvarNovoScore(String nome, int rounds) {
        ArrayList<Pontuacao> scores = carregarHighScores();
        scores.add(new Pontuacao(nome, rounds));
        ordenarBubbleSort(scores);
        salvarHighScores(scores);
    }

    private void salvarHighScores(ArrayList<Pontuacao> scores) {
        try (PrintWriter writer = new PrintWriter(new File(HIGHSCORE_FILE))) {
            for (Pontuacao score : scores) {
                writer.println(score.getNome() + " " + score.getTentativas());
            }
        } catch (FileNotFoundException e) {
        }
    }

    private void ordenarBubbleSort(ArrayList<Pontuacao> lista) {
        int n = lista.size();
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - 1 - i; j++) {
                if (lista.get(j).compareTo(lista.get(j + 1)) > 0) {
                    Pontuacao temp = lista.get(j);
                    lista.set(j, lista.get(j + 1));
                    lista.set(j + 1, temp);
                }
            }
        }
    }
}