package server.service.room;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import server.model.GameRoom;
import server.model.Player;
import common.GamePhase;

public class GameRoomService {

    private final Map<String, GameRoom> rooms = new HashMap<>();

    //새로운 게임방을 생성하고 생성자를 입장시킴
    public synchronized GameRoom createRoom(Player player) {
        Objects.requireNonNull(player, "플레이어 정보는 필수입니다.");
        
        if (findRoomByPlayerId(player.getPlayerId()) != null) {
            throw new IllegalStateException("이미 방에 참여하고 있습니다.");
        }

        String roomCode;
        
        do {
            roomCode = generateRoomCode();
        } while (rooms.containsKey(roomCode));

        GameRoom room = new GameRoom(roomCode);
        room.addPlayer(player);

        rooms.put(roomCode, room);

        return room;
    }
    
    //기존 게임방에 플레이어 입장
    public synchronized GameRoom joinRoom(String roomCode, Player player) {
        if (roomCode == null || roomCode.isBlank()) {
            throw new IllegalArgumentException("방 코드를 입력해야 합니다.");
        }

        Objects.requireNonNull(player, "플레이어 정보는 필수입니다.");
        
        if (findRoomByPlayerId(player.getPlayerId()) != null) {
            throw new RoomException("ALREADY_IN_ROOM", "이미 방에 참여하고 있습니다.");
        }

        GameRoom room = rooms.get(roomCode.trim());

        if (room == null) {
            throw new RoomException("ROOM_NOT_FOUND","존재하지 않는 게임방입니다.");
        }

        // GameRoom이 입장 조건을 검사하고 참가자를 추가
        try {
            room.addPlayer(player);
        } catch (IllegalStateException e) {
            String errorCode =
                    !GamePhase.WAITING.name().equals(room.getPhase())
                            ? "INVALID_PHASE"
                            : "ROOM_FULL";

            throw new RoomException(errorCode, e.getMessage());
        }


        return room;
    }
    
    //방 코드로 게임방 조회
    public synchronized GameRoom getRoom(String roomCode) {
        if (roomCode == null || roomCode.isBlank()) {
            return null;
        }

        return rooms.get(roomCode);
    }

    //플레이어 ID로 해당 플레이어가 속한 게임방 조회
    public synchronized GameRoom findRoomByPlayerId(String playerId) {
        if (playerId == null || playerId.isBlank()) {
            return null;
        }

        for (GameRoom room : rooms.values()) {
            boolean found = room.getPlayers().stream()
                    .anyMatch(player -> player.getPlayerId().equals(playerId));

            if (found) {
                return room;
            }
        }

        return null;
    }

    //방코드로 게임방 없애기
    public synchronized boolean removeRoom(String roomCode) {
        if (roomCode == null || roomCode.isBlank()) {
            return false;
        }

        return rooms.remove(roomCode) != null;
    }

    //게임방 수
    public synchronized int getRoomCount() {
        return rooms.size();
    }

    //6자리 방코드 생성
    private String generateRoomCode() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
    }
    
    // 플레이어 퇴장
    public synchronized GameRoom leaveRoom(String playerId) {
        GameRoom room = findRoomByPlayerId(playerId);

        if (room == null) {
            return null;
        }

        room.removePlayer(playerId);
        
        if (room.getPlayers().size() < 3) {
            room.resetCategory();
        }

        if (room.getPlayers().isEmpty()) {
            rooms.remove(room.getRoomCode());
        }

        return room;
    }
    
    public synchronized GameRoom selectCategory(
            String playerId,
            String category,
            List<String> categories) {

        GameRoom room = findRoomByPlayerId(playerId);

        if (room == null) {
            throw new RoomException("NOT_IN_ROOM", "참여 중인 방이 없습니다.");
        }

        if (!playerId.equals(room.getHostPlayerId())) {
            throw new RoomException("NOT_HOST", "방장만 카테고리를 선택할 수 있습니다.");
        }

        if (!GamePhase.WAITING.name().equals(room.getPhase())) {
            throw new RoomException( "INVALID_PHASE", "대기 중인 방에서만 카테고리를 선택할 수 있습니다.");
        }

        if (room.getPlayers().size() != 3) {
            throw new RoomException( "INVALID_PLAYER_COUNT", "3명이 모두 입장해야 합니다.");
        }

        if (category == null || category.isBlank()) {
            throw new RoomException( "INVALID_CATEGORY", "카테고리를 선택해야 합니다.");
        }

        if (!categories.contains(category)) {
            throw new RoomException( "INVALID_CATEGORY", "존재하지 않는 카테고리입니다.");
        }

        room.setCategory(category);
        return room;
    }
    
    public synchronized boolean shouldCloseRoomOnLeave(
            GameRoom room,
            String playerId) {

        boolean isHost =
                Objects.equals(playerId, room.getHostPlayerId());

        boolean selectingCategory =
                room.getCurrentRound() == null
                        && room.getPlayers().size() == 3;

        boolean gameInProgress =
                room.getCurrentRound() != null
                        && !GamePhase.FINISHED.name()
                                .equals(room.getPhase());

        return isHost || selectingCategory || gameInProgress;
    }
    
    public static class RoomException extends IllegalStateException {

        private final String errorCode;

        public RoomException(String errorCode, String message) {
            super(message);
            this.errorCode = errorCode;
        }

        public String getErrorCode() {
            return errorCode;
        }
    }
}