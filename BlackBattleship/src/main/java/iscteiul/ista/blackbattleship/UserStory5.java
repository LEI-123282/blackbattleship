package iscteiul.ista.blackbattleship;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object Class da <b>US-05 — Condição de vitória, abandono e reinício de partida</b>.
 * <p>
 * Implementa as operações do cenário {@code UserStoryTest5} do ficheiro
 * {@code TestSuite_98455.side}. Todos os localizadores e interações com a página da
 * Batalha Naval do papergames.io ficam nesta classe, para que a classe de testes
 * {@link UserStory5Test} não dependa da estrutura HTML.
 * </p>
 * <p>
 * Decisões de desenho resultantes da gravação no Selenium IDE:
 * </p>
 * <ul>
 *   <li>Antes de iniciar uma partida espera-se alguns segundos, porque o site ignora o
 *       clique em "Play vs robot" enquanto não termina a ligação ao servidor; se a partida
 *       não começar, a página é recarregada e faz-se uma segunda tentativa.</li>
 *   <li>Depois de guardar as definições a página é recarregada, porque as janelas
 *       fechadas podem permanecer no HTML.</li>
 *   <li>Na desforra usa-se o último botão "Abort game" da página (o da partida nova).</li>
 *   <li>Cada elemento é destacado a vermelho antes de ser usado, para a execução ser
 *       fácil de acompanhar (por exemplo, no vídeo).</li>
 * </ul>
 *
 * @author Carmen González (98455)
 */
public class UserStory5 {

    /** Endereço da página da Batalha Naval. */
    public static final String URL = "https://papergames.io/en/battleship";

    private static final Duration TIMEOUT = Duration.ofSeconds(30);
    private static final long HUMAN_PAUSE_MS = 800;
    private static final long SITE_READY_PAUSE_MS = 5000;

    // ---------------------------------------------------------------- localizadores

    /** Botão "Play vs robot" na página inicial. */
    private static final By PLAY_VS_ROBOT_BUTTON =
            By.cssSelector(".w-100:nth-child(2) > .btn .flex-grow-1");

    /** Roda dentada (definições) à direita do botão "Play vs robot". */
    private static final By ROBOT_SETTINGS_BUTTON =
            By.cssSelector(".w-100:nth-child(2) > .btn .mat-mdc-button-touch-target");

    /** Linha "Time per turn: …" do resumo das definições. */
    private static final By TIME_PER_TURN_SUMMARY =
            By.xpath("//div[contains(text(), 'Time per turn:')]");

    /** Botão "Custom options". */
    private static final By CUSTOM_OPTIONS_BUTTON =
            By.xpath("//button[contains(., 'Custom options')]");

    /** Lista "Time per turn" (2.ª lista da janela; a 1.ª é a escolha do jogo). */
    private static final By TIME_PER_TURN_LIST =
            By.xpath("(//app-game-settings-dialog//*[starts-with(@id, 'mat-select-value')])[2]");

    /** Botão "Save settings". */
    private static final By SAVE_SETTINGS_BUTTON =
            By.xpath("//button[contains(., 'Save settings')]");

    /** Botão "Abort game" (só existe no início da partida). */
    private static final By ABORT_GAME_BUTTON =
            By.xpath("//button[contains(., 'Abort game')]");

    /** Botão vermelho que confirma o abandono da partida. */
    private static final By CONFIRM_BUTTON =
            By.xpath("//button[contains(@class, 'btn-danger')]");

    /** Mensagem de vitória do adversário por esgotamento do tempo. */
    private static final By WON_BY_TIME_UP =
            By.xpath("//*[contains(text(), 'won by time-up')]");

    /** Botão "Play again!" (desforra). */
    private static final By PLAY_AGAIN_BUTTON =
            By.xpath("//button[contains(., 'Play again')]");

    /** Botão "Leave room". */
    private static final By LEAVE_ROOM_BUTTON =
            By.xpath("//button[contains(., 'Leave room')]");

    /** Caixa de texto do nickname (janela "Who are you?"). */
    private static final By NICKNAME_INPUT =
            By.xpath("//input[@placeholder='Nickname']");

    /** Mensagem que confirma que o nickname foi aceite. */
    private static final By NICKNAME_ACCEPTED =
            By.xpath("//*[contains(text(), 'Nice choice')]");

    /** Botão "Continue" da janela do nickname. */
    private static final By NICKNAME_CONTINUE_BUTTON =
            By.xpath("//mat-dialog-container//button[contains(., 'Continue')]");

    // -------------------------------------------------------------------- estado

    private final WebDriver driver;
    private final WebDriverWait wait;

    /**
     * Cria o Page Object associado a um WebDriver.
     *
     * @param driver instância do WebDriver usada no teste
     */
    public UserStory5(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, TIMEOUT);
    }

    // ------------------------------------------------------------- navegação

    /** Abre a página da Batalha Naval e espera pelo botão "Play vs robot". */
    public void open() {
        driver.get(URL);
        wait.until(ExpectedConditions.visibilityOfElementLocated(PLAY_VS_ROBOT_BUTTON));
        pause();
    }

    /**
     * Verifica se a página inicial está visível.
     *
     * @return {@code true} se o botão "Play vs robot" estiver visível
     */
    public boolean isOnHomePage() {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(PLAY_VS_ROBOT_BUTTON));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    // ---------------------------------------------------------- definições

    /**
     * Define o tempo por turno através das opções personalizadas e recarrega a página.
     *
     * @param option texto da opção, por exemplo {@code "10 seconds"}
     */
    public void setTimePerTurn(String option) {
        click(ROBOT_SETTINGS_BUTTON);
        visible(TIME_PER_TURN_SUMMARY);
        click(CUSTOM_OPTIONS_BUTTON);
        click(TIME_PER_TURN_LIST);
        click(By.xpath("//mat-option[contains(., '" + option + "')]"));
        click(SAVE_SETTINGS_BUTTON);
        pause();
        open();
    }

    // ----------------------------------------------------------------- partida

    /**
     * Inicia uma partida contra o robot, preenchendo o nickname se for pedido.
     * Se a partida não começar (botão a girar), recarrega a página e tenta outra vez.
     *
     * @param nickname nickname a usar caso seja pedido
     * @return {@code true} se a partida começou
     */
    public boolean startGameVsRobot(String nickname) {
        for (int attempt = 1; attempt <= 2; attempt++) {
            sleep(SITE_READY_PAUSE_MS);
            click(PLAY_VS_ROBOT_BUTTON);
            enterNicknameIfAsked(nickname);
            if (isAbortGameAvailable()) {
                return true;
            }
            open();
        }
        return false;
    }

    /**
     * Verifica se o botão "Abort game" (o mais recente) está visível, esperando até 15 segundos.
     *
     * @return {@code true} se for possível abortar a partida
     */
    public boolean isAbortGameAvailable() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(15)).until(d -> lastVisible(ABORT_GAME_BUTTON) != null);
            highlight(lastVisible(ABORT_GAME_BUTTON));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** Aborta a partida atual e confirma no botão vermelho. */
    public void abortGame() {
        click(ABORT_GAME_BUTTON);
        click(CONFIRM_BUTTON);
    }

    /**
     * Espera, sem jogar, que o tempo do turno se esgote.
     *
     * @return {@code true} se aparecer a mensagem "won by time-up"
     */
    public boolean waitForTimeUpResult() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(90))
                    .until(ExpectedConditions.visibilityOfElementLocated(WON_BY_TIME_UP));
            highlight(lastVisible(WON_BY_TIME_UP));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    /**
     * Verifica se o botão "Play again!" está visível.
     *
     * @return {@code true} se a desforra estiver disponível
     */
    public boolean isPlayAgainAvailable() {
        return isVisible(PLAY_AGAIN_BUTTON);
    }

    /**
     * Verifica se o botão "Leave room" está visível.
     *
     * @return {@code true} se for possível sair da sala
     */
    public boolean isLeaveRoomAvailable() {
        return isVisible(LEAVE_ROOM_BUTTON);
    }

    /** Pede a desforra (botão "Play again!"). */
    public void playAgain() {
        click(PLAY_AGAIN_BUTTON);
    }

    // ------------------------------------------------------------ auxiliares

    /**
     * Preenche o nickname se a janela "Who are you?" aparecer em 5 segundos.
     *
     * @param nickname nickname a escrever
     */
    private void enterNicknameIfAsked(String nickname) {
        WebElement input;
        try {
            input = new WebDriverWait(driver, Duration.ofSeconds(5)).until(d -> lastVisible(NICKNAME_INPUT));
        } catch (TimeoutException e) {
            return; // o nickname não foi pedido
        }
        pause();
        highlight(input);
        try {
            wait.until(ExpectedConditions.elementToBeClickable(input)).click();
            input.sendKeys(nickname);
        } catch (RuntimeException e) {
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].focus(); arguments[0].value = arguments[1];"
                            + "arguments[0].dispatchEvent(new Event('input', {bubbles: true}));"
                            + "arguments[0].dispatchEvent(new Event('change', {bubbles: true}));",
                    input, nickname);
        }
        visible(NICKNAME_ACCEPTED);
        click(NICKNAME_CONTINUE_BUTTON);
        sleep(3000); // a página muda para a sala da partida
    }

    /**
     * Espera até 30 segundos que um elemento fique visível.
     *
     * @param locator localizador do elemento
     * @return {@code true} se ficou visível
     */
    private boolean isVisible(By locator) {
        try {
            highlight(visible(locator));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    /**
     * Espera que o elemento visível mais recente fique clicável, destaca-o e clica.
     *
     * @param locator localizador do elemento
     */
    private void click(By locator) {
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(visible(locator)));
        highlight(element);
        try {
            element.click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        }
        pause();
    }

    /**
     * Espera até existir um elemento visível com o localizador e devolve o último encontrado.
     *
     * @param locator localizador do elemento
     * @return elemento visível
     */
    private WebElement visible(By locator) {
        return wait.until(d -> lastVisible(locator));
    }

    /**
     * Devolve o último elemento visível com o localizador, ou {@code null} se não houver.
     *
     * @param locator localizador do elemento
     * @return elemento visível mais recente
     */
    private WebElement lastVisible(By locator) {
        WebElement last = null;
        for (WebElement e : driver.findElements(locator)) {
            try {
                if (e.isDisplayed()) {
                    last = e;
                }
            } catch (RuntimeException ignored) {
                // o elemento desapareceu entretanto
            }
        }
        return last;
    }

    /**
     * Destaca um elemento com uma moldura vermelha durante uns instantes.
     *
     * @param element elemento a destacar
     */
    private void highlight(WebElement element) {
        if (element == null) {
            return;
        }
        JavascriptExecutor js = (JavascriptExecutor) driver;
        try {
            js.executeScript("arguments[0].style.outline='4px solid red';"
                    + "arguments[0].style.outlineOffset='2px';", element);
            pause();
            js.executeScript("arguments[0].style.outline='';", element);
        } catch (RuntimeException ignored) {
            // o destaque é apenas visual
        }
    }

    /** Pausa a execução para simular o ritmo de um utilizador humano. */
    private void pause() {
        sleep(HUMAN_PAUSE_MS);
    }

    /**
     * Pausa a execução durante o tempo indicado.
     *
     * @param millis tempo em milissegundos
     */
    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
