package iscteiul.ista.blackbattleship.experienciajogador;

import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import iscteiul.ista.blackbattleship.experienciajogador.pages.UserStory8SelenidePage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import static com.codeborne.selenide.Selenide.open;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Classe de testes (Page Test Class) da <b>US-08 — Jogar contra o computador (Play vs robot)</b>,
 * implementada com Selenide e JUnit 5.
 * <p>
 * Testes de aceitação (caixa-preta) baseados no cenário {@code UserStoryTest8} do ficheiro
 * {@code TestSuite_98455.side}. Cada teste verifica um critério de aceitação da user story e
 * usa apenas os métodos da página-objeto {@link UserStory8SelenidePage}, criada com o padrão
 * Page Factory através de {@code Selenide.open(url, UserStory8SelenidePage.class)}.
 * </p>
 * <p>
 * Cada teste começa num Chrome novo, com as definições de origem do site (40 segundos,
 * 3 minutos, Random). Os dois últimos testes estão desativados porque o site não guarda a
 * opção "Who plays first?" (defeito documentado no README). A configuração do Selenide e do
 * Allure e o fecho do browser estão na classe base {@link BaseSelenideTest}.
 * </p>
 *
 * @author Carmen González (98455)
 */
@Feature("US-08 — Jogar contra o computador (Play vs robot)")
@DisplayName("US-08 — Jogar contra o computador (Play vs robot) (Selenide)")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UserStory8SelenideTest extends BaseSelenideTest {

    private UserStory8SelenidePage page;

    /** Abre a página da Batalha Naval (Page Factory) antes de cada teste. */
    @BeforeEach
    void setUp() {
        page = open(UserStory8SelenidePage.URL, UserStory8SelenidePage.class);
        page.waitUntilReady();
    }

    /** Critério: disponibilidade 24/7 — o modo "Play vs robot" está disponível. */
    @Test
    @Order(1)
    @Story("Disponibilidade do modo Play vs robot")
    @Severity(SeverityLevel.BLOCKER)
    @Description("O botão 'Play vs robot' está disponível na página da Batalha Naval.")
    @DisplayName("O modo Play vs robot está disponível")
    void playVsRobotIsAvailable() {
        assertTrue(page.isPlayVsRobotAvailable(), "O botão 'Play vs robot' devia existir na página");
    }

    /** Critério: configuração da partida — as três opções aparecem no resumo. */
    @Test
    @Order(2)
    @Story("Configuração da partida")
    @Severity(SeverityLevel.CRITICAL)
    @Description("As definições mostram os valores de origem: 40 segundos, 3 minutos e Random.")
    @DisplayName("As definições mostram tempo por turno, minutos por jogador e quem joga primeiro")
    void settingsShowAllOptions() {
        page.openRobotSettings();

        assertEquals("Time per turn: 40 seconds", page.getTimePerTurnSummary());
        assertEquals("Minutes per player: 3 minutes", page.getMinutesPerPlayerSummary());
        assertEquals("Who plays first? Random", page.getWhoPlaysFirstSummary());

        page.closeSettings();
    }

    /** Critério: configuração da partida — "Set unlimited time" torna o tempo ilimitado. */
    @Test
    @Order(3)
    @Story("Configuração da partida")
    @Severity(SeverityLevel.NORMAL)
    @Description("Depois de 'Set unlimited time' e 'Save settings', o tempo fica ilimitado.")
    @DisplayName("Set unlimited time torna o tempo ilimitado")
    void setUnlimitedTime() {
        page.openRobotSettings();
        page.setUnlimitedTime();
        page.saveSettings();

        page.openRobotSettings();
        assertEquals("Time per turn: Unlimited", page.getTimePerTurnSummary());
        assertEquals("Minutes per player: Unlimited", page.getMinutesPerPlayerSummary());
    }

    /** Critério: configuração da partida — as listas das opções personalizadas são guardadas. */
    @Test
    @Order(4)
    @Story("Configuração da partida")
    @Severity(SeverityLevel.NORMAL)
    @Description("Os valores escolhidos nas listas de 'Custom options' são guardados.")
    @DisplayName("Custom options guarda o tempo por turno e os minutos por jogador")
    void customOptionsAreSaved() {
        page.openRobotSettings();
        page.openCustomOptions();
        page.chooseTimePerTurn("15 seconds");
        page.chooseMinutesPerPlayer("5 minutes");
        page.chooseWhoPlaysFirst("Random");
        page.saveSettings();

        page.openRobotSettings();
        assertEquals("Time per turn: 15 seconds", page.getTimePerTurnSummary());
        assertEquals("Minutes per player: 5 minutes", page.getMinutesPerPlayerSummary());
        assertEquals("Who plays first? Random", page.getWhoPlaysFirstSummary());
    }

    /** Critério: configuração da partida — o controlo de tempo personalizado aceita valores livres. */
    @Test
    @Order(5)
    @Story("Configuração da partida")
    @Severity(SeverityLevel.NORMAL)
    @Description("Os valores escritos à mão em 'Custom time control' são guardados.")
    @DisplayName("Custom time control guarda valores escritos à mão")
    void customTimeControlIsSaved() {
        page.openRobotSettings();
        page.openCustomOptions();
        page.openCustomTimeControl();
        page.typeCustomSeconds("25");
        page.typeCustomMinutes("4");
        page.saveSettings();

        page.openRobotSettings();
        assertEquals("Time per turn: 25 seconds", page.getTimePerTurnSummary());
        assertEquals("Minutes per player: 4 minutes", page.getMinutesPerPlayerSummary());
    }

    /** Critério: identificação clara do adversário como robô. */
    @Test
    @Order(6)
    @Story("Identificação do adversário")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Ao iniciar uma partida contra o robô, o adversário aparece com o avatar de robô.")
    @DisplayName("O adversário é identificado como robô")
    void opponentIsIdentifiedAsRobot() {
        page.startGameVsRobot(NICKNAME);
        page.waitForOpponent();

        assertTrue(page.isOpponentAvatarPresent(), "O avatar do adversário robô devia estar visível");
    }

    /**
     * Comportamento esperado: a opção "I start first" é guardada.
     * Desativado porque o site não guarda esta escolha (ver README, US-08).
     */
    @Test
    @Order(7)
    @Story("Configuração da partida")
    @Disabled("Defeito no papergames.io: a opção 'I start first' não é guardada e o resumo mostra 'Random'")
    @DisplayName("A opção 'I start first' é guardada")
    void iStartFirstIsSaved() {
        page.openRobotSettings();
        page.openCustomOptions();
        page.chooseWhoPlaysFirst("I start first");
        page.saveSettings();

        page.openRobotSettings();
        assertEquals("Who plays first? I start first", page.getWhoPlaysFirstSummary());
    }

    /**
     * Comportamento esperado: a opção "Opponent starts first" é guardada.
     * Desativado porque o site não guarda esta escolha (ver README, US-08).
     */
    @Test
    @Order(8)
    @Story("Configuração da partida")
    @Disabled("Defeito no papergames.io: a opção 'Opponent starts first' não é guardada e o resumo mostra 'Random'")
    @DisplayName("A opção 'Opponent starts first' é guardada")
    void opponentStartsFirstIsSaved() {
        page.openRobotSettings();
        page.openCustomOptions();
        page.chooseWhoPlaysFirst("Opponent starts first");
        page.saveSettings();

        page.openRobotSettings();
        assertEquals("Who plays first? Opponent starts first", page.getWhoPlaysFirstSummary());
    }
}
