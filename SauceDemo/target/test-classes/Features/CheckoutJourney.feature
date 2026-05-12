Feature: End to End Checkout Journey

@smoke @regression
Scenario: Standard user completes a purchase
Given I am logged into the application with standard credentials
When I add "Sauce Labs Backpack" to the cart and complete the checkout
Then I should see the success message "Thank you for your order!"
And the cart badge should be cleared