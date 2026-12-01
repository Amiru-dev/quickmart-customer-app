package com.sparkflow.quickmart.customer.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.telephony.SmsMessage;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SmsReceiver extends BroadcastReceiver {

    public interface OtpListener {
        void onOtpReceived(String otp);
    }

    private static OtpListener otpListener;

    public static void setOtpListener(OtpListener listener) {
        otpListener = listener;
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent.getAction() == null) return;

        Bundle bundle = intent.getExtras();
        if (bundle == null) return;

        Object[] pdus = (Object[]) bundle.get("pdus");
        if (pdus == null) return;

        for (Object pdu : pdus) {
            SmsMessage smsMessage = SmsMessage.createFromPdu((byte[]) pdu);
            String messageBody = smsMessage.getMessageBody();

            // Extract 6-digit OTP from message
            Pattern pattern = Pattern.compile("(\\d{6})");
            Matcher matcher = pattern.matcher(messageBody);

            if (matcher.find()) {
                String otp = matcher.group(1);
                if (otpListener != null) {
                    otpListener.onOtpReceived(otp);
                }
            }
        }
    }
}