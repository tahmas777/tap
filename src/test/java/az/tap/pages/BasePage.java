package az.tap.pages;

import az.tap.utils.ConfigReader;
import az.tap.utils.DriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.*;

import java.time.Duration;
import java.util.List;

public class BasePage {

    protected WebDriver driver;
    protected WebDriverWait wait;

    private static final int EXPLICIT_WAIT =
            Integer.parseInt(ConfigReader.get("explicit.wait", "20"));

    public BasePage() {
        this.driver = DriverManager.getDriver();
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(EXPLICIT_WAIT));
        PageFactory.initElements(driver, this);
    }

    // ── Navigation ────────────────────────────────────────────

    public void openUrl(String url) {
        driver.get(url);
        waitForPageLoad();
    }

    protected void waitForPageLoad() {
        new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(ExpectedConditions.jsReturnsValue(
                        "return document.readyState === 'complete'"));
    }



    public WebElement waitForClick(By locator) {
        WebDriverWait w = new WebDriverWait(driver, Duration.ofSeconds(EXPLICIT_WAIT));
        return w.until(ExpectedConditions.elementToBeClickable(locator));
    }

    public WebElement waitForClick(WebElement element) {
        WebDriverWait w = new WebDriverWait(driver, Duration.ofSeconds(EXPLICIT_WAIT));
        return w.until(ExpectedConditions.elementToBeClickable(element));
    }


    protected WebElement waitVisible(By locator) {
        return new WebDriverWait(driver, Duration.ofSeconds(EXPLICIT_WAIT))
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    // ── Presence check (short timeout) ───────────────────────

    protected boolean isElementPresent(By locator) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.visibilityOfElementLocated(locator));
            return true;
        } catch (TimeoutException e) { return false; }
    }

    // ── Click with JS fallback ────────────────────────────────

    protected void click(By locator) {
        WebElement el = waitForClick(locator);
        scrollToElement(el);
        try {
            el.click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
        }
    }

    protected void click(WebElement el) {
        waitForClick(el);
        scrollToElement(el);
        try {
            el.click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
        }
    }

    // ── Type ──────────────────────────────────────────────────

    protected void type(By locator, String text) {
        WebElement el = waitForClick(locator);
        el.clear();
        el.sendKeys(text);
    }

    // ── Scroll ────────────────────────────────────────────────

    protected void scrollToElement(WebElement el) {
        ((JavascriptExecutor) driver)
                .executeScript("arguments[0].scrollIntoView({block:'center'});", el);
        try { Thread.sleep(300); } catch (InterruptedException ignored) {}
    }

    // ── Getters ───────────────────────────────────────────────

    public String getCurrentUrl() { return driver.getCurrentUrl(); }
    public String getPageTitle()  { return driver.getTitle(); }
    public String getBodyText()   { return driver.findElement(By.tagName("body")).getText(); }

    public void debugPage() {
        System.out.println("URL   : " + getCurrentUrl());
        System.out.println("TITLE : " + getPageTitle());
    }
}
