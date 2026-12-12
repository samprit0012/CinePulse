package com.cinepulse.ui.panels;

import com.cinepulse.model.MoodTag;
import com.cinepulse.model.plan.CinephileUltraPlan;
import com.cinepulse.model.plan.FreeAdPlan;
import com.cinepulse.model.plan.StandardPlan;
import com.cinepulse.model.plan.SubscriptionPlan;
import com.cinepulse.model.user.BaseUser;
import com.cinepulse.model.user.ViewerUser;
import com.cinepulse.service.AuthService;
import com.cinepulse.ui.CinePulseTheme;
import com.cinepulse.ui.components.RoundedPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.util.Optional;
import java.util.function.Consumer;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

public class LoginPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final AuthService authService;
    private final Consumer<BaseUser> onAuthenticated;
    private final JPanel quickSwitchGrid;

    public LoginPanel(AuthService authService, Consumer<BaseUser> onAuthenticated) {
        this.authService = authService;
        this.onAuthenticated = onAuthenticated;
        setLayout(new BorderLayout(20, 20));
        setBackground(CinePulseTheme.BG_DARK);
        setBorder(new EmptyBorder(28, 36, 28, 36));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("CINEPULSE — Adaptive Mood-Driven OTT & Watch-Party Studio");
        title.setForeground(CinePulseTheme.TEXT_PRIMARY);
        title.setFont(CinePulseTheme.FONT_BRAND);

        JLabel subtitle = new JLabel("Quick-switch profiles to evaluate Free / Standard / Ultra plan rules & Admin Analytics, or register a new viewer.");
        subtitle.setForeground(CinePulseTheme.TEXT_SECONDARY);
        subtitle.setFont(CinePulseTheme.FONT_BODY);

        header.add(title);
        header.add(Box.createVerticalStrut(6));
        header.add(subtitle);
        add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(1, 2, 22, 0));
        center.setOpaque(false);

        RoundedPanel quickCard = new RoundedPanel(18, CinePulseTheme.BG_SURFACE, new BorderLayout(12, 12));
        quickCard.setBorder(new EmptyBorder(18, 18, 18, 18));
        JLabel quickHeading = new JLabel("One-Click Demo Profile Switcher");
        quickHeading.setForeground(CinePulseTheme.TEXT_PRIMARY);
        quickHeading.setFont(CinePulseTheme.FONT_TITLE);
        quickCard.add(quickHeading, BorderLayout.NORTH);

        quickSwitchGrid = new JPanel(new GridLayout(0, 1, 10, 10));
        quickSwitchGrid.setOpaque(false);
        quickCard.add(quickSwitchGrid, BorderLayout.CENTER);

        RoundedPanel authCard = new RoundedPanel(18, CinePulseTheme.BG_SURFACE, new BorderLayout(12, 12));
        authCard.setBorder(new EmptyBorder(18, 18, 18, 18));
        authCard.add(buildSignInAndRegisterBox(), BorderLayout.CENTER);

        center.add(quickCard);
        center.add(authCard);
        add(center, BorderLayout.CENTER);

        refreshProfileCards();
    }

    public void refreshProfileCards() {
        quickSwitchGrid.removeAll();
        for (BaseUser user : authService.getAllUsers()) {
            RoundedPanel row = new RoundedPanel(12, CinePulseTheme.BG_CARD, new BorderLayout(10, 4));
            row.setBorder(new EmptyBorder(10, 14, 10, 14));

            JPanel info = new JPanel();
            info.setOpaque(false);
            info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

            JLabel nameLbl = new JLabel(user.getDisplayName() + "  (" + user.getEmail() + ")");
            nameLbl.setForeground(CinePulseTheme.TEXT_PRIMARY);
            nameLbl.setFont(CinePulseTheme.FONT_SUBTITLE);

            String detail = user instanceof ViewerUser
                    ? ((ViewerUser) user).getSubscriptionPlan().getSummaryBadge()
                    : user.getRoleLabel() + " | Full Catalog & Revenue Access";
            JLabel roleLbl = new JLabel(detail);
            roleLbl.setForeground(user.canAccessAdminPanel() ? CinePulseTheme.ACCENT_GOLD : CinePulseTheme.ACCENT_TEAL);
            roleLbl.setFont(CinePulseTheme.FONT_SMALL);

            info.add(nameLbl);
            info.add(Box.createVerticalStrut(3));
            info.add(roleLbl);

            JButton launchBtn = user.canAccessAdminPanel()
                    ? CinePulseTheme.createStyledButton("Enter Admin", CinePulseTheme.ACCENT_GOLD, Color.BLACK)
                    : CinePulseTheme.createPrimaryButton("Launch");
            launchBtn.addActionListener(e -> {
                authService.quickSwitchUser(user);
                onAuthenticated.accept(user);
            });

            row.add(info, BorderLayout.CENTER);
            row.add(launchBtn, BorderLayout.EAST);
            quickSwitchGrid.add(row);
        }
        quickSwitchGrid.revalidate();
        quickSwitchGrid.repaint();
    }

    private JPanel buildSignInAndRegisterBox() {
        JPanel stack = new JPanel();
        stack.setOpaque(false);
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));

        JLabel loginHeading = new JLabel("Sign In with Credentials");
        loginHeading.setForeground(CinePulseTheme.TEXT_PRIMARY);
        loginHeading.setFont(CinePulseTheme.FONT_TITLE);

        JTextField emailField = CinePulseTheme.createTextField(20);
        emailField.setText("aniket@cinepulse.io");
        JPasswordField passField = new JPasswordField("pass123", 20);
        passField.setBackground(CinePulseTheme.BG_INPUT);
        passField.setForeground(CinePulseTheme.TEXT_PRIMARY);
        passField.setCaretColor(CinePulseTheme.TEXT_PRIMARY);

        JButton signInBtn = CinePulseTheme.createPrimaryButton("Sign In");
        signInBtn.addActionListener(e -> {
            Optional<BaseUser> user = authService.login(emailField.getText(), new String(passField.getPassword()));
            if (user.isPresent()) {
                onAuthenticated.accept(user.get());
            } else {
                JOptionPane.showMessageDialog(this, "Invalid email or password.", "Sign In Failed", JOptionPane.ERROR_MESSAGE);
            }
        });

        stack.add(loginHeading);
        stack.add(Box.createVerticalStrut(8));
        stack.add(labeledRow("Email:", emailField));
        stack.add(Box.createVerticalStrut(6));
        stack.add(labeledRow("Password:", passField));
        stack.add(Box.createVerticalStrut(8));
        stack.add(signInBtn);

        stack.add(Box.createVerticalStrut(22));

        JLabel regHeading = new JLabel("Register New Viewer Account");
        regHeading.setForeground(CinePulseTheme.TEXT_PRIMARY);
        regHeading.setFont(CinePulseTheme.FONT_TITLE);

        JTextField regName = CinePulseTheme.createTextField(18);
        JTextField regEmail = CinePulseTheme.createTextField(18);
        JTextField regPass = CinePulseTheme.createTextField(18);
        SubscriptionPlan[] plans = {new FreeAdPlan(), new StandardPlan(), new CinephileUltraPlan()};
        JComboBox<SubscriptionPlan> planBox = CinePulseTheme.createComboBox(plans);
        JComboBox<MoodTag> moodBox = CinePulseTheme.createComboBox(MoodTag.values());

        JButton regBtn = CinePulseTheme.createStyledButton("Create Account & Enter", CinePulseTheme.ACCENT_TEAL, Color.BLACK);
        regBtn.addActionListener(e -> {
            String n = regName.getText().trim();
            String em = regEmail.getText().trim();
            String pw = regPass.getText().trim();
            if (n.isEmpty() || em.isEmpty() || pw.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill Name, Email, and Password.", "Missing Fields", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                ViewerUser created = authService.registerViewer(
                        n, em, pw,
                        (SubscriptionPlan) planBox.getSelectedItem(),
                        (MoodTag) moodBox.getSelectedItem());
                refreshProfileCards();
                onAuthenticated.accept(created);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Registration Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        stack.add(regHeading);
        stack.add(Box.createVerticalStrut(8));
        stack.add(labeledRow("Display Name:", regName));
        stack.add(Box.createVerticalStrut(6));
        stack.add(labeledRow("Email:", regEmail));
        stack.add(Box.createVerticalStrut(6));
        stack.add(labeledRow("Password:", regPass));
        stack.add(Box.createVerticalStrut(6));
        stack.add(labeledRow("Plan Tier:", planBox));
        stack.add(Box.createVerticalStrut(6));
        stack.add(labeledRow("Favorite Mood:", moodBox));
        stack.add(Box.createVerticalStrut(10));
        stack.add(regBtn);

        return stack;
    }

    private JPanel labeledRow(String label, java.awt.Component comp) {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setForeground(CinePulseTheme.TEXT_SECONDARY);
        l.setFont(CinePulseTheme.FONT_BODY);
        l.setPreferredSize(new java.awt.Dimension(110, 28));
        p.add(l, BorderLayout.WEST);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }
}
