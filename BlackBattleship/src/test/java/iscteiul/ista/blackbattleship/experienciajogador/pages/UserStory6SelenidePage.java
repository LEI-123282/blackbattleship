package iscteiul.ista.blackbattleship.experienciajogador.pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import org.openqa.selenium.support.FindBy;

import java.time.Duration;

import static com.codeborne.selenide.Condition.attribute;
import static com.codeborne.selenide.Condition.exist;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$x;

/**
 * Página-objeto (Page Object Class) da <b>US-06 — Controlos de acessibilidade, som e
 * feedback visual</b>, implementada com Selenide.
 * <p>
 * Corresponde ao cenário {@code UserStoryTest6} do ficheiro {@code TestSuite_98455.side}:
 * abrir o menu <i>Settings</i> (roda dentada no canto superior direito), ligar e desligar
 * os interruptores <i>Sound</i>, <i>Music</i>, <i>Vibrations</i> e <i>Dark mode</i>, e
 * mudar o idioma em <i>Language</i>. Todos os localizadores ficam nesta classe, para que a
 * classe de testes não dependa da estrutura HTML da página.
 * </p>
 * <p>
 * Segue o padrão <b>Page Factory</b>: os elementos fixos da página são declarados como
 * campos anotados com {@link FindBy} e são inicializados pelo Selenide quando a página é
 * criada com {@code Selenide.open(url, UserStory6SelenidePage.class)} ou
 * {@code Selenide.page(UserStory6SelenidePage.class)}. Os elementos que dependem de um
 * parâmetro (por exemplo, o interruptor escolhido) são procurados nos métodos.
 * </p>
 * <p>
 * Diferenças em relação à versão Selenium WebDriver ({@code UserStory6}):
 * </p>
 * <ul>
 *   <li>Os elementos do Selenide são procurados de novo em cada ação, por isso deixa de
 *       ser preciso tratar {@code StaleElementReferenceException}.</li>
 *   <li>As esperas estão incluídas nas verificações ({@code shouldBe}, {@code shouldHave}),
 *       por isso deixa de ser preciso criar {@code WebDriverWait}.</li>
 *   <li>Cada método público é um passo ({@link Step}) do relatório Allure.</li>
 *   <li>O comportamento comum (cookies, cliques, destaque a vermelho e pausas) está na
 *       classe base {@link BaseSelenidePage}.</li>
 * </ul>
 *
 * @author Carmen González (98455)
 */
public class UserStory6SelenidePage extends BaseSelenidePage {

    /** Endereço da página da Batalha Naval. */
    public static final String URL = "https://papergames.io/en/battleship";

    /** Interruptores do menu <i>Settings</i>. */
    public enum Setting {
        /** Efeitos sonoros. */
        SOUND("sound", "Sound"),
        /** Música. */
        MUSIC("music", "Music"),
        /** Resposta háptica (vibração) nos dispositivos compatíveis. */
        VIBRATIONS("vibrations", "Vibrations"),
        /** Tema escuro. */
        DARK_MODE("dark-mode", "Dark mode");

        private final String id;
        private final String label;

        Setting(String id, String label) {
            this.id = id;
            this.label = label;
        }

        /**
         * Devolve o texto da opção no menu.
         *
         * @return texto da opção, em inglês (por exemplo {@code "Sound"})
         */
        public String label() {
            return label;
        }

        /** @return elemento com o atributo {@code aria-checked} que guarda o estado do interruptor */
        private SelenideElement state() {
            return $$x("//*[@id='settings-" + id + "-button']/descendant-or-self::*[@aria-checked]").last();
        }

        /** @return parte clicável do interruptor */
        private SelenideElement toggle() {
            return $("#settings-" + id + "-button .mdc-switch__icons");
        }
    }

    // ------------------------------------------------- elementos (Page Factory)

    /** Botão "Play vs robot" (localizador independente do idioma). */
    @FindBy(css = ".w-100:nth-child(2) > .btn .flex-grow-1")
    private SelenideElement playVsRobotButton;

    /** Botão "Play vs robot" com o texto em inglês. */
    @FindBy(xpath = "//button[contains(., 'Play vs robot')]")
    private SelenideElement playVsRobotEnglish;

    /** Roda dentada no canto superior direito (último botão do cabeçalho; o primeiro é o sino). */
    @FindBy(xpath = "(//app-header-nav//*[contains(@class, 'mat-mdc-button-touch-target')])[last()]")
    private SelenideElement settingsButton;

    /** Primeiro interruptor do menu, usado para saber se o menu já abriu. */
    @FindBy(css = "#settings-sound-button")
    private SelenideElement settingsMenu;

    /** Janelas de diálogo abertas (o menu <i>Settings</i> é uma delas). */
    @FindBy(xpath = "//mat-dialog-container")
    private ElementsCollection dialogs;

    /** Botões X que fecham as janelas de diálogo. */
    @FindBy(css = ".dialog-close .mat-mdc-button-touch-target")
    private ElementsCollection closeButtons;

    /** Opção <i>Language</i>, que abre a lista de idiomas. */
    @FindBy(xpath = "//mat-dialog-container//*[contains(@class, 'mat-mdc-menu-trigger')]")
    private SelenideElement languageButton;

    /** Idiomas da lista <i>Language</i>. */
    @FindBy(css = ".mat-mdc-menu-item")
    private ElementsCollection languageItems;

    // --------------------------------------------------------------- navegação

    /**
     * Espera que a página carregue e aceita o aviso de cookies, se aparecer.
     *
     * @return esta página, para encadear chamadas
     */
    @Step("Esperar que a página da Batalha Naval carregue")
    public UserStory6SelenidePage waitUntilReady() {
        playVsRobotButton.shouldBe(visible, TIMEOUT);
        waitForCookieNoticeAndAccept(); // o aviso aparece uns segundos depois da página
        return this;
    }

    /** Recarrega a página e espera que fique pronta. */
    @Step("Recarregar a página")
    public void reload() {
        Selenide.refresh();
        waitUntilReady();
    }

    // ---------------------------------------------------------- menu Settings

    /** Abre o menu <i>Settings</i> (roda dentada) e espera pelos interruptores. */
    @Step("Abrir o menu Settings")
    public void openSettings() {
        click(settingsButton);
        settingsMenu.shouldBe(visible);
        pause();
    }

    /** Fecha o menu <i>Settings</i>, se estiver aberto. */
    @Step("Fechar o menu Settings")
    public void closeSettings() {
        if (isDialogOpen()) {
            click(closeButtons.filter(visible).last());
        }
    }

    /**
     * Verifica se uma opção com o texto indicado está visível no menu.
     *
     * @param label texto da opção, por exemplo {@code "Sound"}
     * @return {@code true} se a opção estiver visível
     */
    @Step("Verificar se a opção \"{label}\" está visível")
    public boolean isOptionVisible(String label) {
        ElementsCollection options = $$x("//*[normalize-space(text())='" + label + "']").filter(visible);
        if (options.isEmpty()) {
            return false;
        }
        highlight(options.last());
        return true;
    }

    // ---------------------------------------------------------- interruptores

    /**
     * Indica se um interruptor está ligado.
     *
     * @param setting interruptor
     * @return {@code true} se estiver ligado ({@code aria-checked="true"})
     */
    @Step("Ler o estado de {setting}")
    public boolean isOn(Setting setting) {
        return "true".equals(setting.state().shouldBe(exist).getAttribute("aria-checked"));
    }

    /**
     * Muda o estado de um interruptor e espera que a mudança seja aplicada.
     *
     * @param setting interruptor
     */
    @Step("Mudar o estado de {setting}")
    public void toggle(Setting setting) {
        boolean before = isOn(setting);
        click(setting.toggle());
        setting.state().shouldHave(attribute("aria-checked", String.valueOf(!before)));
    }

    /**
     * Coloca um interruptor no estado pretendido (só clica se for preciso).
     *
     * @param setting interruptor
     * @param on      {@code true} para ligar, {@code false} para desligar
     */
    public void set(Setting setting, boolean on) {
        if (isOn(setting) != on) {
            toggle(setting);
        }
    }

    /**
     * Coloca todos os interruptores no estado pretendido.
     *
     * @param on {@code true} para ligar todos, {@code false} para desligar todos
     */
    @Step("Colocar todos os interruptores em {on}")
    public void setAll(boolean on) {
        for (Setting setting : Setting.values()) {
            set(setting, on);
        }
    }

    // ------------------------------------------------------------------ idioma

    /**
     * Escolhe um idioma na lista <i>Language</i> e reabre o menu se ele fechar.
     *
     * @param language nome do idioma na lista, por exemplo {@code "Português"} ou {@code "English"}
     */
    @Step("Escolher o idioma {language}")
    public void chooseLanguage(String language) {
        if (!isDialogOpen()) {
            openSettings(); // o menu pode ter fechado (por exemplo, por causa do aviso de cookies)
        }
        click(languageButton);
        click(languageItems.findBy(text(language)));
        Selenide.sleep(3000); // o site recarrega os textos no novo idioma
        playVsRobotButton.shouldBe(visible);
        if (!isDialogOpen()) {
            openSettings();
        }
    }

    /**
     * Verifica se a página está em inglês.
     *
     * @return {@code true} se o botão "Play vs robot" estiver visível com o texto em inglês
     */
    @Step("Verificar que a página está em inglês")
    public boolean isInEnglish() {
        return isVisible(playVsRobotEnglish, Duration.ofSeconds(10));
    }

    // -------------------------------------------------------------- auxiliares

    /** @return {@code true} se houver uma janela de diálogo visível */
    private boolean isDialogOpen() {
        return !dialogs.filter(visible).isEmpty();
    }
}
