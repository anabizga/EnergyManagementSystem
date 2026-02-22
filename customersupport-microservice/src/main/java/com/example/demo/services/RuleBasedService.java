package com.example.demo.services;

import org.springframework.stereotype.Service;

@Service
public class RuleBasedService {

    public String tryMatchRule(String message) {
        String msg = message.toLowerCase();

        if (msg.contains("hello") || msg.contains("hi") || msg.contains("hey")) {
            return "Hello! How can I assist you today?";
        }

        if (msg.contains("device not working") || msg.contains("not working") || msg.contains("broken device")) {
            return "If your device is not working, try restarting it or checking the power connection.";
        }

        if (msg.contains("see my devices") || msg.contains("where are my devices")) {
            return "You can view all your devices in the Devices section of your dashboard.";
        }

        if (msg.contains("consumption") || msg.contains("energy usage")) {
            return "You can monitor your energy consumption in the Energy Consumption page.";
        }

        if (msg.contains("overconsumption") || msg.contains("alert")) {
            return "Overconsumption alerts notify you when a device exceeds its configured maximum limit.";
        }

        if (msg.contains("add device") || msg.contains("register device")) {
            return "To add a new device, an admin will assign a device to your account.";
        }

        if (msg.contains("delete device") || msg.contains("remove device")) {
            return "You can remove a device by contacting an admin an they will remove it for you.";
        }

        if (msg.contains("reset password") || msg.contains("forgot password")) {
            return "To reset your password, please contact an admin.";
        }

        if (msg.contains("support") || msg.contains("help")) {
            return "I am here to help! Ask me anything about your devices or account.";
        }

        if (msg.contains("what is this") || msg.contains("what does this platform do") || msg.contains("purpose")) {
            return "This platform allows you to manage smart devices and monitor their energy consumption.";
        }

        if (msg.contains("can't login") || msg.contains("cannot login") || msg.contains("login problem")) {
            return "If you can't log in, verify your credentials or contact an admin.";
        }

        if (msg.contains("max consumption") || msg.contains("limit")) {
            return "The maximum consumption value represents the threshold that triggers overconsumption alerts.";
        }

        return null;
    }

}

