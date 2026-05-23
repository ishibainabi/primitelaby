-- Справочники для Postman (если DataLoader не сработал)
INSERT INTO product (name, is_blocked)
SELECT 'Антивирус лаб', false
WHERE NOT EXISTS (SELECT 1 FROM product WHERE name = 'Антивирус лаб');

INSERT INTO license_type (name, default_duration_in_days, description)
SELECT 'ПЛАТНАЯ', 365, 'Платная лицензия'
WHERE NOT EXISTS (SELECT 1 FROM license_type WHERE name = 'ПЛАТНАЯ');

INSERT INTO license_type (name, default_duration_in_days, description)
SELECT 'ПРОБНАЯ', 30, 'Пробная лицензия'
WHERE NOT EXISTS (SELECT 1 FROM license_type WHERE name = 'ПРОБНАЯ');
