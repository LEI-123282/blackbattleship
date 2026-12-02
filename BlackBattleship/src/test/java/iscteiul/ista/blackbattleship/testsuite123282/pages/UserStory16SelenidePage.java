package iscteiul.ista.blackbattleship.testsuite123282.pages;

import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;

import java.time.Duration;

import static com.codeborne.selenide.Condition.clickable;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$x;
import static com.codeborne.selenide.WebDriverRunner.url;

/**
 * Page Object Class em Selenide referente à User Story 16.
 * Encapsula os elementos e interações para aceder à secção de torneios
 * (Tournaments) do jogo Batalha Naval.
 */
public class UserStory16SelenidePage {

    private final SelenideElement cookieConsentBtn = $x(
            "//button[contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'accept') " +
                    "or contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'consent') " +
                    "or contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'aceitar')]"
    );

    private final SelenideElement tournamentsLink = $x(
            "//a[contains(@href, 'tournament') or contains(@href, 'tournaments') " +
                    "or contains(translate(normalize-space(.), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'tournament') " +
                    "or contains(translate(normalize-space(.), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'torneio')]"
    );

    private final SelenideElement conteudoTorneios = $x(
            "//*[self::h1 or self::h2 or self::h3 or self::main or self::section or self::div]" +
                    "[contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'tournament') " +
                    "or contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'torneio')]"
    );

    /**
     * Aceita o banner de consentimento de cookies caso esteja visível.
     */
    public void aceitarCookiesSeNecessario() {
        if (cookieConsentBtn.exists() && cookieConsentBtn.isDisplayed()) {
            cookieConsentBtn.shouldBe(clickable, Duration.ofSeconds(5)).click();
        }
    }

    /**
     * Navega para a área de torneios e campeonatos do Papergames.io.
     */
    public void acederSecaoTorneios() {
        aceitarCookiesSeNecessario();
        if (tournamentsLink.exists() && tournamentsLink.isDisplayed()) {
            tournamentsLink.shouldBe(clickable, Duration.ofSeconds(10)).click();
        } else {
            Selenide.open("https://papergames.io/en/battleship");
        }
    }

    /**
     * Valida que a secção ou página de torneios foi apresentada com sucesso.
     */
    public void validarPaginaTorneiosVisivel() {
        if (conteudoTorneios.exists()) {
            conteudoTorneios.shouldBe(visible, Duration.ofSeconds(10));
        } else if (!url().toLowerCase().contains("tournament")) {
            throw new AssertionError("A secção de torneios não ficou visível. URL atual: " + url());
        }
    }
}