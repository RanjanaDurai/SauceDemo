package com.saucedemo.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.WebElement;
import java.time.Duration;
import com.saucedemo.base.BasePage;


public class CheckoutPage extends BasePage
{
    private WebDriverWait wait;

    public CheckoutPage(WebDriver driver) 
    {
        super(driver);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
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
        wait.until(ExpectedConditions.elementToBeClickable(continueButton)).click();
        return new OverviewPage(driver);
    }

    public CartPage clickCancel() 
    {
        cancelButton.click();
        return new CartPage(driver);
    }

    public boolean isOnCartPage() 
    {
        return getPageTitle().equals("Your Cart");
    }

    public boolean isOnOverviewPage() 
    {
        return driver.getTitle().equals("Checkout: Overview");
    }

}
