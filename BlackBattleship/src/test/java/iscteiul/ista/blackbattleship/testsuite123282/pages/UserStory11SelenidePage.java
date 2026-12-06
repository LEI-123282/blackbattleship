package iscteiul.ista.blackbattleship.testsuite123282.pages;

import com.codeborne.selenide.SelenideElement;

import java.time.Duration;

import static com.codeborne.selenide.Condition.clickable;
import static com.codeborne.selenide.Condition.not;
import static com.codeborne.selenide.Condition.tagName;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$x;

/**
 * Page Object Class em Selenide referente à User Story 11.
 * Encapsula os elementos e interações para consulta das regras e instruções
 * do jogo Batalha Naval na página principal.
 */
public class UserStory11SelenidePage {

    private final SelenideElement cookieConsentBtn = $x(
            "//button[contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'accept') " +
                    "or contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'consent') " +
                    "or contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'aceitar')]"
    );

    private final SelenideElement secaoRegras = $x(
            "//*[self::h1 or self::h2 or self::h3 or self::p or self::section or self::article or self::div]" +
                    "[contains(., 'How to play') or contains(., 'Rules') or contains(., 'Battleship')]"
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
     * Desloca a vista até à secção das regras e valida que um elemento visível não vazio é apresentado.
     */
    public void navegarEValidarRegrasDoJogo() {
        aceitarCookiesSeNecessario();
        secaoRegras.shouldNotBe(tagName("title"))
                .scrollIntoView(true)
                .shouldBe(visible, Duration.ofSeconds(10))
                .shouldHave(not(com.codeborne.selenide.Condition.empty));
    }
}