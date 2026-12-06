package iscteiul.ista.blackbattleship;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Classe de testes de aceitação (JUnit 5 + Selenium) para a User Story 14.
 * Valida o acesso à tabela de classificação (Leaderboard) e a listagem de jogadores.
 */
public class UserStory14Test {

    private WebDriver driver;
    private UserStory14 userStory14;

    /**
     * Inicializa o browser Chrome e acede ao Papergames.io antes de cada teste.
     */
    @BeforeEach
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        driver.get("https://papergames.io/en/battleship");
        userStory14 = new UserStory14(driver);
    }

    /**
     * Encerra a sessão do WebDriver após a execução do teste.
     */
    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    /**
     * Testa a abertura da página de Leaderboard e confirma a existência de registos no ranking.
     *
     * @throws InterruptedException Caso a execução seja interrompida.
     */
    @Test
    public void testVisualizacaoLeaderboard() throws InterruptedException {
        userStory14.abrirLeaderboard();
        int totalJogadores = userStory14.obterTotalJogadoresNoRanking();

        assertTrue(totalJogadores > 0, "A tabela de classificação deve apresentar pelo menos um jogador.");
    }
}