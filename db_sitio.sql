-- MySQL Workbench Forward Engineering

SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

-- -----------------------------------------------------
-- Schema db_sitio
-- -----------------------------------------------------

-- -----------------------------------------------------
-- Schema db_sitio
-- -----------------------------------------------------
CREATE SCHEMA IF NOT EXISTS `db_sitio` DEFAULT CHARACTER SET utf8 ;
USE `db_sitio` ;

-- -----------------------------------------------------
-- Table `db_sitio`.`proprietario`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `db_sitio`.`proprietario` (
  `id_proprietario` INT NOT NULL AUTO_INCREMENT,
  `nome_proprietario` VARCHAR(45) NOT NULL,
  `email_proprietario` VARCHAR(45) NOT NULL,
  PRIMARY KEY (`id_proprietario`))
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `db_sitio`.`sitio`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `db_sitio`.`sitio` (
  `id_sitio` INT NOT NULL AUTO_INCREMENT,
  `nome_sitio` VARCHAR(45) NOT NULL,
  `localizacao_sitio` VARCHAR(45) NOT NULL,
  `id_proprietario` INT NOT NULL,
  PRIMARY KEY (`id_sitio`),
  INDEX `fk_sitio_proprietario1_idx` (`id_proprietario` ASC),
  CONSTRAINT `fk_sitio_proprietario1`
    FOREIGN KEY (`id_proprietario`)
    REFERENCES `db_sitio`.`proprietario` (`id_proprietario`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `db_sitio`.`especie`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `db_sitio`.`especie` (
  `id_especie` INT NOT NULL AUTO_INCREMENT,
  `nome_especie` VARCHAR(45) NOT NULL,
  PRIMARY KEY (`id_especie`))
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `db_sitio`.`animal`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `db_sitio`.`animal` (
  `id_animal` INT NOT NULL AUTO_INCREMENT,
  `nome_animal` VARCHAR(45) NOT NULL,
  `data_nascimento_animal` DATE NOT NULL,
  `sexo_animal` VARCHAR(10) NOT NULL,
  `id_sitio` INT NOT NULL,
  `id_especie` INT NOT NULL,
  PRIMARY KEY (`id_animal`),
  INDEX `fk_animal_sitio1_idx` (`id_sitio` ASC),
  INDEX `fk_animal_especie1_idx` (`id_especie` ASC),
  CONSTRAINT `fk_animal_sitio1`
    FOREIGN KEY (`id_sitio`)
    REFERENCES `db_sitio`.`sitio` (`id_sitio`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `fk_animal_especie1`
    FOREIGN KEY (`id_especie`)
    REFERENCES `db_sitio`.`especie` (`id_especie`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `db_sitio`.`tipo_procedimento`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `db_sitio`.`tipo_procedimento` (
  `id_tipo_procedimento` INT NOT NULL AUTO_INCREMENT,
  `nome_procedimento` VARCHAR(45) NOT NULL,
  `descricao_procedimento` TEXT NOT NULL,
  PRIMARY KEY (`id_tipo_procedimento`))
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `db_sitio`.`procedimento_animal`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `db_sitio`.`procedimento_animal` (
  `id_procedimento_animal` INT NOT NULL AUTO_INCREMENT,
  `data_realizacao` DATE NOT NULL,
  `proxima_data` DATE NOT NULL,
  `obsevacao` TEXT NULL,
  `status` VARCHAR(15) NOT NULL,
  `id_tipo_procedimento` INT NOT NULL,
  PRIMARY KEY (`id_procedimento_animal`),
  INDEX `fk_procedimento_animal_tipo_procedimento1_idx` (`id_tipo_procedimento` ASC),
  CONSTRAINT `fk_procedimento_animal_tipo_procedimento1`
    FOREIGN KEY (`id_tipo_procedimento`)
    REFERENCES `db_sitio`.`tipo_procedimento` (`id_tipo_procedimento`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB;


-- -----------------------------------------------------
-- Table `db_sitio`.`animal_procedimento_animal`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `db_sitio`.`animal_procedimento_animal` (
  `id_animal` INT NOT NULL,
  `id_procedimento_animal` INT NOT NULL,
  PRIMARY KEY (`id_animal`, `id_procedimento_animal`),
  INDEX `fk_animal_has_procedimento_animal_procedimento_animal1_idx` (`id_procedimento_animal` ASC),
  INDEX `fk_animal_has_procedimento_animal_animal1_idx` (`id_animal` ASC),
  CONSTRAINT `fk_animal_has_procedimento_animal_animal1`
    FOREIGN KEY (`id_animal`)
    REFERENCES `db_sitio`.`animal` (`id_animal`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `fk_animal_has_procedimento_animal_procedimento_animal1`
    FOREIGN KEY (`id_procedimento_animal`)
    REFERENCES `db_sitio`.`procedimento_animal` (`id_procedimento_animal`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB;


SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;
