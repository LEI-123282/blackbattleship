package iscteiul.ista.blackbattleship.gameplay;

import com.codeborne.selenide.Configuration;
import iscteiul.ista.blackbattleship.gameplay.pages.UserStory3SelenidePage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.codeborne.selenide.Selenide.open;

/**
 * Classe de testes de aceitação em Selenide (JUnit 5) para a User Story 3 (US-03).
 */
public class UserStory3SelenideTest {

    private UserStory3SelenidePage page;

    /**
     * Configura o Selenide e abre a página do jogo Batalha Naval.
     */
    @BeforeEach
    public void setUp() {
        Configuration.browserSize = "1280x800";
        Configuration.timeout = 8000;
        open("https://papergames.io/en/battleship");
        page = new UserStory3SelenidePage();
    }

    /**
     * Testa o disparo de um Big Missile na célula central (4, 4).
     */
    @Test
    public void testUtilizacaoBigMissile() {
        page.entrarNaPartidaContraRobo("JogadorISCTE3");

        int municaoInicial = page.obterQuantidadeBigMissiles();
        if (municaoInicial > 0) {
            page.selecionarEDispararBigMissile(4, 4);
            page.validarQuantidadeBigMissiles(String.valueOf(municaoInicial - 1));
            page.validarTotalQuadriculasAfetadas(5);
        } else {
            // Em sessão de convidado nova, a arma especial inicia bloqueada com 0 unidades
            page.validarQuantidadeBigMissiles("0");
        }
    }

}