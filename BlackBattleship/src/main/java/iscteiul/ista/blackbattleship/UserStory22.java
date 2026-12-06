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
 * Page Object Class da <b>US-22 — Compra de avatares, emojis e multiplicadores na Loja (Shop)</b>.
 * <p>
 * Implementa as operações do cenário {@code UserStoryTest22} do ficheiro
 * {@code TestSuite_98455.side}: abrir a loja, entrar em cada categoria
 * (Coins, Monsters, Emojis e Boosters) e verificar o que cada uma apresenta.
 * Todos os localizadores ficam nesta classe, para que a classe de testes
 * {@link UserStory22Test} não dependa da estrutura HTML.
 * </p>
 * <p>
 * Decisões de desenho:
 * </p>
 * <ul>
 *   <li>Nenhum botão de compra é clicado; os testes apenas verificam que existem.</li>
 *   <li>Os localizadores não dependem de preços, quantidades ou níveis concretos
 *       (por exemplo, um botão de preço é qualquer botão cujo texto é só um número).</li>
 *   <li>O aviso de cookies só aparece em sessões novas, por isso é aceite apenas se existir.</li>
 *   <li>Cada elemento é destacado a vermelho antes de ser usado, para a execução ser
 *       fácil de acompanhar.</li>
 * </ul>
 *
 * @author Carmen González (98455)
 */
public class UserStory22 {

    /** Endereço da loja. */
    public static final String URL = "https://papergames.io/en/shop";

    private static final Duration TIMEOUT = Duration.ofSeconds(30);
    private static final long HUMAN_PAUSE_MS = 800;

    // ---------------------------------------------------------------- localizadores

    /** Botão de compra de um pacote de moedas ("Get for USD …"). */
    private static final By COIN_PACKAGE_BUTTON =
            By.xpath("//button[contains(normalize-space(.), 'Get for')]");

    /** Etiqueta de desconto de um pacote de moedas ("… % discount"). */
    private static final By DISCOUNT_LABEL = By.xpath(
            "//*[contains(normalize-space(.), '% discount') and not(*[contains(normalize-space(.), '% discount')])]");

    /** Botão de preço em moedas: qualquer botão cujo texto é apenas um número. */
    private static final By COIN_PRICE_BUTTON = By.xpath(
            "//button[normalize-space(.) != '' and translate(normalize-space(.), '0123456789', '') = '']");

    /** Etiqueta "Level N" dos monstros desbloqueados por nível (qualquer nível). */
    private static final By LEVEL_LABEL =
            By.xpath("//*[starts-with(normalize-space(text()), 'Level ')]");

    /** Página da Batalha Naval, usada para criar a conta de convidado. */
    private static final String BATTLESHIP_URL = "https://papergames.io/en/battleship";

    /** Botão "Play vs robot". */
    private static final By PLAY_VS_ROBOT_BUTTON =
            By.cssSelector(".w-100:nth-child(2) > .btn .flex-grow-1");

    /** Caixa de texto do nickname (janela "Who are you?"). */
    private static final By NICKNAME_INPUT = By.xpath("//input[@placeholder='Nickname']");

    /** Mensagem que confirma que o nickname foi aceite. */
    private static final By NICKNAME_ACCEPTED = By.xpath("//*[contains(text(), 'Nice choice')]");

    /** Botão "Continue" da janela do nickname. */
    private static final By NICKNAME_CONTINUE_BUTTON =
            By.xpath("//mat-dialog-container//button[contains(., 'Continue')]");

    /** Botão "Abort game". */
    private static final By ABORT_GAME_BUTTON = By.xpath("//button[contains(., 'Abort game')]");

    /** Botão vermelho que confirma o abandono da partida. */
    private static final By CONFIRM_BUTTON = By.xpath("//button[contains(@class, 'btn-danger')]");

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
    public UserStory22(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, TIMEOUT);
    }

    // ------------------------------------------------------------- navegação

    /**
     * Abre a página inicial da loja com o mesmo tamanho de janela do cenário Selenium IDE
     * e aceita o aviso de cookies se aparecer.
     */
    public void open() {
        driver.manage().window().setSize(new Dimension(724, 1029));
        driver.get(URL);
        visible(text("Coins"));
        sleep(3000);
        acceptCookiesIfAsked();
    }

    /**
     * Cria uma conta de convidado, como faria um visitante novo: inicia uma partida contra
     * o robot, escolhe um nickname e aborta a partida. Num browser sem sessão, a loja só
     * mostra os emojis e os boosters depois de existir uma conta (mesmo de convidado).
     * No fim, volta à página inicial da loja.
     *
     * @param nickname nickname do convidado
     */
    public void createGuestAccount(String nickname) {
        driver.get(BATTLESHIP_URL);
        visible(PLAY_VS_ROBOT_BUTTON);
        sleep(5000); // o site ignora o clique enquanto não termina a ligação ao servidor
        click(PLAY_VS_ROBOT_BUTTON);

        WebElement input;
        try {
            input = new WebDriverWait(driver, Duration.ofSeconds(8)).until(d -> lastVisible(NICKNAME_INPUT));
        } catch (TimeoutException e) {
            input = null; // já existe uma conta: o nickname não foi pedido
        }
        if (input != null) {
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].focus(); arguments[0].value = arguments[1];"
                            + "arguments[0].dispatchEvent(new Event('input', {bubbles: true}));"
                            + "arguments[0].dispatchEvent(new Event('change', {bubbles: true}));",
                    input, nickname);
            visible(NICKNAME_ACCEPTED);
            click(NICKNAME_CONTINUE_BUTTON);
        }

        click(ABORT_GAME_BUTTON);
        click(CONFIRM_BUTTON);
        visible(PLAY_VS_ROBOT_BUTTON);
        open();
    }

    /**
     * Verifica se uma categoria aparece na página inicial da loja.
     *
     * @param category nome da categoria, por exemplo {@code "Monsters"}
     * @return {@code true} se a categoria estiver visível
     */
    public boolean isCategoryVisible(String category) {
        return isVisible(text(category));
    }

    /**
     * Abre uma categoria da loja.
     *
     * @param category nome da categoria, por exemplo {@code "Coins"}
     */
    public void openCategory(String category) {
        click(text(category));
    }

    /**
     * Abre um separador da categoria Monsters.
     *
     * @param tab nome do separador: {@code "Premium"}, {@code "Veteran"} ou {@code "Owned"}
     */
    public void openTab(String tab) {
        click(containsText(tab));
        pause();
    }

    // ------------------------------------------------------------- verificações

    /**
     * Verifica se aparecem pacotes de moedas com botão de compra.
     *
     * @return {@code true} se existir pelo menos um botão "Get for …"
     */
    public boolean hasCoinPackages() {
        return isVisible(COIN_PACKAGE_BUTTON);
    }

    /**
     * Verifica se algum pacote de moedas tem desconto.
     *
     * @return {@code true} se existir uma etiqueta "… % discount"
     */
    public boolean hasDiscount() {
        return isVisible(DISCOUNT_LABEL);
    }

    /**
     * Verifica se um separador da categoria Monsters está visível.
     *
     * @param tab nome do separador
     * @return {@code true} se o separador estiver visível
     */
    public boolean isTabVisible(String tab) {
        return isVisible(containsText(tab));
    }

    /**
     * Verifica se aparecem artigos com preço em moedas (monstros ou emojis).
     *
     * @return {@code true} se existir pelo menos um botão de preço
     */
    public boolean hasItemsWithCoinPrice() {
        return isVisible(COIN_PRICE_BUTTON);
    }

    /**
     * Verifica se aparecem monstros desbloqueados por nível.
     *
     * @return {@code true} se existir pelo menos uma etiqueta "Level N"
     */
    public boolean hasLevelLockedItems() {
        return isVisible(LEVEL_LABEL);
    }

    /**
     * Verifica se um texto aparece na página (por exemplo, a descrição do booster).
     *
     * @param value texto a procurar
     * @return {@code true} se o texto estiver visível
     */
    public boolean isTextVisible(String value) {
        return isVisible(containsText(value));
    }

    // ------------------------------------------------------------ auxiliares

    private static By text(String value) {
        return By.xpath("//*[normalize-space(text())='" + value + "']");
    }

    private static By containsText(String value) {
        return By.xpath("//*[contains(text(), '" + value + "')]");
    }

    private boolean isVisible(By locator) {
        try {
            highlight(visible(locator));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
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
