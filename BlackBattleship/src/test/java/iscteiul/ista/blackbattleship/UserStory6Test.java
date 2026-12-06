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

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Page Test Class da <b>US-06 — Controlos de acessibilidade, som e feedback visual</b>.
 * <p>
 * Testes de aceitação (caixa-preta) baseados no cenário {@code UserStoryTest6}
 * do ficheiro {@code TestSuite_98455.side}. Cada teste verifica um critério de
 * aceitação da user story e usa apenas os métodos da Page Object Class {@link UserStory6}.
 * </p>
 * <p>
 * Cada teste abre um Chrome novo, com um perfil vazio, e começa por ligar todos os
 * interruptores, para não depender do estado deixado por outras execuções.
 * A ordem de execução está fixada com {@link Order} para seguir a sequência do cenário.
 * </p>
 *
 * @author Carmen González (98455)
 */
@DisplayName("US-06 — Controlos de acessibilidade, som e feedback visual")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UserStory6Test {

    private WebDriver driver;
    private UserStory6 page;

    /** Abre o Chrome na página da Batalha Naval e o menu Settings antes de cada teste. */
    @BeforeEach
    void setUp() {
        driver = new ChromeDriver();
        page = new UserStory6(driver);
        page.open();
        page.openSettings();
    }

    /** Fecha o browser no fim de cada teste. */
    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    /** Critério: acesso ao menu Settings com todas as opções. */
    @Test
    @Order(1)
    @DisplayName("O menu Settings mostra Sound, Music, Vibrations, Dark mode e Language")
    void settingsMenuShowsAllOptions() {
        for (UserStory6.Setting setting : UserStory6.Setting.values()) {
            assertTrue(page.isOptionVisible(setting.label()), "Devia existir a opção " + setting.label());
        }
        assertTrue(page.isOptionVisible("Language"), "Devia existir a opção Language");
    }

    /** Critérios: ativação/desativação de som, música, vibração e modo escuro. */
    @Test
    @Order(2)
    @DisplayName("Os interruptores podem ser desligados e voltar a ser ligados")
    void switchesCanBeTurnedOffAndOn() {
        page.setAll(true);

        for (UserStory6.Setting setting : UserStory6.Setting.values()) {
            assertTrue(page.isOn(setting), setting.label() + " devia começar ligado");
            page.toggle(setting);
            assertFalse(page.isOn(setting), setting.label() + " devia ficar desligado");
            page.toggle(setting);
            assertTrue(page.isOn(setting), setting.label() + " devia voltar a ficar ligado");
        }
    }

    /** Critério: as preferências mantêm-se depois de recarregar a página. */
    @Test
    @Order(3)
    @DisplayName("As preferências mantêm-se depois de recarregar a página")
    void preferencesAreKeptAfterReload() {
        page.setAll(true);
        page.setAll(false);
        page.closeSettings();

        page.open();
        page.openSettings();

        for (UserStory6.Setting setting : UserStory6.Setting.values()) {
            assertFalse(page.isOn(setting), setting.label() + " devia continuar desligado depois de recarregar");
        }

        page.setAll(true);
        for (UserStory6.Setting setting : UserStory6.Setting.values()) {
            assertTrue(page.isOn(setting), setting.label() + " devia voltar a ficar ligado");
        }
    }

    /** Critério: escolha do idioma da interface. */
    @Test
    @Order(4)
    @DisplayName("É possível mudar o idioma e voltar a inglês")
    void languageCanBeChanged() {
        page.chooseLanguage("Português");
        assertFalse(page.isOptionVisible("Sound"), "Depois de escolher Português, o menu não devia estar em inglês");

        page.chooseLanguage("English");
        page.closeSettings();
        assertTrue(page.isInEnglish(), "Depois de escolher English, a página devia voltar a inglês");
    }
}
