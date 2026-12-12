Feature: Invoice service
  Customers preview, review, change and confirm the invoices of their own bookings.

  Background:
    Given the invoice event "Summer Hike" costs 150.00 and has one date on 1 May 2027 from 09:00 to 17:00

  # Preview

  Scenario: A group booking preview calculates the totals for all places
    Given the account "anna" is linked to the customer "Anna"
    When I preview the invoice for "Summer Hike" as a group booking of 3 places paying by card
    Then the invoice has no id and is paid by card and billed to "Anna"
    And the invoice status is "INTERM"
    And the invoice has one item with 3 places, a VAT rate of 20 percent and the description "Summer Hike (01.05.2027, 09:00 – 01.05.2027, 17:00)"
    And the invoice totals are net 450.00, VAT 90.00, gross 540.00, advance payment 162.00 and remaining 378.00
    And no invoice is saved

  Scenario: An individual booking preview ignores the places and needs no date
    Given the account "anna" is linked to the customer "Anna"
    When I preview the invoice for "Summer Hike" as an individual booking of 7 places without a date
    Then the invoice has one item with 1 place, a VAT rate of 20 percent and the description "Summer Hike"
    And the gross total is 180.00

  Scenario: A preview for an unknown event is rejected
    When I preview the invoice for an unknown event with an empty booking form
    Then the invoice request fails with "EventNotFoundException"

  Scenario: A preview for an account without a customer is rejected
    Given the account "anna" is not linked to a customer
    When I preview the invoice for "Summer Hike" with an empty booking form
    Then the invoice request fails with "CustomerNotFoundException" and the message "Your account is not linked to a customer"

  # Opening an invoice

  Scenario: A customer opens an own invoice
    Given the account "anna" is linked to the customer "Anna"
    And an interim invoice "INV-1" exists for a booking of the customer "Anna"
    When I open the invoice "INV-1"
    Then the invoice is the invoice "INV-1"
    And the gross total is 240.00
    And the invoice is editable

  Scenario: An unknown invoice is not found
    Given no invoice "INV-9" exists
    When I open the invoice "INV-9"
    Then the invoice request fails with "InvoiceNotFoundException"

  Scenario: The invoice of another customer is not found
    Given the account "anna" is linked to the customer "Anna"
    And an interim invoice "INV-1" exists for a booking of the customer "Bernd"
    When I open the invoice "INV-1"
    Then the invoice request fails with "InvoiceNotFoundException"

  Scenario: An account without a customer finds no invoice
    Given the account "anna" is not linked to a customer
    And an interim invoice "INV-1" exists
    When I open the invoice "INV-1"
    Then the invoice request fails with "InvoiceNotFoundException"
    And the booking is not looked up

  # Invoice of a booking

  Scenario: The invoice of a booking is found by the booking
    Given an interim invoice "INV-1" exists
    And the invoice "INV-1" belongs to the booking "B-1"
    When I open the invoice for the booking "B-1"
    Then the invoice status is "INTERM"

  Scenario: A booking without an invoice is rejected
    Given no invoice exists for the booking "B-2"
    When I open the invoice for the booking "B-2"
    Then the invoice request fails with "InvoiceNotFoundException"

  # Review

  Scenario: The review contains the invoice, the booking and the event
    Given the account "anna" is linked to the customer "Anna"
    And an interim invoice "INV-1" exists for a booking of the customer "Anna"
    When I open the review of the invoice "INV-1"
    Then the review contains the invoice "INV-1", the booking DTO and the event DTO

  Scenario: A review without a booking is not found
    Given the account "anna" is linked to the customer "Anna"
    And an interim invoice "INV-1" exists
    When I open the review of the invoice "INV-1"
    Then the invoice request fails with "InvoiceNotFoundException"

  Scenario: The review of another customer's invoice is not found
    Given the account "anna" is linked to the customer "Anna"
    And an interim invoice "INV-1" exists for a booking of the customer "Bernd"
    When I open the review of the invoice "INV-1"
    Then the invoice request fails with "InvoiceNotFoundException"
    And the booking DTO is not created

  # Requesting changes

  Scenario: Changes to address and payment are saved and the prices stay as booked
    Given the account "anna" is linked to the customer "Anna"
    And an interim invoice "INV-1" exists for a booking of the customer "Anna"
    And I want the invoice data changed to the name " Firma GmbH ", the address "Hauptplatz 1", the email "office@firma.at" and the payment method "CARD"
    When I request the changes for the invoice "INV-1"
    Then the saved invoice is billed to "Firma GmbH" and paid by "CARD"
    And the saved invoice keeps its single item of 2 places at 100.00 each
    And the gross total is 240.00
    And the advance payment is 72.00

  Scenario: Changes to another customer's invoice are rejected
    Given the account "anna" is linked to the customer "Anna"
    And an interim invoice "INV-1" exists for a booking of the customer "Bernd"
    And I want the invoice data changed to the name " Firma GmbH ", the address "Hauptplatz 1", the email "office@firma.at" and the payment method "CARD"
    When I request the changes for the invoice "INV-1"
    Then the invoice request fails with "InvoiceNotFoundException"
    And no invoice is saved

  Scenario: A confirmed invoice cannot be changed
    Given the account "anna" is linked to the customer "Anna"
    And an interim invoice "INV-1" exists for a booking of the customer "Anna"
    And the invoice "INV-1" is already confirmed
    And I want the invoice data changed to the name " Firma GmbH ", the address "Hauptplatz 1", the email "office@firma.at" and the payment method "CARD"
    When I request the changes for the invoice "INV-1"
    Then the invoice request fails with "InvoiceNotEditableException"
    And no invoice is saved

  # Confirming

  Scenario: Confirming saves the invoice as final
    Given the account "anna" is linked to the customer "Anna"
    And an interim invoice "INV-1" exists for a booking of the customer "Anna"
    When I confirm the invoice "INV-1"
    Then the invoice status is "FINAL"
    And the invoice is not editable

  Scenario: Confirming another customer's invoice is rejected
    Given the account "anna" is linked to the customer "Anna"
    And an interim invoice "INV-1" exists for a booking of the customer "Bernd"
    When I confirm the invoice "INV-1"
    Then the invoice request fails with "InvoiceNotFoundException"
    And no invoice is saved

  Scenario: Confirming an unknown invoice is rejected
    Given no invoice "INV-9" exists
    When I confirm the invoice "INV-9"
    Then the invoice request fails with "InvoiceNotFoundException"

  # Confirming with changes

  Scenario: Confirming with changes saves the changes and the final invoice in one save
    Given the account "anna" is linked to the customer "Anna"
    And an interim invoice "INV-1" exists for a booking of the customer "Anna"
    And I want the invoice data changed to the name " Firma GmbH ", the address "Hauptplatz 1", the email "office@firma.at" and the payment method "CARD"
    When I confirm the invoice "INV-1" with the changes
    Then the invoice is saved exactly once
    And the invoice status is "FINAL"
    And the invoice is billed to "Firma GmbH"
    And the gross total is 240.00

  Scenario: Confirming another customer's invoice with changes is rejected
    Given the account "anna" is linked to the customer "Anna"
    And an interim invoice "INV-1" exists for a booking of the customer "Bernd"
    And I want the invoice data changed to the name " Firma GmbH ", the address "Hauptplatz 1", the email "office@firma.at" and the payment method "CARD"
    When I confirm the invoice "INV-1" with the changes
    Then the invoice request fails with "InvoiceNotFoundException"
    And no invoice is saved

  Scenario: A confirmed invoice cannot be confirmed with changes
    Given the account "anna" is linked to the customer "Anna"
    And an interim invoice "INV-1" exists for a booking of the customer "Anna"
    And the invoice "INV-1" is already confirmed
    And I want the invoice data changed to the name " Firma GmbH ", the address "Hauptplatz 1", the email "office@firma.at" and the payment method "CARD"
    When I confirm the invoice "INV-1" with the changes
    Then the invoice request fails with "InvoiceNotEditableException"
    And no invoice is saved

  # Prefilling the change form

  Scenario: The change form is prefilled with the current values
    Given an interim invoice "INV-1" exists
    When I prefill the invoice form from the invoice "INV-1"
    Then the form has the name "Anna", the email "anna@example.com" and the payment method "CARD"