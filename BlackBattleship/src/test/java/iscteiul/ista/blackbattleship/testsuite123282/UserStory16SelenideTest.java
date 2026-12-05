package iscteiul.ista.blackbattleship.testsuite123282;

import com.codeborne.selenide.Configuration;
import iscteiul.ista.blackbattleship.testsuite123282.pages.UserStory16SelenidePage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.codeborne.selenide.Selenide.open;

/**
 * Classe de testes de aceitação em Selenide + JUnit 5 para a User Story 16.
 * Valida o acesso à secção de torneios e campeonatos do jogo.
 */
public class UserStory16SelenideTest {

    private UserStory16SelenidePage page;

    /**
     * Configura o navegador e abre a página inicial do jogo antes de cada teste.
     */
    @BeforeEach
    public void setUp() {
        Configuration.browserSize = "1280x800";
        Configuration.timeout = 8000;
        open("https://papergames.io/en/battleship");
        page = new UserStory16SelenidePage();
    }

    /**
     * Testa o acesso à página de torneios e confirma que esta é apresentada corretamente.
     */
    @Test
    public void testAcessoSecaoTorneios() {
        page.acederSecaoTorneios();
        page.validarPaginaTorneiosVisivel();
    }
}