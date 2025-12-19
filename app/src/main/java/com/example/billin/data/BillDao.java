package com.example.billin.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface BillDao {

    // 插入单个账单
    @Insert
    void insert(Bill bill);

    // 插入多个账单
    @Insert
    void insertAll(Bill... bills);

    // 更新账单
    @Update
    void update(Bill bill);

    // 删除账单
    @Delete
    void delete(Bill bill);

    // 根据ID删除账单
    @Query("DELETE FROM bills WHERE id = :id")
    void deleteById(int id);

    // 删除所有账单
    @Query("DELETE FROM bills")
    void deleteAll();

    // 获取所有账单（按日期倒序）
    @Query("SELECT * FROM bills ORDER BY date DESC")
    LiveData<List<Bill>> getAllBills();

    // 根据类型获取账单（收入或支出）
    @Query("SELECT * FROM bills WHERE type = :type ORDER BY date DESC")
    LiveData<List<Bill>> getBillsByType(String type);

    // 根据月份获取账单（使用date列名）
    @Query("SELECT * FROM bills WHERE strftime('%Y-%m', date/1000, 'unixepoch') = :yearMonth ORDER BY date DESC")
    LiveData<List<Bill>> getBillsByMonth(String yearMonth);

    // 获取指定日期的账单（使用date列名）
    @Query("SELECT * FROM bills WHERE date(date/1000, 'unixepoch') = date(:dateString) ORDER BY date DESC")
    LiveData<List<Bill>> getBillsByDate(String dateString);

    // 获取总收入
    @Query("SELECT SUM(amount) FROM bills WHERE type = 'income'")
    LiveData<Double> getTotalIncome();

    // 获取总支出
    @Query("SELECT SUM(amount) FROM bills WHERE type = 'expense'")
    LiveData<Double> getTotalExpense();

    // 获取余额（收入-支出）
    @Query("SELECT " +
            "(SELECT IFNULL(SUM(amount), 0) FROM bills WHERE type = 'income') - " +
            "(SELECT IFNULL(SUM(amount), 0) FROM bills WHERE type = 'expense')")
    LiveData<Double> getBalance();
}