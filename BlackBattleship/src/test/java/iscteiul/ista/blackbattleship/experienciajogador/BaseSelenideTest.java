package iscteiul.ista.blackbattleship.experienciajogador;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.logevents.SelenideLogger;
import io.qameta.allure.Epic;
import io.qameta.allure.selenide.AllureSelenide;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;

import static com.codeborne.selenide.Selenide.closeWebDriver;

/**
 * Classe base das classes de teste da suite <b>Experiência do Jogador</b>.
 * <p>
 * Reúne a configuração comum a todos os testes Selenide da suite:
 * </p>
 * <ul>
 *   <li>browser Chrome, tamanho de janela por omissão e tempo máximo de espera de 30 segundos;</li>
 *   <li>registo do listener {@link AllureSelenide}, que acrescenta ao relatório Allure cada
 *       ação do Selenide e uma captura de ecrã quando um teste falha;</li>
 *   <li>fecho do browser no fim de cada teste, para que cada teste comece num Chrome novo,
 *       com um perfil vazio, e não dependa dos outros.</li>
 * </ul>
 * <p>
 * Os resultados de cada execução ficam em {@code target/allure-results} (ver
 * {@code src/test/resources/allure.properties}).
 * </p>
 *
 * @author Carmen González (98455)
 */
@Epic("Suite Experiência do Jogador")
public abstract class BaseSelenideTest {

    /** Nickname usado se o site o pedir ao iniciar uma partida. */
    protected static final String NICKNAME = "Tester98455";

    /** Nome do listener do Allure registado no Selenide. */
    private static final String ALLURE_LISTENER = "AllureSelenide";

    /**
     * Configura o Selenide e o Allure antes dos testes de cada classe. As subclasses podem
     * mudar o tamanho da janela no seu próprio método {@code @BeforeAll}, que corre depois deste.
     */
    @BeforeAll
    static void configureSelenide() {
        Configuration.browser = "chrome";
        Configuration.browserSize = "1440x900";
        Configuration.timeout = 30_000; // tempo máximo de espera por um elemento (ms)
        SelenideLogger.addListener(ALLURE_LISTENER,
                new AllureSelenide().screenshots(true).savePageSource(false));
    }

    /** Fecha o browser no fim de cada teste, terminando também qualquer partida aberta. */
    @AfterEach
    void closeBrowser() {
        closeWebDriver();
    }

    /** Remove o listener do Allure no fim dos testes de cada classe. */
    @AfterAll
    static void removeAllureListener() {
        SelenideLogger.removeListener(ALLURE_LISTENER);
    }
}
