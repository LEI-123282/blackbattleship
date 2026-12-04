package iscteiul.ista.blackbattleship.gameplay;

import com.codeborne.selenide.Configuration;
import iscteiul.ista.blackbattleship.gameplay.pages.UserStory2SelenidePage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.codeborne.selenide.Selenide.open;
import static com.codeborne.selenide.Selenide.sleep;

/**
 * Classe de testes de aceitação em Selenide (JUnit 5) para a User Story 2 (US-02).
 */
public class UserStory2SelenideTest {

    private UserStory2SelenidePage page;

    /**
     * Configura o Selenide e abre a página da Batalha Naval.
     */
    @BeforeEach
    public void setUp() {
        Configuration.browserSize = "1280x800";
        Configuration.timeout = 8000;
        open("https://papergames.io/en/battleship");
        page = new UserStory2SelenidePage();
    }

    /**
     * Testa dois disparos em coordenadas distintas da grelha adversária.
     */
    @Test
    public void testDisparosPorTurnos() {
        page.entrarNaPartidaContraRobo("JogadorISCTE2");
        page.preencherNicknameSeNecessario("JogadorISCTE2");

        page.dispararNaCoordenada(2, 2);
        sleep(2000);
        page.dispararNaCoordenada(5, 5);

        page.validarMinimoDisparosNoAdversario(2);
    }
}