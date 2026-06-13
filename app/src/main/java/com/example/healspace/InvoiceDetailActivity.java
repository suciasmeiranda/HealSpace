package com.example.healspace;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.pdf.PdfDocument;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.ParcelFileDescriptor;
import android.print.PageRange;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintDocumentInfo;
import android.print.PrintManager;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.healspace.api.InvoiceRequest;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Locale;

public class InvoiceDetailActivity extends AppCompatActivity {

    private View layoutToPrint;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_invoice_detail);

        InvoiceRequest item = (InvoiceRequest) getIntent().getSerializableExtra("INVOICE_DATA");
        layoutToPrint = findViewById(R.id.layout_invoice_print);

        if (item != null) {
            ((TextView) findViewById(R.id.inv_id)).setText("INV #" + item.getInvoiceId());
            ((TextView) findViewById(R.id.inv_date)).setText(item.getTanggalKonsul());
            ((TextView) findViewById(R.id.inv_patient_name)).setText(item.getNamaPasien());
            ((TextView) findViewById(R.id.inv_desc)).setText("Consultation with " + item.getNamaPsikolog());
            
            String formattedAmount = String.format(Locale.getDefault(), "Rp %,d", item.getTotalBayar());
            ((TextView) findViewById(R.id.inv_amount)).setText(formattedAmount);
            ((TextView) findViewById(R.id.inv_total)).setText(formattedAmount);
            
            TextView tvStatus = findViewById(R.id.inv_status);
            tvStatus.setText("STATUS: " + item.getStatusBayar().toUpperCase());
            if (item.getStatusBayar().equalsIgnoreCase("lunas")) {
                tvStatus.setTextColor(Color.parseColor("#2E7D32"));
            }
        }

        findViewById(R.id.btn_print_invoice).setOnClickListener(v -> doPrint());
    }

    private void doPrint() {
        PrintManager printManager = (PrintManager) getSystemService(Context.PRINT_SERVICE);
        String jobName = getString(R.string.app_name) + " Document";
        
        printManager.print(jobName, new PrintDocumentAdapter() {
            @Override
            public void onLayout(PrintAttributes oldAttributes, PrintAttributes newAttributes, CancellationSignal cancellationSignal, LayoutResultCallback callback, Bundle extras) {
                if (cancellationSignal.isCanceled()) {
                    callback.onLayoutCancelled();
                    return;
                }
                PrintDocumentInfo pdi = new PrintDocumentInfo.Builder("invoice.pdf").setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT).build();
                callback.onLayoutFinished(pdi, true);
            }

            @Override
            public void onWrite(PageRange[] pages, ParcelFileDescriptor destination, CancellationSignal cancellationSignal, WriteResultCallback callback) {
                PdfDocument pdfDocument = new PdfDocument();
                PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(layoutToPrint.getWidth(), layoutToPrint.getHeight(), 1).create();
                PdfDocument.Page page = pdfDocument.startPage(pageInfo);

                Canvas canvas = page.getCanvas();
                layoutToPrint.draw(canvas);
                pdfDocument.finishPage(page);

                try {
                    pdfDocument.writeTo(new FileOutputStream(destination.getFileDescriptor()));
                } catch (IOException e) {
                    callback.onWriteFailed(e.toString());
                    return;
                } finally {
                    pdfDocument.close();
                }
                callback.onWriteFinished(new PageRange[]{PageRange.ALL_PAGES});
                Toast.makeText(InvoiceDetailActivity.this, "Invoice siap dicetak!", Toast.LENGTH_SHORT).show();
            }
        }, null);
    }
}
