package com.labflow.backend.config;

import com.labflow.backend.entity.TestCase;
import com.labflow.backend.repository.TestCaseRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private final TestCaseRepository testCaseRepository;

    public DataSeeder(TestCaseRepository testCaseRepository) {
        this.testCaseRepository = testCaseRepository;
    }

    @Override
    public void run(String... args) {
        if (testCaseRepository.count() > 0) {
            return;
        }
        testCaseRepository.save(build(
                "TC-001", "Verify login with valid credentials",
                TestCase.Category.FUNCTIONAL, TestCase.Priority.HIGH,
                "A registered user signs in with a valid username and password.",
                "1. Open the login page. 2. Enter valid credentials. 3. Click Sign In.",
                "User is redirected to the dashboard."));
        testCaseRepository.save(build(
                "TC-002", "Verify password reset email is sent",
                TestCase.Category.FUNCTIONAL, TestCase.Priority.MEDIUM,
                "A user requests a password reset and the system sends an email.",
                "1. Open the login page. 2. Click Forgot Password. 3. Enter a registered email. 4. Check the inbox.",
                "A password reset email arrives within one minute."));
        testCaseRepository.save(build(
                "TC-003", "Verify cart total updates after quantity change",
                TestCase.Category.FUNCTIONAL, TestCase.Priority.HIGH,
                "The cart total updates correctly when the quantity is changed.",
                "1. Add an item to the cart. 2. Change the quantity from 1 to 3. 3. Observe the cart total.",
                "Cart total reflects the new quantity times the item price."));
        testCaseRepository.save(build(
                "TC-004", "Verify checkout rejects an expired card",
                TestCase.Category.REGRESSION, TestCase.Priority.HIGH,
                "Checkout is rejected when the card is expired.",
                "1. Add an item to the cart. 2. Proceed to checkout. 3. Enter an expired card. 4. Submit the payment.",
                "Payment is declined and an error message is displayed."));
        testCaseRepository.save(build(
                "TC-005", "Verify search results load within two seconds",
                TestCase.Category.PERFORMANCE, TestCase.Priority.MEDIUM,
                "A search request returns results within two seconds.",
                "1. Enter a common search term. 2. Submit the search. 3. Measure the response time.",
                "Results appear in under two seconds."));
        System.out.println("Seeded " + testCaseRepository.count() + " test cases");
    }

    private TestCase build(String code, String title, TestCase.Category category, TestCase.Priority priority,
                           String description, String steps, String expectedResult) {
        TestCase tc = new TestCase();
        tc.setCode(code);
        tc.setTitle(title);
        tc.setCategory(category);
        tc.setPriority(priority);
        tc.setDescription(description);
        tc.setSteps(steps);
        tc.setExpectedResult(expectedResult);
        return tc;
    }
}
