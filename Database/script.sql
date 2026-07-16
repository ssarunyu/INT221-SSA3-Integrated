-- MySQL Script with Local Auth and Task Databases
-- For local self-contained environment running on Docker

SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

-- -----------------------------------------------------
-- Create Schemas
-- -----------------------------------------------------
CREATE SCHEMA IF NOT EXISTS `itbkk_shared` DEFAULT CHARACTER SET utf8mb4 ;
CREATE SCHEMA IF NOT EXISTS `itbkk_db` DEFAULT CHARACTER SET utf8mb4 ;

-- -----------------------------------------------------
-- Grant Privileges
-- -----------------------------------------------------
-- The user 'dev1' is created by the MySQL entrypoint before running this script.
-- We grant it full privileges on both schemas.
GRANT ALL PRIVILEGES ON `itbkk_shared`.* TO 'dev1'@'%';
GRANT ALL PRIVILEGES ON `itbkk_db`.* TO 'dev1'@'%';
FLUSH PRIVILEGES;

-- -----------------------------------------------------
-- Schema itbkk_shared Tables
-- -----------------------------------------------------
USE `itbkk_shared` ;

CREATE TABLE IF NOT EXISTS `itbkk_shared`.`users` (
  `oid` CHAR(36) NOT NULL,
  `username` VARCHAR(50) NOT NULL UNIQUE,
  `password` VARCHAR(120) NOT NULL,
  `name` VARCHAR(100) NOT NULL,
  `email` VARCHAR(50) NOT NULL UNIQUE,
  `role` ENUM('LECTURER', 'STAFF', 'STUDENT') NOT NULL,
  PRIMARY KEY (`oid`))
ENGINE = InnoDB;

-- -----------------------------------------------------
-- Schema itbkk_db Tables
-- -----------------------------------------------------
USE `itbkk_db` ;

CREATE TABLE IF NOT EXISTS `itbkk_db`.`users` (
  `oid` CHAR(36) NOT NULL,
  `username` VARCHAR(50) NOT NULL,
  `name` VARCHAR(100) NOT NULL,
  `email` VARCHAR(50) NOT NULL,
  `created_on` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_on` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`oid`))
ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS `itbkk_db`.`boards` (
  `boardId` VARCHAR(10) NOT NULL,
  `boardName` VARCHAR(120) NOT NULL,
  `created_on` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_on` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `owner_id` CHAR(36) NOT NULL,
  `visibility` ENUM('PRIVATE', 'PUBLIC') NOT NULL DEFAULT 'PRIVATE',
  PRIMARY KEY (`boardId`))
ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS `itbkk_db`.`statuses` (
  `statusId` INT NOT NULL AUTO_INCREMENT,
  `statusName` VARCHAR(50) NOT NULL,
  `statusDescription` VARCHAR(200) NULL DEFAULT NULL,
  `statusColor` VARCHAR(45) NOT NULL DEFAULT '#ffffff',
  `boardId` VARCHAR(10) NOT NULL,
  `created_on` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_on` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`statusId`, `boardId`),
  UNIQUE INDEX `statusName_UNIQUE` (`statusName` ASC, `boardId` ASC) VISIBLE,
  INDEX `fk_statuses_boards1_idx` (`boardId` ASC) VISIBLE,
  CONSTRAINT `fk_statuses_boards1`
    FOREIGN KEY (`boardId`)
    REFERENCES `itbkk_db`.`boards` (`boardId`)
    ON DELETE CASCADE
    ON UPDATE NO ACTION)
ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS `itbkk_db`.`tasks` (
  `taskId` INT NOT NULL AUTO_INCREMENT,
  `taskTitle` VARCHAR(100) NOT NULL,
  `taskDescription` VARCHAR(500) NULL,
  `taskAssignee` VARCHAR(30) NULL,
  `createdOn` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updatedOn` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `boardId` VARCHAR(10) NOT NULL,
  `statusId` INT NOT NULL,
  PRIMARY KEY (`taskId`, `boardId`, `statusId`),
  INDEX `fk_tasks_boards1_idx` (`boardId` ASC) VISIBLE,
  INDEX `fk_tasks_statuses1_idx` (`statusId` ASC) VISIBLE,
  CONSTRAINT `fk_tasks_boards1`
    FOREIGN KEY (`boardId`)
    REFERENCES `itbkk_db`.`boards` (`boardId`)
    ON DELETE CASCADE
    ON UPDATE NO ACTION,
  CONSTRAINT `fk_tasks_statuses1`
    FOREIGN KEY (`statusId`)
    REFERENCES `itbkk_db`.`statuses` (`statusId`)
    ON DELETE CASCADE
    ON UPDATE NO ACTION)
ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS `itbkk_db`.`personal_boards` (
  `sharedId` INT NOT NULL AUTO_INCREMENT,
  `boardId` VARCHAR(10) NOT NULL,
  `ownerOid` CHAR(36) NOT NULL,
  `access_right` ENUM('READ', 'WRITE') NOT NULL DEFAULT 'READ',
  `added_on` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`sharedId`, `boardId`, `ownerOid`),
  INDEX `fk_boards_has_users_store_users_store1_idx` (`ownerOid` ASC) VISIBLE,
  INDEX `fk_boards_has_users_store_boards1_idx` (`boardId` ASC) VISIBLE,
  CONSTRAINT `fk_boards_has_users_store_boards1`
    FOREIGN KEY (`boardId`)
    REFERENCES `itbkk_db`.`boards` (`boardId`)
    ON DELETE CASCADE
    ON UPDATE NO ACTION,
  CONSTRAINT `fk_boards_has_users_store_users_store1`
    FOREIGN KEY (`ownerOid`)
    REFERENCES `itbkk_db`.`users` (`oid`)
    ON DELETE CASCADE
    ON UPDATE NO ACTION)
ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS `itbkk_db`.`collaborators` (
  `collabId` INT NOT NULL AUTO_INCREMENT,
  `boardId` VARCHAR(10) NOT NULL,
  `userId` CHAR(36) NOT NULL,
  `access_right` ENUM('READ', 'WRITE', 'PENDING') NOT NULL DEFAULT 'PENDING',
  `added_on` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `status` ENUM('PENDING_INVITE', 'ACCEPTED', 'DECLINED', 'ACTIVE') NOT NULL,
  PRIMARY KEY (`collabId`),
  INDEX `fk_collaborators_boards_idx` (`boardId` ASC) VISIBLE,
  INDEX `fk_collaborators_users_idx` (`userId` ASC) VISIBLE,
  CONSTRAINT `fk_collaborators_boards`
    FOREIGN KEY (`boardId`)
    REFERENCES `itbkk_db`.`boards` (`boardId`)
    ON DELETE CASCADE
    ON UPDATE NO ACTION,
  CONSTRAINT `fk_collaborators_users`
    FOREIGN KEY (`userId`)
    REFERENCES `itbkk_db`.`users` (`oid`)
    ON DELETE CASCADE
    ON UPDATE NO ACTION)
ENGINE = InnoDB;

-- -----------------------------------------------------
-- Seed Data
-- -----------------------------------------------------

-- Seed Auth Users (itbkk_shared)
-- Password for all is 'password1'
INSERT INTO `itbkk_shared`.`users` (`oid`, `username`, `password`, `name`, `email`, `role`) VALUES
('c0000000-0000-0000-0000-000000000001', 'owner1', '$argon2id$v=19$m=16384,t=2,p=1$nPkeZmFfxkrEHwLZ29fFIg$o5oqIJxSVN2mpvMSnqEaA/3RGiMjtamoZf5sVloe/sk', 'Demo Owner One', 'owner1@local.com', 'STUDENT'),
('c0000000-0000-0000-0000-000000000002', 'collab1', '$argon2id$v=19$m=16384,t=2,p=1$nPkeZmFfxkrEHwLZ29fFIg$o5oqIJxSVN2mpvMSnqEaA/3RGiMjtamoZf5sVloe/sk', 'Demo Collab One', 'collab1@local.com', 'STAFF'),
('c0000000-0000-0000-0000-000000000003', 'lecturer1', '$argon2id$v=19$m=16384,t=2,p=1$nPkeZmFfxkrEHwLZ29fFIg$o5oqIJxSVN2mpvMSnqEaA/3RGiMjtamoZf5sVloe/sk', 'Demo Lecturer One', 'lecturer1@local.com', 'LECTURER');

-- Seed User Cache (itbkk_db)
INSERT INTO `itbkk_db`.`users` (`oid`, `username`, `name`, `email`) VALUES
('c0000000-0000-0000-0000-000000000001', 'owner1', 'Demo Owner One', 'owner1@local.com'),
('c0000000-0000-0000-0000-000000000002', 'collab1', 'Demo Collab One', 'collab1@local.com'),
('c0000000-0000-0000-0000-000000000003', 'lecturer1', 'Demo Lecturer One', 'lecturer1@local.com');

-- Seed Boards (itbkk_db)
INSERT INTO `itbkk_db`.`boards` (`boardId`, `boardName`, `owner_id`, `visibility`) VALUES
('DEMOBOARD1', 'Demo Project Board', 'c0000000-0000-0000-0000-000000000001', 'PRIVATE');

-- Seed Personal Boards (itbkk_db)
INSERT INTO `itbkk_db`.`personal_boards` (`sharedId`, `boardId`, `ownerOid`) VALUES
(1, 'DEMOBOARD1', 'c0000000-0000-0000-0000-000000000001');

-- Seed Statuses for DEMOBOARD1
INSERT INTO `itbkk_db`.`statuses` (`statusId`, `statusName`, `statusDescription`, `statusColor`, `boardId`) VALUES
(1, 'NO STATUS', 'Tasks without status', '#64748B', 'DEMOBOARD1'),
(2, 'TODO', 'Tasks planned to be done', '#0369A1', 'DEMOBOARD1'),
(3, 'DOING', 'Tasks currently in progress', '#B45309', 'DEMOBOARD1'),
(4, 'DONE', 'Tasks finished successfully', '#047857', 'DEMOBOARD1');

-- Seed Tasks for DEMOBOARD1
INSERT INTO `itbkk_db`.`tasks` (`taskId`, `taskTitle`, `taskDescription`, `taskAssignee`, `boardId`, `statusId`) VALUES
(1, 'Setup Local Environment', 'Deploy database, proxy, and Mailpit on local docker containers', 'owner1', 'DEMOBOARD1', 4),
(2, 'Perform Integration Tests', 'Test login, Board API, and email sending via Mailpit', 'owner1', 'DEMOBOARD1', 3),
(3, 'Redesign Frontend UI', 'Implement the new clean ocean design system', 'collab1', 'DEMOBOARD1', 2);

-- Seed Collaborators for DEMOBOARD1
-- Seed collab1 as a WRITE collaborator
INSERT INTO `itbkk_db`.`collaborators` (`collabId`, `boardId`, `userId`, `access_right`, `status`) VALUES
(1, 'DEMOBOARD1', 'c0000000-0000-0000-0000-000000000002', 'WRITE', 'ACTIVE');

SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;
