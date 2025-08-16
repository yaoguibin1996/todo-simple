package com.example.utils;

import org.springframework.stereotype.Service;

import javax.swing.*;
@Service
public class CommonUtils {
    public void showInfoMessage(String message) {
        JOptionPane.showMessageDialog(null, message, "提示", JOptionPane.INFORMATION_MESSAGE);
    }

    public void showErrorMessage(String message) {
        JOptionPane.showMessageDialog(null, message, "错误", JOptionPane.ERROR_MESSAGE);
    }

}
