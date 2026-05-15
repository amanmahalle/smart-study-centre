package com.mountreachsolution.libmanageadmin.Top_menu;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import com.mountreachsolution.libmanageadmin.R;

public class ReportIssueActivity extends AppCompatActivity {

    EditText etIssue;
    AppCompatButton btnReportIssue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_issue);

        etIssue = findViewById(R.id.etIssue);
        btnReportIssue = findViewById(R.id.btnReportIssue);

        btnReportIssue.setOnClickListener(v -> sendEmail());
    }

    private void sendEmail() {
        String issueText = etIssue.getText().toString().trim();

        if (issueText.isEmpty()) {
            Toast.makeText(this, "Please describe the issue.", Toast.LENGTH_SHORT).show();
            return;
        }

        String email = "parthdahaputedev@gmail.com";
        String subject = "Issue Reported";
        String body = issueText;

        // Encode subject and body to avoid special character issues
        String uriText = "mailto:" + email +
                "?subject=" + Uri.encode(subject) +
                "&body=" + Uri.encode(body);

        Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
        emailIntent.setData(Uri.parse(uriText));

        try {
            startActivity(Intent.createChooser(emailIntent, "Send Issue Report"));
        } catch (Exception e) {
            Toast.makeText(this, "No Email App Found", Toast.LENGTH_LONG).show();
        }
    }

}
