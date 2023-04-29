CREATE DATABASE  IF NOT EXISTS `db_twi_proj` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `db_twi_proj`;



DROP TABLE IF EXISTS `category`;

CREATE TABLE `category`(
    `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(30) NOT NULL UNIQUE,
    PRIMARY KEY(`id`)
);



DROP TABLE IF EXISTS `supplier`;

CREATE TABLE `supplier`(
    `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(50) NOT NULL,
    `rating` INT NULL,
    PRIMARY KEY(`id`)
);



DROP TABLE IF EXISTS `ship_policy`;

CREATE TABLE `ship_policy`(
    `supplier_id` INT UNSIGNED NOT NULL,
    `min` INT,
    `max` INT,
    `price` DOUBLE(8, 2) NOT NULL DEFAULT '0',
    PRIMARY KEY(`supplier_id`,`min`,`max`),
    CONSTRAINT `ship_policy_supplier_id_foreign` FOREIGN KEY(`supplier_id`) REFERENCES `supplier`(`id`) ON DELETE CASCADE ON UPDATE CASCADE
);



DROP TABLE IF EXISTS `user`;

CREATE TABLE `user`(
    `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
    `mail` VARCHAR(50) NOT NULL UNIQUE,
    `name` VARCHAR(50) NOT NULL,
    `surname` VARCHAR(50) NOT NULL,
    `password` VARCHAR(255) NOT NULL,
    `addr_country` VARCHAR(50) NOT NULL,
    `addr_city` VARCHAR(50) NOT NULL,
    `addr_cap` SMALLINT NOT NULL,
    `addr_street` VARCHAR(100) NOT NULL,
    PRIMARY KEY(`id`)
);



DROP TABLE IF EXISTS `product`;

CREATE TABLE `product`(
    `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(50) NOT NULL UNIQUE,
    `description` VARCHAR(255) NULL,
    `image` BLOB NOT NULL,
    `category_id` INT UNSIGNED NOT NULL,
    PRIMARY KEY(`id`),
    CONSTRAINT `product_category_foreign` FOREIGN KEY(`category_id`) REFERENCES `category`(`id`) ON DELETE NO ACTION ON UPDATE CASCADE
);



DROP TABLE IF EXISTS `shop_product`;

CREATE TABLE `shop_product`(
    `product_id` INT UNSIGNED NOT NULL,
    `supplier_id` INT UNSIGNED NOT NULL,
    `price` DOUBLE(8, 2) NOT NULL,
    PRIMARY KEY(`product_id`,`supplier_id`),
    CONSTRAINT `shop_product_product_id_foreign` FOREIGN KEY(`product_id`) REFERENCES `product`(`id`) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT `shop_product_supplier_id_foreign` FOREIGN KEY(`supplier_id`) REFERENCES `supplier`(`id`) ON DELETE CASCADE ON UPDATE CASCADE
);



DROP TABLE IF EXISTS `ordered_product`;

CREATE TABLE `ordered_product`(
    `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
    `product_id` INT UNSIGNED,
    `supplier_id` INT UNSIGNED,
    `user_id` INT UNSIGNED NOT NULL,
    `amount` INT NOT NULL,
    PRIMARY KEY(`id`),
    CONSTRAINT `ordered_product_product_id_foreign` FOREIGN KEY(`product_id`) REFERENCES `shop_product`(`product_id`) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT `ordered_product_supplier_id_foreign` FOREIGN KEY(`supplier_id`) REFERENCES `shop_product`(`supplier_id`) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT `ordered_product_user_id_foreign` FOREIGN KEY(`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE ON UPDATE CASCADE
);

