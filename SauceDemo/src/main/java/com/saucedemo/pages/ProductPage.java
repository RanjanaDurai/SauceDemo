package com.saucedemo.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.ArrayList;
import java.util.List;
import com.saucedemo.base.BasePage;

public class ProductPage extends BasePage
{
    public ProductPage(WebDriver driver) 
    { 
        super(driver); 
        this.driver = driver;
    }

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


    @FindBy(xpath = "//option")
    private WebElement sortOptions;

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

    public ProductPage selectSortOption(String option) 
    {
        Select dropdown = new Select(sortDropdown);
        dropdown.selectByVisibleText(option);
        return new ProductPage(driver);
    }

    public ProductPage chooseRandomSortOption() 
    {
        sortDropdown.click();
        int optionCount = sortOptions.findElements(By.tagName("option")).size();
        Random random = new Random();
        int i= random.nextInt(optionCount);
        sortOptions.findElements(By.tagName("option")).get(i).click();
        return new ProductPage(driver);
    }

    public boolean isMenuVisible() 
    {
        return driver.findElement(By.className("bm-item-list")).isDisplayed();
    }

    public boolean isAccurateProductImageDisplayed() 
    {
        String altText = Image.getAttribute("alt");
        return String.CASE_INSENSITIVE_ORDER.compare(altText, inventoryItemName.getText())==0;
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

    public boolean isProximityRemoveButtonDisplayed(String productName)
    {
        WebElement proximityRemoveButton = driver.findElement(By.xpath("//div[text()='"+productName+"']/ancestor::div[@class='inventory_item']//button[contains(.,'Remove')]"));
        return proximityRemoveButton.isDisplayed();
    }

    public boolean isOnCartPage() 
    {
        return driver.getTitle().equals("Your Cart");
    }

    public String getRandomProductName()
    {
        List<String> names = getAllProductNames();
        Random random = new Random();
        int i= random.nextInt(names.size());
        return names.get(i);
    }
    
}
