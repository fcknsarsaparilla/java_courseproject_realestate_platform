# Инструкция по развёртыванию — РиелторПро

## Требования к окружению

| Компонент | Версия |
|-----------|--------|
| JDK | 21+ (рекомендуется 21 LTS) |
| Apache Tomcat | 11.0+ |
| PostgreSQL | 16+ (рекомендуется 17) |
| Maven | 3.9+ |

---

## Шаг 1: Подготовка PostgreSQL

### 1.1 Создать базу данных и пользователя

```sql
-- Подключиться как postgres
psql -U postgres

-- Создать пользователя
CREATE USER realestate_user WITH PASSWORD 'your_secure_password';

-- Создать базу данных
CREATE DATABASE realestate_db
    ENCODING = 'UTF8'
    LC_COLLATE = 'ru_RU.UTF-8'
    LC_CTYPE = 'ru_RU.UTF-8'
    OWNER = realestate_user;

-- Выдать права
GRANT ALL PRIVILEGES ON DATABASE realestate_db TO realestate_user;
```

> Если локали `ru_RU.UTF-8` нет, используйте `en_US.UTF-8` или `C`.

### 1.2 Инициализировать схему

```bash
psql -U realestate_user -d realestate_db -f src/main/resources/db/init.sql
```

Скрипт создаст:
- ENUM-типы (`user_role`, `property_type`, `viewing_status`, `transaction_status`)
- Все таблицы с индексами и внешними ключами
- Триггеры для обновления `updated_at`
- Администратора по умолчанию: `admin@realestate.com` / `Admin@123`

---

## Шаг 2: Настройка `persistence.xml`

Отредактируйте файл `src/main/resources/META-INF/persistence.xml`:

```xml
<property name="jakarta.persistence.jdbc.url"
          value="jdbc:postgresql://localhost:5432/realestate_db"/>
<property name="jakarta.persistence.jdbc.user"
          value="realestate_user"/>
<property name="jakarta.persistence.jdbc.password"
          value="your_secure_password"/>
```

**Важно:** значение `hibernate.hbm2ddl.auto` установлено в `validate` —
Hibernate проверяет схему, но не изменяет её. Схема создаётся вручную через `init.sql`.

---

## Шаг 3: Сборка WAR-файла

```bash
# Из корня проекта
mvn clean package -DskipTests

# WAR будет создан по пути:
# target/realestate.war
```

Для запуска тестов перед сборкой (требует PostgreSQL):
```bash
mvn clean package
```

---

## Шаг 4: Установка Tomcat 11

```bash
# Скачать Apache Tomcat 11
wget https://dlcdn.apache.org/tomcat/tomcat-11/v11.0.x/bin/apache-tomcat-11.0.x.tar.gz
tar -xzf apache-tomcat-11.0.x.tar.gz -C /opt/
export CATALINA_HOME=/opt/apache-tomcat-11.0.x
```

---

## Шаг 5: Деплой WAR в Tomcat

### Вариант A: Копирование в webapps (рекомендуется)

```bash
# Остановить Tomcat (если запущен)
$CATALINA_HOME/bin/shutdown.sh

# Скопировать WAR
cp target/realestate.war $CATALINA_HOME/webapps/

# Запустить Tomcat
$CATALINA_HOME/bin/startup.sh

# Проверить логи
tail -f $CATALINA_HOME/logs/catalina.out
```

После старта приложение будет доступно по адресу:
```
http://localhost:8080/realestate/
```

### Вариант B: Деплой в ROOT (без пути)

```bash
# Удалить существующий ROOT
rm -rf $CATALINA_HOME/webapps/ROOT

# Скопировать WAR как ROOT.war
cp target/realestate.war $CATALINA_HOME/webapps/ROOT.war

# Запустить Tomcat
$CATALINA_HOME/bin/startup.sh
```

Приложение будет доступно по адресу:
```
http://localhost:8080/
```

---

## Шаг 6: Проверка работоспособности

1. Откройте браузер: `http://localhost:8080/realestate/`
2. Должна открыться страница поиска объявлений
3. Войдите как администратор: `admin@realestate.com` / `Admin@123`
4. Перейдите в панель администратора: `/admin`

---

## Логи приложения

Логи пишутся в:
```
$CATALINA_HOME/logs/realestate.log
$CATALINA_HOME/logs/catalina.out
```

Для изменения уровня логирования отредактируйте `src/main/resources/log4j2.xml`:
```xml
<Logger name="com.realestate" level="DEBUG"> <!-- DEBUG для разработки -->
<Logger name="com.realestate" level="INFO">  <!-- INFO для продакшна -->
```

---

## Конфигурация Tomcat (рекомендации для продакшна)

### `$CATALINA_HOME/conf/server.xml` — HTTPS:
```xml
<Connector port="8443" protocol="org.apache.coyote.http11.Http11NioProtocol"
           maxThreads="150" SSLEnabled="true">
    <SSLHostConfig>
        <Certificate certificateKeystoreFile="conf/keystore.jks"
                     type="RSA" />
    </SSLHostConfig>
</Connector>
```

### Увеличение памяти JVM (`$CATALINA_HOME/bin/setenv.sh`):
```bash
export CATALINA_OPTS="-Xms512m -Xmx2g -XX:+UseG1GC"
```

---

## Учётные данные по умолчанию

| Роль | Email | Пароль |
|------|-------|--------|
| ADMIN | `admin@realestate.com` | `Admin@123` |

**Обязательно смените пароль администратора после первого входа!**

---

## Архитектура проекта (краткая схема)

```
Браузер → Tomcat 11 → Фильтры (Auth, CSRF, Encoding)
                    → Сервлеты (@WebServlet)
                    → Сервисный слой (бизнес-логика + транзакции)
                    → DAO (EntityManager / JPQL)
                    → HikariCP → PostgreSQL
                    ↓
                 JSP + Bootstrap 5.3
```

---

## Команды сборки

```bash
# Компиляция
mvn clean compile

# Тесты
mvn test

# WAR (без тестов)
mvn clean package -DskipTests

# WAR + тесты
mvn clean package
```
