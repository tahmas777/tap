package az.tap.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.List;
import java.util.stream.Collectors;

public class HomePage extends BasePage {

    // ═════════════════════════════════════════════════════════
    // Navigation
    // ═════════════════════════════════════════════════════════

    public void open()          { openUrl("https://tap.az"); }
    public void openCategory(String slug) { openUrl("https://tap.az/elanlar/" + slug); }

    // ═════════════════════════════════════════════════════════
    // TC-01: Search
    // ═════════════════════════════════════════════════════════

    public void searchFor(String keyword) {
        openUrl("https://tap.az/elanlar?q%5Bkeywords%5D=" + keyword.replace(" ", "+"));
        waitForPageLoad();
    }

    public boolean isOnSearchResultsPage() {
        String url = getCurrentUrl().toLowerCase();
        return url.contains("keywords") || url.contains("elanlar");
    }

    public List<WebElement> getListingCards() {
        waitForPageLoad();
        printSourceSnippet("elanlar/", 2000);

        // Strategy 1: tap.az standard class
        List<WebElement> cards = driver.findElements(
                By.cssSelector(".products-i, li.products-i, .product_i"));
        if (!cards.isEmpty()) {
            System.out.println("INFO: Found " + cards.size() + " cards via .products-i");
            return cards;
        }

        // Strategy 2: product link class
        cards = driver.findElements(
                By.cssSelector("a.products-link, .products-i a, a[class*='product']"));
        if (!cards.isEmpty()) {
            System.out.println("INFO: Found " + cards.size() + " cards via product link class");
            return cards;
        }

        // Strategy 3: <a> tags matching product URL pattern /elanlar/{cat}/{slug}/{id}
        cards = driver.findElements(By.xpath("//a[contains(@href,'/elanlar/')]"))
                .stream()
                .filter(e -> {
                    String href = e.getAttribute("href");
                    return href != null && href.matches(".*/elanlar/.+/.+/\\d+/?$");
                })
                .collect(Collectors.toList());
        if (!cards.isEmpty()) {
            System.out.println("INFO: Found " + cards.size() + " cards via XPath href pattern");
            return cards;
        }

        // Strategy 4: any <a> ending in a numeric ID
        cards = driver.findElements(By.xpath("//a[contains(@href,'/elanlar/')]"))
                .stream()
                .filter(e -> {
                    String href = e.getAttribute("href");
                    return href != null && href.matches(".*/\\d{5,}/?$");
                })
                .collect(Collectors.toList());
        if (!cards.isEmpty()) {
            System.out.println("INFO: Found " + cards.size() + " cards via numeric ID href");
            return cards;
        }

        System.out.println("ERROR: No listing cards found!");
        return cards;
    }

    public boolean hasListings()              { return !getListingCards().isEmpty(); }

    public boolean listingTitlesContain(String keyword) {
        return getListingCards().stream().anyMatch(e ->
                e.getText().toLowerCase().contains(keyword.toLowerCase()));
    }

    // ═════════════════════════════════════════════════════════
    // TC-02: Category
    // ═════════════════════════════════════════════════════════

    public boolean isCategoryPageLoaded(String expected) {
        return getPageTitle().toLowerCase().contains(expected.toLowerCase())
                || getBodyText().toLowerCase().contains(expected.toLowerCase());
    }

    // ═════════════════════════════════════════════════════════
    // TC-03: Price filter
    // ═════════════════════════════════════════════════════════

    public void applyPriceFilter(String min, String max) {
        openUrl("https://tap.az/elanlar?q%5Bprice_from%5D=" + min
                + "&q%5Bprice_to%5D=" + max);
    }

    // ═════════════════════════════════════════════════════════
    // Debug helper
    // ═════════════════════════════════════════════════════════

    private void printSourceSnippet(String keyword, int chars) {
        try {
            String src = driver.getPageSource();
            int idx = src.indexOf(keyword);
            if (idx >= 0) {
                int from = Math.max(0, idx - 200);
                int to   = Math.min(src.length(), idx + chars);
                System.out.println("=== SOURCE snippet around '" + keyword + "' ===");
                System.out.println(src.substring(from, to));
                System.out.println("===============================================");
            } else {
                System.out.println("WARN: '" + keyword + "' not found in page source");
            }
        } catch (Exception e) {
            System.out.println("WARN: Could not print source: " + e.getMessage());
        }
    }
}
