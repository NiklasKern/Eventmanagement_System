Feature: Customer service
  As a logged-in user
  I want to see my customer data
  So that I can book events for myself

  Scenario: Logged-in user gets the customer linked to their account
    Given the customer "Anna" exists
    And the user "anna" is logged in with the customer "Anna" linked
    When "anna" asks for their own customer
    Then the customer "Anna" is returned

  Scenario: Account without a linked customer is rejected
    Given the user "anna" is logged in without a linked customer
    When "anna" asks for their own customer
    Then the customer request is rejected with the message "Your account is not linked to a customer"

  Scenario: Unknown user is an error
    Given no account exists for the user "ghost"
    When "ghost" asks for their own customer
    Then the customer request fails with an internal error

  Scenario: List all customers
    Given the customer "Anna" exists
    When I list all customers
    Then the customer list contains exactly "Anna"