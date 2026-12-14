package com.srinivas.listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.srinivas.driver.DriverFactory;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

public class ExtentTestListener implements ITestListener {
    private static final ExtentReports EXTENT = new ExtentReports();
    private static final ThreadLocal<ExtentTest> TL_TEST = new ThreadLocal<>();

    static {
        ExtentSparkReporter spark = new ExtentSparkReporter("target/extent-reports/extent-report.html");
        EXTENT.attachReporter(spark);
    }

    @Override
    public void onTestStart(ITestResult result) {
        TL_TEST.set(EXTENT.createTest(result.getMethod().getMethodName()));
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        TL_TEST.get().pass("Test passed");
        TL_TEST.remove();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest test = TL_TEST.get();
        test.fail(result.getThrowable());
        if (DriverFactory.getDriver() != null) {
            String base64 = ((TakesScreenshot) DriverFactory.getDriver()).getScreenshotAs(OutputType.BASE64);
            test.addScreenCaptureFromBase64String(base64, "Failure Screenshot");
        }
        TL_TEST.remove();
    }

    @Override
    public void onFinish(ITestContext context) {
        EXTENT.flush();
    }
}
