# Mod Menu integration

Mod Menu is optional. The settings screen opens with **↑** in a world or through the mod list. See the [supported versions](../README.md#requirements) and the [0.9 beta downloads](https://github.com/gasada-dev/display-model-optimizer/releases/tag/v0.9.0-beta.1).

## Mod card

| Feature | Integration |
| --- | --- |
| Icon, author, version, license | Packaged icon, gasada and Nodelll, installed mod version and MIT AND GPL-3.0-only from Fabric metadata |
| Name, summary, description | Official translation keys in `en_us` and `ru_ru`; description stays one sentence |
| Client badge | Automatically supplied by Mod Menu from `environment: client` |
| Website and issue reporting | Standard Fabric `homepage` and `issues` contacts |
| Source code | Standard Fabric `sources` contact, displayed by Mod Menu |
| Additional links | Localized downloads, changelog and user guide in `custom.modmenu.links` |
| Configuration button | Official `getModConfigScreenFactory()` entrypoint |
| Update notification | Official `getUpdateChecker()` and `UpdateInfo` APIs, with translated version message |

The mod is a standalone client optimization tool. Library/deprecated badges, parent modules and modpack ownership do not describe it, so those declarations are omitted. It does not register settings screens or update checkers for other mods.

## Configuration

| Tab | Contents |
| --- | --- |
| General | Master switch for DMO optimizations, block model cache, off-screen culling, occlusion option and display distance mode |
| Advanced | Debug HUD, JSON export and report path, model cache capacity and geometry cache switch, plus draw-index threshold and verification interval on 26.3 and 26.2 |
| About | Installed versions, authors, Entity Culling status, downloads and the “What the mod does” guide |

Every option has an English/Russian tooltip. Hover a numeric field or its label to see its range and purpose. Vanilla buttons and edit boxes provide keyboard focus and narration; the screen narration also includes the current tab and validation status. Changes stay in a single draft across tabs and resizing. Save validates the entire draft, including hidden fields, and uses the existing atomic settings writer. Cancel and Escape discard edits. Reset changes the draft only.

The default distance cap is **18 blocks**. Choose a limit of **1–50 blocks** or use Minecraft's range with **Unlimited** (`displayRenderDistance=unlimited`). Older numeric values of zero or below, or above 50, still load as **50**.

## Debug HUD

In **Advanced**, turn on **Debug HUD**, save, and return to the world. The panel is off by default and works independently of the DMO master switch. It counts item and block displays that reach the world renderer's visibility check. **Sent to rendering** counts displays with model data passed to the renderer. Distance and frustum counts include Minecraft's own checks. Occlusion counts displays skipped by Entity Culling. A display can also be omitted by other checks, such as chunk visibility.

Cache hits and timing come from the latest sampling interval. Cache memory estimates the vertex payload of the active geometry cache. DMO CPU time is estimated from time spent in instrumented cache and draw lookup paths. Sodium and Iris indicate whether the mod is loaded.

Select **Export debug JSON** in **Advanced**. It creates a new file under `debug/display-model-optimizer/` in the Minecraft instance. The field beside the button shows the path and supports copying. The report contains active settings, mod and runtime versions, and the latest sample if the HUD collected one in the current world. Reports can be attached to an issue manually. [Report a bug](https://github.com/gasada-dev/display-model-optimizer/issues)

## Updates

The checker is invoked by Mod Menu on its worker thread. Mod Menu's global update switch, per-mod exclusion list and preferred channel apply. The checker does not add a startup hook, background timer or automatic installer.

It reads the project's public GitHub release feed, chooses the highest newer semantic version with an uploaded `display-model-optimizer-VERSION+mcMINECRAFT.jar` asset, and requires the asset version to match the release tag. A stable preference excludes pre-releases; beta includes beta/release candidates and stable releases; alpha includes all channels. GitHub pre-releases with a plain numeric version are treated as beta. Unknown pre-release identifiers are treated as alpha.

Only release pages in this repository can be returned to Mod Menu. The request has 5-second connection/read timeouts, disables redirects and limits the body to 2 MiB. Offline operation, HTTP errors, API rate limits and invalid responses return no update notification. Version selection is tested without making network requests.

This custom source works before a Modrinth project exists and replaces Mod Menu's default Modrinth hash lookup for this mod. Releasing to Modrinth does not require changing the metadata links; GitHub releases remain the update source.

## Русский

Интеграция включает локализованную карточку мода, логотип, авторов gasada и Nodelll, лицензии MIT и GPL-3.0-only, стандартный значок клиентского мода, ссылки на сайт, исходники, ошибки, скачивание, историю изменений и инструкцию.

Нажмите **↑** в мире, чтобы открыть настройки. Во вкладке **«Основное»** можно переключить **«Оптимизации DMO»** и задать дальность от **1 до 50 блоков** или выбрать **«Без лимита»**. По умолчанию действует лимит **18 блоков**.

Во вкладке **«Дополнительно»** включите **Debug HUD**, сохраните настройки и вернитесь в мир. Панель работает и с выключенными оптимизациями. Для баг-репорта снова откройте настройки и нажмите **«Экспорт JSON»**. Файл появится в `debug/display-model-optimizer/` внутри папки экземпляра Minecraft. Полный путь доступен рядом с кнопкой. JSON содержит применённые настройки, версии модов и последний замер из мира, если HUD успел его собрать.

Уведомления об обновлениях поступают из релизов GitHub. Учитываются запущенная версия Minecraft и выбранный в Mod Menu канал обновлений. Отключение проверки в Mod Menu распространяется и на наш мод. При выборе обновления открывается страница релиза, самостоятельной установки файлов нет. Ошибки сети не мешают игре. Дополнительные библиотеки настроек не нужны; Mod Menu и Entity Culling остаются необязательными.

## API references

- [Mod Menu 21.0.0 developer documentation](https://github.com/TerraformersMC/ModMenu/tree/v21.0.0#developers)
- [ModMenuApi](https://github.com/TerraformersMC/ModMenu/blob/v21.0.0/src/main/java/com/terraformersmc/modmenu/api/ModMenuApi.java)
- [UpdateChecker](https://github.com/TerraformersMC/ModMenu/blob/v21.0.0/src/main/java/com/terraformersmc/modmenu/api/UpdateChecker.java)
- [UpdateInfo](https://github.com/TerraformersMC/ModMenu/blob/v21.0.0/src/main/java/com/terraformersmc/modmenu/api/UpdateInfo.java)
