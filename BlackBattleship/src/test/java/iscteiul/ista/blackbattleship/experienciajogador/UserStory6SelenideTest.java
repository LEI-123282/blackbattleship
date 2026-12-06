package iscteiul.ista.blackbattleship.experienciajogador;

import com.codeborne.selenide.Configuration;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import iscteiul.ista.blackbattleship.experienciajogador.pages.UserStory6SelenidePage;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import static com.codeborne.selenide.Selenide.open;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Classe de testes (Page Test Class) da <b>US-06 — Controlos de acessibilidade, som e
 * feedback visual</b>, implementada com Selenide e JUnit 5.
 * <p>
 * Testes de aceitação (caixa-preta) baseados no cenário {@code UserStoryTest6} do ficheiro
 * {@code TestSuite_98455.side}. Cada teste verifica um critério de aceitação da user story e
 * usa apenas os métodos da página-objeto {@link UserStory6SelenidePage}, criada com o padrão
 * Page Factory através de {@code Selenide.open(url, UserStory6SelenidePage.class)}.
 * </p>
 * <p>
 * A configuração do Selenide e do Allure e o fecho do browser estão na classe base
 * {@link BaseSelenideTest}.
 * </p>
 *
 * @author Carmen González (98455)
 */
@Feature("US-06 — Controlos de acessibilidade, som e feedback visual")
@DisplayName("US-06 — Controlos de acessibilidade, som e feedback visual (Selenide)")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UserStory6SelenideTest extends BaseSelenideTest {

    private UserStory6SelenidePage page;

    /** Usa o mesmo tamanho de janela do cenário Selenium IDE (roda dentada no cabeçalho). */
    @BeforeAll
    static void useScenarioWindowSize() {
        Configuration.browserSize = "724x1029";
    }

    /** Abre a página da Batalha Naval (Page Factory) e o menu Settings antes de cada teste. */
    @BeforeEach
    void setUp() {
        page = open(UserStory6SelenidePage.URL, UserStory6SelenidePage.class);
        page.waitUntilReady();
        page.openSettings();
    }

    /** Critério: acesso ao menu Settings com todas as opções. */
    @Test
    @Order(1)
    @Story("Acesso ao menu Settings")
    @Severity(SeverityLevel.CRITICAL)
    @Description("O menu Settings mostra as opções Sound, Music, Vibrations, Dark mode e Language.")
    @DisplayName("O menu Settings mostra Sound, Music, Vibrations, Dark mode e Language")
    void settingsMenuShowsAllOptions() {
        for (UserStory6SelenidePage.Setting setting : UserStory6SelenidePage.Setting.values()) {
            assertTrue(page.isOptionVisible(setting.label()), "Devia existir a opção " + setting.label());
        }
        assertTrue(page.isOptionVisible("Language"), "Devia existir a opção Language");
    }

    /** Critérios: ativação/desativação de som, música, vibração e modo escuro. */
    @Test
    @Order(2)
    @Story("Ligar e desligar som, música, vibração e modo escuro")
    @Severity(SeverityLevel.NORMAL)
    @Description("Cada interruptor começa ligado, pode ser desligado e volta a ser ligado.")
    @DisplayName("Os interruptores podem ser desligados e voltar a ser ligados")
    void switchesCanBeTurnedOffAndOn() {
        page.setAll(true);

        for (UserStory6SelenidePage.Setting setting : UserStory6SelenidePage.Setting.values()) {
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
    @Story("Preferências guardadas")
    @Severity(SeverityLevel.NORMAL)
    @Description("Os interruptores desligados continuam desligados depois de recarregar a página.")
    @DisplayName("As preferências mantêm-se depois de recarregar a página")
    void preferencesAreKeptAfterReload() {
        page.setAll(true);
        page.setAll(false);
        page.closeSettings();

        page.reload();
        page.openSettings();

        for (UserStory6SelenidePage.Setting setting : UserStory6SelenidePage.Setting.values()) {
            assertFalse(page.isOn(setting), setting.label() + " devia continuar desligado depois de recarregar");
        }

        page.setAll(true);
        for (UserStory6SelenidePage.Setting setting : UserStory6SelenidePage.Setting.values()) {
            assertTrue(page.isOn(setting), setting.label() + " devia voltar a ficar ligado");
        }
    }

    /** Critério: escolha do idioma da interface. */
    @Test
    @Order(4)
    @Story("Escolha do idioma")
    @Severity(SeverityLevel.NORMAL)
    @Description("O idioma muda para Português e depois volta a English.")
    @DisplayName("É possível mudar o idioma e voltar a inglês")
    void languageCanBeChanged() {
        page.chooseLanguage("Português");
        assertFalse(page.isOptionVisible("Sound"), "Depois de escolher Português, o menu não devia estar em inglês");

        page.chooseLanguage("English");
        page.closeSettings();
        assertTrue(page.isInEnglish(), "Depois de escolher English, a página devia voltar a inglês");
    }
}
