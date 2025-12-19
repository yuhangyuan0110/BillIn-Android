package com.example.billin.data;

import android.app.Application;
import android.util.Log;

import androidx.lifecycle.LiveData;

import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutorService;

public class BillRepository {
    private static final String TAG = "BillRepository";

    private final BillDao billDao;
    private final LiveData<List<Bill>> allBills;
    private final LiveData<Double> totalIncome;
    private final LiveData<Double> totalExpense;
    private final LiveData<Double> balance;
    private final ExecutorService executorService;

    public BillRepository(Application application) {
        AppDatabase database = AppDatabase.getDatabase(application);
        billDao = database.billDao();
        allBills = billDao.getAllBills();
        totalIncome = billDao.getTotalIncome();
        totalExpense = billDao.getTotalExpense();
        balance = billDao.getBalance();
        executorService = AppDatabase.databaseWriteExecutor;
    }

    // 获取所有账单（LiveData观察）
    public LiveData<List<Bill>> getAllBills() {
        return allBills;
    }

    // 获取总收入
    public LiveData<Double> getTotalIncome() {
        return totalIncome;
    }

    // 获取总支出
    public LiveData<Double> getTotalExpense() {
        return totalExpense;
    }

    // 获取余额
    public LiveData<Double> getBalance() {
        return balance;
    }

    // 插入账单（异步）
    public void insert(Bill bill) {
        executorService.execute(() -> {
            try {
                billDao.insert(bill);
                Log.d(TAG, "账单插入成功: " + bill.getDescription());
            } catch (Exception e) {
                Log.e(TAG, "账单插入失败: " + e.getMessage());
            }
        });
    }

    // 更新账单（异步）
    public void update(Bill bill) {
        executorService.execute(() -> {
            try {
                billDao.update(bill);
                Log.d(TAG, "账单更新成功, ID: " + bill.getId());
            } catch (Exception e) {
                Log.e(TAG, "账单更新失败: " + e.getMessage());
            }
        });
    }

    // 删除账单（异步）
    public void delete(Bill bill) {
        executorService.execute(() -> {
            try {
                billDao.delete(bill);
                Log.d(TAG, "账单删除成功, ID: " + bill.getId());
            } catch (Exception e) {
                Log.e(TAG, "账单删除失败: " + e.getMessage());
            }
        });
    }

    // 根据ID删除账单（异步）
    public void deleteById(int id) {
        executorService.execute(() -> {
            try {
                billDao.deleteById(id);
                Log.d(TAG, "账单删除成功, ID: " + id);
            } catch (Exception e) {
                Log.e(TAG, "账单删除失败: " + e.getMessage());
            }
        });
    }

    // 删除所有账单（异步）
    public void deleteAll() {
        executorService.execute(() -> {
            try {
                billDao.deleteAll();
                Log.d(TAG, "所有账单已删除");
            } catch (Exception e) {
                Log.e(TAG, "删除所有账单失败: " + e.getMessage());
            }
        });
    }

    // 按类型获取账单
    public LiveData<List<Bill>> getBillsByType(String type) {
        return billDao.getBillsByType(type);
    }

    // 按月份获取账单
    public LiveData<List<Bill>> getBillsByMonth(String yearMonth) {
        return billDao.getBillsByMonth(yearMonth);
    }

    // 添加示例数据（用于测试）
//    public void addSampleData() {
//        executorService.execute(() -> {
//            try {
//                // 清除旧数据
//                billDao.deleteAll();
//
//                // 获取当前时间戳
//                long currentTime = System.currentTimeMillis();
//                long oneDay = 24 * 60 * 60 * 1000; // 一天的毫秒数
//
//                // 添加示例收入
//                Bill income1 = new Bill(5000.0, "income", "工资", "3月工资", currentTime);
//                Bill income2 = new Bill(1000.0, "income", "兼职", "周末兼职", currentTime - oneDay);
//
//                // 添加示例支出（分布在不同的时间）
//                Bill expense1 = new Bill(30.0, "expense", "餐饮", "早餐", currentTime);
//                Bill expense2 = new Bill(50.0, "expense", "餐饮", "午餐", currentTime - oneDay);
//                Bill expense3 = new Bill(200.0, "expense", "购物", "超市购物", currentTime - 2 * oneDay);
//                Bill expense4 = new Bill(80.0, "expense", "交通", "地铁卡充值", currentTime - 3 * oneDay);
//
//                billDao.insert(income1);
//                billDao.insert(income2);
//                billDao.insert(expense1);
//                billDao.insert(expense2);
//                billDao.insert(expense3);
//                billDao.insert(expense4);
//
//                Log.d(TAG, "示例数据添加成功");
//            } catch (Exception e) {
//                Log.e(TAG, "添加示例数据失败: " + e.getMessage());
//            }
//        });
//    }
}