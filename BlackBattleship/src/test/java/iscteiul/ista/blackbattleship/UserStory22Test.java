package iscteiul.ista.blackbattleship;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Page Test Class da <b>US-22 — Compra de avatares, emojis e multiplicadores na Loja (Shop)</b>.
 * <p>
 * Testes de aceitação (caixa-preta) baseados no cenário {@code UserStoryTest22}
 * do ficheiro {@code TestSuite_98455.side}. Cada teste verifica um critério de
 * aceitação da user story e usa apenas os métodos da Page Object Class {@link UserStory22}.
 * Nenhum artigo é comprado: os testes verificam apenas o que a loja apresenta.
 * </p>
 * <p>
 * Cada teste abre um Chrome novo, com um perfil vazio, na página inicial da loja.
 * A ordem de execução está fixada com {@link Order} para seguir a sequência do cenário.
 * </p>
 *
 * @author Carmen González (98455)
 */
@DisplayName("US-22 — Compra de avatares, emojis e multiplicadores na Loja (Shop)")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UserStory22Test {

    /** Nickname do convidado criado para ver os emojis e os boosters. */
    private static final String NICKNAME = "Tester98455";

    private WebDriver driver;
    private UserStory22 page;

    /** Abre o Chrome na página inicial da loja antes de cada teste. */
    @BeforeEach
    void setUp() {
        driver = new ChromeDriver();
        page = new UserStory22(driver);
        page.open();
    }

    /** Fecha o browser no fim de cada teste. */
    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    /** Critério: catálogo dividido por categorias (Coins, Monsters, Emojis, Boosters). */
    @Test
    @Order(1)
    @DisplayName("A loja mostra as categorias Coins, Monsters, Emojis e Boosters")
    void shopShowsAllCategories() {
        for (String category : new String[] {"Coins", "Monsters", "Emojis", "Boosters"}) {
            assertTrue(page.isCategoryVisible(category), "Devia existir a categoria " + category);
        }
    }

    /** Categoria Coins: pacotes de moedas para comprar, os maiores com desconto. */
    @Test
    @Order(2)
    @DisplayName("A categoria Coins mostra pacotes de moedas com preço e desconto")
    void coinsCategoryShowsPackages() {
        page.openCategory("Coins");

        assertTrue(page.hasCoinPackages(), "Deviam existir pacotes de moedas com botão de compra");
        assertTrue(page.hasDiscount(), "Os pacotes maiores deviam ter desconto");
    }

    /** Categoria Monsters: avatares à venda em moedas e avatares desbloqueados por nível. */
    @Test
    @Order(3)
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
    @DisplayName("A categoria Boosters mostra o Point booster que duplica os pontos")
    void boostersCategoryShowsPointBooster() {
        page.createGuestAccount(NICKNAME);
        page.openCategory("Boosters");

        assertTrue(page.isTextVisible("Point booster"), "Devia existir o Point booster");
        assertTrue(page.isTextVisible("1 hour"), "O booster devia indicar a duração de 1 hora");
        assertTrue(page.isTextVisible("are doubled"), "O booster devia indicar que os pontos são duplicados");
    }
}
