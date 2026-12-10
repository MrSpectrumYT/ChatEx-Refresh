# 🇺🇸 ChatEx-Refresh

## ⚠️ WARNING

**This plugin is not ChatEx. It is a fork of the ChatEx plugin. The authors of the original ChatEx — TheJeterLP and Wizard_x. ChatEx repository — https://github.com/TheJeterLP/ChatEx.**

**ChatEx-Refresh — a modern, lightweight chat management plugin with MiniMessage, RGB/HEX gradients, anti-spam, ad blocker, and private message filtering for Paper-based Minecraft servers.**

## ✨ Features

- **Full Minecraft 1.18.2+ support** — Folia/Paper or Paper forks
- **Omnivorous Hybrid Color Parser (`Fmt`)** — seamlessly parses MiniMessage tags (`<gradient>`, `<rainbow>`, `<hover>`, `<click>`, `<shadow>`), `#RRGGBB`, `&#RRGGBB`, legacy `&`/`§` codes, and even the most cursed mixed BungeeCord HEX hybrids (`§x&f&f§0&0&0&0`) all together in the same string
- **100% Backwards-Compatible Configs** — your old `config.yml` and `locales` work right out of the box without deletion; new options are added automatically while keeping your existing formatting intact
- **24 Granular MiniMessage Permissions** — control every single tag separately so players can use gradients without dangerous `<click:run_command>` exploits
- **Private Message & Command Filtering** — applies anti-spam, ad blocker, word filter, and color checks to `/msg`, `/tell`, `/w`, `/r`, `/me`, and custom commands
- **Anti-Spam system** — configurable cooldowns to prevent chat and PM flooding
- **Smart Ad Blocker** — heuristic scoring and IP/domain filtering with bypass whitelist
- **Range Mode** — local chat with configurable radius (`!` global prefix)
- **Player Mentions** — highlights mentioned names (`@Player` or plain nickname) with configurable sound and separate local/global styles
- **Personal Chat Color** — players can set their own chat color or gradient via `/color` (stored by UUID)
- **Config & Data Integrity Protection** — never wipes broken YAML files on syntax errors; safely falls back until `/chatex reload`
- **40 languages** — including English, Русский, Українська, Қазақша, and more
- **Async Logging** — non-blocking chat and ad logs with daily rotation
- **Message formatting** — fully customizable with LuckPerms and PlaceholderAPI support

## 📁 Commands

| Command | Aliases | Permission | Description |
|---------|---------|------------|-------------|
| `/chatex` | `/chat` | - | Shows interactive help for plugin |
| `/chatex help` | `/chat help` | - | Shows command help |
| `/chatex clear` | `/chat clear` | `chatex.clear` | Clears chat for all players |
| `/chatex reload` | `/chat reload` | `chatex.reload` | Reloads config, locales, and userdata |
| `/color` | `/chatcolor`, `/msgcolor` | `chatex.color` | Set personal chat color or gradient |

## 🔑 Permissions

### General & Moderation

| Permission | Default | Description |
|------------|---------|-------------|
| `chatex.allowchat` | `true` | Allows chatting |
| `chatex.color` | `op` | Use `/color` to change personal chat color |
| `chatex.color.auto` | `op` | Automatically apply a personal chat color/gradient extracted from `color-auto.source` |
| `chatex.chat.global` | `op` | Use global chat (`!`) when ranged mode is enabled |
| `chatex.mention` | `op` | Mention other players with sound and highlight |
| `chatex.antispam.bypass` | `op` | Bypass the anti-spam system |
| `chatex.bypassads` | `op` | Bypass the AdBlocker |
| `chatex.notifyad` | `op` | Receive notification when a player tries to advertise |
| `chatex.notifyupdate` | `op` | Receive notification about new Modrinth updates |
| `chatex.clear` | `op` | Use `/chatex clear` to clear the chat |
| `chatex.reload` | `op` | Use `/chatex reload` to reload config, locales, and userdata |

### Legacy & `/color` Formatting

| Permission | Default | Description |
|------------|---------|-------------|
| `chatex.chat.colorlegacy` | `op` | Use legacy colors (`&c`, `&a`, etc.) |
| `chatex.chat.colormodifier` | `op` | Use formatting codes (`&l`, `&m`, `&n`, `&o`, `&r`) |
| `chatex.chat.colorhex` | `op` | Use HEX colors (`#RRGGBB`, `&#RRGGBB`, `&x...`) |
| `chatex.chat.colormagic` | `op` | Use magic/obfuscated text (`&k`) |
| `chatex.chat.colorgradient` | `op` | Use gradient colors in `/color` (`/color #FF0000,#00FF00&l`) |
| `chatex.chat.color` | `op` | Grants all legacy & HEX color permissions above |

### MiniMessage Tags

| Permission | Default | Description |
|------------|---------|-------------|
| `chatex.chat.minimessagelegacy` | `op` | Use MiniMessage named colors (`<red>`, `<aqua>`) |
| `chatex.chat.minimessagemodifier` | `op` | Use MiniMessage formatting (`<bold>`, `<italic>`, `<underlined>`, `<strikethrough>`, `<reset>`) |
| `chatex.chat.minimessagehex` | `op` | Use MiniMessage HEX tags (`<#FFAA00>`, `<color:#FFAA00>`) |
| `chatex.chat.minimessagemagic` | `op` | Use `<obfuscated>` / `<obf>` tag |
| `chatex.chat.minimessagegradient` | `op` | Use `<gradient>` tag |
| `chatex.chat.minimessagerainbow` | `op` | Use `<rainbow>` tag |
| `chatex.chat.minimessagetransition` | `op` | Use `<transition>` tag |
| `chatex.chat.minimessageshadow` | `op` | Use `<shadow>` tag (Minecraft 1.21.4+) |
| `chatex.chat.minimessagepride` | `op` | Use `<pride>` tag |
| `chatex.chat.minimessageurl` | `op` | Use `<click:open_url>` links |
| `chatex.chat.minimessagesuggest` | `op` | Use `<click:suggest_command>` |
| `chatex.chat.minimessagecommand` | `op` | Use `<click:run_command>` (**⚠️ Admins only!**) |
| `chatex.chat.minimessagecopy` | `op` | Use `<click:copy_to_clipboard>` |
| `chatex.chat.minimessagehover` | `op` | Use `<hover:show_text>` tooltips |
| `chatex.chat.minimessageinsertion` | `op` | Use `<insert>` tag |
| `chatex.chat.minimessagekeybind` | `op` | Use `<key>` keybind tag |
| `chatex.chat.minimessagefont` | `op` | Use `<font>` tag |
| `chatex.chat.minimessagelang` | `op` | Use `<lang>` / `<tr_or>` translatable tags (`<tr_or>` (Minecraft 1.19.4+) |
| `chatex.chat.minimessagenewline` | `op` | Use `<newline>` / `<br>` tag |
| `chatex.chat.minimessagesprite` | `op` | Use `<sprite>` tag (Minecraft 1.21.9+) |
| `chatex.chat.minimessagehead` | `op` | Use `<head>` player head tag (Minecraft 1.21.9+) |
| `chatex.chat.minimessagenbt` | `op` | Use `<nbt>` / `<data>` tags (**⚠️ Admins only!**) |
| `chatex.chat.minimessageselector` | `op` | Use `<selector>` / `<sel>` tags (**⚠️ Admins only!**) |
| `chatex.chat.minimessagescore` | `op` | Use `<score>` tag |
| `chatex.chat.minimessage` | `op` | Grants all MiniMessage permissions above (**⚠️ Do NOT give to players!**) |

## 📦 Requirements

- **Java 17+**
- **Folia/Paper or Paper forks 1.18.2+**
- **PlaceholderAPI** — optional, for custom placeholders
- **LuckPerms** — optional, for prefixes, suffixes, groups, and permissions

## 🎨 Color & Formatting Examples

| Format | Example | Result |
|--------|---------|--------|
| Legacy | `&cHello` | Red text |
| HEX (with `&`) | `&#FF0000Hello` | Red text |
| HEX (without `&`) | `#FF0000Hello` | Red text |
| Mixed Bungee HEX | `§x&f&f§0&0&0&0Hello` | Red text (yes, even cursed hybrids work) |
| Legacy + MiniMessage mix | `&f[&#88FF88Admin&r&f] <gradient:#FF0000:#00FF00>Hello</gradient>` | Works seamlessly in one string |
| MiniMessage Color | `<#FFAA00>Hello` | Orange text |
| MiniMessage Gradient | `<gradient:#FF0000:#00FF00>Hello</gradient>` | Smooth red-to-green gradient |
| MiniMessage Rainbow | `<rainbow>Hello</rainbow>` | Rainbow text |
| Personal Color (Legacy) | `/color &5&l` | Dark purple bold text |
| Personal Color (HEX) | `/color &#E43A96` or `/color #E43A96` | Pink text |
| Gradient Legacy | `/color &f,&c` | Gradient from white to red |
| Gradient (2+ colors) | `/color #FF0000,#FFAA00,#00FF00` | Multi-stop HEX gradient |
| Gradient + Modifier | `/color #FF0000,#00FF00&l` | Gradient + bold text |
| Gradient + Mixed Formats | `/color #FF0000,&#00FF00,&9` | Mixes `#`, `&#`, and `&` codes freely |
| Reset Color | `/color reset` | Removes personal color |

> **💡 Note:** `#FF0000`, `&#FF0000`, legacy `&`/`§` codes, and MiniMessage tags can be mixed freely in chat, `config.yml`, and locale files. The `/color` command supports `#FF0000`, `&#FF0000`, and `&` codes (including mixed together in gradients)!

## ⚠️ Important Notes

### Server Software Compatibility
This plugin is built on Paper's Adventure API and tested exclusively on **Folia**, **Leaf**, **Paper**, **Pufferfish**, and **Purpur** (`1.18.2+`).

**Not supported:**
- ❌ **Spigot / CraftBukkit** (Uses outdated API incompatible with the plugin's architecture — use `4.6.1` if you are still on Spigot)
- ❌ Any Minecraft Bedrock
- ❌ Cardboard (Spigot-Fabric compatibility layer)
- ❌ Hybrid server software (Arclight, Magma, Mohist, etc.)
- ❌ Mod loaders (Fabric, Forge, LegacyFabric, LiteLoader, NeoForge, Quilt, etc.)
- ❌ Proxy servers (BungeeCord, Velocity, Waterfall, etc.)
- ❌ Vanilla Minecraft Java

### Migration & Updating Guide

#### Migrating from Original ChatEx or Versions Below 4.3.0
- ⚠️ **Breaking Changes:** Configs and locales from original **ChatEx** or **ChatEx-Refresh `< 4.3.0`** are **NOT compatible** with `4.3.0+`.
- **Clean reinstall required:** You **must** delete your old `config.yml` and `locales` folder before starting the server — original ChatEx configs contain many obsolete/unused keys and incompatible locale structures.
- **API Removed:** The legacy `ChatExAPI` has been completely removed — third-party plugins hooking into `ChatExAPI` will break.

#### Updating from ChatEx-Refresh 4.3.0+ or 5.0.0 to 5.1.0
- **`config.yml` is 100% compatible** — thanks to the hybrid color parser, your existing `config.yml` with legacy/HEX codes will continue to work without issues, and new options will be added automatically on startup.
- **Recreating `locales` is strongly recommended** — while old locale files won't crash the plugin, the entire localization structure has been overhauled in `5.1.0` with new MiniMessage formatting, interactive clickable menus, and integrity messages. Delete the `locales` folder (or your language file) to get the clean, updated translations.
- **`userdata.yml` UUID migration** — personal colors now strictly use player UUIDs instead of nicknames. Old nickname-based entries are automatically migrated in the background upon first load.
- *Note on Version 5.0.0:* Version `5.0.0` was an unsuccessful public build. Version `5.1.0` was released specifically to fix critical issues and replace `5.0.0`. **Version 5.0.0 should be considered obsolete and ignored.**

## 📣 bStats

![bStats](https://bstats.org/signatures/bukkit/ChatEx-Refresh.svg)

## 📄 License
This project is licensed under the **GNU General Public License v2.0** — you are free to use, modify, and distribute it, as long as you keep the same license.

## 💬 Support
If you encounter issues or have questions:
1. Check that you have **Java 17+**
2. Verify your server is running **Folia/Paper or Paper forks 1.18.2+**
3. Read the console for error messages

## 🌐 Contacts
- **Discord/Telegram:** @MrSpectrumYT
- **Bug reports & feature requests:** Contact via Discord/Telegram or GitHub Issues


# 🇷🇺 ChatEx-Refresh

## ⚠️ ВНИМАНИЕ

**Этот плагин — не оригинальный ChatEx, а его форк. Авторы оригинального ChatEx — TheJeterLP и Wizard_x. Репозиторий оригинального ChatEx — https://github.com/TheJeterLP/ChatEx.**

**ChatEx-Refresh — современный и лёгкий плагин для управления чатом на Minecraft-серверах на базе Paper с поддержкой MiniMessage, RGB/HEX-градиентов, антиспама, антирекламы и фильтрации личных сообщений.**

## ✨ Возможности

- **Полная поддержка Minecraft 1.18.2+** — Folia/Paper форки Paper
- **Всеядный гибридный парсер цветов (`Fmt`)** — одновременно переваривает теги MiniMessage (`<gradient>`, `<rainbow>`, `<hover>`, `<click>`, `<shadow>`), `#RRGGBB`, `&#RRGGBB`, legacy-коды `&`/`§` и даже самые бредовые гибриды BungeeCord HEX с параграфами и амперсандами вперемешку (`§x&f&f§0&0&0&0`) в одной строке
- **Полная совместимость со старыми конфигами** — ваши старые `config.yml` и `locales` с `&`-кодами работают из коробки без необходимости их удалять; новые параметры добавятся в конфиг автоматически
- **24 гранулярных права для MiniMessage** — настраивайте доступ к каждому тегу отдельно, чтобы игроки могли писать градиентом без опасных уязвимостей вроде `<click:run_command>`
- **Фильтрация личных сообщений и команд** — антиспам, антиреклама, фильтр запрещённых слов и проверка прав на цвета работают в `/msg`, `/tell`, `/w`, `/r`, `/me` и любых других указанных командах
- **Система антиспама** — настраиваемая задержка между сообщениями для защиты от флуда
- **Умный антирекламный фильтр (Ad Blocker)** — эвристическая оценка сообщений и блокировка IP-адресов/доменов с белым списком исключений
- **Локальный и глобальный чат (Range Mode)** — общение в заданном радиусе с префиксом `!` для глобального чата
- **Упоминания игроков** — подсветка ника в чате (`@Ник` или без `@`) со звуковым уведомлением и раздельным стилем для локального и глобального чата
- **Личный цвет чата** — игроки могут выбрать собственный цвет или градиент через `/color` (сохраняется по UUID)
- **Защита целостности конфигов и базы данных** — плагин никогда не затрёт сломанный YAML-файл при ошибке синтаксиса, а безопасно продолжит работу до исправления через `/chatex reload`
- **34 языка** — включая Русский, English, Українська, Қазақша и другие
- **Асинхронное логирование** — запись логов чата и рекламы без нагрузки на основной поток сервера с ежедневной ротацией файлов
- **Гибкое форматирование** — полная настройка внешнего вида сообщений с поддержкой LuckPerms и PlaceholderAPI

## 📁 Команды

| Команда | Алиасы | Право | Описание |
|---------|--------|-------|----------|
| `/chatex` | `/chat` | - | Показывает интерактивную справку по плагину |
| `/chatex help` | `/chat help` | - | Показывает справку по командам |
| `/chatex clear` | `/chat clear` | `chatex.clear` | Очищает чат для всех игроков |
| `/chatex reload` | `/chat reload` | `chatex.reload` | Перезагружает конфиг, локализации и базу игроков |
| `/color` | `/chatcolor`, `/msgcolor` | `chatex.color` | Устанавливает личный цвет или градиент в чате |

## 🔑 Права (Permissions)

### Основные и модерация

| Право | По умолчанию | Описание |
|-------|--------------|----------|
| `chatex.allowchat` | `true` | Разрешает писать в чат |
| `chatex.color` | `op` | Доступ к команде `/color` для смены цвета чата |
| `chatex.color.auto` | `op` | Автоматически применять личный цвет или градиент чата из плейсхолдера `color-auto.source` |
| `chatex.chat.global` | `op` | Доступ к глобальному чату (`!`) при включённом локальном режиме |
| `chatex.mention` | `op` | Разрешает упоминать игроков со звуком и подсветкой ника |
| `chatex.antispam.bypass` | `op` | Обход задержки антиспама |
| `chatex.bypassads` | `op` | Обход проверки на рекламу (AdBlocker) |
| `chatex.notifyad` | `op` | Уведомления при попытке игрока прорекламировать IP/сайт |
| `chatex.notifyupdate` | `op` | Уведомления о выходе новых версий на Modrinth при входе |
| `chatex.clear` | `op` | Доступ к `/chatex clear` для очистки чата |
| `chatex.reload` | `op` | Доступ к `/chatex reload` для перезагрузки конфига, языков и базы |

### Legacy и `/color` форматирование

| Право | По умолчанию | Описание |
|-------|--------------|----------|
| `chatex.chat.colorlegacy` | `op` | Использование стандартных цветов (`&c`, `&a` и т. д.) |
| `chatex.chat.colormodifier` | `op` | Использование кодов форматирования (`&l`, `&m`, `&n`, `&o`, `&r`) |
| `chatex.chat.colorhex` | `op` | Использование HEX-цветов (`#RRGGBB`, `&#RRGGBB`, `&x...`) |
| `chatex.chat.colormagic` | `op` | Использование магического текста (`&k`) |
| `chatex.chat.colorgradient` | `op` | Использование градиентов в `/color` (`/color #FF0000,#00FF00&l`) |
| `chatex.chat.color` | `op` | Выдаёт все права на legacy и HEX-цвета выше |

### Теги MiniMessage

| Право | По умолчанию | Описание |
|-------|--------------|----------|
| `chatex.chat.minimessagelegacy` | `op` | Именованные цвета MiniMessage (`<red>`, `<aqua>`) |
| `chatex.chat.minimessagemodifier` | `op` | Форматирование MiniMessage (`<bold>`, `<italic>`, `<underlined>`, `<strikethrough>`, `<reset>`) |
| `chatex.chat.minimessagehex` | `op` | HEX-теги MiniMessage (`<#FFAA00>`, `<color:#FFAA00>`) |
| `chatex.chat.minimessagemagic` | `op` | Тег `<obfuscated>` / `<obf>` |
| `chatex.chat.minimessagegradient` | `op` | Тег градиента `<gradient>` |
| `chatex.chat.minimessagerainbow` | `op` | Радужный тег `<rainbow>` |
| `chatex.chat.minimessagetransition` | `op` | Тег перехода `<transition>` |
| `chatex.chat.minimessageshadow` | `op` | Тег тени текста `<shadow>` (Minecraft 1.21.4+) |
| `chatex.chat.minimessagepride` | `op` | Тег `<pride>` |
| `chatex.chat.minimessageurl` | `op` | Кликабельные ссылки `<click:open_url>` |
| `chatex.chat.minimessagesuggest` | `op` | Подстановка команды по клику `<click:suggest_command>` |
| `chatex.chat.minimessagecommand` | `op` | Выполнение команды по клику `<click:run_command>` (**⚠️ Только админам!**) |
| `chatex.chat.minimessagecopy` | `op` | Копирование в буфер обмена `<click:copy_to_clipboard>` |
| `chatex.chat.minimessagehover` | `op` | Всплывающие подсказки `<hover:show_text>` |
| `chatex.chat.minimessageinsertion` | `op` | Тег `<insert>` |
| `chatex.chat.minimessagekeybind` | `op` | Тег клавиш `<key>` |
| `chatex.chat.minimessagefont` | `op` | Смена шрифта `<font>` |
| `chatex.chat.minimessagelang` | `op` | Теги перевода `<lang>` / `<tr_or>` (`<tr_or>` работает с 1.19.4+) |
| `chatex.chat.minimessagenewline` | `op` | Перенос строки `<newline>` / `<br>` |
| `chatex.chat.minimessagesprite` | `op` | Тег спрайтов `<sprite>` (Minecraft 1.21.9+) |
| `chatex.chat.minimessagehead` | `op` | Тег головы игрока `<head>` (Minecraft 1.21.9+) |
| `chatex.chat.minimessagenbt` | `op` | Теги `<nbt>` / `<data>` (**⚠️ Только админам!**) |
| `chatex.chat.minimessageselector` | `op` | Теги селекторов `<selector>` / `<sel>` (**⚠️ Только админам!**) |
| `chatex.chat.minimessagescore` | `op` | Тег `<score>` |
| `chatex.chat.minimessage` | `op` | Выдаёт все права MiniMessage выше (**⚠️ Не выдавать игрокам!**) |

## 📦 Требования

- **Java 17+**
- **Folia/Paper или форки Paper 1.18.2+**
- **PlaceholderAPI** — опционально, для кастомных плейсхолдеров
- **LuckPerms** — опционально, для префиксов, суффиксов, групп и прав

## 🎨 Примеры цветов и форматирования

| Формат | Пример | Результат |
|--------|--------|-----------|
| Legacy | `&cПривет` | Красный текст |
| HEX (с `&`) | `&#FF0000Привет` | Красный текст |
| HEX (без `&`) | `#FF0000Привет` | Красный текст |
| Гибридный Bungee HEX | `§x&f&f§0&0&0&0Привет` | Красный текст (да, работают даже такие гибриды) |
| Микс Legacy + MiniMessage | `&f[&#88FF88Админ&r&f] <gradient:#FF0000:#00FF00>Привет</gradient>` | Отлично работает в одной строке |
| MiniMessage цвет | `<#FFAA00>Привет` | Оранжевый текст |
| MiniMessage градиент | `<gradient:#FF0000:#00FF00>Привет</gradient>` | Плавный градиент от красного к зелёному |
| MiniMessage радуга | `<rainbow>Привет</rainbow>` | Радужный текст |
| Личный цвет (Legacy) | `/color &5&l` | Тёмно-фиолетовый жирный текст |
| Личный цвет (HEX) | `/color &#E43A96` или `/color #E43A96` | Розовый текст |
| Legacy-градиент | `/color &f,&c` | Градиент от белого к красному |
| Градиент (2+ цвета) | `/color #FF0000,#FFAA00,#00FF00` | Многоцветный HEX-градиент |
| Градиент + модификатор | `/color #FF0000,#00FF00&l` | Градиент + жирный шрифт |
| Смешанный градиент | `/color #FF0000,&#00FF00,&9` | Свободно смешивает `#`, `&#` и `&` коды |
| Сброс цвета | `/color reset` | Убирает личный цвет |

> **💡 Примечание:** Форматы `#FF0000`, `&#FF0000`, legacy-коды `&`/`§` и теги MiniMessage можно свободно смешивать в чате, в `config.yml` и в файлах локализации. В команде `/color` поддерживаются коды `#FF0000`, `&#FF0000` и `&` (в том числе в градиентах вперемешку)!

## ⚠️ Важные примечания

### Совместимость с ядрами серверов
Плагин построен на современном Paper Adventure API и протестирован исключительно на **Folia**, **Leaf**, **Paper**, **Pufferfish** и **Purpur** (`1.18.2+`).

**Не поддерживаются:**
- ❌ **Spigot / CraftBukkit** (используют устаревшее API, несовместимое с новой архитектурой плагина — если вы всё ещё на Spigot, используйте версию `4.6.1`)
- ❌ Любой Minecraft Bedrock
- ❌ Cardboard (прослойка совместимости Spigot-Fabric)
- ❌ Гибридные ядра (Arclight, Magma, Mohist и др.)
- ❌ Загрузчики модов (Fabric, Forge, LegacyFabric, LiteLoader, NeoForge, Quilt и др.)
- ❌ Прокси-серверы (BungeeCord, Velocity, Waterfall и др.)
- ❌ Ванильный сервер Minecraft Java

### Миграция и обновление

#### Переезд с оригинального ChatEx или версий ниже 4.3.0
- ⚠️ **Важно:** Конфиги и локализации от оригинального **ChatEx** или **ChatEx-Refresh `< 4.3.0`** **НЕ совместимы** с версиями `4.3.0+`.
- **Требуется чистая установка:** Перед запуском сервера **обязательно удалите** старый `config.yml` и папку `locales` — в конфигах оригинального ChatEx много устаревшего мусора, неиспользуемых параметров и несовместимая структура языковых файлов.
- **Удаление API:** Устаревший `ChatExAPI` полностью вырезан — сторонние плагины, которые использовали `ChatExAPI`, работать не будут.

#### Обновление с ChatEx-Refresh 4.3.0+ или 5.0.0 до 5.1.0
- **`config.yml` полностью совместим** — благодаря гибридному парсеру цветов ваш текущий `config.yml` со старыми legacy/HEX-кодами продолжит работать без проблем, а новые параметры добавятся автоматически при запуске.
- **Папку `locales` настоятельно рекомендуется пересоздать** — хотя старые файлы локализации не сломают плагин, в `5.1.0` вся структура языковых файлов была полностью перелопачена (добавлено оформление на MiniMessage, кликабельные меню и сообщения системы целостности). Удалите папку `locales` (или свой языковой файл), чтобы получить актуальные и чистые переводы.
- **Миграция `userdata.yml` на UUID** — личные цвета теперь хранятся строго по UUID игроков вместо ников. Старые записи по никам автоматически перенесутся в фоновом режиме при первом запуске.
- *Примечание о версии 5.0.0:* Версия `5.0.0` была неудачной публичной сборкой. Версия `5.1.0` выпущена специально для исправления критических проблем и замены `5.0.0`. **Версию 5.0.0 следует считать устаревшей и игнорировать.**

## 📣 bStats

![bStats](https://bstats.org/signatures/bukkit/ChatEx-Refresh.svg)

## 📄 Лицензия
Проект распространяется под лицензией **GNU General Public License v2.0** — вы можете свободно использовать, изменять и распространять его при условии сохранения той же лицензии.

## 💬 Поддержка
Если возникли проблемы или вопросы:
1. Убедитесь, что у вас установлена **Java 17+**
2. Проверьте, что сервер работает на **Folia/Paper или форках Paper 1.18.2+**
3. Посмотрите сообщения об ошибках в консоли сервера

## 🌐 Контакты
- **Discord/Telegram:** @MrSpectrumYT
- **Баг-репорты и предложения:** через Discord/Telegram или GitHub Issues
