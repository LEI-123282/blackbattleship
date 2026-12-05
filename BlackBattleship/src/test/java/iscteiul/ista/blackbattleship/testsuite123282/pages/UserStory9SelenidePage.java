package iscteiul.ista.blackbattleship.testsuite123282.pages;

import com.codeborne.selenide.SelenideElement;

import java.time.Duration;

import static com.codeborne.selenide.Condition.attributeMatching;
import static com.codeborne.selenide.Condition.clickable;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$x;
import static com.codeborne.selenide.WebDriverRunner.url;

/**
 * Page Object Class em Selenide referente à User Story 9.
 * Encapsula os elementos e interações para criação de uma sala privada
 * e validação/obtenção do respetivo link de convite.
 */
public class UserStory9SelenidePage {

    private final SelenideElement cookieConsentBtn = $x(
            "//button[contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'accept') " +
                    "or contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'consent') " +
                    "or contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'aceitar')]"
    );

    private final SelenideElement playWithFriendBtn = $x(
            "//button[contains(., 'Play with a friend') or contains(., 'Jogar com um amigo') or contains(., 'friend')]"
    );

    private final SelenideElement nicknameInput = $("input[placeholder*='Nickname' i], input[type='text']");

    private final SelenideElement continueBtn = $x(
            "//button[contains(normalize-space(), 'Continue') or contains(normalize-space(), 'Continuar') or contains(normalize-space(), 'Play')]"
    );

    private final SelenideElement inviteLinkInput = $("input[readonly], input[value*='papergames.io']");

    /**
     * Aceita o banner de consentimento de cookies caso esteja visível.
     */
    public void aceitarCookiesSeNecessario() {
        if (cookieConsentBtn.exists() && cookieConsentBtn.isDisplayed()) {
            cookieConsentBtn.shouldBe(clickable, Duration.ofSeconds(5)).click();
        }
    }

    /**
     * Cria uma sala privada contra um amigo e preenche o nickname caso seja solicitado.
     *
     * @param nickname Nome de exibição da jogadora.
     */
    public void criarSalaPrivada(String nickname) {
        aceitarCookiesSeNecessario();
        playWithFriendBtn.shouldBe(clickable, Duration.ofSeconds(10)).click();

        if (nicknameInput.exists() && nicknameInput.isDisplayed()) {
            nicknameInput.shouldBe(visible, Duration.ofSeconds(5)).setValue(nickname);
            if (continueBtn.exists() && continueBtn.isDisplayed()) {
                continueBtn.shouldBe(clickable, Duration.ofSeconds(5)).click();
            }
        }
    }

    /**
     * Valida e devolve o URL de convite gerado para a partida privada.
     *
     * @return Link de convite da sala.
     */
    public String obterEValidarLinkConvite() {
        if (inviteLinkInput.exists()) {
            inviteLinkInput.shouldBe(visible, Duration.ofSeconds(10))
                    .shouldHave(attributeMatching("value", ".*papergames\\.io.*"));
            return inviteLinkInput.getValue().trim();
        }
        String currentUrl = url();
        if (currentUrl == null || !currentUrl.contains("papergames.io")) {
            throw new AssertionError("Não foi possível obter um link válido do papergames.io. URL atual: " + currentUrl);
        }
        return currentUrl.trim();
    }
}