USE novel_system;

CREATE TABLE `order` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_no` varchar(50) NOT NULL,
  `user_id` bigint NOT NULL,
  `novel_id` bigint DEFAULT NULL,
  `chapter_id` bigint DEFAULT NULL,
  `amount` decimal(10,2) NOT NULL,
  `order_type` tinyint NOT NULL,
  `payment_channel` varchar(20) NOT NULL,
  `status` tinyint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `order_no` (`order_no`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;