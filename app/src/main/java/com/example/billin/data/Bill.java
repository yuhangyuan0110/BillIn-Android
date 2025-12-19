package com.example.billin.data;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "bills")
public class Bill {
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    private int id;

    @ColumnInfo(name = "amount")
    private double amount;

    @ColumnInfo(name = "type")
    private String type; // "income" 收入 / "expense" 支出

    @ColumnInfo(name = "category")
    private String category; // 类别：餐饮、交通、购物等

    @ColumnInfo(name = "description")
    private String description;

    @ColumnInfo(name = "date")
    private long timestamp; // 改为long类型，存储时间戳

    // 构造方法
    public Bill(double amount, String type, String category, String description, long timestamp) {
        this.amount = amount;
        this.type = type;
        this.category = category;
        this.description = description;
        this.timestamp = timestamp;
    }

    // Getter 和 Setter 方法
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}