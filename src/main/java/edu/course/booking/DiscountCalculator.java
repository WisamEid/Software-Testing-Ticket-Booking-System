
package edu.course.booking;

public class DiscountCalculator {

    private static final int BASE_DISCOUNT = 5;
    private static final int NEWSLETTER_DISCOUNT = 2;
    private static final int REGULAR_CUSTOMER_DISCOUNT = 3;
    private static final int PREMIUM_CUSTOMER_DISCOUNT = 5;
    private static final int LOYALTY_DISCOUNT = 5;
    private static final int MAX_DISCOUNT = 15;
    private static final int LOYALTY_ORDER_THRESHOLD = 10;

    public int calculateDiscountPercentage(
            CustomerType customerType,
            int totalOrdersInLastYear,
            boolean subscribedToNewsletter) {

        validateInputs(customerType, totalOrdersInLastYear);

        int discount = BASE_DISCOUNT;

        if (subscribedToNewsletter) {
            discount += NEWSLETTER_DISCOUNT;
        }

        discount += getCustomerTypeDiscount(customerType);

        if (totalOrdersInLastYear >= LOYALTY_ORDER_THRESHOLD) {
            discount += LOYALTY_DISCOUNT;
        }

        return Math.min(discount, MAX_DISCOUNT);
    }

    private void validateInputs(
            CustomerType customerType,
            int totalOrdersInLastYear) {

        if (customerType == null) {
            throw new IllegalArgumentException(
                    "Customer type must not be null.");
        }

        if (totalOrdersInLastYear < 0) {
            throw new IllegalArgumentException(
                    "Total orders must not be negative.");
        }

        if (customerType == CustomerType.NEW
                && totalOrdersInLastYear >= LOYALTY_ORDER_THRESHOLD) {
            throw new IllegalArgumentException(
                    "New customers cannot have 10 or more orders.");
        }
    }

    private int getCustomerTypeDiscount(CustomerType customerType) {
        return switch (customerType) {
            case NEW -> 0;
            case REGULAR -> REGULAR_CUSTOMER_DISCOUNT;
            case PREMIUM -> PREMIUM_CUSTOMER_DISCOUNT;
        };
    }
}