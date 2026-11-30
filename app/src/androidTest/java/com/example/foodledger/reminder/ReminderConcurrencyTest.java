package com.example.foodledger.reminder;

import android.content.Context;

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
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class ReminderConcurrencyTest {

    private static final String WORK_NAME =
            "daily_nutrition_reminder";

    private Context context;
    private WorkManager workManager;
    private ReminderScheduler scheduler;
    private ReminderScheduleState scheduleState;
    private ExecutorService executor;

    @Before
    public void setUp() throws Exception {

        context = InstrumentationRegistry
                .getInstrumentation()
                .getTargetContext();

        workManager = WorkManager.getInstance(context);

        scheduler = new ReminderScheduler();

        scheduleState =
                new ReminderScheduleState(context);

        executor = Executors.newFixedThreadPool(2);

        assertTrue(scheduleState.invalidateToken());

        workManager.cancelUniqueWork(WORK_NAME)
                .getResult()
                .get(10, TimeUnit.SECONDS);
    }

    @After
    public void tearDown() throws Exception {

        executor.shutdownNow();

        assertTrue(
                executor.awaitTermination(
                        20, TimeUnit.SECONDS
                )
        );

        assertTrue(scheduleState.invalidateToken());

        workManager.cancelUniqueWork(WORK_NAME)
                .getResult()
                .get(10, TimeUnit.SECONDS);
    }

    // 測試兩個執行緒同時建立排程
    @Test
    public void testConcurrentScheduling()
            throws Exception {

        CountDownLatch startSignal =
                new CountDownLatch(1);

        Future<?> first = executor.submit(() -> {

            startSignal.await();

            scheduler.scheduleDailyReminder(
                    context,
                    LocalTime.now().plusHours(2)
            );

            return null;
        });

        Future<?> second = executor.submit(() -> {

            startSignal.await();

            scheduler.scheduleDailyReminder(
                    context,
                    LocalTime.now().plusHours(3)
            );

            return null;
        });

        startSignal.countDown();

        first.get(20, TimeUnit.SECONDS);

        second.get(20, TimeUnit.SECONDS);

        assertEquals(1, countPendingWork());

        assertNotNull(scheduleState.getActiveToken());
    }

    // 測試取消提醒與舊 Worker 重新排程同時發生
    @Test
    public void testConcurrentCancelAndReschedule()
            throws Exception {

        scheduler.scheduleDailyReminder(
                context,
                LocalTime.now().plusHours(2)
        );

        String token = scheduleState.getActiveToken();

        assertNotNull(token);

        CountDownLatch startSignal =
                new CountDownLatch(1);

        Future<?> cancelTask = executor.submit(() -> {

            startSignal.await();

            scheduler.cancelReminder(context);

            return null;
        });

        Future<Boolean> rescheduleTask =
                executor.submit(() -> {

                    startSignal.await();

                    return scheduler.scheduleNextReminder(
                            context,
                            LocalTime.now().plusHours(2),
                            token
                    );
                });

        startSignal.countDown();

        cancelTask.get(20, TimeUnit.SECONDS);

        rescheduleTask.get(20, TimeUnit.SECONDS);

        assertNull(scheduleState.getActiveToken());

        assertEquals(0, countPendingWork());
    }

    // 測試修改提醒時間與舊 Worker 重新排程同時發生
    @Test
    public void testConcurrentReplaceAndReschedule()
            throws Exception {

        scheduler.scheduleDailyReminder(
                context,
                LocalTime.now().plusHours(2)
        );

        String oldToken =
                scheduleState.getActiveToken();

        assertNotNull(oldToken);

        CountDownLatch startSignal =
                new CountDownLatch(1);

        Future<?> replaceTask = executor.submit(() -> {

            startSignal.await();

            scheduler.scheduleDailyReminder(
                    context,
                    LocalTime.now().plusHours(3)
            );

            return null;
        });

        Future<Boolean> rescheduleTask =
                executor.submit(() -> {

                    startSignal.await();

                    return scheduler.scheduleNextReminder(
                            context,
                            LocalTime.now().plusHours(2),
                            oldToken
                    );
                });

        startSignal.countDown();

        replaceTask.get(20, TimeUnit.SECONDS);

        rescheduleTask.get(20, TimeUnit.SECONDS);

        String newToken =
                scheduleState.getActiveToken();

        assertNotNull(newToken);

        assertNotEquals(oldToken, newToken);

        assertFalse(
                scheduleState.isTokenActive(oldToken)
        );

        assertTrue(
                scheduleState.isTokenActive(newToken)
        );

        assertEquals(1, countPendingWork());
    }

    // 計算尚未完成的排程數量
    private int countPendingWork() throws Exception {

        List<WorkInfo> workInfos = workManager
                .getWorkInfosForUniqueWork(WORK_NAME)
                .get(10, TimeUnit.SECONDS);

        int count = 0;

        for (WorkInfo info : workInfos) {

            if (!info.getState().isFinished()) {

                count++;
            }
        }

        return count;
    }
}