-- -----------------------------------------------------
-- Database Schema for ACMEHealth Application
--
-- In order for the `cst8277`@`localhost` user to be able to create (or drop) a schema,
-- it needs additional privileges.  If you are using MySQL Workbench, log-in to it as root,
-- click on the 'Administration' tab, select 'Users and Privileges' and find and click the cst8277 user.
-- The 'Administrative Roles' tab has an entry 'DBA' - select it, and click all the individual PRIVILEGES
-- and then click 'Apply'.
--
-- If you wish to use a 'raw' .sql-script instead, you still need to log-in as root,
-- the command to GRANT the appropriate PRIVILEGES is:
-- GRANT ALL PRIVILEGES ON *.* TO `cst8277`@`localhost`;
--
-- -----------------------------------------------------
CREATE SCHEMA IF NOT EXISTS `acmehealth` DEFAULT CHARACTER SET utf8mb4;
USE `acmehealth`;

-- --------------------------------------------
-- Table `patient`
-- --------------------------------------------
CREATE TABLE IF NOT EXISTS `patient`(
  `patient_id` INT NOT NULL AUTO_INCREMENT,
  `first_name` VARCHAR(50) NOT NULL,
  `last_name` VARCHAR(50) NOT NULL,
  `email` VARCHAR(100) NULL,
  `phone` VARCHAR(10) NULL,
  `insurance_plan` VARCHAR(45) NULL,
  `created` DATETIME NULL,
  `updated` DATETIME NULL,
  `version` BIGINT NOT NULL DEFAULT 1,
  PRIMARY KEY (`patient_id`))
ENGINE = InnoDB;

-- -----------------------------------------------------
-- Table `insurance_plan`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `insurance_plan`(
  `name` VARCHAR(45) NULL)
ENGINE = InnoDB;

-- -----------------------------------------------------
-- Table `doctor`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `doctor` (
  `doctor_id` INT NOT NULL AUTO_INCREMENT,
  `first_name` VARCHAR(50) NOT NULL,
  `last_name` VARCHAR(50) NOT NULL,
  `credential` VARCHAR(45) NULL,
  `created` DATETIME NULL,
  `updated` DATETIME NULL,
  `version` BIGINT NOT NULL DEFAULT 1,
  PRIMARY KEY (`doctor_id`))
ENGINE = InnoDB;

-- --------------------------------------------
-- Table `credential`
-- --------------------------------------------
CREATE TABLE IF NOT EXISTS `credential`(
  `name` VARCHAR(45) NULL)
ENGINE = InnoDB;

-- -----------------------------------------------------
-- Table `medical_procedure`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `medical_procedure` (
  `procedure_id` INT NOT NULL AUTO_INCREMENT,
  `procedure_code` VARCHAR(7) NOT NULL,
  `procedure_title` VARCHAR(100) NOT NULL,
  `duration_minutes` INT NOT NULL,
  `telehealth` BIT(1) NOT NULL,
  `created` DATETIME NULL,
  `updated` DATETIME NULL,
  `version` BIGINT NOT NULL DEFAULT 1,
  PRIMARY KEY (`procedure_id`))
ENGINE = InnoDB;

-- -----------------------------------------------------
-- Table `appointment`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `appointment` (
  `patient_id` INT NOT NULL,
  `procedure_id` INT NOT NULL,
  `doctor_id` INT NULL,
  `year` INT NOT NULL,
  `quarter` VARCHAR(6) NOT NULL,
  `appointment_status` VARCHAR(3) NULL,
  `created` DATETIME NULL,
  `updated` DATETIME NULL,
  `version` BIGINT NOT NULL DEFAULT 1,
  PRIMARY KEY (`patient_id`, `procedure_id`),
  INDEX `fk_appointment_patient1_idx`(`patient_id` ASC) VISIBLE,
  INDEX `fk_appointment_medical_procedure1_idx`(`procedure_id` ASC) VISIBLE,
  CONSTRAINT `fk_appointment_patient1`
    FOREIGN KEY (`patient_id`)
    REFERENCES `patient`(`patient_id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `fk_appointment_medical_procedure1`
    FOREIGN KEY (`procedure_id`)
    REFERENCES `medical_procedure`(`procedure_id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `fk_appointment_doctor1`
    FOREIGN KEY (`doctor_id`)
    REFERENCES `doctor`(`doctor_id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB;

-- --------------------------------------------
-- Table `quarter`
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `quarter`(
  `name` VARCHAR(6) NULL)
ENGINE = InnoDB;

-- --------------------------------------------
-- Table `appointment_status`
-- -------------------------------------------
CREATE TABLE IF NOT EXISTS `appointment_status`(
  `status` VARCHAR(3) NULL)
ENGINE = InnoDB;

-- -----------------------------------------------------
-- Table `support_group`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `support_group` (
  `group_id` INT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(100) NOT NULL,
  `description` VARCHAR(100) NOT NULL,
  `chronic_care` BIT(1) NOT NULL,
  `created` DATETIME NULL,
  `updated` DATETIME NULL,
  `version` BIGINT NOT NULL DEFAULT 1,
  PRIMARY KEY (`group_id`),
  UNIQUE INDEX `name_UNIQUE`(`name` ASC) VISIBLE)
ENGINE = InnoDB;

-- Table for the many-to-many relationship between Patient and SupportGroup
CREATE TABLE IF NOT EXISTS `support_group_membership` (
  `patient_id` INT NOT NULL,
  `group_id` INT NOT NULL,
  PRIMARY KEY (`patient_id`, `group_id`),
  INDEX `fk_patient_joins_support_group1_idx`(`patient_id` ASC) VISIBLE,
  INDEX `fk_support_group_welcomes_patient1_idx`(`group_id` ASC) VISIBLE,
  CONSTRAINT `fk_patient_joins_support_group1`
    FOREIGN KEY (`patient_id`)
    REFERENCES `patient`(`patient_id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `fk_support_group_welcomes_patient1`
    FOREIGN KEY (`group_id`)
    REFERENCES `support_group`(`group_id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB;

-- Table for SecurityUser
CREATE TABLE IF NOT EXISTS `security_user` (
  `user_id` INT NOT NULL AUTO_INCREMENT,
  `password_hash` VARCHAR(256) NOT NULL,
  `username` VARCHAR(100) NOT NULL,
  `patient_id` INT NULL DEFAULT NULL,
  PRIMARY KEY (`user_id`),
  UNIQUE INDEX `user_id_UNIQUE` (`user_id` ASC) VISIBLE,
  UNIQUE INDEX `username_UNIQUE` (`username` ASC) VISIBLE,
  INDEX `fk_security_user_patient1_idx` (`patient_id` ASC) VISIBLE,
  CONSTRAINT `fk_security_user_patient1`
    FOREIGN KEY (`patient_id`)
    REFERENCES `patient` (`patient_id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB;

-- Table for SecurityRole
CREATE TABLE IF NOT EXISTS `security_role` (
  `role_id` INT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(45) NOT NULL,
  PRIMARY KEY (`role_id`),
  UNIQUE INDEX `role_id_UNIQUE` (`role_id` ASC) VISIBLE,
  UNIQUE INDEX `name_UNIQUE` (`name` ASC) VISIBLE)
ENGINE = InnoDB;

-- Table for the many-to-many relationship between SecurityUser and SecurityRole
CREATE TABLE IF NOT EXISTS `user_has_role` (
  `user_id` INT NOT NULL,
  `role_id` INT NOT NULL,
  PRIMARY KEY (`user_id`, `role_id`),
  INDEX `fk_security_user_has_security_role_security_role1_idx` (`role_id` ASC) VISIBLE,
  INDEX `fk_security_user_has_security_role_security_user1_idx` (`user_id` ASC) VISIBLE,
  CONSTRAINT `fk_security_user_has_security_role_security_user1`
    FOREIGN KEY (`user_id`)
    REFERENCES `security_user` (`user_id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `fk_security_user_has_security_role_security_role1`
    FOREIGN KEY (`role_id`)
    REFERENCES `security_role` (`role_id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB;
