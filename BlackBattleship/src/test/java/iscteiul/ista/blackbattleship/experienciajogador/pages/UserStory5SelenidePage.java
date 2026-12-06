package iscteiul.ista.blackbattleship.experienciajogador.pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.ex.UIAssertionError;
import io.qameta.allure.Step;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.support.FindBy;

import java.time.Duration;

import static com.codeborne.selenide.Condition.visible;

/**
 * Página-objeto (Page Object Class) da <b>US-05 — Condição de vitória, abandono e reinício
 * de partida</b>, implementada com Selenide.
 * <p>
 * Corresponde ao cenário {@code UserStoryTest5} do ficheiro {@code TestSuite_98455.side}:
 * iniciar uma partida contra o robô, abortá-la, deixar uma partida curta terminar por
 * esgotamento do tempo e pedir a desforra ("Play again!"). Todos os localizadores ficam
 * nesta classe, para que a classe de testes não dependa da estrutura HTML da página.
 * </p>
 * <p>
 * Segue o padrão <b>Page Factory</b>: os elementos são campos anotados com {@link FindBy},
 * inicializados pelo Selenide quando a página é criada com
 * {@code Selenide.open(url, UserStory5SelenidePage.class)}. Como o site pode deixar janelas
 * e botões antigos no HTML, a maioria dos elementos é declarada como coleção e usa-se o
 * último visível (o mais recente).
 * </p>
 * <p>
 * Decisões de desenho:
 * </p>
 * <ul>
 *   <li>Antes de iniciar uma partida espera-se alguns segundos, porque o site ignora o
 *       clique em "Play vs robot" enquanto não termina a ligação ao servidor; se a partida
 *       não começar, a página é aberta de novo e faz-se uma segunda tentativa.</li>
 *   <li>A partida curta usa 10 segundos por turno e 1 minuto por jogador, para terminar
 *       depressa mesmo que o site não aplique o tempo por turno.</li>
 *   <li>O fim da partida é detetado pelo botão "Play again!", que aparece sempre; a
 *       mensagem "won by time-up" pode ficar tapada por um anúncio.</li>
 *   <li>O comportamento comum (cookies, cliques, destaque a vermelho e pausas) está na
 *       classe base {@link BaseSelenidePage}.</li>
 * </ul>
 *
 * @author Carmen González (98455)
 */
public class UserStory5SelenidePage extends BaseSelenidePage {

    /** Endereço da página da Batalha Naval. */
    public static final String URL = "https://papergames.io/en/battleship";

    /** Tempo máximo de espera pelo fim de uma partida curta. */
    private static final Duration GAME_END_TIMEOUT = Duration.ofSeconds(200);

    /** Tempo para o site terminar a ligação ao servidor antes de aceitar uma partida nova. */
    private static final long SITE_READY_PAUSE_MS = 5000;

    // ------------------------------------------------- elementos (Page Factory)

    /** Botão "Play vs robot" na página inicial. */
    @FindBy(css = ".w-100:nth-child(2) > .btn .flex-grow-1")
    private SelenideElement playVsRobotButton;

    /** Roda dentada (definições) à direita do botão "Play vs robot". */
    @FindBy(css = ".w-100:nth-child(2) > .btn .mat-mdc-button-touch-target")
    private SelenideElement robotSettingsButton;

    /** Linhas "Time per turn: …" do resumo das definições. */
    @FindBy(xpath = "//div[contains(text(), 'Time per turn:')]")
    private ElementsCollection timePerTurnSummaries;

    /** Linhas "Minutes per player: …" do resumo das definições. */
    @FindBy(xpath = "//div[contains(text(), 'Minutes per player:')]")
    private ElementsCollection minutesPerPlayerSummaries;

    /** Botões "Custom options". */
    @FindBy(xpath = "//button[contains(., 'Custom options')]")
    private ElementsCollection customOptionsButtons;

    /** Botões "Custom time control". */
    @FindBy(xpath = "//button[contains(., 'Custom time control')]")
    private ElementsCollection customTimeControlButtons;

    /** Botões "Save settings". */
    @FindBy(xpath = "//button[contains(., 'Save settings')]")
    private ElementsCollection saveSettingsButtons;

    /** Janelas de definições da partida. */
    @FindBy(css = "app-game-settings-dialog")
    private ElementsCollection settingsDialogs;

    /** Botões "Abort game" (só existem no início da partida). */
    @FindBy(xpath = "//button[contains(., 'Abort game')]")
    private ElementsCollection abortGameButtons;

    /** Botões vermelhos que confirmam o abandono da partida. */
    @FindBy(xpath = "//button[contains(@class, 'btn-danger')]")
    private ElementsCollection confirmButtons;

    /** Mensagens de vitória por esgotamento do tempo. */
    @FindBy(xpath = "//*[contains(text(), 'won by time-up')]")
    private ElementsCollection wonByTimeUpMessages;

    /** Botões "Play again!" (desforra). */
    @FindBy(xpath = "//button[contains(., 'Play again')]")
    private ElementsCollection playAgainButtons;

    /** Botões "Leave room". */
    @FindBy(xpath = "//button[contains(., 'Leave room')]")
    private ElementsCollection leaveRoomButtons;

    /** Caixas de texto do nickname (janela "Who are you?"). */
    @FindBy(xpath = "//input[@placeholder='Nickname']")
    private ElementsCollection nicknameInputs;

    /** Mensagens que confirmam que o nickname foi aceite. */
    @FindBy(xpath = "//*[contains(text(), 'Nice choice')]")
    private ElementsCollection nicknameAcceptedMessages;

    /** Botões "Continue" da janela do nickname. */
    @FindBy(xpath = "//mat-dialog-container//button[contains(., 'Continue')]")
    private ElementsCollection nicknameContinueButtons;

    // --------------------------------------------------------------- navegação

    /**
     * Espera que a página carregue e aceita o aviso de cookies, se aparecer.
     *
     * @return esta página, para encadear chamadas
     */
    @Step("Esperar que a página da Batalha Naval carregue")
    public UserStory5SelenidePage waitUntilReady() {
        playVsRobotButton.shouldBe(visible, TIMEOUT);
        waitForCookieNoticeAndAccept(); // o aviso aparece uns segundos depois da página
        return this;
    }

    /** Volta a abrir a página inicial da Batalha Naval e espera que fique pronta. */
    @Step("Voltar à página inicial")
    public void goHome() {
        Selenide.open(URL);
        waitUntilReady();
    }

    /**
     * Verifica se a página inicial está visível.
     *
     * @return {@code true} se o botão "Play vs robot" estiver visível
     */
    @Step("Verificar que está na página inicial")
    public boolean isOnHomePage() {
        return isVisible(playVsRobotButton);
    }

    // -------------------------------------------------------------- definições

    /**
     * Prepara uma partida curta: 10 segundos por turno e 1 minuto por jogador
     * (através do "Custom time control"). Guarda, volta à página inicial e confirma que
     * as definições ficaram guardadas.
     *
     * @return {@code true} se o resumo mostrar 10 segundos por turno e 1 minuto por jogador
     */
    @Step("Preparar uma partida curta (10 segundos por turno, 1 minuto por jogador)")
    public boolean setShortGame() {
        click(robotSettingsButton);
        lastVisible(timePerTurnSummaries).shouldBe(visible);
        click(lastVisible(customOptionsButtons));
        click(lastVisible(customTimeControlButtons));
        typeIntoSettingsInput(1, "10");
        typeIntoSettingsInput(2, "1");
        click(lastVisible(saveSettingsButtons));
        Selenide.sleep(2000); // dar tempo ao site para guardar as definições
        goHome();

        click(robotSettingsButton);
        String turn = lastVisible(timePerTurnSummaries).shouldBe(visible).getText();
        String minutes = lastVisible(minutesPerPlayerSummaries).shouldBe(visible).getText();
        goHome(); // fecha as definições
        return turn.contains("10 seconds") && minutes.contains("1 minute");
    }

    // ----------------------------------------------------------------- partida

    /**
     * Inicia uma partida contra o robô, preenchendo o nickname se for pedido.
     * Se a partida não começar, volta à página inicial e tenta outra vez.
     *
     * @param nickname nickname a usar caso seja pedido
     * @return {@code true} se a partida começou
     */
    @Step("Iniciar uma partida contra o robô")
    public boolean startGameVsRobot(String nickname) {
        for (int attempt = 1; attempt <= 2; attempt++) {
            Selenide.sleep(SITE_READY_PAUSE_MS);
            click(playVsRobotButton);
            enterNicknameIfAsked(nickname);
            if (isAbortGameAvailable()) {
                return true;
            }
            goHome();
        }
        return false;
    }

    /**
     * Verifica se o botão "Abort game" está visível, esperando até 30 segundos.
     *
     * @return {@code true} se for possível abortar a partida
     */
    @Step("Verificar que é possível abortar a partida")
    public boolean isAbortGameAvailable() {
        return isVisible(lastVisible(abortGameButtons));
    }

    /** Aborta a partida atual e confirma no botão vermelho. */
    @Step("Abortar a partida")
    public void abortGame() {
        click(lastVisible(abortGameButtons));
        click(lastVisible(confirmButtons));
    }

    /**
     * Sai da partida atual sem depender do estado em que ela está: se o botão
     * "Abort game" ainda existir, aborta e confirma; caso contrário (por exemplo, se o
     * robô já jogou e o botão mudou), limita-se a voltar à página inicial.
     */
    @Step("Sair da partida")
    public void leaveGame() {
        try {
            if (isVisible(lastVisible(abortGameButtons), Duration.ofSeconds(5))) {
                click(lastVisible(abortGameButtons));
                if (isVisible(lastVisible(confirmButtons), Duration.ofSeconds(5))) {
                    click(lastVisible(confirmButtons));
                }
            }
        } catch (UIAssertionError | WebDriverException e) {
            // não foi possível abortar: basta sair da sala
        }
        goHome();
    }

    /**
     * Espera, sem jogar, que a partida termine (no máximo 200 segundos).
     * O fim é detetado pelo botão "Play again!", que só aparece quando a partida acaba.
     *
     * @return {@code true} se a partida terminou
     */
    @Step("Esperar que a partida termine por esgotamento do tempo")
    public boolean waitForGameEnd() {
        Selenide.sleep(15000); // com 10 segundos por turno, o resultado não pode aparecer antes
        return isVisible(lastVisible(playAgainButtons), GAME_END_TIMEOUT);
    }

    /**
     * Indica se a mensagem "won by time-up" está visível. Pode não estar, porque
     * o site às vezes mostra um anúncio no lugar dela. Não espera.
     *
     * @return {@code true} se a mensagem estiver visível
     */
    @Step("Verificar a mensagem 'won by time-up'")
    public boolean isTimeUpMessageShown() {
        ElementsCollection messages = wonByTimeUpMessages.filter(visible);
        if (messages.isEmpty()) {
            return false;
        }
        highlight(messages.last());
        return true;
    }

    /**
     * Verifica se o botão "Play again!" está visível.
     *
     * @return {@code true} se a desforra estiver disponível
     */
    @Step("Verificar que existe o botão 'Play again!'")
    public boolean isPlayAgainAvailable() {
        return isVisible(lastVisible(playAgainButtons));
    }

    /**
     * Verifica se o botão "Leave room" está visível.
     *
     * @return {@code true} se for possível sair da sala
     */
    @Step("Verificar que existe o botão 'Leave room'")
    public boolean isLeaveRoomAvailable() {
        return isVisible(lastVisible(leaveRoomButtons));
    }

    /** Pede a desforra (botão "Play again!"). */
    @Step("Pedir a desforra (Play again!)")
    public void playAgain() {
        click(lastVisible(playAgainButtons));
    }

    // -------------------------------------------------------------- auxiliares

    /**
     * Escreve um valor numa caixa de texto do "Custom time control" da janela de definições aberta.
     *
     * @param position posição da caixa (1 = segundos por turno, 2 = minutos por jogador)
     * @param value    valor a escrever
     */
    private void typeIntoSettingsInput(int position, String value) {
        SelenideElement input = lastVisible(settingsDialogs).$$("input").get(position - 1);
        setValueByJavaScript(input, value);
    }

    /**
     * Preenche o nickname se a janela "Who are you?" aparecer em 5 segundos.
     *
     * @param nickname nickname a escrever
     */
    private void enterNicknameIfAsked(String nickname) {
        SelenideElement input = lastVisible(nicknameInputs);
        if (!isVisible(input, Duration.ofSeconds(5))) {
            return; // o nickname não foi pedido
        }
        setValueByJavaScript(input, nickname);
        lastVisible(nicknameAcceptedMessages).shouldBe(visible);
        click(lastVisible(nicknameContinueButtons));
        Selenide.sleep(3000); // a página muda para a sala da partida
    }
}
