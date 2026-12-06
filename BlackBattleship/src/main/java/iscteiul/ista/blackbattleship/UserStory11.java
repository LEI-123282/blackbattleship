package iscteiul.ista.blackbattleship;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object Class referente à User Story 11.
 * Encapsula os localizadores e interações para consulta das regras e instruções
 * do jogo Batalha Naval na página principal.
 */
public class UserStory11 {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By cookieConsentBtn = By.xpath("//button[contains(., 'Consent') or contains(., 'Accept') or contains(., 'Aceitar')]");
    private final By secaoRegras = By.xpath("//*[contains(text(), 'How to play') or contains(text(), 'Rules') or contains(text(), 'Battleship')]");

    /**
     * Construtor da classe Page Object iscteiul.ista.blackbattleship.UserStory11.
     *
     * @param driver Instância do WebDriver utilizada na sessão de teste.
     */
    public UserStory11(WebDriver driver) {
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
     * Desloca a página até à secção informativa com as regras do jogo.
     *
     * @throws InterruptedException Caso a pausa de visualização seja interrompida.
     */
    public void navegarParaInstrucoesDoJogo() throws InterruptedException {
        aceitarCookiesSeNecessario();
        WebElement elementoRegras = wait.until(ExpectedConditions.presenceOfElementLocated(secaoRegras));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({behavior: 'smooth', block: 'center'});", elementoRegras);
        Thread.sleep(1000);
    }

    /**
     * Verifica se o conteúdo textual das regras do jogo está visível na página.
     *
     * @return {@code true} se a secção de regras estiver visível e não vazia.
     */
    public boolean regrasEstaoVisiveis() {
        WebElement elementoRegras = wait.until(ExpectedConditions.visibilityOfElementLocated(secaoRegras));
        return elementoRegras.isDisplayed() && !elementoRegras.getText().trim().isEmpty();
    }
}