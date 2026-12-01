package com.sparkflow.quickmart.customer.ui.invoice;

import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.sparkflow.quickmart.customer.R;
import com.sparkflow.quickmart.customer.data.api.ApiClient;
import com.sparkflow.quickmart.customer.data.model.*;
import com.sparkflow.quickmart.customer.databinding.ActivityInvoiceBinding;
import com.sparkflow.quickmart.customer.util.Constants;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class InvoiceActivity extends AppCompatActivity {

    private ActivityInvoiceBinding binding;
    private OrderResponse currentOrder;
    private long orderId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityInvoiceBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        orderId = getIntent().getLongExtra(Constants.EXTRA_ORDER_ID, -1);
        if (orderId == -1) {
            finish();
            return;
        }

        binding.ivBack.setOnClickListener(v -> onBackPressed());
        binding.ivDownload.setOnClickListener(v -> generatePdf());
        binding.ivEmail.setOnClickListener(v -> emailInvoice());

        loadOrder();
    }

    private void loadOrder() {
        ApiClient.getApiService().getOrder(orderId).enqueue(new Callback<ApiResponse<OrderResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<OrderResponse>> call, Response<ApiResponse<OrderResponse>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    currentOrder = response.body().getData();
                    displayInvoice();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<OrderResponse>> call, Throwable t) {
                Toast.makeText(InvoiceActivity.this, "Failed to load order", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayInvoice() {
        binding.tvInvoiceNo.setText("INV-" + currentOrder.getOrderNumber());
        binding.tvCustomerName.setText(currentOrder.getCustomerName());
        binding.tvStatus.setText(currentOrder.getPaymentStatus());

        if (currentOrder.getOrderedAt() != null) {
            binding.tvDate.setText(currentOrder.getOrderedAt().replace("T", " ").substring(0, Math.min(16, currentOrder.getOrderedAt().length())));
        }

        // Items
        binding.itemsContainer.removeAllViews();
        if (currentOrder.getItems() != null) {
            for (OrderResponse.OrderItemResponse item : currentOrder.getItems()) {
                View itemView = getLayoutInflater().inflate(R.layout.item_invoice_product, binding.itemsContainer, false);
                ((TextView) itemView.findViewById(R.id.tvName)).setText(item.getProductName());
                ((TextView) itemView.findViewById(R.id.tvQty)).setText(String.valueOf(item.getQuantity()));
                ((TextView) itemView.findViewById(R.id.tvAmount)).setText(String.format(Locale.getDefault(), "LKR %.2f", item.getSubtotal()));
                binding.itemsContainer.addView(itemView);
            }
        }

        binding.tvSubtotal.setText(String.format(Locale.getDefault(), "LKR %.2f", currentOrder.getSubtotal()));
        binding.tvDeliveryCharge.setText(String.format(Locale.getDefault(), "LKR %.2f", currentOrder.getDeliveryCharge()));

        if (currentOrder.getDiscountAmount() > 0) {
            binding.discountRow.setVisibility(View.VISIBLE);
            binding.tvDiscount.setText(String.format(Locale.getDefault(), "-LKR %.2f", currentOrder.getDiscountAmount()));
        }

        binding.tvTotal.setText(String.format(Locale.getDefault(), "LKR %.2f", currentOrder.getTotalAmount()));
    }

    private void generatePdf() {
        if (currentOrder == null) return;

        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        Paint titlePaint = new Paint();
        titlePaint.setTextSize(28);
        titlePaint.setFakeBoldText(true);
        titlePaint.setColor(0xFF4CAF50);

        Paint headerPaint = new Paint();
        headerPaint.setTextSize(14);
        headerPaint.setFakeBoldText(true);

        Paint bodyPaint = new Paint();
        bodyPaint.setTextSize(12);

        Paint linePaint = new Paint();
        linePaint.setColor(0xFFCCCCCC);
        linePaint.setStrokeWidth(1);

        int x = 50;
        int y = 60;

        // Title
        canvas.drawText("QuickMart", x, y, titlePaint);
        y += 25;
        bodyPaint.setColor(0xFF757575);
        canvas.drawText("INVOICE", x, y, bodyPaint);
        y += 10;
        canvas.drawLine(x, y, 545, y, linePaint);
        y += 25;

        // Order info
        bodyPaint.setColor(0xFF212121);
        canvas.drawText("Invoice: INV-" + currentOrder.getOrderNumber(), x, y, bodyPaint);
        y += 18;
        canvas.drawText("Customer: " + currentOrder.getCustomerName(), x, y, bodyPaint);
        y += 18;
        canvas.drawText("Address: " + currentOrder.getDeliveryAddress(), x, y, bodyPaint);
        y += 18;
        canvas.drawText("Payment: " + (currentOrder.getPaymentMethod().equals("COD") ? "Cash on Delivery" : "Paid Online"), x, y, bodyPaint);
        y += 18;
        canvas.drawText("Status: " + currentOrder.getPaymentStatus(), x, y, bodyPaint);
        y += 15;
        canvas.drawLine(x, y, 545, y, linePaint);
        y += 20;

        // Items header
        canvas.drawText("Item", x, y, headerPaint);
        canvas.drawText("Qty", 350, y, headerPaint);
        canvas.drawText("Amount", 430, y, headerPaint);
        y += 5;
        canvas.drawLine(x, y, 545, y, linePaint);
        y += 18;

        // Items
        if (currentOrder.getItems() != null) {
            for (OrderResponse.OrderItemResponse item : currentOrder.getItems()) {
                canvas.drawText(item.getProductName(), x, y, bodyPaint);
                canvas.drawText(String.valueOf(item.getQuantity()), 360, y, bodyPaint);
                canvas.drawText(String.format(Locale.getDefault(), "LKR %.2f", item.getSubtotal()), 430, y, bodyPaint);
                y += 18;
            }
        }

        y += 5;
        canvas.drawLine(x, y, 545, y, linePaint);
        y += 20;

        // Totals
        canvas.drawText("Subtotal:", x, y, bodyPaint);
        canvas.drawText(String.format(Locale.getDefault(), "LKR %.2f", currentOrder.getSubtotal()), 430, y, bodyPaint);
        y += 18;
        canvas.drawText("Delivery:", x, y, bodyPaint);
        canvas.drawText(String.format(Locale.getDefault(), "LKR %.2f", currentOrder.getDeliveryCharge()), 430, y, bodyPaint);
        y += 18;

        if (currentOrder.getDiscountAmount() > 0) {
            canvas.drawText("Discount:", x, y, bodyPaint);
            canvas.drawText(String.format(Locale.getDefault(), "-LKR %.2f", currentOrder.getDiscountAmount()), 430, y, bodyPaint);
            y += 18;
        }

        y += 5;
        linePaint.setColor(0xFF4CAF50);
        linePaint.setStrokeWidth(2);
        canvas.drawLine(x, y, 545, y, linePaint);
        y += 22;

        titlePaint.setTextSize(16);
        canvas.drawText("TOTAL: LKR " + String.format(Locale.getDefault(), "%.2f", currentOrder.getTotalAmount()), x, y, titlePaint);

        y += 40;
        bodyPaint.setColor(0xFF9E9E9E);
        bodyPaint.setTextSize(10);
        canvas.drawText("Thank you for shopping with QuickMart!", x, y, bodyPaint);
        y += 14;
        canvas.drawText("Powered by SparkFlow Pvt Ltd", x, y, bodyPaint);

        document.finishPage(page);

        try {
            File pdfDir = new File(getExternalFilesDir(null), "invoices");
            if (!pdfDir.exists()) pdfDir.mkdirs();

            File file = new File(pdfDir, "QuickMart_Invoice_" + currentOrder.getOrderNumber() + ".pdf");
            document.writeTo(new FileOutputStream(file));
            Toast.makeText(this, "Invoice saved! 📄\n" + file.getAbsolutePath(), Toast.LENGTH_LONG).show();
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to save PDF", Toast.LENGTH_SHORT).show();
        } finally {
            document.close();
        }
    }

    private void emailInvoice() {
        if (currentOrder == null) {
            Toast.makeText(this, "Invoice not loaded yet", Toast.LENGTH_SHORT).show();
            return;
        }

        // Generate the PDF first
        File pdfFile = generatePdfFile();
        if (pdfFile == null) {
            Toast.makeText(this, "Failed to generate invoice PDF", Toast.LENGTH_SHORT).show();
            return;
        }

        // Get a content URI via FileProvider
        Uri pdfUri = FileProvider.getUriForFile(
                this,
                getPackageName() + ".fileprovider",
                pdfFile
        );

        // Build the email body text
        StringBuilder body = new StringBuilder();
        body.append("Dear Customer,\n\n");
        body.append("Please find attached your QuickMart invoice.\n\n");
        body.append("Invoice No: INV-").append(currentOrder.getOrderNumber()).append("\n");
        body.append("Total: LKR ").append(String.format(Locale.getDefault(), "%.2f", currentOrder.getTotalAmount())).append("\n");
        body.append("Status: ").append(currentOrder.getPaymentStatus()).append("\n\n");
        body.append("Thank you for shopping with QuickMart!\n");
        body.append("- SparkFlow Pvt Ltd");

        // Create email intent
        Intent emailIntent = new Intent(Intent.ACTION_SEND);
        emailIntent.setType("application/pdf");
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, "QuickMart Invoice - INV-" + currentOrder.getOrderNumber());
        emailIntent.putExtra(Intent.EXTRA_TEXT, body.toString());
        emailIntent.putExtra(Intent.EXTRA_STREAM, pdfUri);
        emailIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        // Launch email chooser
        if (emailIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(Intent.createChooser(emailIntent, "Send Invoice via Email"));
        } else {
            // Fallback: launch chooser anyway (works on most devices)
            startActivity(Intent.createChooser(emailIntent, "Send Invoice via Email"));
        }
    }

    /**
     * Generates the PDF file and returns the File reference.
     * Reuses the same PDF generation logic as generatePdf() but returns the file.
     */
    private File generatePdfFile() {
        if (currentOrder == null) return null;

        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        Paint titlePaint = new Paint();
        titlePaint.setTextSize(28);
        titlePaint.setFakeBoldText(true);
        titlePaint.setColor(0xFF4CAF50);

        Paint headerPaint = new Paint();
        headerPaint.setTextSize(14);
        headerPaint.setFakeBoldText(true);

        Paint bodyPaint = new Paint();
        bodyPaint.setTextSize(12);

        Paint linePaint = new Paint();
        linePaint.setColor(0xFFCCCCCC);
        linePaint.setStrokeWidth(1);

        int x = 50;
        int y = 60;

        canvas.drawText("QuickMart", x, y, titlePaint);
        y += 25;
        bodyPaint.setColor(0xFF757575);
        canvas.drawText("INVOICE", x, y, bodyPaint);
        y += 10;
        canvas.drawLine(x, y, 545, y, linePaint);
        y += 25;

        bodyPaint.setColor(0xFF212121);
        canvas.drawText("Invoice: INV-" + currentOrder.getOrderNumber(), x, y, bodyPaint);
        y += 18;
        canvas.drawText("Customer: " + currentOrder.getCustomerName(), x, y, bodyPaint);
        y += 18;
        canvas.drawText("Address: " + currentOrder.getDeliveryAddress(), x, y, bodyPaint);
        y += 18;
        canvas.drawText("Payment: " + (currentOrder.getPaymentMethod().equals("COD") ? "Cash on Delivery" : "Paid Online"), x, y, bodyPaint);
        y += 18;
        canvas.drawText("Status: " + currentOrder.getPaymentStatus(), x, y, bodyPaint);
        y += 15;
        canvas.drawLine(x, y, 545, y, linePaint);
        y += 20;

        canvas.drawText("Item", x, y, headerPaint);
        canvas.drawText("Qty", 350, y, headerPaint);
        canvas.drawText("Amount", 430, y, headerPaint);
        y += 5;
        canvas.drawLine(x, y, 545, y, linePaint);
        y += 18;

        if (currentOrder.getItems() != null) {
            for (OrderResponse.OrderItemResponse item : currentOrder.getItems()) {
                canvas.drawText(item.getProductName(), x, y, bodyPaint);
                canvas.drawText(String.valueOf(item.getQuantity()), 360, y, bodyPaint);
                canvas.drawText(String.format(Locale.getDefault(), "LKR %.2f", item.getSubtotal()), 430, y, bodyPaint);
                y += 18;
            }
        }

        y += 5;
        canvas.drawLine(x, y, 545, y, linePaint);
        y += 20;

        canvas.drawText("Subtotal:", x, y, bodyPaint);
        canvas.drawText(String.format(Locale.getDefault(), "LKR %.2f", currentOrder.getSubtotal()), 430, y, bodyPaint);
        y += 18;
        canvas.drawText("Delivery:", x, y, bodyPaint);
        canvas.drawText(String.format(Locale.getDefault(), "LKR %.2f", currentOrder.getDeliveryCharge()), 430, y, bodyPaint);
        y += 18;

        if (currentOrder.getDiscountAmount() > 0) {
            canvas.drawText("Discount:", x, y, bodyPaint);
            canvas.drawText(String.format(Locale.getDefault(), "-LKR %.2f", currentOrder.getDiscountAmount()), 430, y, bodyPaint);
            y += 18;
        }

        y += 5;
        linePaint.setColor(0xFF4CAF50);
        linePaint.setStrokeWidth(2);
        canvas.drawLine(x, y, 545, y, linePaint);
        y += 22;

        titlePaint.setTextSize(16);
        canvas.drawText("TOTAL: LKR " + String.format(Locale.getDefault(), "%.2f", currentOrder.getTotalAmount()), x, y, titlePaint);

        y += 40;
        bodyPaint.setColor(0xFF9E9E9E);
        bodyPaint.setTextSize(10);
        canvas.drawText("Thank you for shopping with QuickMart!", x, y, bodyPaint);
        y += 14;
        canvas.drawText("Powered by SparkFlow Pvt Ltd", x, y, bodyPaint);

        document.finishPage(page);

        try {
            File pdfDir = new File(getExternalFilesDir(null), "invoices");
            if (!pdfDir.exists()) pdfDir.mkdirs();

            File file = new File(pdfDir, "QuickMart_Invoice_" + currentOrder.getOrderNumber() + ".pdf");
            document.writeTo(new FileOutputStream(file));
            return file;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        } finally {
            document.close();
        }
    }
}