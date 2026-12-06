package com.trackit.view;

import com.trackit.controller.AuthenticationController;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginView extends JDialog {
    private static final long serialVersionUID = 1L;
    
    private JTextField usernameField;
    private JPasswordField passwordField;
    private AuthenticationController authController;

    public LoginView(AuthenticationController authController) {
        this.authController = authController;
        setTitle("Trackit Login");
        setModal(true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);
        
        UITheme.applyLookAndFeel();
        initializeUI();
        pack();
        setLocationRelativeTo(null);
    }

    private void initializeUI() {
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(UITheme.BG_COLOR);
        mainPanel.setBorder(new EmptyBorder(40, 40, 40, 40));
        
        UITheme.RoundedPanel card = new UITheme.RoundedPanel(18, Color.WHITE, UITheme.BORDER_COLOR);
        card.setLayout(new GridBagLayout());
        card.setBorder(new EmptyBorder(32, 34, 30, 34));
        card.setPreferredSize(new Dimension(400, 490));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 14, 0); 
        gbc.gridx = 0;
        
        // Header with Brand Mark
        gbc.gridy = 0;
        JLabel brandBadge = new JLabel(IconFactory.createBadged(
                IconFactory.IconType.BRAND_LOGO, 48, 26,
                UITheme.PRIMARY_COLOR, UITheme.PRIMARY_SOFT, 14));
        brandBadge.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(brandBadge, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(4, 0, 4, 0);
        JLabel title = new JLabel("Welcome back to Trackit");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(UITheme.TEXT_DARK);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(title, gbc);
        
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 22, 0);
        JLabel sub = new JLabel("Sign in to manage your personal finances");
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(UITheme.TEXT_MUTED);
        sub.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(sub, gbc);

        // Inputs
        gbc.gridy = 3;
        gbc.insets = new Insets(4, 0, 6, 0);
        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(UITheme.FONT_CAPTION);
        lblUser.setForeground(UITheme.TEXT_DARK);
        card.add(lblUser, gbc);
        
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 14, 0);
        usernameField = UITheme.createStyledTextField();
        usernameField.setPreferredSize(new Dimension(320, 42));
        card.add(usernameField, gbc);
        
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 6, 0);
        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(UITheme.FONT_CAPTION);
        lblPass.setForeground(UITheme.TEXT_DARK);
        card.add(lblPass, gbc);
        
        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 22, 0);
        passwordField = UITheme.createStyledPasswordField();
        passwordField.setPreferredSize(new Dimension(320, 42));
        passwordField.addActionListener(e -> attemptLogin());
        card.add(passwordField, gbc);
        
        // Buttons
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 12, 0);
        JButton loginBtn = UITheme.createPrimaryButton("Sign In");
        loginBtn.setPreferredSize(new Dimension(320, 42));
        loginBtn.addActionListener(e -> attemptLogin());
        getRootPane().setDefaultButton(loginBtn);
        card.add(loginBtn, gbc);
        
        gbc.gridy = 8;
        JButton signupBtn = new JButton("Don't have an account? Create one");
        signupBtn.setFont(UITheme.FONT_BOLD);
        signupBtn.setForeground(UITheme.PRIMARY_COLOR);
        signupBtn.setBorderPainted(false);
        signupBtn.setContentAreaFilled(false);
        signupBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        signupBtn.addActionListener(e -> openSignup());
        card.add(signupBtn, gbc);

        mainPanel.add(card);
        setContentPane(mainPanel);
    }
    
    private void attemptLogin() {
        String u = usernameField.getText().trim();
        String p = new String(passwordField.getPassword());
        if(u.isEmpty() || p.isEmpty()) {
            UITheme.showMessage(this, "Fields cannot be empty", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (authController.authenticateUser(u, p)) {
            dispose();
            // Launch the Modern Dashboard
            SwingUtilities.invokeLater(() -> new ModernMainDashboard(u).setVisible(true));
        } else {
            UITheme.showMessage(this, "Invalid credentials", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void openSignup() {
        SignupView s = new SignupView(this, authController);
        s.setVisible(true);
        if(s.isSucceeded()) {
            usernameField.setText(s.getUsername());
            passwordField.requestFocus();
        }
    }
}