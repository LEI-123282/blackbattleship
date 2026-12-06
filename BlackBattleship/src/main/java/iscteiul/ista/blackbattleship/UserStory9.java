package iscteiul.ista.blackbattleship;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object Class referente à User Story 9.
 * Encapsula os localizadores e interações para criação de uma sala privada
 * e obtenção do respetivo link de convite no Papergames.io.
 */
public class UserStory9 {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By cookieConsentBtn = By.xpath("//button[contains(., 'Consent') or contains(., 'Accept') or contains(., 'Aceitar')]");
    private final By playWithFriendBtn = By.xpath("//button[contains(., 'Play with a friend') or contains(., 'Jogar com um amigo')]");
    private final By nicknameInput = By.cssSelector("input[placeholder='Nickname']");
    private final By continueBtn = By.xpath("//button[contains(normalize-space(), 'Continue')]");
    private final By inviteLinkInput = By.cssSelector("input[readonly], input[value*='papergames.io']");

    /**
     * Construtor da classe Page Object iscteiul.ista.blackbattleship.UserStory9.
     *
     * @param driver Instância do WebDriver utilizada na sessão de teste.
     */
    public UserStory9(WebDriver driver) {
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
     * Inicia a criação de uma partida privada contra um amigo e preenche o nickname se solicitado.
     *
     * @param nickname Nome de exibição do jogador.
     * @throws InterruptedException Caso a pausa de sincronização seja interrompida.
     */
    public void criarSalaPrivada(String nickname) throws InterruptedException {
        aceitarCookiesSeNecessario();
        wait.until(ExpectedConditions.elementToBeClickable(playWithFriendBtn)).click();
        Thread.sleep(600);

        try {
            WebElement input = new WebDriverWait(driver, Duration.ofSeconds(3))
                    .until(ExpectedConditions.visibilityOfElementLocated(nicknameInput));
            input.sendKeys(nickname);
            Thread.sleep(500);
            wait.until(ExpectedConditions.elementToBeClickable(continueBtn)).click();
            Thread.sleep(800);
        } catch (Exception ignored) {
        }
    }

    /**
     * Obtém o link de convite gerado para partilhar a sala de jogo.
     *
     * @return URL do convite para a partida privada.
     */
    public String obterLinkConvite() {
        WebElement linkField = wait.until(ExpectedConditions.visibilityOfElementLocated(inviteLinkInput));
        return linkField.getAttribute("value");
    }
}