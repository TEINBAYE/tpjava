-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Hôte : 127.0.0.1
-- Généré le : mar. 22 déc. 2026 à 12:40
-- Version du serveur : 10.11.16-MariaDB
-- Version de PHP : 8.4.27

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de données : `location_materiel`
--

-- --------------------------------------------------------

--
-- Structure de la table `client`
--

CREATE TABLE `client` (
  `id` int(11) NOT NULL,
  `nom` varchar(60) NOT NULL,
  `prenom` varchar(60) NOT NULL,
  `telephone` varchar(20) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `client`
--

INSERT INTO `client` (`id`, `nom`, `prenom`, `telephone`, `email`) VALUES
(1, 'client1', 'client2', '00000012', '	aaaaaaa@gmail.com'),
(11, 'client3', 'client4', '00000034', 'bbbbbbb@gmail.com'),
(12, 'client5', 'client6', '00000056', 'ccccccc@gmail.com');

-- --------------------------------------------------------

--
-- Structure de la table `location`
--

CREATE TABLE `location` (
  `id` int(11) NOT NULL,
  `id_client` int(11) NOT NULL,
  `id_materiel` int(11) NOT NULL,
  `date_debut` date NOT NULL,
  `date_fin_prevue` date NOT NULL,
  `date_retour` date DEFAULT NULL,
  `tarif_applique` decimal(10,2) NOT NULL,
  `statut` enum('EN_COURS','TERMINEE') NOT NULL DEFAULT 'EN_COURS',
  `image` varchar(255) DEFAULT NULL
) ;

--
-- Déchargement des données de la table `location`
--

INSERT INTO `location` (`id`, `id_client`, `id_materiel`, `date_debut`, `date_fin_prevue`, `date_retour`, `tarif_applique`, `statut`) VALUES
(1, 1, 1, '2026-12-14', '2026-12-17', NULL, 5000.00, 'EN_COURS');

-- --------------------------------------------------------

--
-- Structure de la table `materiel`
--

CREATE TABLE `materiel` (
  `id` int(11) NOT NULL,
  `designation` varchar(100) NOT NULL,
  `categorie` varchar(60) DEFAULT NULL,
  `tarif_jour` decimal(10,2) NOT NULL
) ;

--
-- Déchargement des données de la table `materiel`
--

INSERT INTO `materiel` (`id`, `designation`, `categorie`, `tarif_jour`) VALUES
(1, 'Perceuse Bosch', 'Outillage', 5000.00),
(2, 'Vidéoprojecteur', 'Audiovisuel', 15000.00),
(3, 'Groupe électrogène', 'Énergie', 30000.00),
(4, 'ORDINATEUR', 'ENERGETIQUE', 200000.00);

--
-- Index pour les tables déchargées
--

--
-- Index pour la table `client`
--
ALTER TABLE `client`
  ADD PRIMARY KEY (`id`);

--
-- Index pour la table `location`
--
ALTER TABLE `location`
  ADD PRIMARY KEY (`id`),
  ADD KEY `fk_loc_client` (`id_client`),
  ADD KEY `fk_loc_materiel` (`id_materiel`);

--
-- Index pour la table `materiel`
--
ALTER TABLE `materiel`
  ADD PRIMARY KEY (`id`);

--
-- AUTO_INCREMENT pour les tables déchargées
--

--
-- AUTO_INCREMENT pour la table `client`
--
ALTER TABLE `client`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=13;

--
-- AUTO_INCREMENT pour la table `location`
--
ALTER TABLE `location`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT pour la table `materiel`
--
ALTER TABLE `materiel`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- Contraintes pour les tables déchargées
--

--
-- Contraintes pour la table `location`
--
ALTER TABLE `location`
  ADD CONSTRAINT `fk_loc_client` FOREIGN KEY (`id_client`) REFERENCES `client` (`id`),
  ADD CONSTRAINT `fk_loc_materiel` FOREIGN KEY (`id_materiel`) REFERENCES `materiel` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
