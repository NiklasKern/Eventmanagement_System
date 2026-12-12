Feature: Event mapper
  An event of the domain model is turned into a DTO for the pages.

  Scenario: All fields and nested objects are copied to the DTO
    Given the event "Summer Hike" in "Dornbirn", described as "A nice walk", costs 25.00 for 3 to 20 participants
    And the event has the status "ACTIVE"
    And the event is in the category "Hiking"
    And the event is organized by "Alpine Club", address "Street 1", email "a@b.at"
    And the event has one date starting in 10 days and lasting 3 hours
    When the event is mapped to a DTO
    Then the DTO has the id of the event
    And the DTO has the name "Summer Hike", the description "A nice walk" and the location "Dornbirn"
    And the DTO has the price 25.00 and allows 3 to 20 participants
    And the DTO has the status "ACTIVE"
    And the DTO has one date starting in 10 days and lasting 3 hours
    And the DTO has the category "Hiking" with the id of the category
    And the DTO has the organizer "Alpine Club", address "Street 1", email "a@b.at" with the id of the organizer

  Scenario: The status becomes plain text
    Given an event named "X" with the status "INACTIVE"
    When the event is mapped to a DTO
    Then the DTO has the status "INACTIVE"

  Scenario: Missing relations stay empty
    Given an event named "X" without status, category or organizer
    When the event is mapped to a DTO
    Then the DTO has no category, no organizer and no status