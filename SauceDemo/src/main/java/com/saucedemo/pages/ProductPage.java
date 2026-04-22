package com.saucedemo.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;

import java.util.Random;
import java.util.stream.Collectors;
import java.util.ArrayList;
import java.util.List;

public class ProductPage 
{
    WebDriver driver;

    public ProductPage(WebDriver driver) 
    {
        this.driver = driver;
        PageFactory.initElements(driver, this); 
    }

    @FindBy(className = "title")
    private WebElement pageTitle;

    @FindBy(xpath ="//button[text()='Add to cart']")
    private WebElement addToCartButton;

    @FindBy(css="img.inventory_item_img")
    public WebElement Image;

    @FindBy(className = "inventory_item_name")
    private WebElement inventoryItemName;

    @FindBy(className = "inventory_item_desc")
    private WebElement inventoryItemDescription;

    @FindBy(className = "inventory_item_price")
    private WebElement inventoryItemPrice;

    @FindBy(className = "product_sort_container")
    private WebElement sortDropdown;

    @FindBy(className = "shopping_cart_link")
    private WebElement shoppingCartLink;

    @FindBy(xpath = "//option")
    private WebElement sortOptions;

    @FindBy(id="react-burger-menu-btn")
    private WebElement menuButton;

    @FindBy(css="shopping_cart_badge")
    private WebElement cartBadge;

    @FindBy(xpath= "//button[text()='Remove']")
    private WebElement removeButton;

    public String getPageTitle() 
    {
        return pageTitle.getText();
    }

    public void clickAddToCart() 
    {
        addToCartButton.click();
    }

    public String getProductImageSrc() 
    {
        return Image.getAttribute("src");
    }

    public String getInventoryItemName() 
    {
        return inventoryItemName.getText();
    }

    public String getInventoryItemDescription() 
    {
        return inventoryItemDescription.getText();
    }

    public String getInventoryItemPrice() 
    {
        return inventoryItemPrice.getText();
    }

    public void selectSortOption(String option) 
    {
        sortDropdown.click();
        for (WebElement opt : sortOptions.findElements(By.tagName("option"))) {
            if (opt.getText().equals(option)) {
                opt.click();
                break;
            }
        }
    }

    public void chooseRandomSortOption() 
    {
        sortDropdown.click();
        int optionCount = sortOptions.findElements(By.tagName("option")).size();
        Random random = new Random();
        int i= random.nextInt(optionCount);
        sortOptions.findElements(By.tagName("option")).get(i).click();
        
    }

    public void clickShoppingCart() 
    {
        shoppingCartLink.click();
    }

    public void toggleMenu()
    {
        menuButton.click();
    }

    public boolean isMenuOpen() 
    {
        return menuButton.isDisplayed();
    }

    public boolean isAccurateProductImageDisplayed() 
    {
        String altText = Image.getAttribute("alt");
        return String.CASE_INSENSITIVE_ORDER.compare(altText, inventoryItemName.getText())==0;
    }

    public String getCartBadgeCount() 
    {
        return cartBadge.getText();
    }

    public void clickRemoveButton() 
    {
        removeButton.click();
    }

    public List<String> getAllProductNames()
    {
        List<WebElement> items = driver.findElements(By.className("inventory_item_name"));
        List<String> names = new ArrayList<>();
        for (WebElement item : items) {
            names.add(item.getText());
        }
        return names;
    }

    public List<String> getAllProductPrices()
    {
        List<WebElement> items = driver.findElements(By.className("inventory_item_price"));
        List<String> prices = new ArrayList<>();
        for (WebElement item : items) {
            prices.add(item.getText());
        }
        return prices;
    }

    public List<String> getProductAttributeList(String attributeType) 
    {
        String locator = attributeType.equalsIgnoreCase("price") ? ".inventory_item_price" : ".inventory_item_name";
        
        return driver.findElements(By.cssSelector(locator)).stream()
                    .map(e -> e.getText().replace("$", "")) 
                        .collect(Collectors.toList());
    }

    @SuppressWarnings("unchecked")
    public List<String> getAttributesViaJS(String cssSelector) 
    {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        String script = "return Array.from(document.querySelectorAll(arguments[0]))" +
                        ".map(el => el.innerText.replace('$', '').trim());";
        
        return (List<String>) js.executeScript(script, cssSelector);
    }
    
}
