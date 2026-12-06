package iscteiul.ista.blackbattleship;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Classe de testes de aceitação (JUnit 5 + Selenium) para a User Story 16.
 * Valida o acesso à área de torneios e campeonatos do Papergames.io.
 */
public class UserStory16Test {

    private WebDriver driver;
    private UserStory16 userStory16;

    /**
     * Inicializa o browser Chrome e abre o site antes de cada teste.
     */
    @BeforeEach
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        driver.get("https://papergames.io/en/battleship");
        userStory16 = new UserStory16(driver);
    }

    /**
     * Encerra a sessão do WebDriver após o teste.
     */
    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    /**
     * Testa a navegação para a secção de torneios e confirma a sua apresentação.
     *
     * @throws InterruptedException Caso a execução seja interrompida.
     */
    @Test
    public void testAcessoSecaoTorneios() throws InterruptedException {
        userStory16.acederSecaoTorneios();
        Assertions.assertTrue(userStory16.paginaTorneiosVisivel(), "A página de torneios deve estar visível.");
    }
}