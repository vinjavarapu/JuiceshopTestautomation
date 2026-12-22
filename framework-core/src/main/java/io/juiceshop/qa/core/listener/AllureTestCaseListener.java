package io.juiceshop.qa.core.listener;

import io.qameta.allure.Allure;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.lang.reflect.Method;

/** Maps @TestCase annotations to Allure TmsLink for spec traceability. */
public class AllureTestCaseListener implements ITestListener {

    @Override
    public void onTestStart(ITestResult result) {
        Method method = result.getMethod().getConstructorOrMethod().getMethod();
        TestCase testCase = method.getAnnotation(TestCase.class);
        if (testCase != null) {
            Allure.link(testCase.value(), "https://spec.internal/" + testCase.value());
        }
    }
}
