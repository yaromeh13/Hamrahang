-- Hamrahang | Genre taxonomy metadata migration
-- Generated against genre.sql and language.sql on main (MariaDB 11.4.14 dump).
-- Updates ONLY genre.data. Existing data.names and unrelated JSON keys are preserved.
-- No permanent tables or schema changes are made.
--
-- Contract:
--   data.lan: array of language.code values directly defining the language scope of a genre.
--             [] means language-neutral / no language restriction is asserted.
--   data.gnr.parent: array of id_genre values representing direct taxonomy parents.
--                    [] means no parent is asserted.
-- Parent means semantic taxonomy containment, not similarity or recommendation affinity.
--
-- Cross-cutting descriptors (e.g. acoustic, indie, instrumental, live, cover, remix,
-- soundtrack, podcast, children, holiday) intentionally remain unparented where they
-- do not form a reliable genre-subgenre hierarchy. They can still be used as tags.
-- Regional genres may have multiple parents when both a style family and World classification apply.
--
-- IMPORTANT: Take a database backup before execution. Review the preflight and validation
-- result sets in phpMyAdmin. If preflight does not show 89/89/89, do not use the migration.

SET NAMES utf8mb4;
DROP TEMPORARY TABLE IF EXISTS _hh_genre_taxonomy_update;
CREATE TEMPORARY TABLE _hh_genre_taxonomy_update (
  id_genre INT NOT NULL PRIMARY KEY,
  slug VARCHAR(64) NOT NULL,
  lan_json LONGTEXT NOT NULL,
  parent_json LONGTEXT NOT NULL
) ENGINE=MEMORY;

INSERT INTO _hh_genre_taxonomy_update (id_genre, slug, lan_json, parent_json) VALUES
  (1, 'pop', '[]', '[]'),
  (2, 'rock', '[]', '[]'),
  (3, 'alternative-rock', '[]', '[2]'),
  (4, 'indie', '[]', '[]'),
  (5, 'hard-rock', '[]', '[2]'),
  (6, 'metal', '[]', '[2]'),
  (7, 'punk', '[]', '[2]'),
  (8, 'hip-hop', '[]', '[]'),
  (9, 'rap', '[]', '[8]'),
  (10, 'trap', '[]', '[9]'),
  (11, 'rnb', '[]', '[]'),
  (12, 'soul', '[]', '[11]'),
  (13, 'funk', '[]', '[11]'),
  (14, 'jazz', '[]', '[]'),
  (15, 'blues', '[]', '[]'),
  (16, 'country', '[]', '[]'),
  (17, 'folk', '[]', '[]'),
  (18, 'acoustic', '[]', '[]'),
  (19, 'singer-songwriter', '[]', '[]'),
  (20, 'electronic', '[]', '[]'),
  (21, 'dance', '[]', '[]'),
  (22, 'edm', '[]', '[20,21]'),
  (23, 'house', '[]', '[22]'),
  (24, 'techno', '[]', '[22]'),
  (25, 'trance', '[]', '[22]'),
  (26, 'drum-and-bass', '[]', '[22]'),
  (27, 'ambient', '[]', '[20]'),
  (28, 'lo-fi', '[]', '[]'),
  (29, 'classical', '[]', '[]'),
  (30, 'opera', '[]', '[29]'),
  (31, 'soundtrack', '[]', '[]'),
  (32, 'musical', '[]', '[]'),
  (33, 'world', '[]', '[]'),
  (34, 'traditional', '[]', '[33]'),
  (35, 'spiritual', '[]', '[]'),
  (36, 'religious', '[]', '[35]'),
  (37, 'children', '[]', '[]'),
  (38, 'holiday', '[]', '[]'),
  (39, 'comedy', '[]', '[]'),
  (40, 'spoken-word', '[]', '[]'),
  (41, 'podcast', '[]', '[]'),
  (42, 'persian-pop', '["fa"]', '[1,33]'),
  (43, 'persian-traditional', '["fa"]', '[34]'),
  (44, 'persian-rap', '["fa"]', '[9]'),
  (45, 'luri', '["lrc"]', '[34]'),
  (46, 'gilaki', '["glk"]', '[34]'),
  (47, 'azeri', '["az"]', '[34]'),
  (48, 'kurdish', '["ku","ckb"]', '[34]'),
  (49, 'arabic-pop', '["ar"]', '[1,33]'),
  (50, 'arabic-traditional', '["ar"]', '[34]'),
  (51, 'arabic-rap', '["ar"]', '[9]'),
  (52, 'turkish-pop', '["tr"]', '[1,33]'),
  (53, 'turkish-folk', '["tr"]', '[17]'),
  (54, 'arabesk', '["tr"]', '[34]'),
  (55, 'french-pop', '["fr"]', '[1]'),
  (56, 'chanson', '["fr"]', '[]'),
  (57, 'k-pop', '["ko"]', '[1,33]'),
  (58, 'k-rock', '["ko"]', '[2,33]'),
  (59, 'k-hip-hop', '["ko"]', '[8,33]'),
  (60, 'trot', '["ko"]', '[33]'),
  (61, 'j-pop', '["ja"]', '[1,33]'),
  (62, 'j-rock', '["ja"]', '[2,33]'),
  (63, 'anime', '[]', '[]'),
  (64, 'c-pop', '["zh","yue"]', '[1,33]'),
  (65, 'mandopop', '["zh"]', '[64]'),
  (66, 'cantopop', '["yue"]', '[64]'),
  (67, 'bollywood', '[]', '[33]'),
  (68, 'indian-classical', '[]', '[29]'),
  (69, 'bhangra', '["pa"]', '[17]'),
  (70, 'devotional', '[]', '[35]'),
  (71, 'russian-pop', '["ru"]', '[1,33]'),
  (72, 'russian-chanson', '["ru"]', '[33]'),
  (73, 'armenian-pop', '["hy"]', '[1,33]'),
  (74, 'armenian-folk', '["hy"]', '[17]'),
  (75, 'afghan-pop', '["prs","ps"]', '[1,33]'),
  (76, 'afghan-traditional', '["prs","ps"]', '[34]'),
  (77, 'reggae', '[]', '[]'),
  (78, 'latin', '[]', '[]'),
  (79, 'reggaeton', '[]', '[78]'),
  (80, 'afrobeats', '[]', '[33]'),
  (81, 'gospel', '[]', '[35]'),
  (82, 'new-age', '[]', '[]'),
  (83, 'experimental', '[]', '[]'),
  (84, 'instrumental', '[]', '[]'),
  (85, 'live', '[]', '[]'),
  (86, 'cover', '[]', '[]'),
  (87, 'remix', '[]', '[]'),
  (88, 'gangsta-rap', '[]', '[9]'),
  (89, 'comedy-hip-hop', '[]', '[8]');

-- Preflight: expected_rows, matched_rows and valid_data_rows must each be 89.
SELECT
  (SELECT COUNT(*) FROM _hh_genre_taxonomy_update) AS expected_rows,
  (SELECT COUNT(*) FROM genre g JOIN _hh_genre_taxonomy_update t
    ON t.id_genre = g.id_genre AND t.slug = g.slug) AS matched_rows,
  (SELECT COUNT(*) FROM genre g JOIN _hh_genre_taxonomy_update t
    ON t.id_genre = g.id_genre AND t.slug = g.slug
    WHERE JSON_VALID(COALESCE(NULLIF(g.data, ''), '{}'))) AS valid_data_rows;

START TRANSACTION;

-- Guarded update: if any expected ID/slug is missing or any data JSON is invalid,
-- the WHERE guard prevents the update from touching any row.
UPDATE genre g
JOIN _hh_genre_taxonomy_update t
  ON t.id_genre = g.id_genre AND t.slug = g.slug
SET g.data = JSON_SET(
  COALESCE(NULLIF(g.data, ''), '{}'),
  '$.lan', JSON_EXTRACT(t.lan_json, '$'),
  '$.gnr', JSON_MERGE_PATCH(
    COALESCE(
      JSON_EXTRACT(COALESCE(NULLIF(g.data, ''), '{}'), '$.gnr'),
      JSON_OBJECT()
    ),
    JSON_OBJECT('parent', JSON_EXTRACT(t.parent_json, '$'))
  )
)
WHERE
  (SELECT COUNT(*) FROM _hh_genre_taxonomy_update) = 89
  AND (SELECT COUNT(*) FROM genre gx JOIN _hh_genre_taxonomy_update tx
       ON tx.id_genre = gx.id_genre AND tx.slug = gx.slug) = 89
  AND (SELECT COUNT(*) FROM genre gv JOIN _hh_genre_taxonomy_update tv
       ON tv.id_genre = gv.id_genre AND tv.slug = gv.slug
       WHERE JSON_VALID(COALESCE(NULLIF(gv.data, ''), '{}'))) = 89;

-- Validation: all four values should be 89 after a successful update.
SELECT
  COUNT(*) AS matched_genres,
  SUM(JSON_VALID(g.data)) AS valid_json_rows,
  SUM(JSON_TYPE(JSON_EXTRACT(g.data, '$.lan')) = 'ARRAY') AS rows_with_lan_array,
  SUM(JSON_TYPE(JSON_EXTRACT(g.data, '$.gnr.parent')) = 'ARRAY') AS rows_with_parent_array
FROM genre g
JOIN _hh_genre_taxonomy_update t
  ON t.id_genre = g.id_genre AND t.slug = g.slug;

COMMIT;
DROP TEMPORARY TABLE IF EXISTS _hh_genre_taxonomy_update;

-- End migration.