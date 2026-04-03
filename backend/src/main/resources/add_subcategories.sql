USE toymall;

DELETE FROM `categories` WHERE `parent_id` > 0;

INSERT INTO `categories` (`name`, `parent_id`, `icon`, `sort_order`, `status`) VALUES
('动漫手办', 1, NULL, 1, 1),
('电影手办', 1, NULL, 2, 1),
('游戏手办', 1, NULL, 3, 1),
('设计师盲盒', 2, NULL, 4, 1),
('联名盲盒', 2, NULL, 5, 1),
('限定盲盒', 2, NULL, 6, 1),
('科技积木', 3, NULL, 7, 1),
('城市积木', 3, NULL, 8, 1),
('军事积木', 3, NULL, 9, 1),
('毛绒公仔', 4, NULL, 10, 1),
('仿真动物', 4, NULL, 11, 1),
('拼接玩偶', 4, NULL, 12, 1),
('卡通挂件', 5, NULL, 13, 1),
('卡通文具', 5, NULL, 14, 1),
('卡通家居', 5, NULL, 15, 1);

UPDATE `products` SET `category_id` = 6 WHERE `id` BETWEEN 1 AND 6;
UPDATE `products` SET `category_id` = 7 WHERE `id` BETWEEN 7 AND 12;
UPDATE `products` SET `category_id` = 8 WHERE `id` BETWEEN 13 AND 18;
UPDATE `products` SET `category_id` = 9 WHERE `id` BETWEEN 19 AND 24;
UPDATE `products` SET `category_id` = 10 WHERE `id` BETWEEN 25 AND 30;
UPDATE `products` SET `category_id` = 11 WHERE `id` BETWEEN 31 AND 36;
UPDATE `products` SET `category_id` = 12 WHERE `id` BETWEEN 37 AND 42;
UPDATE `products` SET `category_id` = 13 WHERE `id` BETWEEN 43 AND 48;
UPDATE `products` SET `category_id` = 14 WHERE `id` BETWEEN 49 AND 54;
UPDATE `products` SET `category_id` = 15 WHERE `id` BETWEEN 55 AND 60;
UPDATE `products` SET `category_id` = 16 WHERE `id` BETWEEN 61 AND 66;
UPDATE `products` SET `category_id` = 17 WHERE `id` BETWEEN 67 AND 72;
UPDATE `products` SET `category_id` = 18 WHERE `id` BETWEEN 73 AND 78;
UPDATE `products` SET `category_id` = 19 WHERE `id` BETWEEN 79 AND 84;
UPDATE `products` SET `category_id` = 20 WHERE `id` BETWEEN 85 AND 94;
