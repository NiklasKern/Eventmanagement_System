Feature: Event cancel transaction
  Cancelling an event cancels its active bookings and collects the customers to notify.

  Scenario: Cancelling an event with bookings cancels all of them and lists each customer once
    Given the stored event "Summer Hike" is active
    And the customer "Anna" has 2 active bookings for it
    And the customer "Bernd" has 1 active booking for it
    When the cancel transaction runs for "Summer Hike"
    Then the stored event is cancelled
    And all 3 bookings are cancelled today
    And the customers to notify are "Anna" and "Bernd"
    And the stored event is saved once
    And 3 bookings are saved

  Scenario: An event without bookings is cancelled and nobody is to be notified
    Given the stored event "Summer Hike" is active
    When the cancel transaction runs for "Summer Hike"
    Then the stored event is cancelled
    And nobody is to be notified
    And no booking is saved

  Scenario: An unknown event is rejected
    Given no event exists for the id
    When the cancel transaction runs for an unknown event
    Then it fails with "EventNotFoundException"
    And the stored event is not saved
    And the bookings are not touched

  Scenario: An already cancelled event is rejected
    Given the stored event "Summer Hike" is already cancelled
    When the cancel transaction runs for "Summer Hike"
    Then it fails with "EventAlreadyCancelledException"
    And the stored event is not saved
    And the bookings are not touched