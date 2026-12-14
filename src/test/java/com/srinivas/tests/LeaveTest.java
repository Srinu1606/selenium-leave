package com.srinivas.tests;

import com.srinivas.base.BaseTest;
import com.srinivas.config.ConfigReader;
import com.srinivas.pages.LeavePage;
import com.srinivas.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

public class LeaveTest extends BaseTest {

    @DataProvider(name = "leaveRequests")
    public Object[][] leaveRequests() {
        String tag = String.valueOf(System.currentTimeMillis() % 10000);
        return new Object[][] {
            { "CAN - Personal", new String[] { "2026-12-23", "2026-12-24", "2026-12-28", "2026-12-29", "2026-12-30", "2026-12-16" },
              "Medical appointment - Selenium Java " + tag }
        };
    }

    @Test(priority = 1, dataProvider = "leaveRequests", groups = {"smoke", "regression"})
    public void verifyApplyLeaveAndMyLeaveList(String leaveType, String[] candidateDates, String comment) {
        LoginPage loginPage = new LoginPage();
        LeavePage leavePage = new LeavePage();

        loginPage.open(ConfigReader.get("base.url"));
        loginPage.login(ConfigReader.get("username"), ConfigReader.get("password"));

        leavePage.openApplyLeave(leaveType);
        boolean applied = false;
        for (String date : candidateDates) {
            if (leavePage.tryApplyLeave(leaveType, date, date, comment)) {
                applied = true;
                break;
            }
        }

        SoftAssert soft = new SoftAssert();
        soft.assertTrue(applied, "Expected leave application to succeed on an available date");
        soft.assertTrue(leavePage.getMyLeaveTableText().contains(comment), "Leave entry missing in My Leave");
        soft.assertAll();
    }

    @Test(priority = 2, groups = {"regression"})
    public void verifyRequiredValidationOnEmptyApplyLeave() {
        LoginPage loginPage = new LoginPage();
        LeavePage leavePage = new LeavePage();

        loginPage.open(ConfigReader.get("base.url"));
        loginPage.login(ConfigReader.get("username"), ConfigReader.get("password"));

        leavePage.openApplyLeave("CAN - Personal");
        leavePage.submitEmptyForm();
        Assert.assertTrue(leavePage.isRequiredErrorDisplayed(), "Required field validation did not appear");
    }
}
