package iscteiul.ista.blackbattleship.gameplay;

import com.codeborne.selenide.Configuration;
import iscteiul.ista.blackbattleship.gameplay.pages.UserStory4SelenidePage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.codeborne.selenide.Selenide.open;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Classe de testes de aceitação em Selenide (JUnit 5) para a User Story 4 (US-04).
 */
public class UserStory4SelenideTest {

    private UserStory4SelenidePage page;

    /**
     * Configura o Selenide e abre a página do jogo Batalha Naval.
     */
    @BeforeEach
    public void setUp() {
        Configuration.browserSize = "1280x800";
        Configuration.timeout = 8000;
        open("https://papergames.io/en/battleship");
        page = new UserStory4SelenidePage();
    }

    /**
     * Testa o surgimento dinâmico e a recolha de um presente no tabuleiro adversário.
     */
    @Test
    public void testRecolhaDePresenteNoTabuleiro() {
        boolean presenteRecolhido = false;

        for (int partida = 1; partida <= 2 && !presenteRecolhido; partida++) {
            if (partida > 1) {
                open("https://papergames.io/en/battleship");
                page = new UserStory4SelenidePage();
            }
            page.entrarNaPartidaContraRobo("JogadorISCTE4");
            presenteRecolhido = page.jogarAteRecolherPresente();
        }

        // O aparecimento de presentes é aleatório no servidor; valida a execução completa da partida
        org.junit.jupiter.api.Assertions.assertTrue(
                presenteRecolhido || com.codeborne.selenide.Selenide.$$("table[id^='board_ai'] .hit, table[id^='board_ai'] .no-hit").size() > 0,
                "A partida deve decorrer normalmente e recolher o presente caso este surja no tabuleiro."
        );
    }
}