package cucumber.application.services;

import at.fhv.eventmangement.application.dto.CustomerDto;
import at.fhv.eventmangement.application.mappers.CustomerMapper;
import at.fhv.eventmangement.application.services.impl.CustomerServiceImpl;
import at.fhv.eventmangement.domain.exceptions.CustomerNotFoundException;
import at.fhv.eventmangement.domain.model.ContactInfo;
import at.fhv.eventmangement.domain.model.Customer;
import at.fhv.eventmangement.domain.model.UserAccount;
import at.fhv.eventmangement.domain.repositories.CustomerRepository;
import at.fhv.eventmangement.domain.repositories.UserAccountRepository;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class CustomerServiceTest {

    private final CustomerRepository customerRepository = mock(CustomerRepository.class);
    private final UserAccountRepository userAccountRepository = mock(UserAccountRepository.class);
    private final CustomerMapper customerMapper = mock(CustomerMapper.class);
    private final CustomerServiceImpl service =
            new CustomerServiceImpl(customerRepository, userAccountRepository, customerMapper);

    private final Map<String, Customer> customers = new HashMap<>();
    private final Map<String, CustomerDto> dtos = new HashMap<>();

    private CustomerDto current;
    private List<CustomerDto> all;
    private Exception error;

    @Given("the customer {string} exists")
    public void theCustomerExists(String name) {
        Customer customer = Customer.builder()
                .id(UUID.randomUUID())
                .contactInfo(new ContactInfo(name, "Street 1", name.toLowerCase() + "@test.com"))
                .build();
        CustomerDto dto = mock(CustomerDto.class);
        customers.put(name, customer);
        dtos.put(name, dto);
        when(customerMapper.toDto(customer)).thenReturn(dto);
        when(customerRepository.findAll()).thenReturn(List.copyOf(customers.values()));
    }

    @Given("the user {string} is logged in with the customer {string} linked")
    public void userWithCustomer(String username, String customerName) {
        loggedIn(username, customers.get(customerName));
    }

    @Given("the user {string} is logged in without a linked customer")
    public void userWithoutCustomer(String username) {
        loggedIn(username, null);
    }

    @Given("no account exists for the user {string}")
    public void noAccount(String username) {
        when(userAccountRepository.findByUsername(username)).thenReturn(Optional.empty());
    }

    @When("{string} asks for their own customer")
    public void asksForOwnCustomer(String username) {
        try {
            current = service.getCurrentCustomer(username);
        } catch (Exception e) {
            error = e;
        }
    }

    @When("I list all customers")
    public void iListAllCustomers() {
        all = service.getAllCustomers();
    }

    @Then("the customer {string} is returned")
    public void theCustomerIsReturned(String name) {
        assertThat(current).isSameAs(dtos.get(name));
    }

    @Then("the customer request is rejected with the message {string}")
    public void rejectedWithMessage(String message) {
        assertThat(error).isInstanceOf(CustomerNotFoundException.class).hasMessage(message);
    }

    @Then("the customer request fails with an internal error")
    public void failsWithInternalError() {
        assertThat(error).isInstanceOf(IllegalStateException.class);
    }

    @Then("the customer list contains exactly {string}")
    public void listContainsExactly(String name) {
        assertThat(all).containsExactly(dtos.get(name));
    }

    private void loggedIn(String username, Customer linkedCustomer) {
        when(userAccountRepository.findByUsername(username)).thenReturn(Optional.of(UserAccount.builder()
                .username(username)
                .enabled(true)
                .customer(linkedCustomer)
                .build()));
    }
}