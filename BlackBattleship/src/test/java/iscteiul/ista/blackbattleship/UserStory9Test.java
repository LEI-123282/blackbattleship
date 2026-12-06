package iscteiul.ista.blackbattleship;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Classe de testes de aceitação (JUnit 5 + Selenium) para a User Story 9.
 * Valida a criação de uma sala privada e a geração do respetivo link de convite.
 */
public class UserStory9Test {

    private WebDriver driver;
    private UserStory9 userStory9;

    /**
     * Inicializa o browser Chrome e abre a página inicial do jogo antes de cada teste.
     */
    @BeforeEach
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        driver.get("https://papergames.io/en/battleship");
        userStory9 = new UserStory9(driver);
    }

    /**
     * Encerra a instância do navegador após cada teste.
     */
    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    /**
     * Testa a geração de um link de convite válido ao criar uma partida com amigo.
     *
     * @throws InterruptedException Caso a execução seja interrompida.
     */
    @Test
    public void testGeracaoLinkConvitePartidaPrivada() throws InterruptedException {
        userStory9.criarSalaPrivada("JogadoraUS9");
        String link = userStory9.obterLinkConvite();

        assertNotNull(link, "O link de convite não deverá ser nulo.");
        assertTrue(link.contains("papergames.io"), "O link gerado deve pertencer ao domínio papergames.io.");
    }
}