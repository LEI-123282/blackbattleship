package iscteiul.ista.blackbattleship;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Page Object Class referente à User Story 14.
 * Encapsula os localizadores e operações para aceder e validar o ranking
 * (Leaderboard) de jogadores de Batalha Naval.
 */
public class UserStory14 {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By cookieConsentBtn = By.xpath("//button[contains(., 'Consent') or contains(., 'Accept') or contains(., 'Aceitar')]");
    private final By leaderboardLink = By.xpath("//a[contains(@href, 'leaderboard') or contains(., 'Leaderboard') or contains(., 'Ranking')]");
    private final By tabelaRankingLinhas = By.cssSelector("table tbody tr, .leaderboard-item");

    /**
     * Construtor da classe Page Object iscteiul.ista.blackbattleship.UserStory14.
     *
     * @param driver Instância do WebDriver utilizada na sessão de teste.
     */
    public UserStory14(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    /**
     * Aceita o banner de consentimento de cookies caso esteja visível.
     */
    public void aceitarCookiesSeNecessario() {
        try {
            WebElement btn = new WebDriverWait(driver, Duration.ofSeconds(3))
                    .until(ExpectedConditions.elementToBeClickable(cookieConsentBtn));
            btn.click();
        } catch (Exception ignored) {
        }
    }

    /**
     * Acede à página de classificações (Leaderboard) a partir do menu ou navegação direta.
     *
     * @throws InterruptedException Caso a pausa de carregamento seja interrompida.
     */
    public void abrirLeaderboard() throws InterruptedException {
        aceitarCookiesSeNecessario();
        try {
            wait.until(ExpectedConditions.elementToBeClickable(leaderboardLink)).click();
        } catch (Exception e) {
            driver.get("https://papergames.io/en/battleship/leaderboard");
        }
        Thread.sleep(1000);
    }

    /**
     * Obtém o número de entradas visíveis na tabela de classificação.
     *
     * @return Quantidade de jogadores listados no ranking.
     */
    public int obterTotalJogadoresNoRanking() {
        List<WebElement> linhas = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(tabelaRankingLinhas));
        return linhas.size();
    }
}