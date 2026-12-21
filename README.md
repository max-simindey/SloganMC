# MainPlugin

Главный компонент Minecraft сервера SloganMC.
Для работы нужна правильно сформированная база данных, 
конфиги и ресурспак

## Требования

- Java 21
- Paper или Spigot 1.21.8
- ProtocolLib
- NoteBlockAPI
- SkinsRestorer
- WorldEdit

## Сборка

    ./gradlew build

На выходе — `build/libs/mainplugin-1.0.jar` (shadow + remap под 1.21.8).

## Возможности

- Игроки: авторизация по паролю, профили, друзья, личные сообщения, чс, жалобы, привилегии.
- Локации: дома, варпы, телепорты, регионы с правилами, управление мирами.
- Экономика: балансы, переводы, налоги, магазины, промокоды, донат через ЮMoney.
- Мини-игры: bedwars, skywars, tntrun, duels, parkour, landio, hidenseek, skypvp, colorbattle, capybara, randomrush.
- Управление: NPC, голограммы, кастомные достижения, статистика, ресурспак, scoreboard, главное меню.
- Интеграции: Discord (мост чата и логов), Twitch (чат), сайт с API, Velocity (переключение серверов).

## Данные

Хранение — SQLite, файл `database.db` в папке плагина.
Веб-сайт и API работают на порту 8081, общение с Velocity — на портах 55550 и 55555.

## Команды

Полный список — в `src/main/resources/plugin.yml` (86 команд и права к ним).