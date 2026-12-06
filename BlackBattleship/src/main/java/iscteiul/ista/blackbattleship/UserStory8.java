package iscteiul.ista.blackbattleship;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Page Object Class da <b>US-08 — Jogar contra o computador (Play vs robot)</b>.
 * <p>
 * Implementa as operações do cenário {@code UserStoryTest8} do ficheiro
 * {@code TestSuite_98455.side}. Todos os localizadores (CSS e XPath) e todas as
 * interações com a página da Batalha Naval do papergames.io ficam nesta classe,
 * para que a classe de testes {@link UserStory8Test} não dependa da estrutura HTML.
 * Se o site mudar, apenas esta classe tem de ser atualizada.
 * </p>
 * <p>
 * Decisões de desenho resultantes da gravação no Selenium IDE:
 * </p>
 * <ul>
 *   <li>Depois de cada <i>Save settings</i> espera-se que a janela feche e não se
 *       recarrega a página: num browser novo, sem conta, o site pode perder as
 *       definições ao recarregar e o teste leria os valores de origem.</li>
 *   <li>As listas e caixas de texto são procuradas apenas dentro da janela de
 *       definições visível, para nunca se usar uma janela antiga que ainda esteja no HTML.</li>
 *   <li>Os elementos do resumo são procurados pelo seu texto e, havendo vários,
 *       usa-se o último visível (a janela mais recente).</li>
 *   <li>Se o site pedir um nickname ao iniciar a partida, este é preenchido
 *       automaticamente.</li>
 *   <li>O aviso de cookies aparece em sessões novas e pode surgir a qualquer momento,
 *       por isso é aceite antes de cada clique.</li>
 *   <li>Se um elemento não aparecer, o erro indica qual foi, para facilitar a correção.</li>
 *   <li>Cada elemento é destacado a vermelho antes de ser usado, para que a
 *       execução seja fácil de acompanhar (por exemplo, no vídeo).</li>
 * </ul>
 *
 * @author Carmen González (98455)
 */
public class UserStory8 {

    /** Endereço da página da Batalha Naval. */
    public static final String URL = "https://papergames.io/en/battleship";

    /** Tempo máximo de espera por um elemento. */
    private static final Duration TIMEOUT = Duration.ofSeconds(30);

    /** Pausa entre ações, para a execução se assemelhar à de um utilizador humano. */
    private static final long HUMAN_PAUSE_MS = 800;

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

    /** Linha "Who plays first? …" do resumo das definições. */
    private static final By WHO_PLAYS_FIRST_SUMMARY =
            By.xpath("//div[contains(text(), 'Who plays first?')]");

    /** Botão "Set unlimited time". */
    private static final By SET_UNLIMITED_TIME_BUTTON =
            By.xpath("//button[contains(., 'Set unlimited time')]");

    /** Botão "Custom options". */
    private static final By CUSTOM_OPTIONS_BUTTON =
            By.xpath("//button[contains(., 'Custom options')]");

    /** Botão "Custom time control". */
    private static final By CUSTOM_TIME_CONTROL_BUTTON =
            By.xpath("//button[contains(., 'Custom time control')]");

    /** Botão "Save settings". */
    private static final By SAVE_SETTINGS_BUTTON =
            By.xpath("//button[contains(., 'Save settings')]");

    /** Botão "X" que fecha a janela de definições. */
    private static final By CLOSE_SETTINGS_BUTTON =
            By.cssSelector(".dialog-close .mat-mdc-button-touch-target");

    /** Janela de definições da partida. */
    private static final By SETTINGS_DIALOG = By.tagName("app-game-settings-dialog");

    /** Listas da janela de definições (procuradas dentro da janela visível). */
    private static final By DIALOG_LISTS =
            By.xpath(".//*[starts-with(@id, 'mat-select-value')]");

    /** Caixas de texto da janela de definições (procuradas dentro da janela visível). */
    private static final By DIALOG_INPUTS = By.xpath(".//input");

    /** Posição da lista "Time per turn" (a 1.ª lista é a escolha do jogo). */
    private static final int TIME_PER_TURN_LIST = 2;

    /** Posição da lista "Minutes per player". */
    private static final int MINUTES_PER_PLAYER_LIST = 3;

    /** Posição da lista "Who plays first?". */
    private static final int WHO_PLAYS_FIRST_LIST = 4;

    /** Posição da caixa dos segundos por turno (modo "Custom time control"). */
    private static final int CUSTOM_SECONDS_INPUT = 1;

    /** Posição da caixa dos minutos por jogador (modo "Custom time control"). */
    private static final int CUSTOM_MINUTES_INPUT = 2;

    /** Caixa de texto do nickname (janela "Who are you?"). */
    private static final By NICKNAME_INPUT =
            By.xpath("//input[@placeholder='Nickname']");

    /** Mensagem que confirma que o nickname foi aceite. */
    private static final By NICKNAME_ACCEPTED =
            By.xpath("//*[contains(text(), 'Nice choice')]");

    /** Botão "Continue" da janela do nickname. */
    private static final By NICKNAME_CONTINUE_BUTTON =
            By.xpath("//mat-dialog-container//button[contains(., 'Continue')]");

    /** Avatar do adversário (robô) no ecrã de jogo (3.ª imagem de avatar da página). */
    private static final By OPPONENT_AVATAR =
            By.xpath("(//img[@alt='avatar image'])[3]");

    /** Botão "Abort game", que só existe quando a partida já começou. */
    private static final By ABORT_GAME_BUTTON =
            By.xpath("//button[contains(., 'Abort game')]");

    /**
     * Botão que aceita o aviso de cookies. O site mostra dois avisos diferentes:
     * "Consent" (Google) e "We value your privacy" (botão "AGREE").
     */
    private static final By COOKIE_CONSENT_BUTTON = By.xpath(
            "//button[contains(@class, 'fc-cta-consent')"
            + " or translate(normalize-space(.), 'agre', 'AGRE') = 'AGREE']");

    /** Tempo para o site terminar a ligação ao servidor antes de aceitar novas partidas. */
    private static final long SITE_READY_PAUSE_MS = 5000;

    // -------------------------------------------------------------------- estado

    private final WebDriver driver;
    private final WebDriverWait wait;

    /**
     * Cria o Page Object associado a um WebDriver.
     *
     * @param driver instância do WebDriver usada no teste
     */
    public UserStory8(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, TIMEOUT);
    }

    // ------------------------------------------------------------- navegação

    /** Abre a página da Batalha Naval e espera que o botão "Play vs robot" apareça. */
    public void open() {
        driver.get(URL);
        wait.until(ExpectedConditions.presenceOfElementLocated(PLAY_VS_ROBOT_BUTTON));
        sleep(3000);
        acceptCookiesIfAsked();
    }

    /** Recarrega a página, para aplicar as definições guardadas e limpar janelas antigas. */
    public void reload() {
        open();
    }

    // ---------------------------------------------------- verificações da página

    /**
     * Verifica que o modo "Play vs robot" está disponível.
     *
     * @return {@code true} se o botão existir na página
     */
    public boolean isPlayVsRobotAvailable() {
        return !driver.findElements(PLAY_VS_ROBOT_BUTTON).isEmpty();
    }

    // ------------------------------------------------------ janela de definições

    /** Abre a janela de definições da partida contra o robot (roda dentada). */
    public void openRobotSettings() {
        click(ROBOT_SETTINGS_BUTTON);
        visible(TIME_PER_TURN_SUMMARY);
    }

    /**
     * Devolve o texto da linha "Time per turn" do resumo.
     *
     * @return por exemplo {@code "Time per turn: 40 seconds"}
     */
    public String getTimePerTurnSummary() {
        return readText(TIME_PER_TURN_SUMMARY);
    }

    /**
     * Devolve o texto da linha "Minutes per player" do resumo.
     *
     * @return por exemplo {@code "Minutes per player: 3 minutes"}
     */
    public String getMinutesPerPlayerSummary() {
        return readText(MINUTES_PER_PLAYER_SUMMARY);
    }

    /**
     * Devolve o texto da linha "Who plays first?" do resumo.
     *
     * @return por exemplo {@code "Who plays first? Random"}
     */
    public String getWhoPlaysFirstSummary() {
        return readText(WHO_PLAYS_FIRST_SUMMARY);
    }

    /** Escolhe tempo ilimitado (botão "Set unlimited time"). */
    public void setUnlimitedTime() {
        click(SET_UNLIMITED_TIME_BUTTON);
    }

    /** Abre as opções personalizadas (botão "Custom options"). */
    public void openCustomOptions() {
        click(CUSTOM_OPTIONS_BUTTON);
        inDialog(DIALOG_LISTS, TIME_PER_TURN_LIST);
    }

    /**
     * Escolhe o tempo por turno na lista.
     *
     * @param option texto da opção, por exemplo {@code "15 seconds"}
     */
    public void chooseTimePerTurn(String option) {
        chooseFromList(TIME_PER_TURN_LIST, option);
    }

    /**
     * Escolhe os minutos por jogador na lista.
     *
     * @param option texto da opção, por exemplo {@code "5 minutes"}
     */
    public void chooseMinutesPerPlayer(String option) {
        chooseFromList(MINUTES_PER_PLAYER_LIST, option);
    }

    /**
     * Escolhe quem joga primeiro.
     *
     * @param option {@code "Random"}, {@code "I start first"} ou {@code "Opponent starts first"}
     */
    public void chooseWhoPlaysFirst(String option) {
        chooseFromList(WHO_PLAYS_FIRST_LIST, option);
    }

    /** Muda para o controlo de tempo personalizado (botão "Custom time control"). */
    public void openCustomTimeControl() {
        click(CUSTOM_TIME_CONTROL_BUTTON);
        inDialog(DIALOG_INPUTS, CUSTOM_SECONDS_INPUT);
    }

    /**
     * Escreve o número de segundos por turno no controlo de tempo personalizado.
     *
     * @param seconds valor a escrever, por exemplo {@code "25"}
     */
    public void typeCustomSeconds(String seconds) {
        typeInto(CUSTOM_SECONDS_INPUT, seconds);
    }

    /**
     * Escreve o número de minutos por jogador no controlo de tempo personalizado.
     *
     * @param minutes valor a escrever, por exemplo {@code "4"}
     */
    public void typeCustomMinutes(String minutes) {
        typeInto(CUSTOM_MINUTES_INPUT, minutes);
    }

    /**
     * Guarda as definições e espera que a janela feche.
     * A página não é recarregada: num browser novo, sem conta, o site pode perder
     * as definições ao recarregar. A próxima leitura é feita numa janela nova.
     */
    public void saveSettings() {
        click(SAVE_SETTINGS_BUTTON);
        try {
            wait.until(d -> visibleDialog(d) == null);
        } catch (TimeoutException e) {
            throw new TimeoutException("A janela de definições não fechou depois de 'Save settings'", e);
        }
        sleep(1500); // deixar terminar a animação de fecho e o site guardar as definições
    }

    /** Fecha a janela de definições sem guardar alterações. */
    public void closeSettings() {
        click(CLOSE_SETTINGS_BUTTON);
    }

    // ----------------------------------------------------------------- partida

    /**
     * Inicia uma partida contra o robot. Se o site pedir um nickname,
     * preenche-o e confirma.
     *
     * @param nickname nickname a usar caso seja pedido
     */
    public void startGameVsRobot(String nickname) {
        for (int attempt = 1; attempt <= 2; attempt++) {
            sleep(SITE_READY_PAUSE_MS); // o site ignora o clique se ainda não estiver ligado ao servidor
            click(PLAY_VS_ROBOT_BUTTON);
            enterNicknameIfAsked(nickname);
            if (gameStarted()) {
                return;
            }
            reload(); // o botão ficou a girar: recarregar e tentar outra vez
        }
    }

    /**
     * Indica se a partida começou, esperando até 15 segundos pelo botão "Abort game".
     *
     * @return {@code true} se a partida começou
     */
    private boolean gameStarted() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(15))
                    .until(ExpectedConditions.visibilityOfElementLocated(ABORT_GAME_BUTTON));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** Espera (até 30 segundos) que o avatar do adversário apareça. */
    public void waitForOpponent() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(ABORT_GAME_BUTTON));
        wait.until(ExpectedConditions.visibilityOfElementLocated(OPPONENT_AVATAR));
        highlight(driver.findElement(OPPONENT_AVATAR));
    }

    /**
     * Verifica que o adversário é identificado com o avatar de robô.
     *
     * @return {@code true} se o avatar do adversário existir
     */
    public boolean isOpponentAvatarPresent() {
        return !driver.findElements(OPPONENT_AVATAR).isEmpty();
    }

    // ------------------------------------------------------------ auxiliares

    /**
     * Preenche o nickname se a janela "Who are you?" aparecer em 5 segundos.
     * Equivalente ao bloco {@code if} do cenário Selenium IDE.
     *
     * @param nickname nickname a escrever
     */
    private void enterNicknameIfAsked(String nickname) {
        WebElement input;
        try {
            input = new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(d -> d.findElements(NICKNAME_INPUT).stream()
                            .filter(WebElement::isDisplayed)
                            .reduce((first, second) -> second)
                            .orElse(null));
        } catch (TimeoutException e) {
            return; // o nickname não foi pedido: a partida começa diretamente
        }

        pause(); // deixar terminar a animação de abertura da janela
        highlight(input);
        try {
            wait.until(ExpectedConditions.elementToBeClickable(input)).click();
            input.sendKeys(nickname);
        } catch (RuntimeException e) {
            // alternativa: escrever o valor por JavaScript e avisar o site da alteração
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].focus(); arguments[0].value = arguments[1];"
                            + "arguments[0].dispatchEvent(new Event('input', {bubbles: true}));"
                            + "arguments[0].dispatchEvent(new Event('change', {bubbles: true}));",
                    input, nickname);
        }
        visible(NICKNAME_ACCEPTED);
        click(NICKNAME_CONTINUE_BUTTON);
    }

    /**
     * Abre uma lista e escolhe a opção com o texto indicado.
     *
     * @param list   posição da lista na janela (1 = primeira)
     * @param option texto da opção
     */
    private void chooseFromList(int list, String option) {
        acceptCookiesIfAsked();
        clickElement(inDialog(DIALOG_LISTS, list));
        click(By.xpath("//mat-option[contains(normalize-space(.), '" + option + "')]"));
        sleep(500); // deixar fechar a lista de opções
    }

    /**
     * Apaga o conteúdo de uma caixa de texto e escreve um novo valor,
     * terminando com Tab para o site registar a alteração.
     *
     * @param position posição da caixa na janela (1 = primeira)
     * @param value    valor a escrever
     */
    private void typeInto(int position, String value) {
        acceptCookiesIfAsked();
        WebElement input = inDialog(DIALOG_INPUTS, position);
        highlight(input);
        input.click();
        for (int i = 0; i < 4; i++) {
            input.sendKeys(Keys.BACK_SPACE);
        }
        input.sendKeys(value);
        input.sendKeys(Keys.TAB);
        pause();
    }

    /**
     * Lê o texto do elemento visível mais recente que corresponde ao localizador.
     *
     * @param locator localizador do elemento
     * @return texto do elemento
     */
    private String readText(By locator) {
        WebElement element = visible(locator);
        highlight(element);
        return element.getText().trim();
    }

    /**
     * Espera que um elemento fique clicável, destaca-o e clica.
     * Se um anúncio ou outro elemento estiver por cima, o clique é feito por JavaScript.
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
                sleep(500); // a página redesenhou o elemento: procurá-lo outra vez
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
     * Aceita o aviso de cookies, se aparecer. O aviso pode ser redesenhado pelo site
     * enquanto está a ser clicado, por isso tenta-se até três vezes.
     */
    private void acceptCookiesIfAsked() {
        for (int attempt = 1; attempt <= 3; attempt++) {
            WebElement consent = null;
            for (WebElement e : driver.findElements(COOKIE_CONSENT_BUTTON)) {
                try {
                    if (e.isDisplayed()) {
                        consent = e;
                    }
                } catch (RuntimeException ignored) {
                    // o elemento desapareceu entretanto
                }
            }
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
     * Espera até existir um elemento visível com o localizador e devolve o último
     * encontrado, que corresponde à janela mais recente.
     *
     * @param locator localizador do elemento
     * @return elemento visível
     */
    private WebElement visible(By locator) {
        try {
            return findLastVisible(locator);
        } catch (TimeoutException e) {
            throw new TimeoutException("Elemento não apareceu em 30 segundos: " + locator, e);
        }
    }

    /**
     * Procura o último elemento visível com o localizador, esperando até 30 segundos.
     *
     * @param locator localizador do elemento
     * @return elemento visível
     */
    private WebElement findLastVisible(By locator) {
        return wait.until(d -> {
            List<WebElement> found = d.findElements(locator);
            WebElement last = null;
            for (WebElement e : found) {
                try {
                    if (e.isDisplayed()) {
                        last = e;
                    }
                } catch (RuntimeException ignored) {
                    // o elemento desapareceu entretanto
                }
            }
            return last;
        });
    }

    /**
     * Devolve a janela de definições visível (a mais recente), ou {@code null} se não houver.
     *
     * @param d WebDriver
     * @return janela visível ou {@code null}
     */
    private static WebElement visibleDialog(WebDriver d) {
        WebElement last = null;
        for (WebElement e : d.findElements(SETTINGS_DIALOG)) {
            try {
                if (e.isDisplayed()) {
                    last = e;
                }
            } catch (RuntimeException ignored) {
                // a janela desapareceu entretanto
            }
        }
        return last;
    }

    /**
     * Espera (até 30 segundos) pelo n-ésimo elemento dentro da janela de definições visível.
     *
     * @param locator  localizador relativo à janela
     * @param position posição do elemento (1 = primeiro)
     * @return elemento encontrado
     */
    private WebElement inDialog(By locator, int position) {
        try {
            return wait.until(d -> {
                WebElement dialog = visibleDialog(d);
                if (dialog == null) {
                    return null;
                }
                try {
                    List<WebElement> found = dialog.findElements(locator);
                    if (found.size() < position || !found.get(position - 1).isDisplayed()) {
                        return null;
                    }
                    return found.get(position - 1);
                } catch (StaleElementReferenceException e) {
                    return null; // a janela foi redesenhada: procurar outra vez
                }
            });
        } catch (TimeoutException e) {
            throw new TimeoutException("Elemento n.º " + position + " não apareceu na janela de definições: "
                    + locator, e);
        }
    }

    /**
     * Destaca um elemento com uma moldura vermelha durante uns instantes,
     * para tornar a execução fácil de acompanhar.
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
            // o destaque é apenas visual: uma falha aqui não afeta o teste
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
