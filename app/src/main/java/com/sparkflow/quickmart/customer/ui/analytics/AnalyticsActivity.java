package com.sparkflow.quickmart.customer.ui.analytics;

import android.graphics.Color;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.*;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.sparkflow.quickmart.customer.R;
import com.sparkflow.quickmart.customer.data.api.ApiClient;
import com.sparkflow.quickmart.customer.data.model.*;
import com.sparkflow.quickmart.customer.data.preferences.PreferenceManager;
import com.sparkflow.quickmart.customer.databinding.ActivityAnalyticsBinding;

import java.util.*;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AnalyticsActivity extends AppCompatActivity {

    private ActivityAnalyticsBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAnalyticsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.ivBack.setOnClickListener(v -> onBackPressed());
        loadOrderData();
    }

    private void loadOrderData() {
        long userId = PreferenceManager.getInstance().getUserId();

        ApiClient.getApiService().getCustomerOrders(userId).enqueue(new Callback<ApiResponse<List<OrderResponse>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<OrderResponse>>> call, Response<ApiResponse<List<OrderResponse>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    List<OrderResponse> orders = response.body().getData();
                    displayStats(orders);
                    displayBarChart(orders);
                    displayPieChart(orders);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<OrderResponse>>> call, Throwable t) {
            }
        });
    }

    private void displayStats(List<OrderResponse> orders) {
        binding.tvTotalOrders.setText(String.valueOf(orders.size()));

        double totalSpent = 0;
        for (OrderResponse order : orders) {
            if ("PAID".equals(order.getPaymentStatus())) {
                totalSpent += order.getTotalAmount();
            }
        }
        binding.tvTotalSpent.setText(String.format(Locale.getDefault(), "LKR %.0f", totalSpent));
    }

    private void displayBarChart(List<OrderResponse> orders) {
        // Group spending by month
        Map<String, Float> monthlySpending = new LinkedHashMap<>();
        String[] months = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};

        for (String month : months) {
            monthlySpending.put(month, 0f);
        }

        for (OrderResponse order : orders) {
            if (order.getOrderedAt() != null && order.getOrderedAt().length() >= 7) {
                try {
                    int monthIndex = Integer.parseInt(order.getOrderedAt().substring(5, 7)) - 1;
                    if (monthIndex >= 0 && monthIndex < 12) {
                        String month = months[monthIndex];
                        monthlySpending.put(month, monthlySpending.get(month) + (float) order.getTotalAmount());
                    }
                } catch (Exception e) {
                    // Skip invalid dates
                }
            }
        }

        List<BarEntry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        int index = 0;
        for (Map.Entry<String, Float> entry : monthlySpending.entrySet()) {
            entries.add(new BarEntry(index, entry.getValue()));
            labels.add(entry.getKey());
            index++;
        }

        BarDataSet dataSet = new BarDataSet(entries, "Spending (LKR)");
        dataSet.setColor(Color.parseColor("#4CAF50"));
        dataSet.setValueTextSize(8f);
        dataSet.setDrawValues(false); // Hide values on top of bars to reduce clutter

        BarData data = new BarData(dataSet);
        data.setBarWidth(0.6f); // Thinner bars

        binding.barChart.setData(data);

        binding.barChart.getDescription().setEnabled(false);

        binding.barChart.getLegend().setVerticalAlignment(com.github.mikephil.charting.components.Legend.LegendVerticalAlignment.TOP);
        binding.barChart.getLegend().setHorizontalAlignment(com.github.mikephil.charting.components.Legend.LegendHorizontalAlignment.RIGHT);
        binding.barChart.getLegend().setTextSize(11f);

        // Fix X axis
        XAxis xAxis = binding.barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setLabelRotationAngle(-45f);
        xAxis.setTextSize(10f);
        xAxis.setDrawGridLines(false);
        xAxis.setLabelCount(12); // Show all 12 months

        // Fix Y axis
        binding.barChart.getAxisLeft().setTextSize(10f);
        binding.barChart.getAxisLeft().setAxisMinimum(0f);
        binding.barChart.getAxisRight().setEnabled(false);

        binding.barChart.setExtraBottomOffset(10f);
        binding.barChart.setExtraTopOffset(10f);
        binding.barChart.setFitBars(true);

        binding.barChart.animateY(1000);
        binding.barChart.invalidate();
    }

    private void displayPieChart(List<OrderResponse> orders) {
        Map<String, Integer> statusCounts = new HashMap<>();

        for (OrderResponse order : orders) {
            String status = order.getOrderStatus();
            statusCounts.put(status, statusCounts.getOrDefault(status, 0) + 1);
        }

        List<PieEntry> entries = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : statusCounts.entrySet()) {
            entries.add(new PieEntry(entry.getValue(), entry.getKey().replace("_", " ")));
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(
                Color.parseColor("#4CAF50"),
                Color.parseColor("#2196F3"),
                Color.parseColor("#FF9800"),
                Color.parseColor("#F44336"),
                Color.parseColor("#9C27B0"),
                Color.parseColor("#00BCD4")
        );
        dataSet.setValueTextSize(12f);
        dataSet.setValueTextColor(Color.WHITE);

        PieData data = new PieData(dataSet);
        binding.pieChart.setData(data);
        binding.pieChart.getDescription().setEnabled(false);
        binding.pieChart.setCenterText("Orders");
        binding.pieChart.setCenterTextSize(14f);
        binding.pieChart.setHoleRadius(40f);
        binding.pieChart.setTransparentCircleRadius(45f);
        binding.pieChart.animateXY(1000, 1000);
        binding.pieChart.invalidate();
    }
}