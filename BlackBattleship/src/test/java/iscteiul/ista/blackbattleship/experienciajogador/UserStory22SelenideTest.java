package iscteiul.ista.blackbattleship.experienciajogador;

import com.codeborne.selenide.Configuration;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import iscteiul.ista.blackbattleship.experienciajogador.pages.UserStory22SelenidePage;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import static com.codeborne.selenide.Selenide.open;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Classe de testes (Page Test Class) da <b>US-22 — Compra de avatares, emojis e
 * multiplicadores na Loja (Shop)</b>, implementada com Selenide e JUnit 5.
 * <p>
 * Testes de aceitação (caixa-preta) baseados no cenário {@code UserStoryTest22} do ficheiro
 * {@code TestSuite_98455.side}. Cada teste verifica um critério de aceitação da user story e
 * usa apenas os métodos da página-objeto {@link UserStory22SelenidePage}, criada com o padrão
 * Page Factory através de {@code Selenide.open(url, UserStory22SelenidePage.class)}.
 * Nenhum artigo é comprado: os testes verificam apenas o que a loja apresenta.
 * </p>
 * <p>
 * A configuração do Selenide e do Allure e o fecho do browser estão na classe base
 * {@link BaseSelenideTest}.
 * </p>
 *
 * @author Carmen González (98455)
 */
@Feature("US-22 — Compra de avatares, emojis e multiplicadores na Loja (Shop)")
@DisplayName("US-22 — Compra de avatares, emojis e multiplicadores na Loja (Shop) (Selenide)")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UserStory22SelenideTest extends BaseSelenideTest {

    private UserStory22SelenidePage page;

    /** Usa o mesmo tamanho de janela do cenário Selenium IDE. */
    @BeforeAll
    static void useScenarioWindowSize() {
        Configuration.browserSize = "724x1029";
    }

    /** Abre a página inicial da loja (Page Factory) antes de cada teste. */
    @BeforeEach
    void setUp() {
        page = open(UserStory22SelenidePage.URL, UserStory22SelenidePage.class);
        page.waitUntilReady();
    }

    /** Critério: catálogo dividido por categorias (Coins, Monsters, Emojis, Boosters). */
    @Test
    @Order(1)
    @Story("Catálogo por categorias")
    @Severity(SeverityLevel.CRITICAL)
    @Description("A página inicial da loja mostra as categorias Coins, Monsters, Emojis e Boosters.")
    @DisplayName("A loja mostra as categorias Coins, Monsters, Emojis e Boosters")
    void shopShowsAllCategories() {
        for (String category : new String[] {"Coins", "Monsters", "Emojis", "Boosters"}) {
            assertTrue(page.isCategoryVisible(category), "Devia existir a categoria " + category);
        }
    }

    /** Categoria Coins: pacotes de moedas para comprar, os maiores com desconto. */
    @Test
    @Order(2)
    @Story("Compra de moedas")
    @Severity(SeverityLevel.NORMAL)
    @Description("A categoria Coins mostra pacotes de moedas com botão de compra e desconto nos maiores.")
    @DisplayName("A categoria Coins mostra pacotes de moedas com preço e desconto")
    void coinsCategoryShowsPackages() {
        page.openCategory("Coins");

        assertTrue(page.hasCoinPackages(), "Deviam existir pacotes de moedas com botão de compra");
        assertTrue(page.hasDiscount(), "Os pacotes maiores deviam ter desconto");
    }

    /** Categoria Monsters: avatares à venda em moedas e avatares desbloqueados por nível. */
    @Test
    @Order(3)
    @Story("Compra de avatares")
    @Severity(SeverityLevel.NORMAL)
    @Description("A categoria Monsters mostra os separadores Premium, Veteran e Owned,"
            + " avatares com preço em moedas e avatares desbloqueados por nível.")
    @DisplayName("A categoria Monsters mostra os separadores, preços em moedas e níveis")
    void monstersCategoryShowsTabsPricesAndLevels() {
        page.openCategory("Monsters");

        assertTrue(page.isTabVisible("Premium"), "Devia existir o separador Premium");
        assertTrue(page.isTabVisible("Veteran"), "Devia existir o separador Veteran");
        assertTrue(page.isTabVisible("Owned"), "Devia existir o separador Owned");
        assertTrue(page.hasItemsWithCoinPrice(), "Os monstros Premium deviam ter preço em moedas");

        page.openTab("Veteran");
        assertTrue(page.hasLevelLockedItems(), "Os monstros Veteran deviam ser desbloqueados por nível");

        page.openTab("Owned");
        assertTrue(page.isTabVisible("Owned"), "O separador Owned devia continuar disponível");
    }

    /**
     * Categoria Emojis: emojis à venda em moedas.
     * Num Chrome novo a lista só aparece depois de existir uma conta, por isso cria-se
     * primeiro uma conta de convidado.
     */
    @Test
    @Order(4)
    @Story("Compra de emojis")
    @Severity(SeverityLevel.NORMAL)
    @Description("Com uma conta de convidado, a categoria Emojis mostra emojis com preço em moedas.")
    @DisplayName("A categoria Emojis mostra emojis com preço em moedas")
    void emojisCategoryShowsPrices() {
        page.createGuestAccount(NICKNAME);
        page.openCategory("Emojis");

        assertTrue(page.hasItemsWithCoinPrice(), "Os emojis deviam ter preço em moedas");
    }

    /**
     * Critério: multiplicador de pontos (Booster x2) nos torneios elegíveis.
     * Tal como nos emojis, cria-se primeiro uma conta de convidado.
     */
    @Test
    @Order(5)
    @Story("Multiplicador de pontos")
    @Severity(SeverityLevel.NORMAL)
    @Description("Com uma conta de convidado, a categoria Boosters mostra o Point booster"
            + " de 1 hora que duplica os pontos.")
    @DisplayName("A categoria Boosters mostra o Point booster que duplica os pontos")
    void boostersCategoryShowsPointBooster() {
        page.createGuestAccount(NICKNAME);
        page.openCategory("Boosters");

        assertTrue(page.isTextVisible("Point booster"), "Devia existir o Point booster");
        assertTrue(page.isTextVisible("1 hour"), "O booster devia indicar a duração de 1 hora");
        assertTrue(page.isTextVisible("are doubled"), "O booster devia indicar que os pontos são duplicados");
    }
}
