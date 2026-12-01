package client.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Image;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.function.Consumer;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class AnswererPanel extends JPanel {

    private final JLabel drawingLabel;
    private final JTextField answerField;
    private final JButton submitButton;
    private final Timer saveTimer;

    private Consumer<String> progressListener;
    private BufferedImage originalDrawing;

    public AnswererPanel() {
        setLayout(new BorderLayout(10, 10));

        drawingLabel = new JLabel("힌트를 기다리는 중입니다.", SwingConstants.CENTER);
        answerField = new JTextField(20);
        submitButton = new JButton("정답 제출");

        saveTimer = new Timer(1000, e -> saveProgress());
        saveTimer.setRepeats(true);

        answerField.getDocument().addDocumentListener(
            new DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent e) {
                	saveProgress();
                	scheduleSave();
                }

                @Override
                public void removeUpdate(DocumentEvent e) {
                	saveProgress();
                	scheduleSave();
                }

                @Override
                public void changedUpdate(DocumentEvent e) {
                	saveProgress();
                	scheduleSave();
                }
            }
        );
        
        JPanel guidePanel = new JPanel(new BorderLayout(5, 5));
        guidePanel.add(new JLabel("그림을 보고 정답을 입력하세요.", SwingConstants.CENTER), BorderLayout.NORTH);
        guidePanel.add(drawingLabel, BorderLayout.CENTER);

        JPanel inputPanel = new JPanel(new FlowLayout());
        inputPanel.add(new JLabel("정답:"));
        inputPanel.add(answerField);
        inputPanel.add(submitButton);

        add(guidePanel, BorderLayout.CENTER);
        add(inputPanel, BorderLayout.SOUTH);
        
        drawingLabel.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                updateDrawingImage();
            }
        });
    }

    private void scheduleSave() {
        saveTimer.restart();
    }

    private void saveProgress() {
        if (progressListener != null && answerField.isEditable()) {
            progressListener.accept(answerField.getText());
        }
    }
    
    public void setProgressListener(Consumer<String> listener) {
        this.progressListener = listener;
    }
    
 // 서버에서 전달받은 그림 표시
    public void setDrawing(byte[] drawingData) {
        originalDrawing = null;

        if (drawingData == null || drawingData.length == 0) {
            drawingLabel.setIcon(null);
            drawingLabel.setText("Drawer가 그림을 그리지 않았습니다.");
            return;
        }
        try {
            BufferedImage image = ImageIO.read(
                new ByteArrayInputStream(drawingData)
            );

            if (image == null) {
                drawingLabel.setIcon(null);
                drawingLabel.setText("그림을 표시할 수 없습니다.");
                return;
            }

            originalDrawing = image;
            drawingLabel.setText("");
            updateDrawingImage();
            SwingUtilities.invokeLater(this::updateDrawingImage);

        } catch (IOException e) {
            drawingLabel.setIcon(null);
            drawingLabel.setText("그림을 불러오지 못했습니다.");
        }
    }

    private void updateDrawingImage() {
        if (originalDrawing == null) {
            return;
        }

        int labelWidth = drawingLabel.getWidth();
        int labelHeight = drawingLabel.getHeight();

        if (labelWidth <= 0 || labelHeight <= 0) {
            return;
        }

        double scale = Math.min(
            (double) labelWidth / originalDrawing.getWidth(),
            (double) labelHeight / originalDrawing.getHeight()
        );

        int width = Math.max(1, (int) (originalDrawing.getWidth() * scale));
        int height = Math.max(1, (int) (originalDrawing.getHeight() * scale));

        Image scaledImage = originalDrawing.getScaledInstance(
            width,
            height,
            Image.SCALE_SMOOTH
        );

        drawingLabel.setIcon(new ImageIcon(scaledImage));
    }

    // 입력한 정답 가져오기
    public String getAnswer() {
        return answerField.getText().trim();
    }

    // 입력창 초기화
    public void clearInput() {
    	answerField.setText("");
        setInputEnabled(true);
    }

    // 제출 버튼 가져오기
    public JButton getSubmitButton() {
        return submitButton;
    }
    
    public void setInputEnabled(boolean enabled) {
        answerField.setEditable(enabled);
        submitButton.setEnabled(enabled);
        if (enabled) {
            saveTimer.start();
        } else {
            saveTimer.stop();
        }
    }
}