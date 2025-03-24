package project1_2.odegui;

import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Main {
    public static void main(String[] args) {
        
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (UnsupportedLookAndFeelException e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("FlatLaf UI Demo");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(300, 200);  
            frame.setLocationRelativeTo(null);
            frame.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10)); 

            JTextField textField = new JTextField(15);
            textField.setFont(new Font("Arial", Font.PLAIN, 16));
            textField.setBackground(new Color(240, 240, 240));
            textField.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));

            JButton actionButton = new JButton("Submit");
            actionButton.setFont(new Font("Arial", Font.BOLD, 16));
            actionButton.setBackground(new Color(75, 150, 255));
            actionButton.setForeground(Color.WHITE);
            actionButton.setFocusPainted(false);
            actionButton.setPreferredSize(new Dimension(150, 40));

            actionButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    String inputText = textField.getText();
                    textField.setText("");
                }
            });

            frame.add(textField);
            frame.add(actionButton);

            frame.setVisible(true);
        });
    }
}
