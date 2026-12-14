package com.srinivas.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

public class LeavePage extends BasePage {
    private final By leaveMenu = By.xpath("//span[normalize-space()='Leave']");
    private final By applyTab = By.xpath("//a[normalize-space()='Apply']");
    private final By myLeaveTab = By.xpath("//a[normalize-space()='My Leave']");
    private final By applyHeading = By.xpath("//h6[normalize-space()='Apply Leave']");
    private final By noBalanceMsg = By.xpath("//*[contains(text(),'No Leave Types with Leave Balance')]");
    private final By leaveTypeDropdown = By.cssSelector(".oxd-select-text");
    private final By selectOptions = By.cssSelector(".oxd-select-option");
    private final By fromDateInput = By.xpath("//label[normalize-space()='From Date']/../following-sibling::div//input");
    private final By toDateInput = By.xpath("//label[normalize-space()='To Date']/../following-sibling::div//input");
    private final By commentsBox = By.tagName("textarea");
    private final By applyButton = By.xpath("//button[normalize-space()='Apply']");
    private final By toastMessage = By.cssSelector(".oxd-toast");
    private final By overlappingWarning = By.xpath("//*[contains(text(),'Overlapping Leave Request')]");
    private final By requiredError = By.xpath("//span[normalize-space()='Required']");
    private final By leaveTableRows = By.cssSelector(".oxd-table-body .oxd-table-row");
    private final By leaveTableBody = By.cssSelector(".oxd-table-body");

    public void openApplyLeave(String defaultLeaveType) {
        click(leaveMenu);
        click(applyTab);
        isVisible(applyHeading);
        waitForLoader();
        getWait().until(ExpectedConditions.or(
            ExpectedConditions.visibilityOfElementLocated(leaveTypeDropdown),
            ExpectedConditions.visibilityOfElementLocated(noBalanceMsg)
        ));
        if (isPresentVisible(noBalanceMsg, 1)) {
            addLeaveEntitlement(defaultLeaveType);
        }
        isVisible(leaveTypeDropdown);
    }

    private void addLeaveEntitlement(String leaveType) {
        String empName = getText(By.cssSelector(".oxd-userdropdown-name")).trim();
        String hint = empName.split("\\s+")[0];

        click(By.xpath("//span[normalize-space()='Entitlements']"));
        click(By.xpath("//a[normalize-space()='Add Entitlements']"));
        waitForLoader();

        type(By.cssSelector("input[placeholder='Type for hints...']"), hint);
        By validOption = By.xpath("//div[contains(@class,'oxd-autocomplete-option') and not(contains(.,'Searching'))]");
        click(validOption);

        selectLeaveType(leaveType);
        List<WebElement> inputs = driver().findElements(By.cssSelector("input.oxd-input"));
        WebElement entitlementInput = inputs.get(inputs.size() - 1);
        entitlementInput.click();
        entitlementInput.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        entitlementInput.sendKeys("15");

        click(By.xpath("//button[normalize-space()='Save']"));
        By confirmBtn = By.xpath("//button[normalize-space()='Confirm']");
        if (isPresentVisible(confirmBtn, 4)) {
            click(confirmBtn);
        }
        isVisible(toastMessage);
        click(applyTab);
        waitForLoader();
    }

    public void selectLeaveType(String leaveType) {
        click(leaveTypeDropdown);
        By preferred = By.xpath("//div[@role='option']//span[normalize-space()='" + leaveType + "']");
        if (isPresentVisible(preferred, 3)) {
            click(preferred);
        } else {
            List<WebElement> opts = getWait().until(ExpectedConditions.visibilityOfAllElementsLocatedBy(selectOptions));
            opts.get(1).click();
        }
        waitForLoader();
    }

    private String formatDateForInput(String isoDate) {
        WebElement input = getWait().until(ExpectedConditions.visibilityOfElementLocated(fromDateInput));
        String placeholder = input.getAttribute("placeholder");
        String[] parts = isoDate.split("-");
        if (placeholder != null && placeholder.toLowerCase().contains("dd-mm") && parts.length == 3) {
            return parts[0] + "-" + parts[2] + "-" + parts[1];
        }
        return isoDate;
    }

    public boolean tryApplyLeave(String leaveType, String isoFromDate, String isoToDate, String comment) {
        selectLeaveType(leaveType);
        String fromVal = formatDateForInput(isoFromDate);
        String toVal = formatDateForInput(isoToDate);

        type(fromDateInput, fromVal);
        driver().findElement(fromDateInput).sendKeys(Keys.TAB);
        waitForLoader();

        type(toDateInput, toVal);
        driver().findElement(toDateInput).sendKeys(Keys.TAB);
        waitForLoader();

        if (comment != null && !comment.isBlank()) {
            type(commentsBox, comment);
        }
        click(applyButton);

        if (isPresentVisible(toastMessage, 8)) {
            return getText(toastMessage).toLowerCase().contains("success");
        }
        if (isPresentVisible(overlappingWarning, 2)) {
            click(applyTab);
            waitForLoader();
        }
        return false;
    }

    public void submitEmptyForm() {
        waitForLoader();
        click(applyButton);
    }

    public boolean isRequiredErrorDisplayed() {
        return isVisible(requiredError);
    }

    public String getMyLeaveTableText() {
        click(myLeaveTab);
        waitForLoader();
        isVisible(leaveTableRows);
        return getText(leaveTableBody);
    }
}
