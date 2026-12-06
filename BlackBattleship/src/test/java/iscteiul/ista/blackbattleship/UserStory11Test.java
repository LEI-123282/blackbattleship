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
 * Classe de testes de aceitação (JUnit 5 + Selenium) para a User Story 11.
 * Valida a disponibilidade e visibilidade das regras e instruções do jogo.
 */
public class UserStory11Test {

    private WebDriver driver;
    private UserStory11 userStory11;

    /**
     * Inicializa o browser Chrome e abre a página do jogo antes de cada teste.
     */
    @BeforeEach
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        driver.get("https://papergames.io/en/battleship");
        userStory11 = new UserStory11(driver);
    }

    /**
     * Encerra a sessão do WebDriver após cada teste.
     */
    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    /**
     * Testa a navegação até à secção de instruções e confirma a apresentação das regras.
     *
     * @throws InterruptedException Caso a execução seja interrompida.
     */
    @Test
    public void testConsultaRegrasDoJogo() throws InterruptedException {
        userStory11.navegarParaInstrucoesDoJogo();
        Assertions.assertTrue(userStory11.regrasEstaoVisiveis(), "As instruções do jogo devem estar visíveis na página.");
    }
}