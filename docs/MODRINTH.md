# Display Model Optimizer

Client-side rendering optimization for item and block displays. It caches supported models, skips displays outside the camera view or your chosen distance, and can hide displays behind opaque blocks with Entity Culling.

The [latest stable release](https://github.com/gasada-dev/display-model-optimizer/releases/latest) contains separate client JARs for **Minecraft 26.3, 26.2 and 1.21.11**. Use **Fabric Loader 0.19.5+** and Java 25 for 26.3 or 26.2, or Java 21 for 1.21.11.

Press **↑** in a world to set the display distance from **1 to 50 blocks**, with **18** as the default. Old numeric settings of zero or below, or above 50, use 50 blocks. Mod Menu is optional. Fabric API enables the additional geometry cache with a supported Renderer API. [Compatibility and historical performance results](https://github.com/gasada-dev/display-model-optimizer#requirements)

## Русский

Мод снижает нагрузку на отрисовку item_display и block_display на клиенте. Он кэширует поддерживаемые модели, скрывает декорации вне поля зрения или выбранной дальности, а с Entity Culling может скрывать их за непрозрачными блоками.

В [последнем стабильном релизе](https://github.com/gasada-dev/display-model-optimizer/releases/latest) есть отдельные JAR для **Minecraft 26.3, 26.2 и 1.21.11**. Нужен **Fabric Loader 0.19.5+**. Для 26.3 и 26.2 используется Java 25, для 1.21.11 — Java 21.

Нажмите **↑** в мире, чтобы выставить дальность от **1 до 50 блоков**. По умолчанию используется **18**. Старые числовые значения 0 и ниже или выше 50 при загрузке дают дальность 50 блоков. Mod Menu необязателен. Для дополнительного кэша геометрии нужен Fabric API с совместимым Renderer API. [Совместимость и исторические замеры](https://github.com/gasada-dev/display-model-optimizer/blob/main/README.ru.md#требования)

Авторы форка и оригинала — **gasada** и **Nodelll**. [Оригинальный мод](https://github.com/Nodelll/display-model-optimizer) · [Лицензии](https://github.com/gasada-dev/display-model-optimizer/blob/main/LICENSE)
