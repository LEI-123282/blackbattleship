package iscteiul.ista.blackbattleship;

import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object Class da <b>US-06 — Controlos de acessibilidade, som e feedback visual</b>.
 * <p>
 * Implementa as operações do cenário {@code UserStoryTest6} do ficheiro
 * {@code TestSuite_98455.side}: abrir o menu <i>Settings</i> (roda dentada no canto
 * superior direito), ligar e desligar os interruptores <i>Sound</i>, <i>Music</i>,
 * <i>Vibrations</i> e <i>Dark mode</i>, e mudar o idioma em <i>Language</i>.
 * Todos os localizadores ficam nesta classe, para que a classe de testes
 * {@link UserStory6Test} não dependa da estrutura HTML.
 * </p>
 * <p>
 * Decisões de desenho resultantes da gravação no Selenium IDE:
 * </p>
 * <ul>
 *   <li>A roda dentada é o último botão do cabeçalho; o primeiro é o sino das notificações.</li>
 *   <li>O estado de cada interruptor é lido no atributo {@code aria-checked}
 *       ({@code "true"} = ligado, {@code "false"} = desligado).</li>
 *   <li>O aviso de cookies só aparece em sessões novas, por isso é aceite apenas se existir.</li>
 *   <li>Cada elemento é destacado a vermelho antes de ser usado, para a execução ser fácil
 *       de acompanhar.</li>
 * </ul>
 *
 * @author Carmen González (98455)
 */
public class UserStory6 {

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

        /** @return texto da opção no menu, em inglês */
        public String label() {
            return label;
        }

        private By state() {
            return By.xpath("//*[@id='settings-" + id + "-button']/descendant-or-self::*[@aria-checked]");
        }

        private By toggle() {
            return By.cssSelector("#settings-" + id + "-button .mdc-switch__icons");
        }
    }

    private static final Duration TIMEOUT = Duration.ofSeconds(30);
    private static final long HUMAN_PAUSE_MS = 800;

    // ---------------------------------------------------------------- localizadores

    /** Botão "Play vs robot" (localizador independente do idioma). */
    private static final By PLAY_VS_ROBOT_BUTTON =
            By.cssSelector(".w-100:nth-child(2) > .btn .flex-grow-1");

    /** Botão "Play vs robot" com o texto em inglês. */
    private static final By PLAY_VS_ROBOT_ENGLISH =
            By.xpath("//button[contains(., 'Play vs robot')]");

    /** Roda dentada no canto superior direito (último botão do cabeçalho). */
    private static final By SETTINGS_BUTTON =
            By.xpath("(//app-header-nav//*[contains(@class, 'mat-mdc-button-touch-target')])[last()]");

    /** Primeiro interruptor do menu, usado para saber se o menu está aberto. */
    private static final By SETTINGS_MENU = By.cssSelector("#settings-sound-button");

    /** Janela do menu <i>Settings</i>. */
    private static final By DIALOG = By.xpath("//mat-dialog-container");

    /** Botão X que fecha o menu. */
    private static final By CLOSE_BUTTON = By.cssSelector(".dialog-close .mat-mdc-button-touch-target");

    /** Opção <i>Language</i>, que abre a lista de idiomas. */
    private static final By LANGUAGE_BUTTON =
            By.xpath("//mat-dialog-container//*[contains(@class, 'mat-mdc-menu-trigger')]");

    /**
     * Botão que aceita o aviso de cookies. O site mostra dois avisos diferentes:
     * "Consent" (Google) e "We value your privacy" (botão "AGREE").
     */
    private static final By COOKIE_CONSENT_BUTTON = By.xpath(
            "//button[contains(@class, 'fc-cta-consent')"
            + " or translate(normalize-space(.), 'agre', 'AGRE') = 'AGREE']");

    // -------------------------------------------------------------------- estado

    private final WebDriver driver;
    private final WebDriverWait wait;

    /**
     * Cria o Page Object associado a um WebDriver.
     *
     * @param driver instância do WebDriver usada no teste
     */
    public UserStory6(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, TIMEOUT);
    }

    // ------------------------------------------------------------- navegação

    /**
     * Abre a página da Batalha Naval com o mesmo tamanho de janela do cenário Selenium IDE
     * e aceita o aviso de cookies se aparecer.
     */
    public void open() {
        driver.manage().window().setSize(new Dimension(724, 1029));
        driver.get(URL);
        wait.until(ExpectedConditions.visibilityOfElementLocated(PLAY_VS_ROBOT_BUTTON));
        sleep(3000);
        acceptCookiesIfAsked();
    }

    // -------------------------------------------------------------- menu Settings

    /** Abre o menu <i>Settings</i> (roda dentada) e espera pelos interruptores. */
    public void openSettings() {
        click(SETTINGS_BUTTON);
        visible(SETTINGS_MENU);
        pause();
    }

    /** Fecha o menu <i>Settings</i>, se estiver aberto. */
    public void closeSettings() {
        if (lastVisible(DIALOG) != null) {
            click(CLOSE_BUTTON);
        }
    }

    /**
     * Verifica se uma opção com o texto indicado existe no menu.
     *
     * @param label texto da opção, por exemplo {@code "Sound"}
     * @return {@code true} se a opção estiver visível
     */
    public boolean isOptionVisible(String label) {
        WebElement option = lastVisible(By.xpath("//*[normalize-space(text())='" + label + "']"));
        highlight(option);
        return option != null;
    }

    // -------------------------------------------------------------- interruptores

    /**
     * Indica se um interruptor está ligado.
     *
     * @param setting interruptor
     * @return {@code true} se estiver ligado ({@code aria-checked="true"})
     */
    public boolean isOn(Setting setting) {
        WebElement state = visibleOrPresent(setting.state());
        highlight(state);
        return "true".equals(state.getAttribute("aria-checked"));
    }

    /**
     * Muda o estado de um interruptor e espera que a mudança seja aplicada.
     *
     * @param setting interruptor
     */
    public void toggle(Setting setting) {
        boolean before = isOn(setting);
        click(setting.toggle());
        wait.until(d -> isOnQuietly(setting) != before);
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
    public void setAll(boolean on) {
        for (Setting setting : Setting.values()) {
            set(setting, on);
        }
    }

    // -------------------------------------------------------------------- idioma

    /**
     * Escolhe um idioma na lista <i>Language</i> e reabre o menu se ele fechar.
     *
     * @param language nome do idioma na lista, por exemplo {@code "Português"} ou {@code "English"}
     */
    public void chooseLanguage(String language) {
        if (lastVisible(DIALOG) == null) {
            openSettings(); // o menu pode ter fechado (por exemplo, por causa do aviso de cookies)
        }
        click(LANGUAGE_BUTTON);
        click(By.xpath("(//*[contains(@class, 'mat-mdc-menu-item')][contains(., '" + language + "')])[1]"));
        sleep(3000);
        wait.until(ExpectedConditions.visibilityOfElementLocated(PLAY_VS_ROBOT_BUTTON));
        if (lastVisible(DIALOG) == null) {
            openSettings();
        }
    }

    /**
     * Verifica se a página está em inglês.
     *
     * @return {@code true} se o botão "Play vs robot" estiver visível com o texto em inglês
     */
    public boolean isInEnglish() {
        try {
            highlight(visible(PLAY_VS_ROBOT_ENGLISH));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    // ------------------------------------------------------------ auxiliares

    private boolean isOnQuietly(Setting setting) {
        WebElement state = lastPresent(setting.state());
        return state != null && "true".equals(state.getAttribute("aria-checked"));
    }

    /**
     * Aceita o aviso de cookies, se aparecer. O aviso pode ser redesenhado pelo site
     * enquanto está a ser clicado, por isso tenta-se até três vezes.
     */
    private void acceptCookiesIfAsked() {
        for (int attempt = 1; attempt <= 3; attempt++) {
            WebElement consent = lastVisible(COOKIE_CONSENT_BUTTON);
            if (consent == null) {
                return;
            }
            try {
                clickElement(consent);
            } catch (StaleElementReferenceException e) {
                // o aviso foi redesenhado entretanto: volta a procurá-lo
            }
            sleep(500);
        }
    }

    /**
     * Clica num elemento, voltando a procurá-lo se a página o tiver redesenhado
     * entretanto ({@link StaleElementReferenceException}).
     *
     * @param locator localizador do elemento
     */
    private void click(By locator) {
        for (int attempt = 1; ; attempt++) {
            acceptCookiesIfAsked(); // o aviso pode aparecer a qualquer momento e tapar a página
            try {
                clickElement(wait.until(ExpectedConditions.elementToBeClickable(visible(locator))));
                return;
            } catch (StaleElementReferenceException e) {
                if (attempt == 3) {
                    throw e;
                }
                sleep(500);
            }
        }
    }

    private void clickElement(WebElement element) {
        highlight(element);
        try {
            element.click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        }
        pause();
    }

    private WebElement visible(By locator) {
        return wait.until(d -> lastVisible(locator));
    }

    private WebElement visibleOrPresent(By locator) {
        return wait.until(d -> lastPresent(locator));
    }

    private WebElement lastVisible(By locator) {
        WebElement last = null;
        for (WebElement e : driver.findElements(locator)) {
            try {
                if (e.isDisplayed()) {
                    last = e;
                }
            } catch (RuntimeException ignored) {
                // o elemento desapareceu entretanto
            }
        }
        return last;
    }

    private WebElement lastPresent(By locator) {
        var all = driver.findElements(locator);
        return all.isEmpty() ? null : all.get(all.size() - 1);
    }

    private void highlight(WebElement element) {
        if (element == null) {
            return;
        }
        JavascriptExecutor js = (JavascriptExecutor) driver;
        try {
            js.executeScript("arguments[0].style.outline='4px solid red';"
                    + "arguments[0].style.outlineOffset='2px';", element);
            pause();
            js.executeScript("arguments[0].style.outline='';", element);
        } catch (RuntimeException ignored) {
            // o destaque é apenas visual
        }
    }

    private void pause() {
        sleep(HUMAN_PAUSE_MS);
    }

    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
