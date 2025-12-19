package com.example.billin.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.billin.data.Bill;
import com.example.billin.data.BillRepository;

import java.util.List;

public class BillViewModel extends AndroidViewModel {
    private final BillRepository repository;
    private final LiveData<List<Bill>> allBills;
    private final LiveData<Double> totalIncome;
    private final LiveData<Double> totalExpense;
    private final LiveData<Double> balance;

    // 用于筛选的LiveData
    private final MutableLiveData<String> currentFilterType = new MutableLiveData<>("all");
    private final MutableLiveData<String> currentFilterMonth = new MutableLiveData<>();

    public BillViewModel(@NonNull Application application) {
        super(application);
        repository = new BillRepository(application);
        allBills = repository.getAllBills();
        totalIncome = repository.getTotalIncome();
        totalExpense = repository.getTotalExpense();
        balance = repository.getBalance();
    }

    // 获取所有账单
    public LiveData<List<Bill>> getAllBills() {
        return allBills;
    }

    // 获取按类型筛选的账单
    public LiveData<List<Bill>> getBillsByType(String type) {
        return repository.getBillsByType(type);
    }

    // 获取按月份筛选的账单
    public LiveData<List<Bill>> getBillsByMonth(String yearMonth) {
        return repository.getBillsByMonth(yearMonth);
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

    // 插入账单
    public void insert(Bill bill) {
        repository.insert(bill);
    }

    // 更新账单
    public void update(Bill bill) {
        repository.update(bill);
    }

    // 删除账单
    public void delete(Bill bill) {
        repository.delete(bill);
    }

    // 根据ID删除账单
    public void deleteById(int id) {
        repository.deleteById(id);
    }

    // 删除所有账单
    public void deleteAll() {
        repository.deleteAll();
    }

    // 添加示例数据（用于测试）
//    public void addSampleData() {
//        repository.addSampleData();
//    }

    // 设置当前筛选类型
    public void setFilterType(String type) {
        currentFilterType.setValue(type);
    }

    // 获取当前筛选类型
    public LiveData<String> getFilterType() {
        return currentFilterType;
    }

    // 设置当前筛选月份
    public void setFilterMonth(String yearMonth) {
        currentFilterMonth.setValue(yearMonth);
    }

    // 获取当前筛选月份
    public LiveData<String> getFilterMonth() {
        return currentFilterMonth;
    }

    // 创建一个新的账单对象（方便UI层使用）
    public Bill createNewBill(double amount, String type, String category, String description, long timestamp) {
        return new Bill(amount, type, category, description, timestamp);
    }

    // 获取当前月份字符串（格式：YYYY-MM）
    public String getCurrentMonth() {
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM", java.util.Locale.getDefault());
        return sdf.format(new java.util.Date());
    }

    // 获取今天日期字符串（格式：YYYY-MM-DD）
    public String getTodayDate() {
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault());
        return sdf.format(new java.util.Date());
    }
}