package iscteiul.ista.blackbattleship.experienciajogador;

import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import iscteiul.ista.blackbattleship.experienciajogador.pages.UserStory5SelenidePage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import static com.codeborne.selenide.Selenide.open;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Classe de testes (Page Test Class) da <b>US-05 — Condição de vitória, abandono e reinício
 * de partida</b>, implementada com Selenide e JUnit 5.
 * <p>
 * Testes de aceitação (caixa-preta) baseados no cenário {@code UserStoryTest5} do ficheiro
 * {@code TestSuite_98455.side}. Cada teste verifica um critério de aceitação da user story e
 * usa apenas os métodos da página-objeto {@link UserStory5SelenidePage}, criada com o padrão
 * Page Factory através de {@code Selenide.open(url, UserStory5SelenidePage.class)}.
 * </p>
 * <p>
 * Os testes 2 e 3 esperam que uma partida curta termine por esgotamento do tempo, por isso
 * demoram cerca de 2 a 3 minutos cada. A configuração do Selenide e do Allure e o fecho do
 * browser estão na classe base {@link BaseSelenideTest}.
 * </p>
 *
 * @author Carmen González (98455)
 */
@Feature("US-05 — Condição de vitória, abandono e reinício de partida")
@DisplayName("US-05 — Condição de vitória, abandono e reinício de partida (Selenide)")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UserStory5SelenideTest extends BaseSelenideTest {

    private UserStory5SelenidePage page;

    /** Abre a página da Batalha Naval (Page Factory) antes de cada teste. */
    @BeforeEach
    void setUp() {
        page = open(UserStory5SelenidePage.URL, UserStory5SelenidePage.class);
        page.waitUntilReady();
    }

    /** Critério: opção de abortar a partida. */
    @Test
    @Order(1)
    @Story("Abandono da partida")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Uma partida contra o robô pode ser abortada no início e o jogador volta à página inicial.")
    @DisplayName("É possível abortar uma partida no início")
    void abortGame() {
        assertTrue(page.startGameVsRobot(NICKNAME), "A partida contra o robô devia ter começado");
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
    @Story("Resultado no fim da partida")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Numa partida curta em que o jogador não joga, a partida termina por esgotamento do tempo"
            + " e são apresentadas as opções 'Play again!' e 'Leave room'.")
    @DisplayName("O resultado é apresentado quando o tempo se esgota")
    void resultIsShownOnTimeUp() {
        assertTrue(page.startGameVsRobot(NICKNAME), "A partida contra o robô devia ter começado");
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
    @Story("Desforra")
    @Severity(SeverityLevel.NORMAL)
    @Description("Depois de uma partida terminar, o botão 'Play again!' inicia uma nova partida.")
    @DisplayName("A desforra inicia uma nova partida")
    void rematchStartsNewGame() {
        assertTrue(page.startGameVsRobot(NICKNAME), "A partida contra o robô devia ter começado");
        page.leaveGame(); // a primeira partida só serve para criar o convidado
        assertTrue(page.setShortGame(), "As definições deviam ficar em 10 segundos e 1 minuto");
        assertTrue(page.startGameVsRobot(NICKNAME), "A partida curta devia ter começado");
        assertTrue(page.waitForGameEnd(), "A primeira partida devia terminar por tempo");

        page.playAgain();

        assertTrue(page.isAbortGameAvailable(), "A desforra devia ter iniciado uma nova partida");
    }
}
