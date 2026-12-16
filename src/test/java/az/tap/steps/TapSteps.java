package az.tap.steps;

import az.tap.pages.HomePage;
import az.tap.utils.DriverManager;
import io.cucumber.java.After;
import io.cucumber.java.AfterAll;
import io.cucumber.java.Before;
import io.cucumber.java.en.*;
import org.junit.Assert;

public class TapSteps {

    private HomePage tapPage;


    @Before(order = 0)
    public void setUp() {
        tapPage = new HomePage();
    }


    @After
    public void returnToHomePage() {
        try {
            tapPage.openUrl("https://tap.az");
        } catch (Exception e) {
            System.out.println("WARN: Could not return to homepage: " + e.getMessage());
        }
    }


    @AfterAll
    public static void closeBrowser() {
        DriverManager.quitDriver();
    }



    @Given("user opens {string}")
    public void userOpens(String url) {
        tapPage.openUrl(url);
    }

    // ══════════════════════════════════════════════════════════
    // TC-01 – Search
    // ══════════════════════════════════════════════════════════

    @When("user searches for {string}")
    public void userSearchesFor(String keyword) {
        tapPage.searchFor(keyword);
    }

    @Then("search results page is displayed")
    public void searchResultsPageIsDisplayed() {
        Assert.assertTrue(
                "Not on search results page. URL: " + tapPage.getCurrentUrl(),
                tapPage.isOnSearchResultsPage());
    }

    @Then("listing results are not empty")
    public void listingResultsAreNotEmpty() {
        tapPage.debugPage();
        Assert.assertTrue(
                "No listing cards found. URL: " + tapPage.getCurrentUrl() +
                " | Title: " + tapPage.getPageTitle(),
                tapPage.hasListings());
    }

    @Then("listings contain keyword {string}")
    public void listingsContainKeyword(String keyword) {
        Assert.assertTrue(
                "No listings found containing keyword: " + keyword,
                tapPage.listingTitlesContain(keyword));
    }

    // ══════════════════════════════════════════════════════════
    // TC-02 – Category
    // ══════════════════════════════════════════════════════════

    @When("user opens category {string}")
    public void userOpensCategory(String categorySlug) {
        tapPage.openCategory(categorySlug);
    }

    @Then("the category page is loaded with title {string}")
    public void categoryPageIsLoadedWithTitle(String expectedTitle) {
        tapPage.debugPage();
        Assert.assertTrue(
                "Category page not loaded. Expected: " + expectedTitle +
                " | Actual title: " + tapPage.getPageTitle(),
                tapPage.isCategoryPageLoaded(expectedTitle));
    }

    // ══════════════════════════════════════════════════════════
    // TC-03 – Price filter
    // ══════════════════════════════════════════════════════════

    @When("user applies price filter from {string} to {string}")
    public void userAppliesPriceFilter(String min, String max) {
        tapPage.applyPriceFilter(min, max);
    }
}
