package client.ui;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.function.Consumer;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import javax.swing.Timer;

import client.command.DrawCommand;
import client.command.EraseCommand;

public class CanvasPanel extends JPanel {

    public static final int CANVAS_WIDTH = 700;
    public static final int CANVAS_HEIGHT = 450;

    private BufferedImage canvasImage;
    private Point lastPoint = null;

    private final int brushSize = 4;
    private boolean eraserMode = false;
    private boolean canDraw = true;

    private Consumer<byte[]> progressListener;
    
    private final Timer saveTimer;

    public CanvasPanel() {
        setPreferredSize(new Dimension(CANVAS_WIDTH, CANVAS_HEIGHT));
        setBackground(Color.WHITE);

        canvasImage = new BufferedImage(CANVAS_WIDTH, CANVAS_HEIGHT, BufferedImage.TYPE_INT_ARGB);
        clearAll();
        
        saveTimer = new Timer(1000, e -> saveProgress());
        saveTimer.setRepeats(true);

        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (!canDraw) return;
                ensureCanvasSize(getWidth(), getHeight());
                lastPoint = e.getPoint();
                applyTool(lastPoint, lastPoint);
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (!canDraw) return;
                ensureCanvasSize(getWidth(), getHeight());
                Point current = e.getPoint();
                if (lastPoint != null) {
                    applyTool(lastPoint, current);
                }
                lastPoint = current;
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                lastPoint = null;
                saveProgress();
                scheduleSave();
            }
        };

        addMouseListener(mouse);
        addMouseMotionListener(mouse);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                ensureCanvasSize(getWidth(), getHeight());
                repaint();
            }
        });
    }

    private void ensureCanvasSize(int width, int height) {
        int targetW = Math.max(1, width);
        int targetH = Math.max(1, height);

        if (canvasImage != null
                && canvasImage.getWidth() == targetW
                && canvasImage.getHeight() == targetH) {
            return;
        }

        BufferedImage resized = new BufferedImage(targetW, targetH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = resized.createGraphics();
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, targetW, targetH);
        if (canvasImage != null) {
            g2.drawImage(canvasImage, 0, 0, null);
        }
        g2.dispose();
        canvasImage = resized;
    }

    private void applyTool(Point p1, Point p2) {
        if (eraserMode) {
            new EraseCommand(this, p2.x, p2.y, brushSize * 3).execute();
        } else {
            new DrawCommand(this, p1.x, p1.y, p2.x, p2.y, brushSize).execute();
        }
    }

    // 펜 그리기
    public void drawLine(int x1, int y1, int x2, int y2, int strokeSize) {
        Graphics2D g2 = canvasImage.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Color.BLACK); // 색상 고정
        g2.setStroke(new BasicStroke(strokeSize, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(x1, y1, x2, y2);
        g2.dispose();
        repaint();
    }

    // 부분 지우개
    public void erase(int x, int y, int eraserSize) {
        Graphics2D g2 = canvasImage.createGraphics();
        g2.setColor(Color.WHITE);
        g2.fillOval(x - eraserSize / 2, y - eraserSize / 2, eraserSize, eraserSize);
        g2.dispose();
        repaint();
    }

    // 전체 지우개
    public void clearAll() {
        int w = (canvasImage != null) ? canvasImage.getWidth() : CANVAS_WIDTH;
        int h = (canvasImage != null) ? canvasImage.getHeight() : CANVAS_HEIGHT;

        Graphics2D g2 = canvasImage.createGraphics();
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, w, h);
        g2.dispose();
        lastPoint = null;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        ensureCanvasSize(getWidth(), getHeight());
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, getWidth(), getHeight());
        g.drawImage(canvasImage, 0, 0, null);
    }

    // PNG 변환 및 복원
    public byte[] exportPng() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        if (!ImageIO.write(canvasImage, "png", baos)) {
            throw new IOException("PNG 이미지 인코딩 실패");
        }
        return baos.toByteArray();
    }

    public void showPng(byte[] drawingData) throws IOException {
        if (drawingData == null) {
            throw new IOException("그림 데이터가 비어 있습니다.");
        }
        BufferedImage loaded = ImageIO.read(new ByteArrayInputStream(drawingData));
        if (loaded == null) {
            throw new IOException("올바르지 않은 PNG 데이터입니다.");
        }
        ensureCanvasSize(Math.max(1, getWidth()), Math.max(1, getHeight()));
        clearAll();
        Graphics2D g2 = canvasImage.createGraphics();
        g2.drawImage(loaded, 0, 0, canvasImage.getWidth(), canvasImage.getHeight(), null);
        g2.dispose();
        repaint();
    }
    // 버튼 연결
    public void usePen() {
        this.eraserMode = false;
    }

    public void useEraser() {
        this.eraserMode = true;
    }

    private void scheduleSave() {
        saveTimer.restart();
    }

    public void setCanDraw(boolean canDraw) {
        this.canDraw = canDraw;
        this.lastPoint = null;
        if (canDraw) {
            saveTimer.start();
        } else {
            saveTimer.stop();
        }
    }
    
    public void requestClearAll() {
        new EraseCommand(this, true).execute();
        saveProgress();
        saveTimer.stop();
    }
    
    private void saveProgress() {
        if (progressListener == null || !canDraw || !isShowing()) {
            saveTimer.stop();;
        	return;
        }

        try {
            progressListener.accept(exportPng());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public void setProgressListener(Consumer<byte[]> listener) {
        this.progressListener = listener;
    }
    
    public void stopSaveTimer() {
        saveTimer.stop();
    }
}