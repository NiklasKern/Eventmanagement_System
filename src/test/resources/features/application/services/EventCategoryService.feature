Feature: Event category service
  As an organizer
  I want to manage event categories
  So that events can be sorted into categories

  Scenario: List all categories
    Given the category "Hiking" exists
    When I list all categories
    Then I get the category "Hiking"

  Scenario: Save a new category with spaces removed
    Given no category named "Climbing" exists
    When I add the category "  Climbing  "
    Then the category "Climbing" is saved

  Scenario: Reject a duplicate name
    Given the category "Hiking" exists
    When I add the category "Hiking"
    Then I get the error "category already exists"
    And nothing is saved

  Scenario: Duplicate check ignores spaces
    Given the category "Hiking" exists
    When I add the category "Hiking "
    Then I get the error "category already exists"
    And nothing is saved