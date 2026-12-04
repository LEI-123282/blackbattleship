package iscteiul.ista.blackbattleship.gameplay.pages;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import org.openqa.selenium.support.FindBy;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.page;

/**
 * Page Object Class em Selenide correspondente à User Story 3 (US-03):
 * Utilização de armas especiais com áreas de impacto distintas (Big Missile em cruz de 5 quadrículas).
 */
public class UserStory3SelenidePage {

    @FindBy(css = ".w-100:nth-child(2) > .btn .flex-grow-1")
    public SelenideElement playVsRobotButton;

    @FindBy(css = "input[type='text']")
    public SelenideElement nicknameInput;

    @FindBy(xpath = "//button[@type='submit' or contains(., 'Continue') or contains(., 'Play')]")
    public SelenideElement confirmNicknameButton;

    @FindBy(css = "#player_weapons .weapon-button:nth-child(3)")
    public SelenideElement bigMissileButton;

    @FindBy(css = "#player_weapons .weapon-button:nth-child(3) > .badge")
    public SelenideElement bigMissileCountBadge;

    @FindBy(css = "table[id^='board_ai'] .hit, table[id^='board_ai'] .no-hit")
    public ElementsCollection celulasAfetadas;

    /**
     * Construtor que inicializa os elementos Page Factory do Selenide.
     */
    public UserStory3SelenidePage() {
        page(this);
    }

    /**
     * Inicia uma partida contra o computador.
     */
    /**
     * Aceita eventuais avisos de cookies, inicia partida contra o robô
     * e preenche o nickname na janela modal caso seja apresentada.
     *
     * @param nickname Nome de exibição do jogador.
     */
    public void aceitarCookiesSeNecessario() {
        try {
            SelenideElement consentBtn = com.codeborne.selenide.Selenide.$x(
                    "//button[contains(@class, 'fc-cta-consent') or contains(., 'Consent') or contains(., 'Accept') or contains(., 'Agree') or contains(., 'Aceitar') or contains(., 'Consentir')]"
            );
            consentBtn.shouldBe(visible, java.time.Duration.ofSeconds(4)).click();
            com.codeborne.selenide.Selenide.sleep(500);
        } catch (Throwable ignored) {
            try {
                com.codeborne.selenide.ElementsCollection frames = com.codeborne.selenide.Selenide.$$("iframe");
                for (SelenideElement frame : frames) {
                    com.codeborne.selenide.Selenide.switchTo().frame(frame);
                    SelenideElement frameBtn = com.codeborne.selenide.Selenide.$x(
                            "//button[contains(., 'Consent') or contains(., 'Accept') or contains(., 'Agree') or contains(., 'Aceitar')]"
                    );
                    if (frameBtn.exists() && frameBtn.isDisplayed()) {
                        frameBtn.click();
                        com.codeborne.selenide.Selenide.sleep(500);
                        break;
                    }
                    com.codeborne.selenide.Selenide.switchTo().defaultContent();
                }
            } catch (Throwable ignoredInner) {
                // No cookie banner present
            } finally {
                com.codeborne.selenide.Selenide.switchTo().defaultContent();
            }
        }
    }

    /**
     * Fluxo completo de entrada numa partida contra o robô (cookies -> Play vs robot -> nickname).
     *
     * @param nickname Nome de exibição do jogador.
     */
    public void entrarNaPartidaContraRobo(String nickname) {
        aceitarCookiesSeNecessario(); // <-- First step: clear the cookie popup

        SelenideElement playRobotBtn = com.codeborne.selenide.Selenide.$x("//button[contains(., 'Play vs robot')]");
        playRobotBtn.shouldBe(visible, enabled).click();

        SelenideElement campoNickname = com.codeborne.selenide.Selenide.$("input[placeholder='Nickname']");
        try {
            campoNickname.shouldBe(visible, java.time.Duration.ofSeconds(4));
            com.codeborne.selenide.Selenide.sleep(500);
            campoNickname.click();
            campoNickname.sendKeys(nickname);
            com.codeborne.selenide.Selenide.sleep(500);

            com.codeborne.selenide.Selenide.$x("//button[contains(normalize-space(), 'Continue')]")
                    .shouldBe(visible, enabled)
                    .click();
            com.codeborne.selenide.Selenide.sleep(1000);
        } catch (Throwable ignored) {
            // Nickname already set in this browser session
        }

        if (playRobotBtn.exists() && playRobotBtn.isDisplayed()) {
            playRobotBtn.click();
        }
    }

    public int obterQuantidadeBigMissiles() {
        String texto = bigMissileCountBadge.shouldBe(visible).getText().trim();
        return Integer.parseInt(texto);
    }

    /**
     * Preenche o nickname caso o modal de convidado seja apresentado.
     *
     * @param nickname Nome de exibição do jogador.
     */
    /**
     * Aguarda pelo modal de nickname (ou consentimento) após clicar em Play vs robot,
     * preenche o nome e confirma a entrada na partida.
     *
     * @param nickname Nome de exibição do jogador.
     */
    /**
     * Preenche o campo "Nickname" no modal "Who are you?" e clica em "Continue".
     *
     * @param nickname Nome de exibição do jogador.
     */
    public void preencherNicknameSeNecessario(String nickname) {
        SelenideElement campoNickname = com.codeborne.selenide.Selenide.$("input[placeholder='Nickname']");
        try {
            campoNickname.shouldBe(visible, java.time.Duration.ofSeconds(4));
            com.codeborne.selenide.Selenide.sleep(600); // wait for modal animation to settle
            campoNickname.click();
            campoNickname.setValue(nickname);
            com.codeborne.selenide.Selenide.sleep(600); // let the form validate and enable "Continue"

            com.codeborne.selenide.Selenide.$x("//button[contains(normalize-space(), 'Continue')]")
                    .shouldBe(visible, enabled)
                    .click();
            com.codeborne.selenide.Selenide.sleep(1000); // wait for board transition
        } catch (Throwable ignored) {
            // Nickname already set in this browser session
        }
    }

    /**
     * Valida a quantidade disponível de Big Missiles no indicador visual.
     *
     * @param quantidadeEsperada Valor textual esperado no badge (ex.: "2" ou "1").
     */
    public void validarQuantidadeBigMissiles(String quantidadeEsperada) {
        bigMissileCountBadge.shouldBe(visible).shouldHave(exactText(quantidadeEsperada));
    }

    /**
     * Seleciona o Big Missile na barra de armas e dispara na coordenada especificada.
     *
     * @param linha  Índice da linha (0 a 9).
     * @param coluna Índice da coluna (0 a 9).
     */
    public void selecionarEDispararBigMissile(int linha, int coluna) {
        bigMissileButton.shouldBe(visible, enabled).click();
        $("table[id^='board_ai'] .cell-" + linha + "-" + coluna)
                .shouldBe(visible, enabled)
                .click();
    }

    /**
     * Valida o total de quadrículas atingidas no tabuleiro adversário após o impacto em área.
     *
     * @param totalEsperado Número esperado de quadrículas marcadas (5 para cruz central).
     */
    public void validarTotalQuadriculasAfetadas(int totalEsperado) {
        celulasAfetadas.shouldHave(CollectionCondition.size(totalEsperado));
    }
}