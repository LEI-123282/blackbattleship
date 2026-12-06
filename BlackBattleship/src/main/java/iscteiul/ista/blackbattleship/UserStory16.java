package iscteiul.ista.blackbattleship;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object Class referente à User Story 16.
 * Encapsula os localizadores e interações para aceder à secção de torneios
 * (Tournaments) do jogo Batalha Naval.
 */
public class UserStory16 {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By cookieConsentBtn = By.xpath("//button[contains(., 'Consent') or contains(., 'Accept') or contains(., 'Aceitar')]");
    private final By tournamentsLink = By.xpath("//a[contains(@href, 'tournaments') or contains(., 'Tournaments') or contains(., 'Torneios')]");
    private final By tituloTorneios = By.xpath("//h1[contains(., 'Tournament') or contains(., 'Torneio')] | //*[contains(text(), 'Tournaments')]");

    /**
     * Construtor da classe Page Object iscteiul.ista.blackbattleship.UserStory16.
     *
     * @param driver Instância do WebDriver utilizada na sessão de teste.
     */
    public UserStory16(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    /**
     * Aceita o banner de consentimento de cookies caso esteja visível.
     */
    public void aceitarCookiesSeNecessario() {
        try {
            WebElement btn = new WebDriverWait(driver, Duration.ofSeconds(3))
                    .until(ExpectedConditions.elementToBeClickable(cookieConsentBtn));
            btn.click();
        } catch (Exception ignored) {
        }
    }

    /**
     * Navega para a página de torneios de Batalha Naval.
     *
     * @throws InterruptedException Caso a pausa de navegação seja interrompida.
     */
    public void acederSecaoTorneios() throws InterruptedException {
        aceitarCookiesSeNecessario();
        try {
            wait.until(ExpectedConditions.elementToBeClickable(tournamentsLink)).click();
        } catch (Exception e) {
            driver.get("https://papergames.io/en/battleship/tournaments");
        }
        Thread.sleep(1000);
    }

    /**
     * Verifica se a página de torneios foi carregada corretamente.
     *
     * @return {@code true} se o cabeçalho ou lista de torneios estiver visível.
     */
    public boolean paginaTorneiosVisivel() {
        WebElement titulo = wait.until(ExpectedConditions.visibilityOfElementLocated(tituloTorneios));
        return titulo.isDisplayed();
    }
}