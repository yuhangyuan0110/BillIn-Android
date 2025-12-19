package com.example.billin;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.billin.adapter.BillAdapter;
import com.example.billin.data.Bill;
import com.example.billin.viewmodel.BillViewModel;

import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity implements BillAdapter.OnItemClickListener {

    private BillViewModel billViewModel;
    private BillAdapter adapter;

    private TextView tvTotalIncome;
    private TextView tvTotalExpense;
    private TextView tvBalance;
    private TextView tvEmpty;
    private RecyclerView recyclerView;
    private Button btnSampleData;
    private Button fabAdd;

    private DecimalFormat decimalFormat = new DecimalFormat("¥#,##0.00");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 初始化视图
        initViews();

        // 设置RecyclerView
        setupRecyclerView();

        // 初始化ViewModel
        initViewModel();

        // 设置点击事件
        setupClickListeners();
    }

    private void initViews() {
        tvTotalIncome = findViewById(R.id.tv_total_income);
        tvTotalExpense = findViewById(R.id.tv_total_expense);
        tvBalance = findViewById(R.id.tv_balance);
        tvEmpty = findViewById(R.id.tv_empty);
        recyclerView = findViewById(R.id.recycler_view);
//        btnSampleData = findViewById(R.id.btn_sample_data);
        fabAdd = findViewById(R.id.fab_add);

        // 设置标题
        TextView tvTitle = findViewById(R.id.tv_title);
        tvTitle.setText("BillIn 记账");
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new BillAdapter(this);
        recyclerView.setAdapter(adapter);
    }

    private void initViewModel() {
        billViewModel = new ViewModelProvider(this).get(BillViewModel.class);

        // 观察账单列表变化
        billViewModel.getAllBills().observe(this, bills -> {
            adapter.setBillList(bills);

            // 显示/隐藏空状态提示
            if (bills == null || bills.isEmpty()) {
                tvEmpty.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
            } else {
                tvEmpty.setVisibility(View.GONE);
                recyclerView.setVisibility(View.VISIBLE);
            }
        });

        // 观察总收入变化
        billViewModel.getTotalIncome().observe(this, totalIncome -> {
            if (totalIncome != null) {
                tvTotalIncome.setText(decimalFormat.format(totalIncome));
            } else {
                tvTotalIncome.setText("¥0.00");
            }
            updateBalance();
        });

        // 观察总支出变化
        billViewModel.getTotalExpense().observe(this, totalExpense -> {
            if (totalExpense != null) {
                tvTotalExpense.setText(decimalFormat.format(totalExpense));
            } else {
                tvTotalExpense.setText("¥0.00");
            }
            updateBalance();
        });
    }

    private void updateBalance() {
        Double income = billViewModel.getTotalIncome().getValue();
        Double expense = billViewModel.getTotalExpense().getValue();

        if (income != null && expense != null) {
            double balance = income - expense;
            tvBalance.setText(decimalFormat.format(balance));

            // 根据余额正负设置颜色
            if (balance >= 0) {
                tvBalance.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
            } else {
                tvBalance.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
            }
        } else {
            tvBalance.setText("¥0.00");
            tvBalance.setTextColor(getResources().getColor(android.R.color.holo_blue_dark));
        }
    }

    private void setupClickListeners() {
        // 添加示例数据按钮
//        btnSampleData.setOnClickListener(v -> {
//            billViewModel.addSampleData();
//            Toast.makeText(this, "示例数据已添加", Toast.LENGTH_SHORT).show();
//        });


        // 添加账单按钮
        fabAdd.setOnClickListener(v -> {
            // 跳转到添加账单页面
            Intent intent = new Intent(MainActivity.this, AddEditBillActivity.class);
            startActivity(intent);
        });
    }

    // 账单项点击事件
    @Override
    public void onItemClick(Bill bill) {
        // 跳转到编辑页面
        Intent intent = new Intent(MainActivity.this, AddEditBillActivity.class);
        intent.putExtra("bill_id", bill.getId());
        startActivity(intent);
    }

    // 账单项长按事件
    @Override
    public void onItemLongClick(Bill bill) {
        showDeleteConfirmationDialog(bill);
    }

    private void showDeleteConfirmationDialog(final Bill bill) {
        new AlertDialog.Builder(this)
                .setTitle("删除账单")
                .setMessage("确定要删除这个账单吗？\n分类: " + bill.getCategory() + "\n金额: ¥" + bill.getAmount())
                .setPositiveButton("删除", (dialog, which) -> {
                    billViewModel.delete(bill);
                    Toast.makeText(this, "账单已删除", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // 清理资源
        if (adapter != null) {
            adapter.clear();
        }
    }
}