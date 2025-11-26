package org.example.demo2;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.util.ArrayList;
import java.util.Optional;

public class BatalhaNavalController {

    @FXML private GridPane gridPlayer1Own;
    @FXML private GridPane gridPlayer2Own;
    @FXML private Label lblMessage;
    @FXML private Button btnStartGame;
    @FXML private Button btnViewScores;
    @FXML private Button btnUndo;
    @FXML private Label lblRounds;
    @FXML private Label lblTabuleiroTitle; // NOVO: Rótulo do Tabuleiro

    @FXML private HBox hboxOrientation;
    @FXML private ToggleGroup orientationGroup;
    @FXML private RadioButton radioVertical;
    @FXML private RadioButton radioHorizontal;

    private BatalhaNavalLogic jogo = new BatalhaNavalLogic();
    private EstadoJogo estadoAtual = EstadoJogo.MENU;
    private int jogadorEmSetup = 1;
    private int orientacaoNavio = 0; // 0 = Vertical, 1 = Horizontal (isRow = true)

    private enum EstadoJogo {
        MENU, SETUP_J1, SETUP_J2, COMBATE
    }

    public void initialize() {
        btnStartGame.setOnAction(e -> iniciarSetup());
        btnViewScores.setOnAction(e -> exibirHighScores());
        btnUndo.setOnAction(e -> desfazerJogada());
        btnUndo.setVisible(false);
        lblRounds.setText("");

        lblMessage.setText("Pressione 'Iniciar Jogo' para começar!");

        orientationGroup.selectedToggleProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == radioHorizontal) {
                orientacaoNavio = 1;
            } else {
                orientacaoNavio = 0;
            }
        });
    }

    private void atualizarMensagemECor(String mensagem, int jogador) {
        String corHex;
        if (jogador == 1) {
            corHex = "#28a745"; // Verde (J1)
        } else {
            corHex = "#dc3545"; // Vermelho (J2)
        }

        lblMessage.setText(mensagem);
        lblMessage.setStyle("-fx-font-style: italic; -fx-font-weight: bold; -fx-text-fill: " + corHex + ";");
    }

    // --- Funções de Controle de Jogo ---

    private void iniciarSetup() {
        jogo.iniciarNovoJogo();
        estadoAtual = EstadoJogo.SETUP_J1;
        // J1: VERDE
        atualizarMensagemECor("JOGADOR 1: Selecione a orientação e clique no tabuleiro para posicionar navios.", 1);

        btnStartGame.setVisible(false);
        btnViewScores.setVisible(false);
        btnUndo.setVisible(false);
        lblTabuleiroTitle.setVisible(true); // MOSTRA RÓTULO
        lblRounds.setText("Navios Restantes: " + jogo.MAX_SHIPS);

        hboxOrientation.setVisible(true);
        radioVertical.setSelected(true);

        criarTabuleiroUI(gridPlayer1Own, true, 1);
        gridPlayer1Own.setVisible(true);
        gridPlayer2Own.setVisible(false);
        jogadorEmSetup = 1;
    }

    private void iniciarCombate() {
        estadoAtual = EstadoJogo.COMBATE;
        lblRounds.setText("Rounds J1: 0 | Rounds J2: 0");
        // J1: VERDE
        atualizarMensagemECor("JOGADOR 1, sua vez! Atire no tabuleiro do J2.", 1);
        btnUndo.setVisible(true);
        hboxOrientation.setVisible(false);

        criarTabuleiroUI(gridPlayer2Own, false, 2);
        gridPlayer1Own.setVisible(false);
        gridPlayer2Own.setVisible(true);
        jogo.trocarJogador();
        jogo.trocarJogador();
    }

    // --- Criação da UI do Tabuleiro ---

    private void criarTabuleiroUI(GridPane grid, boolean isOwnBoard, int player) {
        grid.getChildren().clear();
        grid.setAlignment(Pos.CENTER);

        for (int i = 0; i < jogo.BOARD_SIZE; i++) {
            grid.add(createHeaderLabel(String.valueOf(i + 1)), i + 1, 0);
            grid.add(createHeaderLabel(String.valueOf((char)('A' + i))), 0, i + 1);
        }

        for (int row = 0; row < jogo.BOARD_SIZE; row++) {
            for (int col = 0; col < jogo.BOARD_SIZE; col++) {
                Button cell = createCellButton(row, col);

                final int r = row;
                final int c = col;

                if (isOwnBoard) {
                    cell.setOnAction(e -> handleShipPlacement(r, c, cell));
                } else {
                    cell.setOnAction(e -> handleShot(r, c, cell));
                }

                grid.add(cell, col + 1, row + 1);
            }
        }

        atualizarGrid(grid, isOwnBoard, player);
    }

    // COORDENADAS EM NEGRITO
    private Label createHeaderLabel(String text) {
        Label label = new Label(text);
        label.setFont(new Font("System Bold", 14));
        label.setPrefSize(30, 30);
        label.setAlignment(Pos.CENTER);
        label.setTextFill(Color.WHITE);
        label.setStyle("-fx-font-weight: bold;");
        return label;
    }

    private Button createCellButton(int r, int c) {
        Button cell = new Button();
        cell.setUserData(new int[]{r, c});
        cell.setPrefSize(40, 40);
        cell.setMinSize(40, 40);
        cell.setAlignment(Pos.CENTER);
        cell.setFont(new Font("System Bold", 14));
        cell.setTextFill(Color.web("#eee"));

        cell.setStyle("-fx-background-color: #aaa; -fx-background-radius: 5; -fx-border-color: #888; -fx-border-radius: 5; -fx-border-width: 1; -fx-padding: 0;");

        return cell;
    }

    // --- Atualização da UI (Cores) ---

    private void atualizarGrid(GridPane grid, boolean isOwnBoard, int player) {
        char[][] board = (player == 1) ? jogo.getBoardJ1() : jogo.getBoardJ2();

        String baseStyle = "-fx-background-radius: 5; -fx-border-color: #888; -fx-border-radius: 5; -fx-border-width: 1;";

        for (int row = 0; row < jogo.BOARD_SIZE; row++) {
            for (int col = 0; col < jogo.BOARD_SIZE; col++) {
                Button cell = (Button) getNodeByRowColumnIndex(row + 1, col + 1, grid);
                if (cell == null) continue;

                char content = board[row][col];

                if (isOwnBoard) {
                    cell.setText(String.valueOf(content));
                    if (content == '#') {
                        // COR DE POSICIONAMENTO: AZUL ESCURO
                        cell.setStyle("-fx-background-color: #004a77; -fx-text-fill: white; " + baseStyle);
                    } else if (content == 'x') {
                        cell.setStyle("-fx-background-color: red; -fx-text-fill: white; " + baseStyle);
                    } else if (content == '~') {
                        cell.setStyle("-fx-background-color: #0077b6; -fx-text-fill: white; " + baseStyle);
                    } else {
                        cell.setStyle("-fx-background-color: #aaa; -fx-text-fill: black; " + baseStyle);
                    }
                } else {
                    if (content == '#') {
                        cell.setText("-");
                        cell.setStyle("-fx-background-color: #aaa; -fx-text-fill: black; " + baseStyle);
                    } else if (content == 'x') {
                        cell.setText("X");
                        cell.setStyle("-fx-background-color: red; -fx-text-fill: white; -fx-font-weight: bold; " + baseStyle);
                    } else if (content == '~') {
                        cell.setText("~");
                        cell.setStyle("-fx-background-color: #0077b6; -fx-text-fill: white; " + baseStyle);
                    } else {
                        cell.setText("-");
                        cell.setStyle("-fx-background-color: #aaa; -fx-text-fill: black; " + baseStyle);
                    }
                }
            }
        }
    }

    private javafx.scene.Node getNodeByRowColumnIndex(final int row, final int column, GridPane gridPane) {
        for (javafx.scene.Node node : gridPane.getChildren()) {
            Integer r = GridPane.getRowIndex(node);
            Integer c = GridPane.getColumnIndex(node);
            if (r != null && c != null && r == row && c == column) {
                return node;
            }
        }
        return null;
    }

    // --- Handlers de Eventos de Ação (Clique) ---

    private void handleShipPlacement(int r, int c, Button cell) {
        if (estadoAtual != EstadoJogo.SETUP_J1 && estadoAtual != EstadoJogo.SETUP_J2) return;

        boolean isRow = (orientacaoNavio == 1);

        if (jogo.insertShipManual(r, c, isRow, jogadorEmSetup)) {
            GridPane currentGrid = (jogadorEmSetup == 1) ? gridPlayer1Own : gridPlayer2Own;
            atualizarGrid(currentGrid, true, jogadorEmSetup);

            int shipsPlaced = getShipCount(jogadorEmSetup);
            int remaining = jogo.MAX_SHIPS - shipsPlaced;
            lblRounds.setText("Navios Restantes: " + remaining);

            if (remaining == 0) {
                if (jogadorEmSetup == 1) {
                    estadoAtual = EstadoJogo.SETUP_J2;
                    // JOGADOR 2
                    atualizarMensagemECor("JOGADOR 2: Selecione a orientação e clique no tabuleiro para posicionar navios.", 2);

                    gridPlayer1Own.setVisible(false);
                    criarTabuleiroUI(gridPlayer2Own, true, 2);
                    gridPlayer2Own.setVisible(true);

                    jogadorEmSetup = 2;
                    lblRounds.setText("Navios Restantes: " + jogo.MAX_SHIPS);

                } else {
                    hboxOrientation.setVisible(false);
                    iniciarCombate();
                }
            }
        } else {
            lblMessage.setText("Posição inválida. O navio não cabe aqui ou interfere com outro.");
        }
    }

    private int getShipCount(int player) {
        char[][] board = (player == 1) ? jogo.getBoardJ1() : jogo.getBoardJ2();
        int count = 0;
        for (int i = 0; i < jogo.BOARD_SIZE; i++) {
            for (int j = 0; j < jogo.BOARD_SIZE; j++) {
                if (board[i][j] == '#') {
                    count++;
                }
            }
        }
        return count / jogo.SHIP_SIZE;
    }

    private void handleShot(int r, int c, Button cell) {
        if (estadoAtual != EstadoJogo.COMBATE) return;

        if (!jogo.isCoordinatesValid(r, c)) {
            lblMessage.setText("Coordenadas inválidas! Você já atirou aí.");
            return;
        }

        boolean deveTrocarJogador = jogo.throwBomb(r, c);

        atualizarGrid(gridPlayer2Own, false, (jogo.getJogadorAtual() == 1 ? 2 : 1));

        if (jogo.isGameOver()) {
            fimDeJogo();
            return;
        }

        if (deveTrocarJogador) {
            jogo.trocarJogador();
            int proxJogador = jogo.getJogadorAtual();
            String msg = "JOGADOR " + proxJogador + ", sua vez! Atire no tabuleiro do J" +
                    (proxJogador == 1 ? 2 : 1) + ".";
            // PRÓXIMO JOGADOR
            atualizarMensagemECor(msg, proxJogador);
            atualizarGrid(gridPlayer2Own, false, (jogo.getJogadorAtual() == 1 ? 2 : 1));

        } else {
            // ACERTOU, JOGADOR ATUAL CONTINUA
            atualizarMensagemECor("ACERTOU! JOGADOR " + jogo.getJogadorAtual() + " continua jogando.", jogo.getJogadorAtual());
        }

        lblRounds.setText("Rounds J1: " + jogo.getRoundsJ1() + " | Rounds J2: " + jogo.getRoundsJ2());
    }

    private void desfazerJogada() {
        if (estadoAtual != EstadoJogo.COMBATE) return;

        if (jogo.canUndo()) {
            jogo.desfazerJogada();
            atualizarMensagemECor("Jogada desfeita. JOGADOR " + jogo.getJogadorAtual() + " repete a jogada.", jogo.getJogadorAtual());
            lblRounds.setText("Rounds J1: " + jogo.getRoundsJ1() + " | Rounds J2: " + jogo.getRoundsJ2());
            atualizarGrid(gridPlayer2Own, false, (jogo.getJogadorAtual() == 1 ? 2 : 1));
        } else {
            lblMessage.setText("Nada para desfazer.");
        }
    }

    private void fimDeJogo() {
        estadoAtual = EstadoJogo.MENU;
        int vencedor = jogo.getVencedor();
        int roundsVencedor = jogo.getRoundsVencedor();

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Fim de Jogo!");
        alert.setHeaderText("Parabéns, JOGADOR " + vencedor + "! Você venceu em " + roundsVencedor + " tentativas!");

        String content = "Histórico de jogadas do vencedor:\n" + jogo.getHistoricoVencedor();
        alert.setContentText(content);
        alert.showAndWait();

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Ranking");
        dialog.setHeaderText("Você está no ranking!");
        dialog.setContentText("Digite seu nome (sem espaços):");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(nome -> {
            jogo.salvarNovoScore(nome, roundsVencedor);
            exibirHighScores();
        });

        resetUI();
    }

    private void exibirHighScores() {
        ArrayList<Pontuacao> scores = jogo.carregarHighScores();
        StringBuilder sb = new StringBuilder();
        sb.append("--- RANKING - MELHORES JOGADORES ---\n");

        if (scores.isEmpty()) {
            sb.append("Nenhum score registrado ainda.");
        } else {
            int rank = 1;
            for (Pontuacao score : scores) {
                sb.append(String.format("%d. %s - %d tentativas\n", rank++, score.getNome(), score.getTentativas()));
                if (rank > 10) break;
            }
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("High Scores");
        alert.setHeaderText("Melhores Resultados");
        alert.setContentText(sb.toString());
        alert.showAndWait();
    }

    private void resetUI() {
        lblMessage.setText("Pressione 'Iniciar Jogo' para jogar novamente!");
        lblRounds.setText("");
        btnStartGame.setVisible(true);
        btnViewScores.setVisible(true);
        btnUndo.setVisible(false);
        lblTabuleiroTitle.setVisible(false); // ESCONDE RÓTULO
        hboxOrientation.setVisible(false);
        gridPlayer1Own.getChildren().clear();
        gridPlayer2Own.getChildren().clear();
        gridPlayer1Own.setVisible(false);
        gridPlayer2Own.setVisible(false);
        estadoAtual = EstadoJogo.MENU;
    }
}