RegTime — плагин для Paper 1.21.1 + PlaceholderAPI.

Плейсхолдер для TAB:
  %regtime_time%

Пример:
  49 ч. 37 мин.

Считает время от поля joined в таблице librepremium_data базы:
  plugins/LibreLogin/user-data.db

joined хранится как Unix timestamp в миллисекундах.
Плагин открывает SQLite в режиме только для чтения и обновляет кэш раз в 60 секунд.

Сборка JAR:
  Требуется JDK 21 и Maven 3.9+.
  В папке проекта выполнить: mvn clean package
  Готовый файл появится в target/regtime-1.0.0.jar

Установка:
  Скопировать target/regtime-1.0.0.jar в папку plugins/ сервера.
  Полностью перезапустить сервер.

Проверка:
  /papi parse me %regtime_time%

После успешной проверки в TAB укажи строку:
  - "&7Наиграно: &f%regtime_time%"
