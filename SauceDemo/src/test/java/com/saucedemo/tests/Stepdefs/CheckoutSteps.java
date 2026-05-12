package com.saucedemo.tests.Stepdefs;

import com.saucedemo.base.BaseTest;
import com.saucedemo.pages.*;
import com.saucedemo.config.ConfigManager;
import io.cucumber.java.en.*;
import org.testng.Assert;

public class CheckoutSteps 
{
    private ProductPage productPage;
    private CheckoutCompletePage completePage;

    @Given("I am logged into the application with standard credentials")
    public void login() 
    {
        this.productPage = BaseTest.getPage(LoginPage.class)
            .loginToApplication(ConfigManager.get("username"), ConfigManager.get("password"));
    }

    @When("I add {string} to the cart and complete the checkout")
    public void addProductAndCheckout(String productName) 
    {
        this.completePage = this.productPage
            .performCartActionOnProduct(productName, "Add to cart")
            .clickShoppingCart()
            .clickCheckout()
            .fillCheckoutInformation("John", "Doe", "12345")
            .clickFinishButton();
    }

    @Then("I should see the success message {string}")
    public void verifySuccess(String expectedMessage) {
        // The chain ends with a "Question" (String return)
        String actualMessage = completePage.getSuccessMessage();
        Assert.assertEquals(actualMessage, expectedMessage);
    }

    @And("the cart badge should be cleared")
    public void verifyBadgeIsGone() {
        // Using your newly created check for absence
        Assert.assertFalse(completePage.isCartBadgeEmpty());
    }
} 
