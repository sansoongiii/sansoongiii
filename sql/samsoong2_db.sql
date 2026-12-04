-- --------------------------------------------------------
-- 호스트:                          127.0.0.1
-- 서버 버전:                        12.3.3-MariaDB - MariaDB Server
-- 서버 OS:                        Win64
-- HeidiSQL 버전:                  12.22.0.7382
-- --------------------------------------------------------

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET NAMES utf8 */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;


-- game 데이터베이스 구조 내보내기
CREATE DATABASE IF NOT EXISTS `game` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_uca1400_ai_ci */;
USE `game`;

-- 테이블 game.player 구조 내보내기
CREATE TABLE IF NOT EXISTS `player` (
  `PlayerID` varchar(50) DEFAULT NULL,
  `RoomCode` varchar(50) NOT NULL,
  `Category` varchar(50) DEFAULT NULL,
  `RoundCount` int(11) DEFAULT NULL,
  `CorrectCount` int(11) DEFAULT NULL,
  PRIMARY KEY (`RoomCode`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;

-- 테이블 데이터 game.player:~1 rows (대략적) 내보내기
INSERT INTO `player` (`PlayerID`, `RoomCode`, `Category`, `RoundCount`, `CorrectCount`) VALUES
	('0a564fa9-a332-44a6-b476-db230162d85e', '0B0E0F', '동물', 3, 0);

-- 테이블 game.quiz 구조 내보내기
CREATE TABLE IF NOT EXISTS `quiz` (
  `keywordNo` int(11) NOT NULL AUTO_INCREMENT,
  `Category` enum('음식','동물','스포츠','가수') DEFAULT NULL,
  `Keyword` varchar(50) DEFAULT NULL,
  PRIMARY KEY (`keywordNo`)
) ENGINE=InnoDB AUTO_INCREMENT=81 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_uca1400_ai_ci;

-- 테이블 데이터 game.quiz:~48 rows (대략적) 내보내기
INSERT INTO `quiz` (`keywordNo`, `Category`, `Keyword`) VALUES
	(1, '음식', '피자'),
	(2, '음식', '햄버거'),
	(3, '음식', '붕어빵'),
	(4, '음식', '도넛'),
	(5, '음식', '마라탕'),
	(6, '음식', '떡볶이'),
	(7, '음식', '라면'),
	(8, '음식', '치킨'),
	(9, '음식', '케이크'),
	(10, '음식', '볶음밥'),
	(11, '음식', '연어초밥'),
	(12, '음식', '아이스크림'),
	(13, '동물', '고양이'),
	(14, '동물', '강아지'),
	(15, '동물', '토끼'),
	(16, '동물', '코끼리'),
	(17, '동물', '기린'),
	(18, '동물', '펭귄'),
	(19, '동물', '달팽이'),
	(20, '동물', '사자'),
	(21, '동물', '호랑이'),
	(22, '동물', '거북이'),
	(23, '동물', '하마'),
	(24, '동물', '고슴도치'),
	(25, '스포츠', '축구'),
	(26, '스포츠', '야구'),
	(27, '스포츠', '농구'),
	(28, '스포츠', '배구'),
	(29, '스포츠', '클라이밍'),
	(30, '스포츠', '배드민턴'),
	(31, '스포츠', '탁구'),
	(32, '스포츠', '수영'),
	(33, '스포츠', '피겨스케이팅'),
	(34, '스포츠', '펜싱'),
	(35, '스포츠', '양궁'),
	(36, '스포츠', '스키'),
	(37, '가수', '아이유'),
	(38, '가수', '방탄소년단'),
	(39, '가수', '워너원'),
	(40, '가수', '트와이스'),
	(41, '가수', '아일릿'),
	(42, '가수', '리센느'),
	(43, '가수', '아이브'),
	(44, '가수', '코르티스'),
	(45, '가수', '이무진'),
	(46, '가수', '싸이'),
	(47, '가수', '빅뱅'),
	(48, '가수', '블랙핑크');

/*!40103 SET TIME_ZONE=IFNULL(@OLD_TIME_ZONE, 'system') */;
/*!40101 SET SQL_MODE=IFNULL(@OLD_SQL_MODE, '') */;
/*!40014 SET FOREIGN_KEY_CHECKS=IFNULL(@OLD_FOREIGN_KEY_CHECKS, 1) */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40111 SET SQL_NOTES=IFNULL(@OLD_SQL_NOTES, 1) */;
