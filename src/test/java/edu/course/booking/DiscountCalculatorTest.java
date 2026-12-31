
package edu.course.booking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class DiscountCalculatorTest {

    private final DiscountCalculator calculator = new DiscountCalculator();

    @ParameterizedTest(name = "Pair-wise case {index}: {0}, orders={1}, newsletter={2}")
    @MethodSource("pairwiseScenarios")
    void shouldCalculateDiscountForPairwiseScenarios(
            CustomerType customerType,
            int totalOrders,
            boolean subscribedToNewsletter,
            int expectedDiscount) {

        int actualDiscount = calculator.calculateDiscountPercentage(
                customerType,
                totalOrders,
                subscribedToNewsletter);

        assertEquals(expectedDiscount, actualDiscount);
    }

    private static Stream<Arguments> pairwiseScenarios() {
        return Stream.of(
                Arguments.of(CustomerType.NEW, 0, false, 5),
                Arguments.of(CustomerType.NEW, 9, true, 7),
                Arguments.of(CustomerType.REGULAR, 0, true, 10),
                Arguments.of(CustomerType.REGULAR, 10, false, 13),
                Arguments.of(CustomerType.PREMIUM, 9, false, 10),
                Arguments.of(CustomerType.PREMIUM, 10, true, 15)
        );
    }

    @Test
    void shouldRejectNullCustomerType() {
        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculateDiscountPercentage(null, 0, false));
    }

    @ParameterizedTest
    @MethodSource("negativeOrderCounts")
    void shouldRejectNegativeOrderCounts(int totalOrders) {
        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculateDiscountPercentage(
                        CustomerType.REGULAR,
                        totalOrders,
                        false));
    }

    private static Stream<Integer> negativeOrderCounts() {
        return Stream.of(-1, -5);
    }

    @ParameterizedTest
    @MethodSource("infeasibleNewCustomerOrderCounts")
    void shouldRejectNewCustomerWithTenOrMoreOrders(int totalOrders) {
        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculateDiscountPercentage(
                        CustomerType.NEW,
                        totalOrders,
                        false));
    }

    private static Stream<Integer> infeasibleNewCustomerOrderCounts() {
        return Stream.of(10, 11);
    }

    @Test
    void shouldApplyLoyaltyDiscountAtTenOrders() {
        assertEquals(
                13,
                calculator.calculateDiscountPercentage(
                        CustomerType.REGULAR, 10, false));
    }

    @Test
    void shouldNotApplyLoyaltyDiscountBelowTenOrders() {
        assertEquals(
                8,
                calculator.calculateDiscountPercentage(
                        CustomerType.REGULAR, 9, false));
    }

    @Test
    void shouldApplyMaximumDiscountOfFifteenPercent() {
        assertEquals(
                15,
                calculator.calculateDiscountPercentage(
                        CustomerType.PREMIUM, 10, true));
    }
}
