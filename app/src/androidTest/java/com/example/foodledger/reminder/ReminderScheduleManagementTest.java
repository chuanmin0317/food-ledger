package com.example.foodledger.reminder;

import android.content.Context;
import android.os.SystemClock;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import androidx.work.WorkInfo;
import androidx.work.WorkManager;

import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class ReminderScheduleManagementTest {

    private static final String WORK_NAME =
            "daily_nutrition_reminder";

    private Context context;
    private ReminderScheduler scheduler;
    private WorkManager workManager;

    @Before
    public void setUp() throws Exception {

        context = InstrumentationRegistry
                .getInstrumentation()
                .getTargetContext();

        scheduler = new ReminderScheduler();

        workManager = WorkManager.getInstance(context);

        workManager.cancelUniqueWork(WORK_NAME)
                .getResult()
                .get(10, TimeUnit.SECONDS);
    }

    @After
    public void tearDown() throws Exception {

        workManager.cancelUniqueWork(WORK_NAME)
                .getResult()
                .get(10, TimeUnit.SECONDS);
    }

    // 測試建立提醒排程
    @Test
    public void testScheduleReminder() throws Exception {

        scheduler.scheduleDailyReminder(
                context,
                LocalTime.now().plusHours(2)
        );

        UUID workId = waitForPendingWork(null);

        assertNotNull(workId);

        assertEquals(1, countPendingWork());
    }

    // 測試取消提醒排程
    @Test
    public void testCancelReminder() throws Exception {

        scheduler.scheduleDailyReminder(
                context,
                LocalTime.now().plusHours(2)
        );

        UUID workId = waitForPendingWork(null);

        scheduler.cancelReminder(context);

        WorkInfo info = waitForCancelledWork(workId);

        assertNotNull(info);

        assertEquals(
                WorkInfo.State.CANCELLED,
                info.getState()
        );

        assertEquals(0, countPendingWork());
    }

    // 測試修改提醒時間
    @Test
    public void testReplaceReminder() throws Exception {

        scheduler.scheduleDailyReminder(
                context,
                LocalTime.now().plusHours(2)
        );

        UUID oldWorkId = waitForPendingWork(null);

        scheduler.scheduleDailyReminder(
                context,
                LocalTime.now().plusHours(3)
        );

        UUID newWorkId =
                waitForPendingWork(oldWorkId);

        assertNotEquals(oldWorkId, newWorkId);

        assertEquals(1, countPendingWork());
    }

    // 計算尚未執行完畢的任務數量
    private int countPendingWork() throws Exception {

        List<WorkInfo> workInfos = workManager
                .getWorkInfosForUniqueWork(WORK_NAME)
                .get(5, TimeUnit.SECONDS);

        int count = 0;

        for (WorkInfo info : workInfos) {

            if (!info.getState().isFinished()) {
                count++;
            }
        }

        return count;
    }

    // 等待新的排程建立完成
    private UUID waitForPendingWork(UUID excludedId)
            throws Exception {

        long deadline =
                SystemClock.elapsedRealtime() + 10000;

        while (SystemClock.elapsedRealtime() < deadline) {

            List<WorkInfo> workInfos = workManager
                    .getWorkInfosForUniqueWork(WORK_NAME)
                    .get(5, TimeUnit.SECONDS);

            for (WorkInfo info : workInfos) {

                if (info.getState() ==
                        WorkInfo.State.ENQUEUED
                        && !info.getId().equals(excludedId)) {

                    return info.getId();
                }
            }

            SystemClock.sleep(200);
        }

        throw new AssertionError("找不到新的提醒排程");
    }

    // 等待指定任務被取消
    private WorkInfo waitForCancelledWork(UUID workId)
            throws Exception {

        long deadline =
                SystemClock.elapsedRealtime() + 10000;

        while (SystemClock.elapsedRealtime() < deadline) {

            WorkInfo info = workManager
                    .getWorkInfoById(workId)
                    .get(5, TimeUnit.SECONDS);

            if (info != null &&
                    info.getState() ==
                            WorkInfo.State.CANCELLED) {

                return info;
            }

            SystemClock.sleep(200);
        }

        throw new AssertionError("提醒排程未成功取消");
    }
}