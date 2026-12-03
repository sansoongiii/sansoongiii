package client.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

import client.ui.game.postGame.PostGamePanel;
import client.ui.game.round.AnswererPanel;
import client.ui.game.round.ResultPanel;
import client.ui.game.round.TextWriterPanel;
import client.ui.game.round.drawer.DrawingPanel;
import client.ui.room.RoomEntryPanel;
import client.ui.room.WaitingRoomPanel;

public class GameFrame extends JFrame {

	private final CardLayout cardLayout;
    private final JPanel mainPanel;

    private final JLabel roundLabel;
    private final JLabel timeLabel;
    private final JLabel categoryLabel;
    
    private final JPanel infoPanel;
    private final RoomEntryPanel roomEntryPanel;
    private final WaitingRoomPanel waitingRoomPanel;
    private final TextWriterPanel textWriterPanel;
    private final DrawingPanel drawingPanel;
    private final AnswererPanel answererPanel;
    private final ResultPanel resultPanel;
    private final JLabel phaseLabel;
    private Timer countdownTimer;

    private final PostGamePanel postGamePanel;

    public GameFrame() {
        setTitle("삼숭이 게임🙈🙉🐵");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));

        // 상단 정보 영역
        infoPanel = new JPanel(new BorderLayout());

        roomEntryPanel = new RoomEntryPanel();
        waitingRoomPanel = new WaitingRoomPanel();
        categoryLabel = new JLabel("카테고리: ", SwingConstants.LEFT);
        roundLabel = new JLabel("라운드 1", SwingConstants.LEFT);
        phaseLabel = new JLabel("대기 중", SwingConstants.CENTER);
        timeLabel = new JLabel("남은 시간: --초", SwingConstants.RIGHT);

        JPanel leftInfoPanel = new JPanel(new BorderLayout(10, 0));
        leftInfoPanel.add(categoryLabel, BorderLayout.WEST);
        leftInfoPanel.add(roundLabel, BorderLayout.CENTER);

        infoPanel.add(leftInfoPanel, BorderLayout.WEST);
        infoPanel.add(phaseLabel, BorderLayout.CENTER);
        infoPanel.add(timeLabel, BorderLayout.EAST);

        // 화면 전환 영역
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        textWriterPanel = new TextWriterPanel();
        drawingPanel = new DrawingPanel();
        answererPanel = new AnswererPanel();
        resultPanel = new ResultPanel();
        postGamePanel = new PostGamePanel();

        mainPanel.add(roomEntryPanel, "ROOM_ENTRY");
        mainPanel.add(waitingRoomPanel, "WAITING_ROOM");
        mainPanel.add(textWriterPanel, "TEXT_WRITER");
        mainPanel.add(drawingPanel, "DRAWER");
        mainPanel.add(answererPanel, "ANSWERER");
        mainPanel.add(resultPanel, "RESULT");
        mainPanel.add(postGamePanel, "POST_GAME");

        add(infoPanel, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);

        setSize(700, 550);
        setLocationRelativeTo(null);
    }
    
    // 화면 전환
    public void showScreen(String screenName) {
        cardLayout.show(mainPanel, screenName);
    }

    public void setCategory(String category) {
        categoryLabel.setText("카테고리: " + category);
    }
    
    public void setRound(int round) {
        roundLabel.setText("라운드 " + round);
    }
    
    public void setPhase(String phase) {
        phaseLabel.setText(phase);
    }
    
    public void setRemainingTime(int seconds) {
        timeLabel.setText("남은 시간: " + seconds + "초");
    }
    
    public void resetRemainingTime() {
        timeLabel.setText("남은 시간: --초");
    }
    
    public RoomEntryPanel getRoomEntryPanel() {
        return roomEntryPanel;
    }

    public WaitingRoomPanel getWaitingRoomPanel() {
        return waitingRoomPanel;
    }

    public TextWriterPanel getTextWriterPanel() {
        return textWriterPanel;
    }

    public DrawingPanel getDrawingPanel() {
        return drawingPanel;
    }

    public AnswererPanel getAnswererPanel() {
        return answererPanel;
    }

    public ResultPanel getResultPanel() {
        return resultPanel;
    }

    public PostGamePanel getPostGamePanel() {
        return postGamePanel;
    }
    
    public void showRoomEntry() {
        infoPanel.setVisible(false);
        showScreen("ROOM_ENTRY");
    }

    public void showWaitingRoom() {
        infoPanel.setVisible(false);
        showScreen("WAITING_ROOM");
    }
    
    public void showTextWriter(int round, String word) {
        infoPanel.setVisible(true);
        setRound(round);
        textWriterPanel.clearInput();
        textWriterPanel.setWord(word);
        showScreen("TEXT_WRITER");
    }

    public void showDrawing(int round, String description) {
        infoPanel.setVisible(true);
        setRound(round);
        drawingPanel.clearCanvas();
        drawingPanel.setDescription(description);
        drawingPanel.setCanDraw(true);
        showScreen("DRAWER");
    }

    public void showAnswerer(int round, byte[] drawingData) {
        infoPanel.setVisible(true);
        setRound(round);
        answererPanel.clearInput();
        answererPanel.setDrawing(drawingData);
        showScreen("ANSWERER");
    }

    public void showResult(
            int round,
            String answer,
            String description,
            byte[] drawingData,
            String submittedAnswer,
            boolean correct) {

        infoPanel.setVisible(true);
        stopCountdown();
        resetRemainingTime();

        setRound(round);

        resultPanel.setResult(
            answer,
            description,
            drawingData,
            submittedAnswer,
            correct
        );

        showScreen("RESULT");
    }

    public void showPostGame(boolean isHost, String notice) {
        infoPanel.setVisible(false);

        postGamePanel.setHostMode(isHost);
        postGamePanel.setNotice(notice);

        showScreen("POST_GAME");
    }
    
    public void startCountdown(long deadlineEpochMillis, Runnable onTimeout) {
        stopCountdown();

        countdownTimer = new javax.swing.Timer(1000, e -> {

            long remainingMillis =
                deadlineEpochMillis - System.currentTimeMillis();

            int remainingSeconds =
                (int) Math.ceil(remainingMillis / 1000.0);

            if (remainingSeconds <= 0) {
                setRemainingTime(0);
                countdownTimer.stop();
                countdownTimer = null;

                onTimeout.run();
                return;
            }

            setRemainingTime(remainingSeconds);
        });

        countdownTimer.setInitialDelay(0);
        countdownTimer.start();
    }

    public void stopCountdown() {
        if (countdownTimer != null) {
            countdownTimer.stop();
            countdownTimer = null;
        }
    }
}