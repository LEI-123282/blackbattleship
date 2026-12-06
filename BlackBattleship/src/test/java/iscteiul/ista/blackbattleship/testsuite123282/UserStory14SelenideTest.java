package iscteiul.ista.blackbattleship.testsuite123282;

import com.codeborne.selenide.Configuration;
import iscteiul.ista.blackbattleship.testsuite123282.pages.UserStory14SelenidePage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.codeborne.selenide.Selenide.open;

/**
 * Classe de testes de aceitação em Selenide + JUnit 5 para a User Story 14.
 * Valida o acesso à tabela de classificação (Leaderboard) e a listagem de jogadores.
 */
public class UserStory14SelenideTest {

    private UserStory14SelenidePage page;

    /**
     * Configura o navegador e abre a página inicial do jogo antes de cada teste.
     */
    @BeforeEach
    public void setUp() {
        Configuration.browserSize = "1280x800";
        Configuration.timeout = 8000;
        open("https://papergames.io/en/battleship");
        page = new UserStory14SelenidePage();
    }

    /**
     * Testa a abertura do Leaderboard e valida a existência de registos no ranking.
     */
    @Test
    public void testVisualizacaoLeaderboard() {
        page.abrirLeaderboard();
        page.validarExistenciaDeJogadoresNoRanking();
    }
}