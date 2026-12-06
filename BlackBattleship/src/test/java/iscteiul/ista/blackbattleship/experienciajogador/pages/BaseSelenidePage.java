package iscteiul.ista.blackbattleship.experienciajogador.pages;

import com.codeborne.selenide.ClickOptions;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.ex.UIAssertionError;
import org.openqa.selenium.WebDriverException;

import java.time.Duration;

import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.CollectionCondition.sizeGreaterThan;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$$x;

/**
 * Classe base das páginas-objeto da suite <b>Experiência do Jogador</b>.
 * <p>
 * Reúne o comportamento comum a todas as páginas do papergames.io, para não ser repetido
 * em cada página-objeto:
 * </p>
 * <ul>
 *   <li>aceitar o aviso de cookies, que pode aparecer a qualquer momento e em duas versões
 *       ("Consent" do Google e "We value your privacy" com o botão "AGREE");</li>
 *   <li>clicar num elemento, recorrendo a um clique por JavaScript se um anúncio estiver por cima;</li>
 *   <li>destacar cada elemento com uma moldura vermelha antes de o usar, para a execução ser
 *       fácil de acompanhar (por exemplo, no vídeo);</li>
 *   <li>pausas entre ações, para a execução se assemelhar à de um utilizador humano.</li>
 * </ul>
 *
 * @author Carmen González (98455)
 */
public abstract class BaseSelenidePage {

    /** Pausa entre ações, para a execução se assemelhar à de um utilizador humano. */
    protected static final long HUMAN_PAUSE_MS = 800;

    /** Tempo máximo de espera por um elemento nas verificações. */
    protected static final Duration TIMEOUT = Duration.ofSeconds(30);

    /** Botões que aceitam o aviso de cookies (as duas versões do aviso). */
    private static final String COOKIE_CONSENT_XPATH = "//button[contains(@class, 'fc-cta-consent')"
            + " or translate(normalize-space(.), 'agre', 'AGRE') = 'AGREE']";

    /** Tempo máximo de espera pelo aparecimento do aviso de cookies depois de abrir a página. */
    private static final Duration COOKIE_NOTICE_TIMEOUT = Duration.ofSeconds(10);

    /** Tempo máximo de espera pelo fecho do aviso de cookies depois de aceitar. */
    private static final Duration COOKIE_CLOSE_TIMEOUT = Duration.ofSeconds(10);

    /** Indica se o aviso de cookies já foi tratado neste browser (só aparece uma vez). */
    private boolean cookieNoticeHandled;

    /**
     * Espera (até 10 segundos) que o aviso de cookies apareça e aceita-o. Usa-se logo
     * depois de abrir a página, porque o aviso aparece alguns segundos depois do resto
     * da página e tapa tudo o que está por trás. Num browser novo o aviso aparece só uma
     * vez, por isso nas aberturas seguintes já não se espera por ele.
     */
    protected void waitForCookieNoticeAndAccept() {
        if (!cookieNoticeHandled) {
            try {
                $$x(COOKIE_CONSENT_XPATH).filter(visible).shouldHave(sizeGreaterThan(0), COOKIE_NOTICE_TIMEOUT);
            } catch (UIAssertionError e) {
                // o aviso não apareceu neste browser
            }
            cookieNoticeHandled = true;
        }
        acceptCookiesIfAsked();
    }

    /**
     * Aceita o aviso de cookies, se estiver visível, e espera que a janela do aviso feche
     * antes de continuar, para não tapar o que o teste vai fazer a seguir. Não espera pelo
     * aparecimento do aviso: se ele não existir, continua logo.
     */
    protected void acceptCookiesIfAsked() {
        ElementsCollection consent = $$x(COOKIE_CONSENT_XPATH).filter(visible);
        if (consent.isEmpty()) {
            return;
        }
        for (int attempt = 1; attempt <= 3 && !consent.isEmpty(); attempt++) {
            try {
                if (attempt == 1) {
                    consent.first().click(); // clique normal, como um utilizador
                } else {
                    consent.first().click(ClickOptions.usingJavaScript()); // alternativa por JavaScript
                }
                consent.shouldHave(size(0), COOKIE_CLOSE_TIMEOUT); // esperar que o aviso feche
            } catch (UIAssertionError | WebDriverException ignored) {
                // o aviso não fechou ou foi redesenhado entretanto: tenta outra vez
            }
        }
        if (consent.isEmpty()) {
            cookieNoticeHandled = true;
        }
        Selenide.sleep(500); // deixar terminar a animação de fecho
    }

    /**
     * Aceita os cookies se for preciso, destaca o elemento e clica nele. Se outro elemento
     * (por exemplo, um anúncio) estiver por cima, o clique é feito por JavaScript.
     *
     * @param element elemento a clicar
     */
    protected void click(SelenideElement element) {
        acceptCookiesIfAsked(); // o aviso pode aparecer a qualquer momento e tapar a página
        highlight(element.shouldBe(visible));
        try {
            element.click();
        } catch (UIAssertionError | WebDriverException e) {
            element.click(ClickOptions.usingJavaScript());
        }
        pause();
    }

    /**
     * Verifica se um elemento fica visível dentro do tempo indicado e, se ficar, destaca-o.
     *
     * @param element elemento a verificar
     * @param timeout tempo máximo de espera
     * @return {@code true} se o elemento ficou visível
     */
    protected boolean isVisible(SelenideElement element, Duration timeout) {
        acceptCookiesIfAsked(); // o aviso pode ter aparecido entretanto e tapar a página
        try {
            highlight(element.shouldBe(visible, timeout));
            return true;
        } catch (UIAssertionError e) {
            return false;
        }
    }

    /**
     * Verifica se um elemento fica visível em 30 segundos e, se ficar, destaca-o.
     *
     * @param element elemento a verificar
     * @return {@code true} se o elemento ficou visível
     */
    protected boolean isVisible(SelenideElement element) {
        return isVisible(element, TIMEOUT);
    }

    /**
     * Devolve o último elemento visível de uma coleção (o da janela mais recente).
     * O elemento só é procurado quando for usado.
     *
     * @param elements coleção de elementos
     * @return último elemento visível
     */
    protected static SelenideElement lastVisible(ElementsCollection elements) {
        return elements.filter(visible).last();
    }

    /**
     * Escreve um valor numa caixa de texto por JavaScript e avisa o site da alteração.
     * Usa-se nas caixas em que a escrita normal nem sempre é registada pelo site.
     *
     * @param input caixa de texto
     * @param value valor a escrever
     */
    protected void setValueByJavaScript(SelenideElement input, String value) {
        highlight(input.shouldBe(visible));
        Selenide.executeJavaScript(
                "arguments[0].focus(); arguments[0].value = arguments[1];"
                        + "arguments[0].dispatchEvent(new Event('input', {bubbles: true}));"
                        + "arguments[0].dispatchEvent(new Event('change', {bubbles: true}));"
                        + "arguments[0].blur();",
                input.toWebElement(), value);
        pause();
    }

    /**
     * Destaca um elemento com uma moldura vermelha durante uns instantes e retira-a depois.
     *
     * @param element elemento a destacar
     */
    protected void highlight(SelenideElement element) {
        try {
            Selenide.executeJavaScript("arguments[0].style.outline='4px solid red';"
                    + "arguments[0].style.outlineOffset='2px';", element.toWebElement());
            pause();
            Selenide.executeJavaScript("arguments[0].style.outline='';", element.toWebElement());
        } catch (RuntimeException ignored) {
            // o destaque é apenas visual: uma falha aqui não afeta o teste
        }
    }

    /** Pausa a execução para simular o ritmo de um utilizador humano. */
    protected void pause() {
        Selenide.sleep(HUMAN_PAUSE_MS);
    }
}
