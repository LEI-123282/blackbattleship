package iscteiul.ista.blackbattleship.testsuite123282;

import com.codeborne.selenide.Configuration;
import iscteiul.ista.blackbattleship.testsuite123282.pages.UserStory11SelenidePage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.codeborne.selenide.Selenide.open;

/**
 * Classe de testes de aceitação em Selenide + JUnit 5 para a User Story 11.
 * Valida a apresentação das regras e instruções do jogo na página principal.
 */
public class UserStory11SelenideTest {

    private UserStory11SelenidePage page;

    /**
     * Configura o navegador e abre a página inicial do jogo antes de cada teste.
     */
    @BeforeEach
    public void setUp() {
        Configuration.browserSize = "1280x800";
        Configuration.timeout = 8000;
        open("https://papergames.io/en/battleship");
        page = new UserStory11SelenidePage();
    }

    /**
     * Testa a navegação até à secção de instruções e valida o seu conteúdo.
     */
    @Test
    public void testConsultaRegrasDoJogo() {
        page.navegarEValidarRegrasDoJogo();
    }
}