package com.saucedemo.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.WebElement;
import com.saucedemo.base.BasePage;


public class CheckoutPage extends BasePage
{
    public CheckoutPage(WebDriver driver) 
    {
        super(driver);
    }

    @FindBy(id = "first-name")
    private WebElement firstNameInput;

    @FindBy(id = "last-name")
    private WebElement lastNameInput;

    @FindBy(name = "postalCode")
    private WebElement postalCodeInput;

    @FindBy(id="continue")
    private WebElement continueButton;

    @FindBy(id="cancel")
    private WebElement cancelButton;


    private void enterFirstName(String firstName) 
    {
        firstNameInput.sendKeys(firstName);
    }

    private void enterLastName(String lastName) 
    {
        lastNameInput.sendKeys(lastName);
    }

    private void enterPostalCode(String postalCode) 
    {
        postalCodeInput.sendKeys(postalCode);
    }

    public OverviewPage fillCheckoutInformation(String firstName, String lastName, String postalCode) 
    {
        enterFirstName(firstName);
        enterLastName(lastName);
        enterPostalCode(postalCode);
        continueButton.click();
        return new OverviewPage(driver);
    }

    public CartPage clickCancel() 
    {
        cancelButton.click();
        return new CartPage(driver);
    }

    public boolean isOnCartPage() 
    {
        return driver.getTitle().equals("Your Cart");
    }

    public boolean isOnOverviewPage() 
    {
        return driver.getTitle().equals("Checkout: Overview");
    }

}
