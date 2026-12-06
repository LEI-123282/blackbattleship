package iscteiul.ista.blackbattleship.experienciajogador.pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import org.openqa.selenium.support.FindBy;

import java.time.Duration;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$$x;

/**
 * Página-objeto (Page Object Class) da <b>US-22 — Compra de avatares, emojis e
 * multiplicadores na Loja (Shop)</b>, implementada com Selenide.
 * <p>
 * Corresponde ao cenário {@code UserStoryTest22} do ficheiro {@code TestSuite_98455.side}:
 * abrir a loja, entrar em cada categoria (Coins, Monsters, Emojis e Boosters) e verificar o
 * que cada uma apresenta. Todos os localizadores ficam nesta classe, para que a classe de
 * testes não dependa da estrutura HTML da página.
 * </p>
 * <p>
 * Segue o padrão <b>Page Factory</b>: os elementos fixos são campos anotados com
 * {@link FindBy}, inicializados pelo Selenide quando a página é criada com
 * {@code Selenide.open(url, UserStory22SelenidePage.class)}. Os elementos que dependem de um
 * texto (por exemplo, o nome da categoria) são procurados nos métodos.
 * </p>
 * <p>
 * Decisões de desenho:
 * </p>
 * <ul>
 *   <li>Nenhum botão de compra é clicado; os testes apenas verificam que existem.</li>
 *   <li>Os localizadores não dependem de preços, quantidades ou níveis concretos
 *       (por exemplo, um botão de preço é qualquer botão cujo texto é só um número).</li>
 *   <li>Num browser sem sessão, a loja só mostra os emojis e os boosters depois de existir
 *       uma conta, por isso há um método que cria uma conta de convidado.</li>
 *   <li>O comportamento comum (cookies, cliques, destaque a vermelho e pausas) está na
 *       classe base {@link BaseSelenidePage}.</li>
 * </ul>
 *
 * @author Carmen González (98455)
 */
public class UserStory22SelenidePage extends BaseSelenidePage {

    /** Endereço da loja. */
    public static final String URL = "https://papergames.io/en/shop";

    /** Página da Batalha Naval, usada para criar a conta de convidado. */
    private static final String BATTLESHIP_URL = "https://papergames.io/en/battleship";

    // ------------------------------------------------- elementos (Page Factory)

    /** Botões de compra de pacotes de moedas ("Get for USD …"). */
    @FindBy(xpath = "//button[contains(normalize-space(.), 'Get for')]")
    private ElementsCollection coinPackageButtons;

    /** Etiquetas de desconto dos pacotes de moedas ("… % discount"). */
    @FindBy(xpath = "//*[contains(normalize-space(.), '% discount')"
            + " and not(*[contains(normalize-space(.), '% discount')])]")
    private ElementsCollection discountLabels;

    /** Botões de preço em moedas: qualquer botão cujo texto é apenas um número. */
    @FindBy(xpath = "//button[normalize-space(.) != ''"
            + " and translate(normalize-space(.), '0123456789', '') = '']")
    private ElementsCollection coinPriceButtons;

    /** Etiquetas "Level N" dos monstros desbloqueados por nível (qualquer nível). */
    @FindBy(xpath = "//*[starts-with(normalize-space(text()), 'Level ')]")
    private ElementsCollection levelLabels;

    /** Botão "Play vs robot" da página da Batalha Naval. */
    @FindBy(css = ".w-100:nth-child(2) > .btn .flex-grow-1")
    private SelenideElement playVsRobotButton;

    /** Caixas de texto do nickname (janela "Who are you?"). */
    @FindBy(xpath = "//input[@placeholder='Nickname']")
    private ElementsCollection nicknameInputs;

    /** Mensagens que confirmam que o nickname foi aceite. */
    @FindBy(xpath = "//*[contains(text(), 'Nice choice')]")
    private ElementsCollection nicknameAcceptedMessages;

    /** Botões "Continue" da janela do nickname. */
    @FindBy(xpath = "//mat-dialog-container//button[contains(., 'Continue')]")
    private ElementsCollection nicknameContinueButtons;

    /** Botões "Abort game". */
    @FindBy(xpath = "//button[contains(., 'Abort game')]")
    private ElementsCollection abortGameButtons;

    /** Botões vermelhos que confirmam o abandono da partida. */
    @FindBy(xpath = "//button[contains(@class, 'btn-danger')]")
    private ElementsCollection confirmButtons;

    // --------------------------------------------------------------- navegação

    /**
     * Espera que a página inicial da loja carregue e aceita o aviso de cookies, se aparecer.
     *
     * @return esta página, para encadear chamadas
     */
    @Step("Esperar que a loja carregue")
    public UserStory22SelenidePage waitUntilReady() {
        withText("Coins").shouldBe(visible, TIMEOUT);
        waitForCookieNoticeAndAccept(); // o aviso aparece uns segundos depois da página
        return this;
    }

    /** Volta a abrir a página inicial da loja e espera que fique pronta. */
    @Step("Voltar à página inicial da loja")
    public void goToShop() {
        Selenide.open(URL);
        waitUntilReady();
    }

    /**
     * Cria uma conta de convidado, como faria um visitante novo: inicia uma partida contra
     * o robô, escolhe um nickname e aborta a partida. No fim, volta à página inicial da loja.
     *
     * @param nickname nickname do convidado
     */
    @Step("Criar uma conta de convidado com o nickname {nickname}")
    public void createGuestAccount(String nickname) {
        Selenide.open(BATTLESHIP_URL);
        playVsRobotButton.shouldBe(visible, TIMEOUT);
        Selenide.sleep(5000); // o site ignora o clique enquanto não termina a ligação ao servidor
        click(playVsRobotButton);

        SelenideElement input = lastVisible(nicknameInputs);
        if (isVisible(input, Duration.ofSeconds(8))) {
            setValueByJavaScript(input, nickname);
            lastVisible(nicknameAcceptedMessages).shouldBe(visible);
            click(lastVisible(nicknameContinueButtons));
        }

        click(lastVisible(abortGameButtons));
        click(lastVisible(confirmButtons));
        playVsRobotButton.shouldBe(visible, TIMEOUT);
        goToShop();
    }

    /**
     * Verifica se uma categoria aparece na página inicial da loja.
     *
     * @param category nome da categoria, por exemplo {@code "Monsters"}
     * @return {@code true} se a categoria estiver visível
     */
    @Step("Verificar que existe a categoria {category}")
    public boolean isCategoryVisible(String category) {
        return isVisible(withText(category));
    }

    /**
     * Abre uma categoria da loja.
     *
     * @param category nome da categoria, por exemplo {@code "Coins"}
     */
    @Step("Abrir a categoria {category}")
    public void openCategory(String category) {
        click(withText(category));
    }

    /**
     * Abre um separador da categoria Monsters.
     *
     * @param tab nome do separador: {@code "Premium"}, {@code "Veteran"} ou {@code "Owned"}
     */
    @Step("Abrir o separador {tab}")
    public void openTab(String tab) {
        click(containingText(tab));
        pause();
    }

    // ------------------------------------------------------------- verificações

    /**
     * Verifica se aparecem pacotes de moedas com botão de compra.
     *
     * @return {@code true} se existir pelo menos um botão "Get for …"
     */
    @Step("Verificar que existem pacotes de moedas")
    public boolean hasCoinPackages() {
        return isVisible(lastVisible(coinPackageButtons));
    }

    /**
     * Verifica se algum pacote de moedas tem desconto.
     *
     * @return {@code true} se existir uma etiqueta "… % discount"
     */
    @Step("Verificar que há pacotes com desconto")
    public boolean hasDiscount() {
        return isVisible(lastVisible(discountLabels));
    }

    /**
     * Verifica se um separador da categoria Monsters está visível.
     *
     * @param tab nome do separador
     * @return {@code true} se o separador estiver visível
     */
    @Step("Verificar que existe o separador {tab}")
    public boolean isTabVisible(String tab) {
        return isVisible(containingText(tab));
    }

    /**
     * Verifica se aparecem artigos com preço em moedas (monstros ou emojis).
     *
     * @return {@code true} se existir pelo menos um botão de preço
     */
    @Step("Verificar que há artigos com preço em moedas")
    public boolean hasItemsWithCoinPrice() {
        return isVisible(lastVisible(coinPriceButtons));
    }

    /**
     * Verifica se aparecem monstros desbloqueados por nível.
     *
     * @return {@code true} se existir pelo menos uma etiqueta "Level N"
     */
    @Step("Verificar que há monstros desbloqueados por nível")
    public boolean hasLevelLockedItems() {
        return isVisible(lastVisible(levelLabels));
    }

    /**
     * Verifica se um texto aparece na página (por exemplo, a descrição do booster).
     *
     * @param value texto a procurar
     * @return {@code true} se o texto estiver visível
     */
    @Step("Verificar que aparece o texto \"{value}\"")
    public boolean isTextVisible(String value) {
        return isVisible(containingText(value));
    }

    // -------------------------------------------------------------- auxiliares

    /**
     * Último elemento visível cujo texto é exatamente o indicado.
     *
     * @param value texto
     * @return elemento (procurado só quando for usado)
     */
    private static SelenideElement withText(String value) {
        return lastVisible($$x("//*[normalize-space(text())='" + value + "']"));
    }

    /**
     * Último elemento visível cujo texto contém o indicado.
     *
     * @param value texto
     * @return elemento (procurado só quando for usado)
     */
    private static SelenideElement containingText(String value) {
        return lastVisible($$x("//*[contains(text(), '" + value + "')]"));
    }
}
