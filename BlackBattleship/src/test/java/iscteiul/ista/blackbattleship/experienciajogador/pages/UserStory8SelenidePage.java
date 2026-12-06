package iscteiul.ista.blackbattleship.experienciajogador.pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import org.openqa.selenium.Keys;
import org.openqa.selenium.support.FindBy;

import java.time.Duration;

import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$x;

/**
 * Página-objeto (Page Object Class) da <b>US-08 — Jogar contra o computador (Play vs robot)</b>,
 * implementada com Selenide.
 * <p>
 * Corresponde ao cenário {@code UserStoryTest8} do ficheiro {@code TestSuite_98455.side}:
 * abrir as definições da partida contra o robô, consultar e alterar o tempo por turno,
 * os minutos por jogador e quem joga primeiro, e iniciar uma partida para confirmar que o
 * adversário é identificado como robô. Todos os localizadores ficam nesta classe, para que
 * a classe de testes não dependa da estrutura HTML da página.
 * </p>
 * <p>
 * Segue o padrão <b>Page Factory</b>: os elementos são campos anotados com {@link FindBy},
 * inicializados pelo Selenide quando a página é criada com
 * {@code Selenide.open(url, UserStory8SelenidePage.class)}.
 * </p>
 * <p>
 * Decisões de desenho:
 * </p>
 * <ul>
 *   <li>Depois de <i>Save settings</i> espera-se que a janela feche e não se recarrega a
 *       página: num browser novo, sem conta, o site pode perder as definições ao recarregar.</li>
 *   <li>As listas e caixas de texto são procuradas dentro da janela de definições visível,
 *       para nunca se usar uma janela antiga que ainda esteja no HTML.</li>
 *   <li>O comportamento comum (cookies, cliques, destaque a vermelho e pausas) está na
 *       classe base {@link BaseSelenidePage}.</li>
 * </ul>
 *
 * @author Carmen González (98455)
 */
public class UserStory8SelenidePage extends BaseSelenidePage {

    /** Endereço da página da Batalha Naval. */
    public static final String URL = "https://papergames.io/en/battleship";

    /** Tempo para o site terminar a ligação ao servidor antes de aceitar uma partida nova. */
    private static final long SITE_READY_PAUSE_MS = 5000;

    /** Posição da lista "Time per turn" na janela (a 1.ª lista é a escolha do jogo). */
    private static final int TIME_PER_TURN_LIST = 2;

    /** Posição da lista "Minutes per player" na janela. */
    private static final int MINUTES_PER_PLAYER_LIST = 3;

    /** Posição da lista "Who plays first?" na janela. */
    private static final int WHO_PLAYS_FIRST_LIST = 4;

    /** Posição da caixa dos segundos por turno (modo "Custom time control"). */
    private static final int CUSTOM_SECONDS_INPUT = 1;

    /** Posição da caixa dos minutos por jogador (modo "Custom time control"). */
    private static final int CUSTOM_MINUTES_INPUT = 2;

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

    /** Linhas "Who plays first? …" do resumo das definições. */
    @FindBy(xpath = "//div[contains(text(), 'Who plays first?')]")
    private ElementsCollection whoPlaysFirstSummaries;

    /** Botões "Set unlimited time". */
    @FindBy(xpath = "//button[contains(., 'Set unlimited time')]")
    private ElementsCollection setUnlimitedTimeButtons;

    /** Botões "Custom options". */
    @FindBy(xpath = "//button[contains(., 'Custom options')]")
    private ElementsCollection customOptionsButtons;

    /** Botões "Custom time control". */
    @FindBy(xpath = "//button[contains(., 'Custom time control')]")
    private ElementsCollection customTimeControlButtons;

    /** Botões "Save settings". */
    @FindBy(xpath = "//button[contains(., 'Save settings')]")
    private ElementsCollection saveSettingsButtons;

    /** Botões "X" que fecham a janela de definições. */
    @FindBy(css = ".dialog-close .mat-mdc-button-touch-target")
    private ElementsCollection closeSettingsButtons;

    /** Janelas de definições da partida. */
    @FindBy(css = "app-game-settings-dialog")
    private ElementsCollection settingsDialogs;

    /** Caixas de texto do nickname (janela "Who are you?"). */
    @FindBy(xpath = "//input[@placeholder='Nickname']")
    private ElementsCollection nicknameInputs;

    /** Mensagens que confirmam que o nickname foi aceite. */
    @FindBy(xpath = "//*[contains(text(), 'Nice choice')]")
    private ElementsCollection nicknameAcceptedMessages;

    /** Botões "Continue" da janela do nickname. */
    @FindBy(xpath = "//mat-dialog-container//button[contains(., 'Continue')]")
    private ElementsCollection nicknameContinueButtons;

    /** Avatar do adversário (robô) no ecrã de jogo (3.ª imagem de avatar da página). */
    @FindBy(xpath = "(//img[@alt='avatar image'])[3]")
    private SelenideElement opponentAvatar;

    /** Botões "Abort game", que só existem quando a partida já começou. */
    @FindBy(xpath = "//button[contains(., 'Abort game')]")
    private ElementsCollection abortGameButtons;

    // --------------------------------------------------------------- navegação

    /**
     * Espera que a página carregue e aceita o aviso de cookies, se aparecer.
     *
     * @return esta página, para encadear chamadas
     */
    @Step("Esperar que a página da Batalha Naval carregue")
    public UserStory8SelenidePage waitUntilReady() {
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
     * Verifica que o modo "Play vs robot" está disponível.
     *
     * @return {@code true} se o botão estiver visível
     */
    @Step("Verificar que o modo Play vs robot está disponível")
    public boolean isPlayVsRobotAvailable() {
        return isVisible(playVsRobotButton);
    }

    // ------------------------------------------------------ janela de definições

    /** Abre a janela de definições da partida contra o robô (roda dentada). */
    @Step("Abrir as definições da partida contra o robô")
    public void openRobotSettings() {
        click(robotSettingsButton);
        lastVisible(timePerTurnSummaries).shouldBe(visible);
    }

    /**
     * Devolve o texto da linha "Time per turn" do resumo.
     *
     * @return por exemplo {@code "Time per turn: 40 seconds"}
     */
    @Step("Ler o tempo por turno")
    public String getTimePerTurnSummary() {
        return readText(lastVisible(timePerTurnSummaries));
    }

    /**
     * Devolve o texto da linha "Minutes per player" do resumo.
     *
     * @return por exemplo {@code "Minutes per player: 3 minutes"}
     */
    @Step("Ler os minutos por jogador")
    public String getMinutesPerPlayerSummary() {
        return readText(lastVisible(minutesPerPlayerSummaries));
    }

    /**
     * Devolve o texto da linha "Who plays first?" do resumo.
     *
     * @return por exemplo {@code "Who plays first? Random"}
     */
    @Step("Ler quem joga primeiro")
    public String getWhoPlaysFirstSummary() {
        return readText(lastVisible(whoPlaysFirstSummaries));
    }

    /** Escolhe tempo ilimitado (botão "Set unlimited time"). */
    @Step("Escolher tempo ilimitado")
    public void setUnlimitedTime() {
        click(lastVisible(setUnlimitedTimeButtons));
    }

    /** Abre as opções personalizadas (botão "Custom options"). */
    @Step("Abrir as opções personalizadas")
    public void openCustomOptions() {
        click(lastVisible(customOptionsButtons));
        inDialog(".//*[starts-with(@id, 'mat-select-value')]", TIME_PER_TURN_LIST).shouldBe(visible);
    }

    /**
     * Escolhe o tempo por turno na lista.
     *
     * @param option texto da opção, por exemplo {@code "15 seconds"}
     */
    @Step("Escolher o tempo por turno: {option}")
    public void chooseTimePerTurn(String option) {
        chooseFromList(TIME_PER_TURN_LIST, option);
    }

    /**
     * Escolhe os minutos por jogador na lista.
     *
     * @param option texto da opção, por exemplo {@code "5 minutes"}
     */
    @Step("Escolher os minutos por jogador: {option}")
    public void chooseMinutesPerPlayer(String option) {
        chooseFromList(MINUTES_PER_PLAYER_LIST, option);
    }

    /**
     * Escolhe quem joga primeiro.
     *
     * @param option {@code "Random"}, {@code "I start first"} ou {@code "Opponent starts first"}
     */
    @Step("Escolher quem joga primeiro: {option}")
    public void chooseWhoPlaysFirst(String option) {
        chooseFromList(WHO_PLAYS_FIRST_LIST, option);
    }

    /** Muda para o controlo de tempo personalizado (botão "Custom time control"). */
    @Step("Abrir o controlo de tempo personalizado")
    public void openCustomTimeControl() {
        click(lastVisible(customTimeControlButtons));
        inDialog(".//input", CUSTOM_SECONDS_INPUT).shouldBe(visible);
    }

    /**
     * Escreve o número de segundos por turno no controlo de tempo personalizado.
     *
     * @param seconds valor a escrever, por exemplo {@code "25"}
     */
    @Step("Escrever {seconds} segundos por turno")
    public void typeCustomSeconds(String seconds) {
        typeInto(inDialog(".//input", CUSTOM_SECONDS_INPUT), seconds);
    }

    /**
     * Escreve o número de minutos por jogador no controlo de tempo personalizado.
     *
     * @param minutes valor a escrever, por exemplo {@code "4"}
     */
    @Step("Escrever {minutes} minutos por jogador")
    public void typeCustomMinutes(String minutes) {
        typeInto(inDialog(".//input", CUSTOM_MINUTES_INPUT), minutes);
    }

    /**
     * Guarda as definições e espera que a janela feche. A página não é recarregada: num
     * browser novo, sem conta, o site pode perder as definições ao recarregar.
     */
    @Step("Guardar as definições")
    public void saveSettings() {
        click(lastVisible(saveSettingsButtons));
        settingsDialogs.filter(visible).shouldHave(size(0));
        Selenide.sleep(1500); // deixar terminar a animação de fecho e o site guardar as definições
    }

    /** Fecha a janela de definições sem guardar alterações. */
    @Step("Fechar as definições")
    public void closeSettings() {
        click(lastVisible(closeSettingsButtons));
    }

    // ----------------------------------------------------------------- partida

    /**
     * Inicia uma partida contra o robô. Se o site pedir um nickname, preenche-o e confirma.
     * Se a partida não começar, volta à página inicial e tenta outra vez.
     *
     * @param nickname nickname a usar caso seja pedido
     */
    @Step("Iniciar uma partida contra o robô")
    public void startGameVsRobot(String nickname) {
        for (int attempt = 1; attempt <= 2; attempt++) {
            Selenide.sleep(SITE_READY_PAUSE_MS); // o site ignora o clique se ainda não estiver ligado
            click(playVsRobotButton);
            enterNicknameIfAsked(nickname);
            if (isVisible(lastVisible(abortGameButtons), Duration.ofSeconds(15))) {
                return;
            }
            goHome(); // o botão ficou a girar: voltar a abrir a página e tentar outra vez
        }
    }

    /** Espera (até 30 segundos) que a partida comece e que o avatar do adversário apareça. */
    @Step("Esperar pelo adversário")
    public void waitForOpponent() {
        lastVisible(abortGameButtons).shouldBe(visible, TIMEOUT);
        highlight(opponentAvatar.shouldBe(visible, TIMEOUT));
    }

    /**
     * Verifica que o adversário é identificado com o avatar de robô.
     *
     * @return {@code true} se o avatar do adversário estiver visível
     */
    @Step("Verificar o avatar do adversário")
    public boolean isOpponentAvatarPresent() {
        return isVisible(opponentAvatar);
    }

    // -------------------------------------------------------------- auxiliares

    /**
     * Devolve o n-ésimo elemento, dentro da janela de definições visível, que corresponde
     * ao XPath relativo indicado.
     *
     * @param relativeXpath XPath relativo à janela (começa por {@code .//})
     * @param position      posição do elemento (1 = primeiro)
     * @return elemento (procurado só quando for usado)
     */
    private SelenideElement inDialog(String relativeXpath, int position) {
        return lastVisible(settingsDialogs).$$x(relativeXpath).get(position - 1);
    }

    /**
     * Abre uma lista da janela de definições e escolhe a opção com o texto indicado.
     *
     * @param list   posição da lista na janela (1 = primeira)
     * @param option texto da opção
     */
    private void chooseFromList(int list, String option) {
        click(inDialog(".//*[starts-with(@id, 'mat-select-value')]", list));
        click($x("//mat-option[contains(normalize-space(.), '" + option + "')]"));
        Selenide.sleep(500); // deixar fechar a lista de opções
    }

    /**
     * Apaga o conteúdo de uma caixa de texto e escreve um novo valor, terminando com Tab
     * para o site registar a alteração.
     *
     * @param input caixa de texto
     * @param value valor a escrever
     */
    private void typeInto(SelenideElement input, String value) {
        click(input);
        for (int i = 0; i < 4; i++) {
            input.sendKeys(Keys.BACK_SPACE);
        }
        input.sendKeys(value);
        input.sendKeys(Keys.TAB);
        pause();
    }

    /**
     * Destaca um elemento e devolve o seu texto.
     *
     * @param element elemento a ler
     * @return texto do elemento, sem espaços no início e no fim
     */
    private String readText(SelenideElement element) {
        highlight(element.shouldBe(visible));
        return element.getText().trim();
    }

    /**
     * Preenche o nickname se a janela "Who are you?" aparecer em 5 segundos.
     *
     * @param nickname nickname a escrever
     */
    private void enterNicknameIfAsked(String nickname) {
        SelenideElement input = lastVisible(nicknameInputs);
        if (!isVisible(input, Duration.ofSeconds(5))) {
            return; // o nickname não foi pedido: a partida começa diretamente
        }
        setValueByJavaScript(input, nickname);
        lastVisible(nicknameAcceptedMessages).shouldBe(visible);
        click(lastVisible(nicknameContinueButtons));
    }
}
