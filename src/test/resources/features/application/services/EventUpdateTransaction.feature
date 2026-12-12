Feature: Event update transaction
  Updating an event must not break the bookings that already exist.

  Background:
    Given the stored event "Summer Hike" has room for 20 participants and one date

  Scenario: A maximum below the places booked for a date is rejected
    Given 12 places are booked for that date
    When the update transaction changes "Summer Hike" to a maximum of 10 participants and keeps the date
    Then the update is rejected with "MaxParticipantsBelowBookedPlacesException" and a message containing "12"
    And the update is not saved

  Scenario: A maximum equal to the booked places is allowed
    Given 10 places are booked for that date
    When the update transaction changes "Summer Hike" to a maximum of 10 participants and keeps the date
    Then the update succeeds with a maximum of 10 participants

  Scenario: A date with active bookings cannot be removed
    Given that date has active bookings
    When the update transaction replaces the date of "Summer Hike" with a new date
    Then the update is rejected with "EventDateHasBookingsException"
    And the update is not saved