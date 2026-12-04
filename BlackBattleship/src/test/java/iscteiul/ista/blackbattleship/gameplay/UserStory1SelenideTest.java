package iscteiul.ista.blackbattleship.gameplay;

import com.codeborne.selenide.Configuration;
import iscteiul.ista.blackbattleship.gameplay.pages.UserStory1SelenidePage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.codeborne.selenide.Selenide.open;

/**
 * Classe de testes de aceitação em Selenide (JUnit 5) para a User Story 1 (US-01).
 */
public class UserStory1SelenideTest {

    private UserStory1SelenidePage page;

    /**
     * Configura o browser e abre a página de Batalha Naval antes de cada teste.
     */
    @BeforeEach
    public void setUp() {
        Configuration.browserSize = "1280x800";
        Configuration.timeout = 8000;
        open("https://papergames.io/en/battleship");
        page = new UserStory1SelenidePage();
    }

    /**
     * Testa a inicialização de dois tabuleiros 10x10 ao jogar contra o robô.
     */
    @Test
    public void testInicializacaoTabuleiro10x10() {
        page.entrarNaPartidaContraRobo("JogadorISCTE1");
        page.preencherNicknameSeNecessario("JogadorISCTE1");
        page.validarTabuleiros10x10();
    }
}