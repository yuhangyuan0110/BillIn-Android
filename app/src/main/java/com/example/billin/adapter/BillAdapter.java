package com.example.billin.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.billin.R;
import com.example.billin.data.Bill;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class BillAdapter extends RecyclerView.Adapter<BillAdapter.BillViewHolder> {

    private List<Bill> billList;
    private OnItemClickListener listener;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    // 定义点击事件接口
    public interface OnItemClickListener {
        void onItemClick(Bill bill);

        void onItemLongClick(Bill bill);
    }

    // 构造方法
    public BillAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    // 更新数据
    public void setBillList(List<Bill> bills) {
        this.billList = bills;
        notifyDataSetChanged();
    }

    // 创建ViewHolder
    @NonNull
    @Override
    public BillViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_bill, parent, false);
        return new BillViewHolder(view);
    }

    // 绑定数据到ViewHolder
    @Override
    public void onBindViewHolder(@NonNull BillViewHolder holder, int position) {
        if (billList != null) {
            Bill currentBill = billList.get(position);
            holder.bind(currentBill);

            // 设置点击事件
            holder.itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(currentBill);
                }
            });

            // 设置长按事件
            holder.itemView.setOnLongClickListener(v -> {
                if (listener != null) {
                    listener.onItemLongClick(currentBill);
                    return true;
                }
                return false;
            });
        }
    }

    // 获取数据项数量
    @Override
    public int getItemCount() {
        return billList != null ? billList.size() : 0;
    }

    // ViewHolder内部类
    class BillViewHolder extends RecyclerView.ViewHolder {
        private final ImageView ivType;
        private final TextView tvAmount;
        private final TextView tvCategory;
        private final TextView tvDescription;
        private final TextView tvDate;

        public BillViewHolder(@NonNull View itemView) {
            super(itemView);
            // 初始化视图组件
            ivType = itemView.findViewById(R.id.iv_type);
            tvAmount = itemView.findViewById(R.id.tv_amount);
            tvCategory = itemView.findViewById(R.id.tv_category);
            tvDescription = itemView.findViewById(R.id.tv_description);
            tvDate = itemView.findViewById(R.id.tv_date);
        }

        public void bind(Bill bill) {
            // 设置金额（格式化为两位小数）
            String amountText = String.format(Locale.getDefault(), "¥%.2f", bill.getAmount());
            tvAmount.setText(amountText);

            // 根据类型设置颜色
            if ("income".equals(bill.getType())) {
                // 收入：绿色
                tvAmount.setTextColor(Color.parseColor("#4CAF50"));
                ivType.setImageResource(android.R.drawable.ic_input_add);
                ivType.setColorFilter(Color.parseColor("#4CAF50"));
            } else {
                // 支出：红色
                tvAmount.setTextColor(Color.parseColor("#F44336"));
                ivType.setImageResource(android.R.drawable.ic_delete);
                ivType.setColorFilter(Color.parseColor("#F44336"));
            }

            // 设置其他文本
            tvCategory.setText(bill.getCategory());
            tvDescription.setText(bill.getDescription());

            // 格式化时间戳为日期
            if (bill.getTimestamp() > 0) {
                Date date = new Date(bill.getTimestamp());
                String dateString = dateFormat.format(date);
                tvDate.setText(dateString);
            } else {
                tvDate.setText("");
            }
        }
    }

    // 获取指定位置的账单
    public Bill getBillAtPosition(int position) {
        if (billList != null && position >= 0 && position < billList.size()) {
            return billList.get(position);
        }
        return null;
    }

    // 清除所有数据
    public void clear() {
        if (billList != null) {
            billList.clear();
            notifyDataSetChanged();
        }
    }
}