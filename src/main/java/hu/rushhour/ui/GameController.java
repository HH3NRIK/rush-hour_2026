package hu.rushhour.ui;

import hu.rushhour.domain.Board;
import hu.rushhour.domain.Move;
import hu.rushhour.domain.Player;
import hu.rushhour.persistence.GameStore;
import hu.rushhour.persistence.HighScoreRepository;
import hu.rushhour.persistence.PersistenceException;
import hu.rushhour.service.GameSession;
import hu.rushhour.service.MoveStrategy;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Drives the command line interaction: menu, name prompt, turn loop, saving and the high score table. */
public final class GameController {

    private static final Logger LOG = LoggerFactory.getLogger(GameController.class);
    private static final String COMPUTER_NAME = "Computer";
    private static final int MAX_NAME_LENGTH = 30;
    private static final int TOP_SCORES = 10;
    private static final String MENU = String.join("\n",
            "", "1) New game", "2) Continue saved game", "3) High scores", "4) Quit", "> ");

    private final BufferedReader in;
    private final ConsoleView view;
    private final Supplier<Board> boardSupplier;
    private final MoveStrategy computerStrategy;
    private final HighScoreRepository scores;
    private final GameStore store;

    /**
     * Wires the controller.
     *
     * @param in            user input
     * @param view          output
     * @param boardSupplier source of the starting board of a new game
     * @param computerStrategy strategy of the computer player
     * @param scores        high score storage
     * @param store         save game storage
     */
    public GameController(BufferedReader in, ConsoleView view, Supplier<Board> boardSupplier,
                          MoveStrategy computerStrategy, HighScoreRepository scores, GameStore store) {
        this.in = in;
        this.view = view;
        this.boardSupplier = boardSupplier;
        this.computerStrategy = computerStrategy;
        this.scores = scores;
        this.store = store;
    }

    /** Runs the main menu until the user quits or the input ends. */
    public void run() {
        view.println("=== RUSH HOUR ===");
        while (true) {
            String choice = prompt(MENU);
            if (choice == null) {
                return;
            }
            switch (choice.strip()) {
                case "1" -> startNewGame();
                case "2" -> continueSavedGame();
                case "3" -> showHighScores();
                case "4" -> {
                    return;
                }
                default -> view.println("Unknown option, please choose 1-4.");
            }
        }
    }

    private void startNewGame() {
        Boolean twoPlayers = askMode();
        if (twoPlayers == null) {
            return;
        }
        String first = askName(twoPlayers ? "Player one (A), enter your name: " : "Enter your name: ");
        if (first == null) {
            return;
        }
        Player second;
        if (twoPlayers) {
            String secondName = askName("Player two (B), enter your name: ");
            if (secondName == null) {
                return;
            }
            second = new Player(secondName, Player.SECOND_HERO, true);
        } else {
            second = new Player(COMPUTER_NAME, Player.SECOND_HERO, false);
        }
        List<Player> players = List.of(new Player(first, Player.FIRST_HERO, true), second);
        view.println("Type 'help' for the rules of input.");
        playGame(new GameSession(boardSupplier.get(), players, 0));
    }

    private void continueSavedGame() {
        Optional<GameSession> saved;
        try {
            saved = store.load();
        } catch (IOException e) {
            LOG.warn("Cannot load the saved game", e);
            view.println("Could not load the saved game: " + e.getMessage());
            return;
        }
        if (saved.isEmpty()) {
            view.println("No saved game found.");
            return;
        }
        playGame(saved.get());
    }

    private Boolean askMode() {
        while (true) {
            String line = prompt("Game mode: 1) two players  2) against the computer > ");
            if (line == null) {
                return null;
            }
            switch (line.strip()) {
                case "1" -> {
                    return Boolean.TRUE;
                }
                case "2" -> {
                    return Boolean.FALSE;
                }
                default -> view.println("Please choose 1 or 2.");
            }
        }
    }

    private String askName(String question) {
        while (true) {
            String line = prompt(question);
            if (line == null) {
                return null;
            }
            String name = line.strip();
            if (!name.isEmpty() && name.length() <= MAX_NAME_LENGTH) {
                return name;
            }
            view.println("The name must be 1-" + MAX_NAME_LENGTH + " characters long.");
        }
    }

    private void playGame(GameSession session) {
        int passes = 0;
        while (!session.isFinished()) {
            view.println(view.renderBoard(session.board()));
            Player current = session.currentPlayer();
            if (session.legalMoves().isEmpty()) {
                if (++passes >= 2) {
                    view.println("Nobody can move - the game is a draw.");
                    return;
                }
                view.println(current.name() + " cannot move and passes.");
                session.pass();
                continue;
            }
            passes = 0;
            if (current.human()) {
                if (!playTurn(session)) {
                    view.println("Game abandoned.");
                    return;
                }
            } else {
                computerTurn(session);
            }
        }
        announceWinner(session);
    }

    private boolean playTurn(GameSession session) {
        Player player = session.currentPlayer();
        while (true) {
            String line = prompt(player.name() + " (" + player.heroId() + ") > ");
            if (line == null) {
                return false;
            }
            Command command;
            try {
                command = CommandParser.parse(line);
            } catch (IllegalArgumentException e) {
                view.println(e.getMessage());
                continue;
            }
            if (command instanceof Command.MoveCommand moveCommand) {
                if (session.isLegal(moveCommand.move())) {
                    session.play(moveCommand.move());
                    return true;
                }
                view.println("Illegal move: vehicles slide along their axis over free cells only.");
            } else if (command instanceof Command.SaveCommand) {
                saveGame(session);
            } else if (command instanceof Command.HelpCommand) {
                view.println(view.helpText());
            } else {
                return false;
            }
        }
    }

    private void computerTurn(GameSession session) {
        Player computer = session.currentPlayer();
        Optional<Move> move = computerStrategy.chooseMove(session.board(), computer.heroId());
        if (move.isEmpty()) {
            session.pass();
            return;
        }
        view.println(computer.name() + " moves: " + view.describe(move.get()));
        session.play(move.get());
    }

    private void saveGame(GameSession session) {
        try {
            store.save(session);
            view.println("Game saved.");
        } catch (IOException e) {
            LOG.warn("Cannot save the game", e);
            view.println("Could not save the game: " + e.getMessage());
        }
    }

    private void announceWinner(GameSession session) {
        Player winner = session.winner().orElseThrow();
        view.println(view.renderBoard(session.board()));
        view.println("*** " + winner.name() + " wins! ***");
        try {
            scores.recordWin(winner.name());
        } catch (PersistenceException e) {
            LOG.error("Cannot record the win", e);
            view.println("(The result could not be saved to the high score table.)");
        }
        showHighScores();
    }

    private void showHighScores() {
        try {
            view.println(view.renderHighScores(scores.topScores(TOP_SCORES)));
        } catch (PersistenceException e) {
            LOG.error("Cannot read the high scores", e);
            view.println("The high score table is not available.");
        }
    }

    private String prompt(String text) {
        view.print(text);
        try {
            return in.readLine();
        } catch (IOException e) {
            LOG.error("Cannot read the input", e);
            return null;
        }
    }
}
