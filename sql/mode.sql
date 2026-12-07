-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Host: localhost:3306
-- Generation Time: Dec 07, 2026 at 02:26 PM
-- Server version: 11.4.14-MariaDB
-- PHP Version: 8.4.27

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `hamraha2_app`
--

-- --------------------------------------------------------

--
-- Table structure for table `mode`
--

CREATE TABLE `mode` (
  `id_mode` int(11) NOT NULL,
  `slug` varchar(64) NOT NULL,
  `name` varchar(100) NOT NULL,
  `data` text DEFAULT NULL,
  `mode_act` tinyint(4) NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `mode`
--

INSERT INTO `mode` (`id_mode`, `slug`, `name`, `data`, `mode_act`) VALUES
(1, 'romantic', 'Romantic', '{\"names\":{\"en\":\"Romantic\",\"fa\":\"عاشقانه\",\"ar\":\"رومانسي\",\"ku\":\"ڕۆمانسی\",\"tr\":\"Romantik\",\"fr\":\"Romantique\",\"zh\":\"浪漫\",\"ko\":\"로맨틱\",\"ru\":\"Романтический\",\"hy\":\"Ռոմանտիկ\",\"ps\":\"رومانتيک\",\"hi\":\"रोमांटिक\",\"ja\":\"ロマンチック\"}}', 1),
(2, 'happy', 'Happy', '{\"names\":{\"en\":\"Happy\",\"fa\":\"شاد\",\"ar\":\"سعيد\",\"ku\":\"دڵخۆش\",\"tr\":\"Mutlu\",\"fr\":\"Joyeux\",\"zh\":\"快乐\",\"ko\":\"행복한\",\"ru\":\"Счастливый\",\"hy\":\"Ուրախ\",\"ps\":\"خوشحاله\",\"hi\":\"खुश\",\"ja\":\"幸せ\"}}', 1),
(3, 'sad', 'Sad', '{\"names\":{\"en\":\"Sad\",\"fa\":\"غمگین\",\"ar\":\"حزين\",\"ku\":\"خەمگین\",\"tr\":\"Hüzünlü\",\"fr\":\"Triste\",\"zh\":\"悲伤\",\"ko\":\"슬픈\",\"ru\":\"Грустный\",\"hy\":\"Տխուր\",\"ps\":\"خفه\",\"hi\":\"उदास\",\"ja\":\"悲しい\"}}', 1),
(4, 'energetic', 'Energetic', '{\"names\":{\"en\":\"Energetic\",\"fa\":\"پرانرژی\",\"ar\":\"مليء بالطاقة\",\"ku\":\"پڕ وزە\",\"tr\":\"Enerjik\",\"fr\":\"Énergique\",\"zh\":\"充满活力\",\"ko\":\"활기찬\",\"ru\":\"Энергичный\",\"hy\":\"Էներգետիկ\",\"ps\":\"له انرژۍ ډک\",\"hi\":\"ऊर्जावान\",\"ja\":\"エネルギッシュ\"}}', 1),
(5, 'calm', 'Calm', '{\"names\":{\"en\":\"Calm\",\"fa\":\"آرام\",\"ar\":\"هادئ\",\"ku\":\"ئارام\",\"tr\":\"Sakin\",\"fr\":\"Calme\",\"zh\":\"平静\",\"ko\":\"차분한\",\"ru\":\"Спокойный\",\"hy\":\"Հանգիստ\",\"ps\":\"ارام\",\"hi\":\"शांत\",\"ja\":\"穏やか\"}}', 1),
(6, 'nostalgic', 'Nostalgic', '{\"names\":{\"en\":\"Nostalgic\",\"fa\":\"نوستالژیک\",\"ar\":\"حنين إلى الماضي\",\"ku\":\"بیرەوەری\",\"tr\":\"Nostaljik\",\"fr\":\"Nostalgique\",\"zh\":\"怀旧\",\"ko\":\"향수를 불러일으키는\",\"ru\":\"Ностальгический\",\"hy\":\"Նոստալգիկ\",\"ps\":\"د تېر وخت یادونه\",\"hi\":\"पुरानी यादों भरा\",\"ja\":\"ノスタルジック\"}}', 1),
(7, 'motivational', 'Motivational', '{\"names\":{\"en\":\"Motivational\",\"fa\":\"انگیزشی\",\"ar\":\"تحفيزي\",\"ku\":\"هاندەر\",\"tr\":\"Motivasyon\",\"fr\":\"Motivant\",\"zh\":\"励志\",\"ko\":\"동기 부여\",\"ru\":\"Мотивирующий\",\"hy\":\"Ոգեշնչող\",\"ps\":\"هڅوونکی\",\"hi\":\"प्रेरणादायक\",\"ja\":\"モチベーション\"}}', 1),
(8, 'party', 'Party', '{\"names\":{\"en\":\"Party\",\"fa\":\"مهمانی\",\"ar\":\"حفلة\",\"ku\":\"ئاهەنگ\",\"tr\":\"Parti\",\"fr\":\"Fête\",\"zh\":\"派对\",\"ko\":\"파티\",\"ru\":\"Вечеринка\",\"hy\":\"Խնջույք\",\"ps\":\"محفل\",\"hi\":\"पार्टी\",\"ja\":\"パーティー\"}}', 1),
(9, 'chill', 'Chill', '{\"names\":{\"en\":\"Chill\",\"fa\":\"ریلکس\",\"ar\":\"استرخاء\",\"ku\":\"پشوودان\",\"tr\":\"Rahat\",\"fr\":\"Détente\",\"zh\":\"轻松\",\"ko\":\"편안한\",\"ru\":\"Расслабленный\",\"hy\":\"Հանգիստ\",\"ps\":\"ارام او هوسا\",\"hi\":\"आरामदायक\",\"ja\":\"チル\"}}', 1),
(10, 'focus', 'Focus', '{\"names\":{\"en\":\"Focus\",\"fa\":\"تمرکز\",\"ar\":\"تركيز\",\"ku\":\"سەرنج\",\"tr\":\"Odaklanma\",\"fr\":\"Concentration\",\"zh\":\"专注\",\"ko\":\"집중\",\"ru\":\"Сосредоточенность\",\"hy\":\"Կենտրոնացում\",\"ps\":\"تمرکز\",\"hi\":\"एकाग्रता\",\"ja\":\"集中\"}}', 1),
(11, 'dreamy', 'Dreamy', '{\"names\":{\"en\":\"Dreamy\",\"fa\":\"رویاگونه\",\"ar\":\"حالم\",\"ku\":\"خەیاڵی\",\"tr\":\"Hayalperest\",\"fr\":\"Rêveur\",\"zh\":\"梦幻\",\"ko\":\"몽환적인\",\"ru\":\"Мечтательный\",\"hy\":\"Երազկոտ\",\"ps\":\"خیالي\",\"hi\":\"सपनीला\",\"ja\":\"夢のような\"}}', 1),
(12, 'melancholic', 'Melancholic', '{\"names\":{\"en\":\"Melancholic\",\"fa\":\"مالیخولیایی\",\"ar\":\"كئيب\",\"ku\":\"دڵتەنگ\",\"tr\":\"Melankolik\",\"fr\":\"Mélancolique\",\"zh\":\"忧郁\",\"ko\":\"우울한\",\"ru\":\"Меланхоличный\",\"hy\":\"Մելանխոլիկ\",\"ps\":\"خفه او خپه\",\"hi\":\"उदासीन\",\"ja\":\"メランコリック\"}}', 1),
(13, 'hopeful', 'Hopeful', '{\"names\":{\"en\":\"Hopeful\",\"fa\":\"امیدوار\",\"ar\":\"مفعم بالأمل\",\"ku\":\"هیوادار\",\"tr\":\"Umutlu\",\"fr\":\"Plein d’espoir\",\"zh\":\"充满希望\",\"ko\":\"희망찬\",\"ru\":\"Полный надежды\",\"hy\":\"Հուսադրող\",\"ps\":\"هیله من\",\"hi\":\"आशावान\",\"ja\":\"希望に満ちた\"}}', 1),
(14, 'dark', 'Dark', '{\"names\":{\"en\":\"Dark\",\"fa\":\"تاریک\",\"ar\":\"مظلم\",\"ku\":\"تاریک\",\"tr\":\"Karanlık\",\"fr\":\"Sombre\",\"zh\":\"黑暗\",\"ko\":\"어두운\",\"ru\":\"Мрачный\",\"hy\":\"Մութ\",\"ps\":\"تیاره\",\"hi\":\"अंधकारमय\",\"ja\":\"ダーク\"}}', 1),
(15, 'playful', 'Playful', '{\"names\":{\"en\":\"Playful\",\"fa\":\"سرزنده\",\"ar\":\"مرح\",\"ku\":\"گاڵتەجاڕ\",\"tr\":\"Eğlenceli\",\"fr\":\"Enjoué\",\"zh\":\"活泼\",\"ko\":\"장난스러운\",\"ru\":\"Игривый\",\"hy\":\"Խաղային\",\"ps\":\"لوبیز\",\"hi\":\"चंचल\",\"ja\":\"遊び心のある\"}}', 1);

--
-- Indexes for dumped tables
--

--
-- Indexes for table `mode`
--
ALTER TABLE `mode`
  ADD PRIMARY KEY (`id_mode`),
  ADD UNIQUE KEY `uq_mode_slug` (`slug`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `mode`
--
ALTER TABLE `mode`
  MODIFY `id_mode` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=16;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
