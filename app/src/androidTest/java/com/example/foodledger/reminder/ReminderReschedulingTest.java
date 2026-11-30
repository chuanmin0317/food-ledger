package com.example.foodledger.reminder;

import android.content.Context;
import android.os.SystemClock;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import androidx.work.Data;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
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
public class ReminderReschedulingTest {

    private static final String WORK_NAME =
            "daily_nutrition_reminder";

    private Context context;
    private WorkManager workManager;
    private ReminderScheduler scheduler;
    private ReminderScheduleState scheduleState;

    @Before
    public void setUp() throws Exception {

        context = InstrumentationRegistry
                .getInstrumentation()
                .getTargetContext();

        workManager = WorkManager.getInstance(context);

        scheduler = new ReminderScheduler();

        scheduleState = new ReminderScheduleState(context);

        assertTrue(scheduleState.invalidateToken());

        workManager.cancelUniqueWork(WORK_NAME)
                .getResult()
                .get(10, TimeUnit.SECONDS);
    }

    @After
    public void tearDown() throws Exception {

        assertTrue(scheduleState.invalidateToken());

        workManager.cancelUniqueWork(WORK_NAME)
                .getResult()
                .get(10, TimeUnit.SECONDS);
    }

    // 測試有效 Worker 可以安排下一次提醒
    @Test
    public void testWorkerSchedulesNextReminder()
            throws Exception {

        String token = scheduleState.createNewToken();

        UUID workId = enqueueWorker(token);

        WorkInfo info = waitForFinishedWork(workId);

        assertEquals(
                WorkInfo.State.SUCCEEDED,
                info.getState()
        );

        assertEquals(1, countPendingWork());

        assertTrue(scheduleState.isTokenActive(token));
    }

    // 測試舊 Worker 不得重新排程
    @Test
    public void testInactiveWorkerCannotReschedule()
            throws Exception {

        String oldToken = scheduleState.createNewToken();

        String newToken = scheduleState.createNewToken();

        UUID workId = enqueueWorker(oldToken);

        WorkInfo info = waitForFinishedWork(workId);

        assertEquals(
                WorkInfo.State.SUCCEEDED,
                info.getState()
        );

        assertEquals(0, countPendingWork());

        assertTrue(
                scheduleState.isTokenActive(newToken)
        );
    }

    // 測試關閉提醒後，舊 Worker 不得重新排程
    @Test
    public void testDisabledWorkerCannotReschedule()
            throws Exception {

        String token = scheduleState.createNewToken();

        assertTrue(scheduleState.invalidateToken());

        UUID workId = enqueueWorker(token);

        waitForFinishedWork(workId);

        assertEquals(0, countPendingWork());

        assertNull(scheduleState.getActiveToken());
    }

    // 測試沒有 Token 的 Worker
    @Test
    public void testMissingTokenCannotReschedule()
            throws Exception {

        scheduleState.createNewToken();

        UUID workId = enqueueWorker(null);

        waitForFinishedWork(workId);

        assertEquals(0, countPendingWork());
    }

    // 測試 Scheduler 拒絕舊 Token
    @Test
    public void testSchedulerRejectsOldToken()
            throws Exception {

        String oldToken = scheduleState.createNewToken();

        String newToken = scheduleState.createNewToken();

        boolean scheduled = scheduler.scheduleNextReminder(
                context,
                LocalTime.of(20, 0),
                oldToken
        );

        assertFalse(scheduled);

        assertEquals(0, countPendingWork());

        assertTrue(
                scheduleState.isTokenActive(newToken)
        );
    }

    // 測試關閉提醒後 Scheduler 拒絕重新排程
    @Test
    public void testSchedulerRejectsDisabledToken()
            throws Exception {

        String token = scheduleState.createNewToken();

        scheduler.cancelReminder(context);

        boolean scheduled = scheduler.scheduleNextReminder(
                context,
                LocalTime.of(20, 0),
                token
        );

        assertFalse(scheduled);

        assertNull(scheduleState.getActiveToken());

        assertEquals(0, countPendingWork());
    }

    // 建立即時執行的測試 Worker
    private UUID enqueueWorker(String token)
            throws Exception {

        Data.Builder dataBuilder = new Data.Builder()
                .putString(
                        ReminderScheduler.KEY_REMINDER_TIME,
                        LocalTime.now()
                                .plusHours(2)
                                .toString()
                );

        if (token != null) {

            dataBuilder.putString(
                    ReminderScheduler.KEY_SCHEDULE_TOKEN,
                    token
            );
        }

        OneTimeWorkRequest request =
                new OneTimeWorkRequest.Builder(
                        ReminderWorker.class
                )
                        .setInputData(dataBuilder.build())
                        .build();

        workManager.enqueueUniqueWork(
                WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                request
        ).getResult().get(10, TimeUnit.SECONDS);

        return request.getId();
    }

    // 等待 Worker 執行完成
    private WorkInfo waitForFinishedWork(UUID workId)
            throws Exception {

        long deadline =
                SystemClock.elapsedRealtime() + 60000;

        while (SystemClock.elapsedRealtime() < deadline) {

            WorkInfo info = workManager
                    .getWorkInfoById(workId)
                    .get(5, TimeUnit.SECONDS);

            if (info != null &&
                    info.getState().isFinished()) {

                return info;
            }

            SystemClock.sleep(500);
        }

        throw new AssertionError(
                "Worker 未在指定時間內完成"
        );
    }

    // 計算尚未完成的排程數量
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
}