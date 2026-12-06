package iscteiul.ista.blackbattleship;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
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
 *   <li>O aviso de cookies aparece em sessões novas e tapa a página, por isso é aceite
 *       sempre que existir.</li>
 *   <li>Antes de iniciar uma partida espera-se alguns segundos, porque o site ignora o
 *       clique em "Play vs robot" enquanto não termina a ligação ao servidor; se a partida
 *       não começar, a página é recarregada e faz-se uma segunda tentativa.</li>
 *   <li>A partida curta usa 10 segundos por turno e 1 minuto por jogador, para terminar
 *       depressa mesmo que o site não aplique o tempo por turno.</li>
 *   <li>O fim da partida é detetado pelo botão "Play again!", que aparece sempre; a
 *       mensagem "won by time-up" pode ficar tapada por um anúncio.</li>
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
    private static final Duration GAME_END_TIMEOUT = Duration.ofSeconds(200);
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

    /** Linha "Minutes per player: …" do resumo das definições. */
    private static final By MINUTES_PER_PLAYER_SUMMARY =
            By.xpath("//div[contains(text(), 'Minutes per player:')]");

    /** Botão "Custom options". */
    private static final By CUSTOM_OPTIONS_BUTTON =
            By.xpath("//button[contains(., 'Custom options')]");

    /** Botão "Custom time control". */
    private static final By CUSTOM_TIME_CONTROL_BUTTON =
            By.xpath("//button[contains(., 'Custom time control')]");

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

    /**
     * Botão que aceita o aviso de cookies. O site mostra dois avisos diferentes:
     * "Consent" (Google) e "We value your privacy" (botão "AGREE").
     */
    private static final By COOKIE_CONSENT_BUTTON = By.xpath(
            "//button[contains(@class, 'fc-cta-consent')"
            + " or translate(normalize-space(.), 'agre', 'AGRE') = 'AGREE']");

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

    /**
     * Abre a página da Batalha Naval, espera pelo botão "Play vs robot" e aceita o
     * aviso de cookies se aparecer.
     */
    public void open() {
        driver.get(URL);
        wait.until(ExpectedConditions.visibilityOfElementLocated(PLAY_VS_ROBOT_BUTTON));
        sleep(3000);
        acceptCookiesIfAsked();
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
     * Prepara uma partida curta: 10 segundos por turno e 1 minuto por jogador
     * (através do "Custom time control"). Guarda, recarrega a página e confirma que
     * as definições ficaram guardadas.
     *
     * @return {@code true} se o resumo mostrar 10 segundos por turno e 1 minuto por jogador
     */
    public boolean setShortGame() {
        click(ROBOT_SETTINGS_BUTTON);
        visible(TIME_PER_TURN_SUMMARY);
        click(CUSTOM_OPTIONS_BUTTON);
        click(CUSTOM_TIME_CONTROL_BUTTON);
        typeIntoSettingsInput(1, "10");
        typeIntoSettingsInput(2, "1");
        click(SAVE_SETTINGS_BUTTON);
        sleep(2000); // dar tempo ao site para guardar as definições
        open();

        click(ROBOT_SETTINGS_BUTTON);
        String turn = visible(TIME_PER_TURN_SUMMARY).getText();
        String minutes = visible(MINUTES_PER_PLAYER_SUMMARY).getText();
        open(); // fecha as definições
        return turn.contains("10 seconds") && minutes.contains("1 minute");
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
            acceptCookiesIfAsked();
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
     * Verifica se o botão "Abort game" (o mais recente) está visível, esperando até 30 segundos.
     *
     * @return {@code true} se for possível abortar a partida
     */
    public boolean isAbortGameAvailable() {
        try {
            highlight(visible(ABORT_GAME_BUTTON));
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
     * Sai da partida atual sem depender do estado em que ela está: se o botão
     * "Abort game" ainda existir, aborta e confirma; caso contrário (por exemplo, se o
     * robot já jogou e o botão mudou), limita-se a voltar à página inicial.
     */
    public void leaveGame() {
        WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(5));
        try {
            WebElement abort = shortWait.until(d -> lastVisible(ABORT_GAME_BUTTON));
            clickElement(abort);
            clickElement(shortWait.until(d -> lastVisible(CONFIRM_BUTTON)));
        } catch (TimeoutException | StaleElementReferenceException e) {
            // não foi possível abortar: basta sair da sala
        }
        open();
    }

    /**
     * Espera, sem jogar, que a partida termine (no máximo 200 segundos).
     * O fim é detetado pelo botão "Play again!", que só aparece quando a partida acaba.
     *
     * @return {@code true} se a partida terminou
     */
    public boolean waitForGameEnd() {
        sleep(15000); // com 10 segundos por turno, o resultado não pode aparecer antes
        try {
            new WebDriverWait(driver, GAME_END_TIMEOUT).until(d -> lastVisible(PLAY_AGAIN_BUTTON) != null);
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    /**
     * Indica se a mensagem "won by time-up" está na página. Pode não estar, porque
     * o site às vezes mostra um anúncio no lugar dela.
     *
     * @return {@code true} se a mensagem existir
     */
    public boolean isTimeUpMessageShown() {
        WebElement message = lastVisible(WON_BY_TIME_UP);
        highlight(message);
        return message != null;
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
     * Escreve um valor numa caixa de texto do "Custom time control".
     *
     * @param index posição da caixa (1 = segundos por turno, 2 = minutos por jogador)
     * @param value valor a escrever
     */
    private void typeIntoSettingsInput(int index, String value) {
        WebElement input = visible(By.xpath("(//app-game-settings-dialog//input)[" + index + "]"));
        highlight(input);
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].focus(); arguments[0].value = arguments[1];"
                        + "arguments[0].dispatchEvent(new Event('input', {bubbles: true}));"
                        + "arguments[0].dispatchEvent(new Event('change', {bubbles: true}));"
                        + "arguments[0].blur();",
                input, value);
        pause();
    }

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
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].focus(); arguments[0].value = arguments[1];"
                        + "arguments[0].dispatchEvent(new Event('input', {bubbles: true}));"
                        + "arguments[0].dispatchEvent(new Event('change', {bubbles: true}));",
                input, nickname);
        visible(NICKNAME_ACCEPTED);
        click(NICKNAME_CONTINUE_BUTTON);
        sleep(3000); // a página muda para a sala da partida
    }

    /**
     * Aceita o aviso de cookies, se aparecer. O aviso pode ser redesenhado pelo site
     * enquanto está a ser clicado, por isso tenta-se até três vezes.
     */
    private void acceptCookiesIfAsked() {
        for (int attempt = 1; attempt <= 3; attempt++) {
            WebElement consent = lastVisible(COOKIE_CONSENT_BUTTON);
            if (consent == null) {
                return;
            }
            try {
                clickElement(consent);
            } catch (StaleElementReferenceException e) {
                // o aviso foi redesenhado entretanto: volta a procurá-lo
            }
            sleep(500);
        }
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
     * Clica no elemento visível mais recente, voltando a procurá-lo se a página o tiver
     * redesenhado entretanto ({@link StaleElementReferenceException}).
     *
     * @param locator localizador do elemento
     */
    private void click(By locator) {
        for (int attempt = 1; ; attempt++) {
            acceptCookiesIfAsked(); // o aviso pode aparecer a qualquer momento e tapar a página
            try {
                clickElement(wait.until(ExpectedConditions.elementToBeClickable(visible(locator))));
                return;
            } catch (StaleElementReferenceException e) {
                if (attempt == 3) {
                    throw e;
                }
                sleep(500);
            }
        }
    }

    /**
     * Destaca um elemento e clica nele; se outro elemento estiver por cima, clica por JavaScript.
     *
     * @param element elemento a clicar
     */
    private void clickElement(WebElement element) {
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
