Feature: Event booking service
  Bookings belong to the customer linked to the logged-in account

  Background:
    Given an active event "Summer Hike" costs 150.00 per place and has room for 10 participants
    And the next booking number is "BK-ABCDEFGH"

  Scenario: Booking belongs to the customer of the logged-in account
    Given I am logged in as "anna", linked to the customer "Anna"
    When I book 2 places on the event
    Then the saved booking belongs to the customer "Anna"
    And the saved booking has number "BK-ABCDEFGH"
    And the saved booking has 2 places at a price of 300.00
    And the saved booking is confirmed

  Scenario: A booking creates an interim invoice
    Given I am logged in as "anna", linked to the customer "Anna"
    When I book 2 places on the event
    Then an interim invoice is saved for the booking
    And the invoice is addressed to "Anna"
    And the invoice has one item with quantity 2
    And the invoice gross total is 360.00

  Scenario: The customer receives a booking confirmation
    Given I am logged in as "anna", linked to the customer "Anna"
    When I book 2 places on the event
    Then a booking confirmation is sent to the customer

  Scenario: Account without a customer cannot book
    Given I am logged in as "anna" without a linked customer
    When I book 2 places on the event
    Then the booking is rejected with the message "Your account is not linked to a customer"
    And no booking, invoice or confirmation is saved

  Scenario: Not enough places left
    Given 9 places of the event are already booked
    When I book 2 places on the event
    Then the booking is rejected because not enough places are left
    And the user account is not looked up
    And no booking, invoice or confirmation is saved

  Scenario: Own bookings are listed
    Given I am logged in as "anna", linked to the customer "Anna"
    And a booking "BK-ABCDEFGH" of the customer "Anna" exists
    When I ask for my bookings
    Then my bookings contain exactly "BK-ABCDEFGH"

  Scenario: Own booking is found by number
    Given I am logged in as "anna", linked to the customer "Anna"
    And a booking "BK-ABCDEFGH" of the customer "Anna" exists
    When I look up the booking "BK-ABCDEFGH"
    Then the lookup returns the booking "BK-ABCDEFGH"

  Scenario: Booking of another customer is not found
    Given I am logged in as "anna", linked to the customer "Anna"
    And a booking "BK-OTHER123" of the customer "Bernd" exists
    When I look up the booking "BK-OTHER123"
    Then the lookup finds nothing
    And no booking data is prepared for display

  Scenario: Next booking is the soonest upcoming one
    Given I am logged in as "anna", linked to the customer "Anna"
    And "Anna" has these bookings
      | number   | days from now | status    |
      | BK-PAST  | -3            | CONFIRMED |
      | BK-CANC  | 2             | CANCELLED |
      | BK-NEXT  | 10            | CONFIRMED |
      | BK-LATER | 20            | OPTION    |
    When I ask for my next booking
    Then my next booking is "BK-NEXT"

  Scenario: No next booking when all are past or expired
    Given I am logged in as "anna", linked to the customer "Anna"
    And "Anna" has these bookings
      | number | days from now | status    |
      | BK-OLD | -1            | CONFIRMED |
      | BK-EXP | 5             | EXPIRED   |
    When I ask for my next booking
    Then I have no next booking

  Scenario: Next booking needs a linked customer
    Given I am logged in as "anna" without a linked customer
    When I ask for my next booking
    Then the booking is rejected with the message "Your account is not linked to a customer"