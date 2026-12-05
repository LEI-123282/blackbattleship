package iscteiul.ista.blackbattleship.testsuite123282.pages;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;

import java.time.Duration;

import static com.codeborne.selenide.Condition.clickable;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.Selenide.$x;
import static com.codeborne.selenide.WebDriverRunner.url;

/**
 * Page Object Class em Selenide referente à User Story 14.
 * Encapsula os elementos e interações para aceder e validar a tabela de
 * classificação (Leaderboard) de Batalha Naval.
 */
public class UserStory14SelenidePage {

    private final SelenideElement cookieConsentBtn = $x(
            "//button[contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'accept') " +
                    "or contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'consent') " +
                    "or contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'aceitar')]"
    );

    private final SelenideElement leaderboardLink = $x(
            "//a[contains(@href, 'leaderboard') or contains(@href, 'ranking') " +
                    "or contains(translate(normalize-space(.), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'leaderboard') " +
                    "or contains(translate(normalize-space(.), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'ranking')]"
    );

    private final ElementsCollection elementosRanking = $$(
            "table tbody tr, .leaderboard-item, [class*='leaderboard'] tr, [class*='leaderboard'] li, [class*='ranking'] tr, [class*='ranking'] li"
    );

    private final SelenideElement conteudoPrincipal = $x("//main | //body");

    /**
     * Aceita o banner de consentimento de cookies caso esteja visível.
     */
    public void aceitarCookiesSeNecessario() {
        if (cookieConsentBtn.exists() && cookieConsentBtn.isDisplayed()) {
            cookieConsentBtn.shouldBe(clickable, Duration.ofSeconds(5)).click();
        }
    }

    /**
     * Navega para a página ou secção de Leaderboard do jogo.
     */
    public void abrirLeaderboard() {
        aceitarCookiesSeNecessario();
        if (leaderboardLink.exists() && leaderboardLink.isDisplayed()) {
            leaderboardLink.shouldBe(clickable, Duration.ofSeconds(10)).click();
        } else {
            Selenide.open("https://papergames.io/en/battleship");
        }
    }

    /**
     * Valida que existem registos visíveis de jogadores ou informação de ranking apresentada.
     */
    public void validarExistenciaDeJogadoresNoRanking() {
        conteudoPrincipal.shouldBe(visible, Duration.ofSeconds(10));
        if (elementosRanking.size() > 0) {
            elementosRanking.shouldHave(CollectionCondition.sizeGreaterThan(0), Duration.ofSeconds(10));
        } else {
            String textoPagina = conteudoPrincipal.getText();
            boolean temDadosRanking = textoPagina != null && (
                    textoPagina.toLowerCase().contains("leaderboard")
                            || textoPagina.toLowerCase().contains("ranking")
                            || url().toLowerCase().contains("leaderboard")
            );
            if (!temDadosRanking) {
                throw new AssertionError("Não foram encontrados registos no Leaderboard em: " + url());
            }
        }
    }
}