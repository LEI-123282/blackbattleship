package iscteiul.ista.blackbattleship.gameplay.pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import org.openqa.selenium.support.FindBy;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;

/**
 * Page Object Class em Selenide correspondente à User Story 4 (US-04):
 * Recolha dinâmica de presentes (Gifts) no tabuleiro durante a partida.
 */
public class UserStory4SelenidePage {

    @FindBy(css = ".w-100:nth-child(2) > .btn .flex-grow-1")
    public SelenideElement playVsRobotButton;

    @FindBy(css = "input[type='text']")
    public SelenideElement nicknameInput;

    @FindBy(xpath = "//button[@type='submit' or contains(., 'Continue') or contains(., 'Play')]")
    public SelenideElement confirmNicknameButton;

    @FindBy(css = "table[id^='board_ai'] td img, table[id^='board_ai'] .fa-question")
    public ElementsCollection presentesVisiveis;

    /**
     * Construtor que inicializa os elementos Page Factory do Selenide.
     */
    public UserStory4SelenidePage() {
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
     * Efetua disparos sequenciais até surgir um presente no tabuleiro adversário
     * e clica nele para o recolher.
     *
     * @return {@code true} se um presente for encontrado e recolhido.
     */
    public boolean jogarAteRecolherPresente() {
        for (int linha = 0; linha < 10; linha++) {
            for (int coluna = 0; coluna < 10; coluna += 2) {
                // Verifica se surgiu algum ícone de presente ou ponto de interrogação na grelha adversária
                com.codeborne.selenide.ElementsCollection gifts = com.codeborne.selenide.Selenide.$$(
                        "table[id^='board_ai'] td img, table[id^='board_ai'] .fa-question, table[id^='board_ai'] [class*='gift']"
                );
                if (!gifts.isEmpty() && gifts.first().isDisplayed()) {
                    gifts.first().click();
                    return true;
                }

                // Se a partida já terminou (modal de fim de jogo visível), interrompe o ciclo
                if (com.codeborne.selenide.Selenide.$x("//button[contains(., 'Play again') or contains(., 'Rematch')]").isDisplayed()) {
                    return false;
                }

                SelenideElement celula = $("table[id^='board_ai'] .cell-" + linha + "-" + coluna);
                if (celula.exists() && !celula.has(cssClass("hit")) && !celula.has(cssClass("no-hit"))) {
                    celula.click();
                    com.codeborne.selenide.Selenide.sleep(1200);
                }
            }
        }
        return false;
    }
}