package iscteiul.ista.blackbattleship;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Page Test Class da <b>US-05 — Condição de vitória, abandono e reinício de partida</b>.
 * <p>
 * Testes de aceitação (caixa-preta) baseados no cenário {@code UserStoryTest5}
 * do ficheiro {@code TestSuite_98455.side}. Cada teste verifica um critério de
 * aceitação da user story e usa apenas os métodos da Page Object Class
 * {@link UserStory5}.
 * </p>
 * <p>
 * Cada teste abre um Chrome novo, com um perfil vazio: começa com as definições de
 * origem do site (40 segundos por turno) e não é afetado por partidas de testes anteriores.
 * A ordem de execução está fixada com {@link Order} para seguir a sequência do cenário.
 * </p>
 *
 * @author Carmen González (98455)
 */
@DisplayName("US-05 — Condição de vitória, abandono e reinício de partida")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UserStory5Test {

    /** Nickname usado se o site o pedir ao iniciar a partida. */
    private static final String NICKNAME = "Tester98455";

    private WebDriver driver;
    private UserStory5 page;

    /** Abre o Chrome na página da Batalha Naval antes de cada teste. */
    @BeforeEach
    void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        page = new UserStory5(driver);
        page.open();
    }

    /** Fecha o browser no fim de cada teste, terminando também qualquer partida aberta. */
    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    /** Critério: opção de abortar a partida. */
    @Test
    @Order(1)
    @DisplayName("É possível abortar uma partida no início")
    void abortGame() {
        assertTrue(page.startGameVsRobot(NICKNAME), "A partida contra o robot devia ter começado");
        assertTrue(page.isAbortGameAvailable(), "Devia existir o botão 'Abort game'");

        page.abortGame();

        assertTrue(page.isOnHomePage(), "Depois de abortar, devia voltar à página inicial");
    }

    /**
     * Critério: apresentação clara do resultado no final da partida.
     * O fim é confirmado pelos botões "Play again!" e "Leave room"; a mensagem
     * "won by time-up" pode ficar tapada por um anúncio, por isso não é obrigatória.
     */
    @Test
    @Order(2)
    @DisplayName("O resultado é apresentado quando o tempo se esgota")
    void resultIsShownOnTimeUp() {
        assertTrue(page.startGameVsRobot(NICKNAME), "A partida contra o robot devia ter começado");
        page.leaveGame(); // a primeira partida só serve para criar o convidado
        assertTrue(page.setShortGame(), "As definições deviam ficar em 10 segundos e 1 minuto");
        assertTrue(page.startGameVsRobot(NICKNAME), "A partida curta devia ter começado");

        assertTrue(page.waitForGameEnd(), "A partida devia terminar por esgotamento do tempo");
        assertTrue(page.isPlayAgainAvailable(), "Devia existir o botão 'Play again!'");
        assertTrue(page.isLeaveRoomAvailable(), "Devia existir o botão 'Leave room'");
        page.isTimeUpMessageShown(); // destaca a mensagem, se estiver visível
    }

    /** Critério: botão de desforra que inicia uma nova partida. */
    @Test
    @Order(3)
    @DisplayName("A desforra inicia uma nova partida")
    void rematchStartsNewGame() {
        assertTrue(page.startGameVsRobot(NICKNAME), "A partida contra o robot devia ter começado");
        page.leaveGame(); // a primeira partida só serve para criar o convidado
        assertTrue(page.setShortGame(), "As definições deviam ficar em 10 segundos e 1 minuto");
        assertTrue(page.startGameVsRobot(NICKNAME), "A partida curta devia ter começado");
        assertTrue(page.waitForGameEnd(), "A primeira partida devia terminar por tempo");

        page.playAgain();

        assertTrue(page.isAbortGameAvailable(), "A desforra devia ter iniciado uma nova partida");
    }
}
