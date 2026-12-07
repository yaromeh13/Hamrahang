-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Host: localhost:3306
-- Generation Time: Dec 07, 2026 at 01:45 PM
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
-- Table structure for table `language`
--

CREATE TABLE `language` (
  `code` char(5) NOT NULL,
  `name` varchar(64) NOT NULL,
  `data` text DEFAULT NULL,
  `lang_act` tinyint(4) NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `language`
--

INSERT INTO `language` (`code`, `name`, `data`, `lang_act`) VALUES
('af', 'af', '{\"des\":\"Afrikaans (Afrikaans)\"}', 1),
('ak', 'ak', '{\"des\":\"Akan (Akan)\"}', 1),
('am', 'am', '{\"des\":\"Amharic (አማርኛ)\"}', 1),
('ar', 'ar', '{\"des\":\"Arabic (العربية)\"}', 1),
('arc', 'arc', '{\"des\":\"Aramaic\"}', 1),
('as', 'as', '{\"des\":\"Assamese (অসমীয়া)\"}', 1),
('ay', 'ay', '{\"des\":\"Aymara (Aymar aru)\"}', 1),
('az', 'az', '{\"des\":\"Azerbaijani (Azərbaycan)\"}', 1),
('ba', 'ba', '{\"des\":\"Bashkir (Башҡорт)\"}', 1),
('bal', 'bal', '{\"des\":\"Balochi (بلوچی)\"}', 1),
('be', 'be', '{\"des\":\"Belarusian (Беларуская)\"}', 1),
('ber', 'ber', '{\"des\":\"Berber / Tamazight (Tamaziɣt)\"}', 1),
('bg', 'bg', '{\"des\":\"Bulgarian (Български)\"}', 1),
('bm', 'bm', '{\"des\":\"Bambara (Bamanankan)\"}', 1),
('bn', 'bn', '{\"des\":\"Bengali (বাংলা)\"}', 1),
('bo', 'bo', '{\"des\":\"Tibetan (བོད་སྐད་)\"}', 1),
('bs', 'bs', '{\"des\":\"Bosnian (Bosanski)\"}', 1),
('ca', 'ca', '{\"des\":\"Catalan (Català)\"}', 1),
('ckb', 'ckb', '{\"des\":\"Central Kurdish (سۆرانی)\"}', 1),
('cs', 'cs', '{\"des\":\"Czech (Čeština)\"}', 1),
('cv', 'cv', '{\"des\":\"Chuvash (Чӑваш)\"}', 1),
('cy', 'cy', '{\"des\":\"Welsh (Cymraeg)\"}', 1),
('da', 'da', '{\"des\":\"Danish (Dansk)\"}', 1),
('de', 'de', '{\"des\":\"German (Deutsch)\"}', 1),
('ee', 'ee', '{\"des\":\"Ewe (Eʋegbe)\"}', 1),
('el', 'el', '{\"des\":\"Greek (Ελληνικά)\"}', 1),
('en', 'en', '{\"des\":\"English (English)\"}', 1),
('eo', 'eo', '{\"des\":\"Esperanto (Esperanto)\"}', 1),
('es', 'es', '{\"des\":\"Spanish (Español)\"}', 1),
('et', 'et', '{\"des\":\"Estonian (Eesti)\"}', 1),
('eu', 'eu', '{\"des\":\"Basque (Euskara)\"}', 1),
('fa', 'fa', '{\"des\":\"Persian (فارسی)\"}', 1),
('ff', 'ff', '{\"des\":\"Fula / Fulfulde (Fulfulde)\"}', 1),
('fi', 'fi', '{\"des\":\"Finnish (Suomi)\"}', 1),
('fr', 'fr', '{\"des\":\"French (Français)\"}', 1),
('ga', 'ga', '{\"des\":\"Irish (Gaeilge)\"}', 1),
('gd', 'gd', '{\"des\":\"Scottish Gaelic (Gàidhlig)\"}', 1),
('gl', 'gl', '{\"des\":\"Galician (Galego)\"}', 1),
('glk', 'glk', '{\"des\":\"Gilaki (گیلکی)\"}', 1),
('gn', 'gn', '{\"des\":\"Guarani (Avañe\'ẽ)\"}', 1),
('gu', 'gu', '{\"des\":\"Gujarati (ગુજરાતી)\"}', 1),
('ha', 'ha', '{\"des\":\"Hausa (Hausa)\"}', 1),
('he', 'he', '{\"des\":\"Hebrew (עברית)\"}', 1),
('hi', 'hi', '{\"des\":\"Hindi (हिन्दी)\"}', 1),
('hr', 'hr', '{\"des\":\"Croatian (Hrvatski)\"}', 1),
('hu', 'hu', '{\"des\":\"Hungarian (Magyar)\"}', 1),
('hy', 'hy', '{\"des\":\"Armenian (Հայերեն)\"}', 1),
('id', 'id', '{\"des\":\"Indonesian (Bahasa Indonesia)\"}', 1),
('ig', 'ig', '{\"des\":\"Igbo (Igbo)\"}', 1),
('is', 'is', '{\"des\":\"Icelandic (Íslenska)\"}', 1),
('it', 'it', '{\"des\":\"Italian (Italiano)\"}', 1),
('ja', 'ja', '{\"des\":\"Japanese (日本語)\"}', 1),
('jv', 'jv', '{\"des\":\"Javanese (Basa Jawa)\"}', 1),
('ka', 'ka', '{\"des\":\"Georgian (ქართული)\"}', 1),
('kg', 'kg', '{\"des\":\"Kongo (Kikongo)\"}', 1),
('kk', 'kk', '{\"des\":\"Kazakh (Қазақ)\"}', 1),
('km', 'km', '{\"des\":\"Khmer (ខ្មែរ)\"}', 1),
('kn', 'kn', '{\"des\":\"Kannada (ಕನ್ನಡ)\"}', 1),
('ko', 'ko', '{\"des\":\"Korean (한국어)\"}', 1),
('ku', 'ku', '{\"des\":\"Kurdish (Kurdî)\"}', 1),
('ky', 'ky', '{\"des\":\"Kyrgyz (Кыргызча)\"}', 1),
('la', 'la', '{\"des\":\"Latin (Latina)\"}', 1),
('lb', 'lb', '{\"des\":\"Luxembourgish (Lëtzebuergesch)\"}', 1),
('lg', 'lg', '{\"des\":\"Ganda (Luganda)\"}', 1),
('ln', 'ln', '{\"des\":\"Lingala (Lingála)\"}', 1),
('lo', 'lo', '{\"des\":\"Lao (ລາວ)\"}', 1),
('lrc', 'lrc', '{\"des\":\"Northern Luri (لری)\"}', 1),
('lt', 'lt', '{\"des\":\"Lithuanian (Lietuvių)\"}', 1),
('lv', 'lv', '{\"des\":\"Latvian (Latviešu)\"}', 1),
('mg', 'mg', '{\"des\":\"Malagasy (Malagasy)\"}', 1),
('mis', 'mis', '{\"des\":\"Uncoded / local dialect\"}', 1),
('mk', 'mk', '{\"des\":\"Macedonian (Македонски)\"}', 1),
('ml', 'ml', '{\"des\":\"Malayalam (മലയാളം)\"}', 1),
('mn', 'mn', '{\"des\":\"Mongolian (Монгол)\"}', 1),
('mr', 'mr', '{\"des\":\"Marathi (मराठी)\"}', 1),
('ms', 'ms', '{\"des\":\"Malay (Bahasa Melayu)\"}', 1),
('mt', 'mt', '{\"des\":\"Maltese (Malti)\"}', 1),
('mul', 'mul', '{\"des\":\"Multiple languages\"}', 1),
('my', 'my', '{\"des\":\"Burmese (မြန်မာ)\"}', 1),
('mzn', 'mzn', '{\"des\":\"Mazanderani (مازندرانی)\"}', 1),
('nan', 'nan', '{\"des\":\"Min Nan / Hokkien (閩南語)\"}', 1),
('nd', 'nd', '{\"des\":\"North Ndebele (isiNdebele)\"}', 1),
('ne', 'ne', '{\"des\":\"Nepali (नेपाली)\"}', 1),
('nl', 'nl', '{\"des\":\"Dutch (Nederlands)\"}', 1),
('no', 'no', '{\"des\":\"Norwegian (Norsk)\"}', 1),
('nr', 'nr', '{\"des\":\"South Ndebele (isiNdebele)\"}', 1),
('ny', 'ny', '{\"des\":\"Chichewa (Chichewa)\"}', 1),
('om', 'om', '{\"des\":\"Oromo (Afaan Oromoo)\"}', 1),
('or', 'or', '{\"des\":\"Odia (ଓଡ଼ିଆ)\"}', 1),
('pa', 'pa', '{\"des\":\"Punjabi (ਪੰਜਾਬੀ)\"}', 1),
('pl', 'pl', '{\"des\":\"Polish (Polski)\"}', 1),
('prs', 'prs', '{\"des\":\"Dari (دری)\"}', 1),
('ps', 'ps', '{\"des\":\"Pashto (پښتو)\"}', 1),
('pt', 'pt', '{\"des\":\"Portuguese (Português)\"}', 1),
('qu', 'qu', '{\"des\":\"Quechua (Runa Simi)\"}', 1),
('rm', 'rm', '{\"des\":\"Romansh (Rumantsch)\"}', 1),
('rn', 'rn', '{\"des\":\"Kirundi (Ikirundi)\"}', 1),
('ro', 'ro', '{\"des\":\"Romanian (Română)\"}', 1),
('ru', 'ru', '{\"des\":\"Russian (Русский)\"}', 1),
('rw', 'rw', '{\"des\":\"Kinyarwanda (Ikinyarwanda)\"}', 1),
('sa', 'sa', '{\"des\":\"Sanskrit (संस्कृतम्)\"}', 1),
('sd', 'sd', '{\"des\":\"Sindhi (سنڌي)\"}', 1),
('sg', 'sg', '{\"des\":\"Sango (Sängö)\"}', 1),
('si', 'si', '{\"des\":\"Sinhala (සිංහල)\"}', 1),
('sk', 'sk', '{\"des\":\"Slovak (Slovenčina)\"}', 1),
('sl', 'sl', '{\"des\":\"Slovenian (Slovenščina)\"}', 1),
('sn', 'sn', '{\"des\":\"Shona (chiShona)\"}', 1),
('so', 'so', '{\"des\":\"Somali (Soomaali)\"}', 1),
('sq', 'sq', '{\"des\":\"Albanian (Shqip)\"}', 1),
('sr', 'sr', '{\"des\":\"Serbian (Српски)\"}', 1),
('ss', 'ss', '{\"des\":\"Swati (siSwati)\"}', 1),
('st', 'st', '{\"des\":\"Southern Sotho (Sesotho)\"}', 1),
('su', 'su', '{\"des\":\"Sundanese (Basa Sunda)\"}', 1),
('sv', 'sv', '{\"des\":\"Swedish (Svenska)\"}', 1),
('sw', 'sw', '{\"des\":\"Swahili (Kiswahili)\"}', 1),
('syr', 'syr', '{\"des\":\"Syriac (ܣܘܪܝܝܐ)\"}', 1),
('ta', 'ta', '{\"des\":\"Tamil (தமிழ்)\"}', 1),
('te', 'te', '{\"des\":\"Telugu (తెలుగు)\"}', 1),
('tg', 'tg', '{\"des\":\"Tajik (Тоҷикӣ)\"}', 1),
('th', 'th', '{\"des\":\"Thai (ไทย)\"}', 1),
('ti', 'ti', '{\"des\":\"Tigrinya (ትግርኛ)\"}', 1),
('tk', 'tk', '{\"des\":\"Turkmen (Türkmen)\"}', 1),
('tl', 'tl', '{\"des\":\"Tagalog / Filipino (Tagalog)\"}', 1),
('tn', 'tn', '{\"des\":\"Tswana (Setswana)\"}', 1),
('tr', 'tr', '{\"des\":\"Turkish (Türkçe)\"}', 1),
('ts', 'ts', '{\"des\":\"Tsonga (Xitsonga)\"}', 1),
('tt', 'tt', '{\"des\":\"Tatar (Татар)\"}', 1),
('tw', 'tw', '{\"des\":\"Twi (Twi)\"}', 1),
('ug', 'ug', '{\"des\":\"Uyghur (ئۇيغۇرچە)\"}', 1),
('uk', 'uk', '{\"des\":\"Ukrainian (Українська)\"}', 1),
('und', 'und', '{\"des\":\"Undetermined\"}', 1),
('ur', 'ur', '{\"des\":\"Urdu (اردو)\"}', 1),
('uz', 'uz', '{\"des\":\"Uzbek (Oʻzbek)\"}', 1),
('ve', 've', '{\"des\":\"Venda (Tshivenḓa)\"}', 1),
('vi', 'vi', '{\"des\":\"Vietnamese (Tiếng Việt)\"}', 1),
('wo', 'wo', '{\"des\":\"Wolof (Wolof)\"}', 1),
('xh', 'xh', '{\"des\":\"Xhosa (isiXhosa)\"}', 1),
('yi', 'yi', '{\"des\":\"Yiddish (ייִדיש)\"}', 1),
('yo', 'yo', '{\"des\":\"Yoruba (Yorùbá)\"}', 1),
('yue', 'yue', '{\"des\":\"Cantonese (粵語)\"}', 1),
('zh', 'zh', '{\"des\":\"Chinese (中文)\"}', 1),
('zu', 'zu', '{\"des\":\"Zulu (isiZulu)\"}', 1),
('zxx', 'zxx', '{\"des\":\"No linguistic content (instrumental)\"}', 1);

--
-- Indexes for dumped tables
--

--
-- Indexes for table `language`
--
ALTER TABLE `language`
  ADD PRIMARY KEY (`code`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
