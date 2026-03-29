USE novel_system;
DELETE FROM author_apply WHERE reason IS NULL OR TRIM(reason) = '';
