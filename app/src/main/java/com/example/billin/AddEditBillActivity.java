package com.example.billin;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.billin.data.Bill;
import com.example.billin.viewmodel.BillViewModel;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddEditBillActivity extends AppCompatActivity {

    private EditText etAmount, etDescription;
    private RadioGroup rgType;
    private RadioButton rbIncome, rbExpense;
    private Spinner spinnerCategory;
    private Button btnDate, btnSave, btnCancel;

    private BillViewModel billViewModel;
    private Calendar selectedDate;
    private Bill currentBill; // 用于编辑模式
    private boolean isEditMode = false;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_bill);

        initViews();
        setupViewModel();
        setupCategorySpinner();
        setupDatePicker();
        setupClickListeners();

        // 检查是否是从MainActivity传递过来的账单（编辑模式）
        checkEditMode();
    }

    private void initViews() {
        etAmount = findViewById(R.id.et_amount);
        etDescription = findViewById(R.id.et_description);
        rgType = findViewById(R.id.rg_type);
        rbIncome = findViewById(R.id.rb_income);
        rbExpense = findViewById(R.id.rb_expense);
        spinnerCategory = findViewById(R.id.spinner_category);
        btnDate = findViewById(R.id.btn_date);
        btnSave = findViewById(R.id.btn_save);
        btnCancel = findViewById(R.id.btn_cancel);
        progressBar = findViewById(R.id.progress_bar);

        // 默认选择支出（因为支出更常见）
        rbExpense.setChecked(true);

        // 设置默认日期为今天
        selectedDate = Calendar.getInstance();
        updateDateButton();
    }

    private void setupViewModel() {
        billViewModel = new BillViewModel(getApplication());
    }

    private void setupCategorySpinner() {
        // 设置分类选项
        String[] categories = {"餐饮", "交通", "购物", "娱乐", "医疗", "教育", "房租", "水电费", "工资", "兼职", "投资", "其他"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);
    }

    private void setupDatePicker() {
        btnDate.setOnClickListener(v -> showDatePickerDialog());
    }

    private void showDatePickerDialog() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(this, new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                selectedDate.set(year, month, dayOfMonth);
                updateDateButton();
            }
        }, selectedDate.get(Calendar.YEAR), selectedDate.get(Calendar.MONTH), selectedDate.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.show();
    }

    private void updateDateButton() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        btnDate.setText(sdf.format(selectedDate.getTime()));
    }

    private void setupClickListeners() {
        btnSave.setOnClickListener(v -> saveBill());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void checkEditMode() {
        // 检查是否传递了账单ID（编辑模式）
        Bundle extras = getIntent().getExtras();
        if (extras != null && extras.containsKey("bill_id")) {
            isEditMode = true;
            int billId = extras.getInt("bill_id");

            // 这里应该从数据库加载账单数据，但为了简化，我们暂时只显示提示
            // 在实际应用中，你需要从数据库查询账单数据
            setTitle("编辑账单");
            btnSave.setText("更新");

//            Toast.makeText(this, "编辑功能需要从数据库加载数据", Toast.LENGTH_SHORT).show();
            // 从数据库加载账单数据
            loadBillData(billId);
        } else {
            setTitle("添加账单");
            btnSave.setText("保存");
        }
    }

    private void loadBillData(int billId) {
        showLoading();

        // 观察所有账单，找到对应的账单
        billViewModel.getAllBills().observe(this, bills -> {
            hideLoading();  // 确保在这里关闭加载

            if (bills != null) {
                boolean found = false;
                for (Bill bill : bills) {
                    if (bill.getId() == billId) {
                        currentBill = bill;
                        populateBillData(bill);
                        found = true;
                        break;
                    }
                }

                if (found) {
                    // 移除观察者，避免重复加载
                    billViewModel.getAllBills().removeObservers(this);
                } else {
                    Toast.makeText(this, "未找到账单数据", Toast.LENGTH_SHORT).show();
                    finish();
                }
            } else {
                Toast.makeText(this, "数据加载失败", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void populateBillData(Bill bill) {
        // 填充金额
        etAmount.setText(String.format(Locale.getDefault(), "%.2f", bill.getAmount()));

        // 设置类型
        if ("income".equals(bill.getType())) {
            rbIncome.setChecked(true);
        } else {
            rbExpense.setChecked(true);
        }

        // 设置分类
        String category = bill.getCategory();
        for (int i = 0; i < spinnerCategory.getCount(); i++) {
            if (spinnerCategory.getItemAtPosition(i).toString().equals(category)) {
                spinnerCategory.setSelection(i);
                break;
            }
        }

        // 设置描述
        etDescription.setText(bill.getDescription());

        // 设置日期
        selectedDate.setTimeInMillis(bill.getTimestamp());
        updateDateButton();
    }

    private void saveBill() {
        // 验证输入
        if (!validateInput()) {
            return;
        }

        // 获取用户输入
        double amount = Double.parseDouble(etAmount.getText().toString());
        String type = rbIncome.isChecked() ? "income" : "expense";
        String category = spinnerCategory.getSelectedItem().toString();
        String description = etDescription.getText().toString();
        long timestamp = selectedDate.getTimeInMillis();

        if (isEditMode && currentBill != null) {
            // 编辑模式：更新现有账单
            currentBill.setAmount(amount);
            currentBill.setType(type);
            currentBill.setCategory(category);
            currentBill.setDescription(description);
            currentBill.setTimestamp(timestamp);

            billViewModel.update(currentBill);
            Toast.makeText(this, "账单已更新", Toast.LENGTH_SHORT).show();
        } else {
            // 添加模式：创建新账单
            Bill newBill = new Bill(amount, type, category, description, timestamp);
            billViewModel.insert(newBill);
            Toast.makeText(this, "账单已添加", Toast.LENGTH_SHORT).show();
        }

        // 返回MainActivity
        finish();
    }

    private boolean validateInput() {
        // 检查金额
        String amountStr = etAmount.getText().toString().trim();
        if (amountStr.isEmpty()) {
            etAmount.setError("请输入金额");
            etAmount.requestFocus();
            return false;
        }

        try {
            double amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                etAmount.setError("金额必须大于0");
                etAmount.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            etAmount.setError("请输入有效的金额");
            etAmount.requestFocus();
            return false;
        }

        // 检查描述
        String description = etDescription.getText().toString().trim();
        if (description.isEmpty()) {
            etDescription.setError("请输入描述");
            etDescription.requestFocus();
            return false;
        }

        return true;
    }

    private void showLoading() {
        progressBar.setVisibility(View.VISIBLE);
        setInputEnabled(false);
    }

    private void hideLoading() {
        progressBar.setVisibility(View.GONE);
        setInputEnabled(true);
    }

    private void setInputEnabled(boolean enabled) {
        etAmount.setEnabled(enabled);
        etDescription.setEnabled(enabled);
        rgType.setEnabled(enabled);
        rbIncome.setEnabled(enabled);
        rbExpense.setEnabled(enabled);
        spinnerCategory.setEnabled(enabled);
        btnDate.setEnabled(enabled);
        btnSave.setEnabled(enabled);
        btnCancel.setEnabled(enabled);
    }
}