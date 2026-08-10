/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.pos_system;

import com.formdev.flatlaf.FlatLightLaf;
import view.MainFrame;

import javax.swing.*;
 
public class Main {
    public static void main(String[] args) {
        FlatLightLaf.setup();
        UIManager.put("Component.arc", 8);
        UIManager.put("Button.arc", 8);
        UIManager.put("defaultFont", new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 13));
 
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
 