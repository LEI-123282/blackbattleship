package iscteiul.ista.blackbattleship;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Page Test Class da <b>US-08 — Jogar contra o computador (Play vs robot)</b>.
 * <p>
 * Testes de aceitação (caixa-preta) baseados no cenário {@code UserStoryTest8}
 * do ficheiro {@code TestSuite_98455.side}. Cada teste verifica um critério de
 * aceitação da user story e usa apenas os métodos da Page Object Class
 * {@link UserStory8}, sem conhecer os localizadores da página.
 * </p>
 * <p>
 * Cada teste abre um Chrome novo, com um perfil vazio. Assim todos começam com
 * as definições de origem do site (40 segundos, 3 minutos, Random) e são
 * independentes entre si, mesmo que um teste anterior tenha falhado a meio.
 * </p>
 * <p>
 * A ordem de execução está fixada com {@link Order} para seguir a sequência do
 * cenário gravado no Selenium IDE; os testes não dependem dessa ordem.
 * </p>
 *
 * @author Carmen González (98455)
 */
@DisplayName("US-08 — Jogar contra o computador (Play vs robot)")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UserStory8Test {

    /** Nickname usado se o site o pedir ao iniciar a partida. */
    private static final String NICKNAME = "Tester98455";

    private WebDriver driver;
    private UserStory8 page;

    /** Abre o Chrome na página da Batalha Naval antes de cada teste. */
    @BeforeEach
    void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        page = new UserStory8(driver);
        page.open();
    }

    /** Fecha o browser no fim de cada teste, terminando também qualquer partida aberta. */
    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    /** Critério: disponibilidade 24/7 — o modo "Play vs robot" está disponível. */
    @Test
    @Order(1)
    @DisplayName("O modo Play vs robot está disponível")
    void playVsRobotIsAvailable() {
        assertTrue(page.isPlayVsRobotAvailable(),
                "O botão 'Play vs robot' devia existir na página");
    }

    /** Critério: configuração da partida — as três opções aparecem no resumo. */
    @Test
    @Order(2)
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
    @DisplayName("O adversário é identificado como robô")
    void opponentIsIdentifiedAsRobot() {
        page.startGameVsRobot(NICKNAME);
        page.waitForOpponent();

        assertTrue(page.isOpponentAvatarPresent(),
                "O avatar do adversário robô devia estar visível");
    }

    /**
     * Comportamento esperado: a opção "I start first" é guardada.
     * Desativado porque o site não guarda esta escolha (ver README, US-08).
     */
    @Test
    @Order(7)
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