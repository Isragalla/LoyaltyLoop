
package com.loyaltyloop.customer.service;

import com.loyaltyloop.customer.entity.Customer;
import com.loyaltyloop.customer.repository.CustomerRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    private Customer customer;

    @BeforeEach
    void setUp() {
        customer = new Customer();
        customer.setId(1L);
        customer.setFirstName("Amina");
        customer.setLastName("Test");
        customer.setEmail("amina.test@example.com");
        customer.setPhone("22111222");
        customer.setNotificationsEnabled(true);
        customer.setLocationConsent(false);
    }

    @Test
    void shouldCreateCustomerSuccessfully() {
        when(customerRepository.existsByEmail(customer.getEmail()))
                .thenReturn(false);
        when(customerRepository.save(customer)).thenReturn(customer);

        Customer result = customerService.createCustomer(customer);

        assertNotNull(result);
        assertEquals("Amina", result.getFirstName());
        assertEquals("amina.test@example.com", result.getEmail());
        verify(customerRepository).save(customer);
    }

    @Test
    void shouldRejectDuplicateEmail() {
        when(customerRepository.existsByEmail(customer.getEmail()))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> customerService.createCustomer(customer));

        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void shouldReturnAllCustomers() {
        when(customerRepository.findAll()).thenReturn(List.of(customer));

        List<Customer> result = customerService.getAllCustomers();

        assertEquals(1, result.size());
        assertEquals("Amina", result.get(0).getFirstName());
        verify(customerRepository).findAll();
    }

    @Test
    void shouldFindCustomerById() {
        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        Optional<Customer> result = customerService.getCustomerById(1L);

        assertTrue(result.isPresent());
        assertEquals("Amina", result.get().getFirstName());
    }

    @Test
    void shouldFindCustomerByEmail() {
        when(customerRepository.findByEmail("amina.test@example.com"))
                .thenReturn(Optional.of(customer));

        Optional<Customer> result =
                customerService.getCustomerByEmail("amina.test@example.com");

        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getId());
    }

    @Test
    void shouldUpdateCustomerSuccessfully() {
        Customer updatedCustomer = new Customer();
        updatedCustomer.setFirstName("Amina Updated");
        updatedCustomer.setLastName("New Name");
        updatedCustomer.setEmail("amina.updated@example.com");
        updatedCustomer.setPhone("22999888");
        updatedCustomer.setNotificationsEnabled(false);
        updatedCustomer.setLocationConsent(true);

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));
        when(customerRepository.save(any(Customer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Customer result = customerService.updateCustomer(1L, updatedCustomer);

        assertEquals("Amina Updated", result.getFirstName());
        assertEquals("New Name", result.getLastName());
        assertEquals("amina.updated@example.com", result.getEmail());
        assertEquals("22999888", result.getPhone());
        assertFalse(result.getNotificationsEnabled());
        assertTrue(result.getLocationConsent());

        verify(customerRepository).save(customer);
    }

    @Test
    void shouldThrowExceptionWhenUpdatingMissingCustomer() {
        when(customerRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> customerService.updateCustomer(99L, new Customer()));

        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void shouldDeleteCustomerSuccessfully() {
        when(customerRepository.existsById(1L)).thenReturn(true);

        customerService.deleteCustomer(1L);

        verify(customerRepository).deleteById(1L);
    }

    @Test
    void shouldThrowExceptionWhenDeletingMissingCustomer() {
        when(customerRepository.existsById(99L)).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> customerService.deleteCustomer(99L));

        verify(customerRepository, never()).deleteById(anyLong());
    }
}
