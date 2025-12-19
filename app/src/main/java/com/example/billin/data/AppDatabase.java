package com.example.billin.data;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {Bill.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    // DAO的抽象getter方法
    public abstract BillDao billDao();

    // 单例模式，防止多个数据库实例
    private static volatile AppDatabase INSTANCE;

    // 线程池，用于在后台线程执行数据库操作
    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor = Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    // 获取数据库单例
    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(), AppDatabase.class, "bill_database").addCallback(roomDatabaseCallback).build();
                }
            }
        }
        return INSTANCE;
    }

    // 数据库创建时的回调，可以用于预填充数据
    private static final RoomDatabase.Callback roomDatabaseCallback = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);

            databaseWriteExecutor.execute(() -> {
                // 在这里可以预填充一些初始数据
                BillDao dao = INSTANCE.billDao();

                // 示例：添加一些初始数据（可选）
                // 注意：这里的时间戳可能需要调整
                /*
                Bill bill1 = new Bill(100.0, "income", "工资", "月薪", new Date());
                Bill bill2 = new Bill(50.0, "expense", "餐饮", "午餐", new Date());
                dao.insert(bill1);
                dao.insert(bill2);
                */
            });
        }

        @Override
        public void onOpen(@NonNull SupportSQLiteDatabase db) {
            super.onOpen(db);
            // 数据库打开时的操作
        }
    };

    // 关闭数据库连接（可选，通常在应用退出时调用）
    public static void closeDatabase() {
        if (INSTANCE != null && INSTANCE.isOpen()) {
            INSTANCE.close();
            INSTANCE = null;
        }
        databaseWriteExecutor.shutdown();
    }
}
