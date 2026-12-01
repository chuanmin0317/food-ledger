package com.example.foodledger.reminder;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.UUID;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class ReminderScheduleStateTest {

    private Context context;
    private ReminderScheduleState scheduleState;

    @Before
    public void setUp() {

        context = InstrumentationRegistry
                .getInstrumentation()
                .getTargetContext();

        scheduleState =
                new ReminderScheduleState(context);

        assertTrue(scheduleState.invalidateToken());
    }

    @After
    public void tearDown() {

        assertTrue(scheduleState.invalidateToken());
    }

    // 測試初始狀態
    @Test
    public void testInitialState() {

        assertNull(scheduleState.getActiveToken());
    }

    // 測試建立新的識別碼
    @Test
    public void testCreateNewToken() {

        String token = scheduleState.createNewToken();

        assertNotNull(token);

        assertEquals(
                token,
                scheduleState.getActiveToken()
        );
    }

    // 測試識別碼符合 UUID 格式
    @Test
    public void testTokenFormat() {

        String token = scheduleState.createNewToken();

        UUID uuid = UUID.fromString(token);

        assertEquals(token, uuid.toString());
    }

    // 測試目前識別碼有效
    @Test
    public void testActiveToken() {

        String token = scheduleState.createNewToken();

        assertTrue(
                scheduleState.isTokenActive(token)
        );
    }

    // 測試錯誤識別碼
    @Test
    public void testInvalidToken() {

        scheduleState.createNewToken();

        assertFalse(
                scheduleState.isTokenActive("invalid-token")
        );
    }

    // 測試 null 識別碼
    @Test
    public void testNullToken() {

        assertFalse(
                scheduleState.isTokenActive(null)
        );

        scheduleState.createNewToken();

        assertFalse(
                scheduleState.isTokenActive(null)
        );
    }

    // 測試建立新識別碼後，舊識別碼失效
    @Test
    public void testReplaceToken() {

        String oldToken =
                scheduleState.createNewToken();

        String newToken =
                scheduleState.createNewToken();

        assertNotEquals(oldToken, newToken);

        assertFalse(
                scheduleState.isTokenActive(oldToken)
        );

        assertTrue(
                scheduleState.isTokenActive(newToken)
        );
    }

    // 測試取消識別碼
    @Test
    public void testInvalidateToken() {

        String token = scheduleState.createNewToken();

        assertTrue(scheduleState.invalidateToken());

        assertNull(scheduleState.getActiveToken());

        assertFalse(
                scheduleState.isTokenActive(token)
        );
    }

    // 測試關閉提醒後重新開啟
    @Test
    public void testDisableAndReenable() {

        String oldToken =
                scheduleState.createNewToken();

        assertTrue(scheduleState.invalidateToken());

        String newToken =
                scheduleState.createNewToken();

        assertNotEquals(oldToken, newToken);

        assertFalse(
                scheduleState.isTokenActive(oldToken)
        );

        assertTrue(
                scheduleState.isTokenActive(newToken)
        );
    }

    // 測試重新建立物件後仍能讀取識別碼
    @Test
    public void testTokenPersistence() {

        String token = scheduleState.createNewToken();

        ReminderScheduleState newState =
                new ReminderScheduleState(context);

        assertEquals(
                token,
                newState.getActiveToken()
        );

        assertTrue(
                newState.isTokenActive(token)
        );
    }
}