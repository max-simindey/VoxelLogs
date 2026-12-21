# VoxelLogs

Логи чата, наказаний, отчётов, приватов и прочих событий для Spigot/Paper + мост событий mcAuth через Velocity.

## Зависимости

- Paper 1.20.1+
- Java 17+
- AdvancedBan 2.3.0
- CdChunkPrivate 0.0.2
- TigerReports
- PlayerPoints 3.2.7
- LuckPerms 5.4
- VaultAPI 1.7
- EssentialsX 2.19.0
- mcAuth 1.7.12

## Структура

```
VoxelLogs/
├── spigot/                  # серверный плагин (Spigot/Paper 1.20+)
│   ├── build.gradle
│   ├── libs/                # локальные API-джары (нужны для компиляции)
│   └── src/main/
│       ├── templates/       # шаблон plugin.yml (генерируется в сборку)
│       ├── java/  resources/
├── velocity/                # прокси-плагин (Velocity 3.x)
│   ├── build.gradle
│   ├── lib/                 # mcAuth API (нужен для компиляции)
│   └── src/main/
│       ├── templates/       # шаблон BuildConstants.java (подставляет версию)
│       └── java/
├── settings.gradle          # оба модуля подключены сюда
├── gradle.properties        # версия Spigot-плагина
└── gradlew
```

Это один Gradle-проект с двумя модулями — исходники лежат в отдельных папках, но собираются одной командой.

## Сборка

Нужен JDK 17 или новее (проверено на 17, 21 и 25).

```bash
./gradlew build              # оба плагина
./gradlew :spigot:build      # только Spigot-плагин
./gradlew :velocity:build    # только Velocity-плагин
./gradlew clean              # очистить сборки
```

Windows: `gradlew.bat build`.

Готовые артефакты:

| Плагин | Файл |
|--------|------|
| Spigot | `spigot/build/libs/VoxelLogs-<версия>-all.jar` |
| Velocity | `velocity/build/libs/VoxelLogsVelocity-<версия>.jar` |

Версия Spigot-плагина задаётся в `gradle.properties` (`version=...`), версия Velocity-плагина — в `velocity/build.gradle` (`version = '...'`).

## Установка

- `VoxelLogs-*-all.jar` → `plugins/` Spigot-сервера.
- `VoxelLogsVelocity-*.jar` → `plugins/` Velocity. Плагину требуется [mcAuth](https://github.com/revxrsal/mcAuth) — он объявлен в `velocity-plugin.json` как зависимость `mcauth` и в сборку не входит.

## Зависимости для сборки

`spigot/libs/` и `velocity/lib/` содержат джары, которые не публикуются в публичных репозиториях. Без них проект не соберётся — эти папки не должны попасть в `.gitignore`.
