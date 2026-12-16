package com.appdroid.hellokrushi.Activities.OTP;

public interface OtpReceivedInterface {
    void onOtpReceived(String otp);
    void onOtpTimeout();
}
