package client.ui.room;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class RoomEntryPanel extends JPanel {

    private final JLabel titleLabel;
    private final JButton createRoomButton;
    private final JButton joinRoomButton;
    private final JButton rulesButton;

    public RoomEntryPanel() {
        setLayout(new BorderLayout(10, 10));

        titleLabel = new JLabel("삼숭이 게임", SwingConstants.CENTER);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 28f));

        createRoomButton = new JButton("방 생성");
        joinRoomButton = new JButton("방 입장");
        rulesButton = new JButton("게임 규칙");

        JPanel mainButtonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        mainButtonPanel.add(createRoomButton);
        mainButtonPanel.add(joinRoomButton);

        JPanel subButtonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        subButtonPanel.add(rulesButton);

        JPanel buttonPanel = new JPanel(new BorderLayout());
        buttonPanel.add(mainButtonPanel, BorderLayout.NORTH);
        buttonPanel.add(subButtonPanel, BorderLayout.CENTER);

        add(titleLabel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    public JButton getCreateRoomButton() {
        return createRoomButton;
    }

    public JButton getJoinRoomButton() {
        return joinRoomButton;
    }

    public JButton getRulesButton() {
        return rulesButton;
    }

    public void setButtonsEnabled(boolean enabled) {
        createRoomButton.setEnabled(enabled);
        joinRoomButton.setEnabled(enabled);
        rulesButton.setEnabled(enabled);
    }
}