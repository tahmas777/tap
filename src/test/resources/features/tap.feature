Feature: Tap.az Online Classifieds Platform
  As a user of tap.az
  I want to search, browse and interact with listings
  So that I can buy and sell items effectively

  Background:
    Given user opens "https://tap.az"


  #  Keyword search returns results

  @smoke @search
  Scenario: TC-01 - User searches for a product by keyword
    When  user searches for "iPhone"
    Then  search results page is displayed
    And   listing results are not empty
    And   listings contain keyword "iPhone"


  #  Category navigation

  @smoke @navigation
  Scenario: TC-02 - User navigates to Electronics category
    When  user opens category "elektronika"
    Then  the category page is loaded with title "elektronika"
    And   listing results are not empty


  #  Price filter

  @regression @filter
  Scenario: TC-03 - User filters listings by price range
    When  user opens category "elektronika"
    And   user applies price filter from "100" to "500"
    Then  listing results are not empty
