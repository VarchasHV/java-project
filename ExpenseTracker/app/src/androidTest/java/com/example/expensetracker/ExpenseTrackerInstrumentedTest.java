package com.example.expensetracker;

import static org.junit.Assert.assertEquals;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Checks the application package on an Android device.
 * Demonstrates an instrumented Android test.
 */
@RunWith(AndroidJUnit4.class)
public class ExpenseTrackerInstrumentedTest {

    @Test
    public void appUsesExpectedPackageName() {
        Context appContext = InstrumentationRegistry.getInstrumentation().getTargetContext();
        assertEquals("com.example.expensetracker", appContext.getPackageName());
    }
}
