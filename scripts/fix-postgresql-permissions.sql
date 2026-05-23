-- Выполнить в pgAdmin от имени суперпользователя (postgres), БД: antivirus
-- Причина ошибки "relation users does not exist": Hibernate не смог создать таблицы
-- из-за "permission denied for schema public" (PostgreSQL 15+).

-- В pgAdmin: подключитесь к БД antivirus, затем выполните скрипт.

GRANT CONNECT ON DATABASE antivirus TO antivirus_user;
GRANT USAGE, CREATE ON SCHEMA public TO antivirus_user;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO antivirus_user;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO antivirus_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON TABLES TO antivirus_user;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON SEQUENCES TO antivirus_user;
