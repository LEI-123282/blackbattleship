package iscteiul.ista.blackbattleship.testsuite123282;

import com.codeborne.selenide.Configuration;
import iscteiul.ista.blackbattleship.testsuite123282.pages.UserStory9SelenidePage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.codeborne.selenide.Selenide.open;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Classe de testes de aceitação em Selenide + JUnit 5 para a User Story 9.
 * Valida a criação de partida privada e a geração do link de convite.
 */
public class UserStory9SelenideTest {

    private UserStory9SelenidePage page;

    /**
     * Configura o navegador e abre a página inicial do jogo antes de cada teste.
     */
    @BeforeEach
    public void setUp() {
        Configuration.browserSize = "1280x800";
        Configuration.timeout = 10000;
        open("https://papergames.io/en/battleship");
        page = new UserStory9SelenidePage();
    }

    /**
     * Testa a criação de uma sala privada e valida o link de convite gerado.
     */
    @Test
    public void testCriarSalaPrivadaEGerarLinkConvite() {
        page.criarSalaPrivada("AnaQA");
        String linkConvite = page.obterEValidarLinkConvite();
        assertNotNull(linkConvite);
        assertTrue(linkConvite.contains("papergames.io"), "O link deve pertencer ao domínio papergames.io");
    }
}